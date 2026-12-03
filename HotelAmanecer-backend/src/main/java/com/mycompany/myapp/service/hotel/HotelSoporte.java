package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.MetodoPago;
import com.mycompany.myapp.domain.enumeration.TipoDocumento;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;

/** Reglas y utilidades compartidas por los servicios del hotel. */
public final class HotelSoporte {

    /** Zona horaria del hotel: "hoy" se calcula con la hora de Lima. */
    public static final ZoneId ZONA = ZoneId.of("America/Lima");

    public static final String HORA_ENTRADA = "14:00";
    public static final String HORA_SALIDA = "12:00";

    /** Una reserva en estos estados ocupa la habitación en sus fechas. */
    public static final Set<EstadoReserva> ESTADOS_QUE_OCUPAN = EnumSet.of(
        EstadoReserva.PENDIENTE_PAGO,
        EstadoReserva.CONFIRMADA,
        EstadoReserva.ACTIVA
    );

    /** Prefijo obligatorio del n.° de operación según el método de pago. */
    public static final Map<MetodoPago, String> PREFIJOS_PAGO = Map.of(MetodoPago.TARJETA, "PT", MetodoPago.YAPE, "PY", MetodoPago.PLIN, "PP");

    /** Cantidad exacta de dígitos de cada documento. */
    public static final Map<TipoDocumento, Integer> DIGITOS_DOCUMENTO = Map.of(
        TipoDocumento.DNI,
        8,
        TipoDocumento.CARNET_EXTRANJERIA,
        9,
        TipoDocumento.PASAPORTE,
        9
    );

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_CODIGO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private HotelSoporte() {}

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    /** Error 400 con un mensaje que el frontend muestra tal cual. */
    public static HotelException error(String mensaje) {
        return new HotelException(HttpStatus.BAD_REQUEST, mensaje);
    }

    public static HotelException noEncontrado(String mensaje) {
        return new HotelException(HttpStatus.NOT_FOUND, mensaje);
    }

    public static HotelException prohibido(String mensaje) {
        return new HotelException(HttpStatus.FORBIDDEN, mensaje);
    }

    public static String nombreCompleto(Usuario usuario) {
        if (usuario == null) {
            return "—";
        }
        return (nvl(usuario.getNombres()) + " " + nvl(usuario.getApellidos())).trim();
    }

    public static String descripcionHabitacion(Habitacion habitacion) {
        return habitacion == null ? "—" : habitacion.getNumero() + " · " + habitacion.getTipoHabitacion();
    }

    public static String nvl(String valor) {
        return valor == null ? "" : valor;
    }

    public static String nombreDocumento(TipoDocumento tipo) {
        return switch (tipo) {
            case DNI -> "DNI";
            case PASAPORTE -> "Pasaporte";
            case CARNET_EXTRANJERIA -> "Carné de extranjería";
        };
    }

    /** DNI: 8 dígitos · Carné de extranjería: 9 dígitos · Pasaporte: 9 dígitos. Solo números. */
    public static void validarDocumento(TipoDocumento tipo, String numero) {
        int digitos = DIGITOS_DOCUMENTO.get(tipo);
        if (numero == null || !numero.matches("^\\d{" + digitos + "}$")) {
            throw error("El " + nombreDocumento(tipo) + " debe tener exactamente " + digitos + " dígitos (solo números).");
        }
    }

    /** El n.° de operación debe empezar con el prefijo de su método: PT- (tarjeta), PY- (Yape) o PP- (Plin). */
    public static String validarNumeroOperacion(MetodoPago metodo, String numeroOperacion) {
        String prefijo = PREFIJOS_PAGO.get(metodo);
        if (prefijo == null) {
            throw error("El método de pago " + metodo + " ya no está disponible. Usa Tarjeta, Yape o Plin.");
        }
        String limpio = numeroOperacion == null ? "" : numeroOperacion.trim().toUpperCase(Locale.ROOT);
        if (!limpio.matches("^" + prefijo + "-\\d{6,12}$")) {
            throw error("Para " + metodo + " el n.° de operación debe tener el formato " + prefijo + "-######## (6 a 12 dígitos).");
        }
        return limpio;
    }

    /**
     * El cliente elige libremente la hora de llegada (check-in) y de salida (check-out), de 00:00 a 23:59.
     * Solo se valida que sea una hora real (HH:mm); si no se envía, se usa 14:00 / 12:00.
     */
    public static String[] validarHoras(String horaEntrada, String horaSalida) {
        String entrada = horaEntrada == null || horaEntrada.isBlank() ? HORA_ENTRADA : horaEntrada.trim();
        String salida = horaSalida == null || horaSalida.isBlank() ? HORA_SALIDA : horaSalida.trim();
        try {
            // Se guarda siempre como HH:mm (el navegador a veces envía 18:00:00).
            entrada = LocalTime.parse(entrada).format(DateTimeFormatter.ofPattern("HH:mm"));
            salida = LocalTime.parse(salida).format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (java.time.format.DateTimeParseException ex) {
            throw error("La hora debe tener el formato HH:mm (por ejemplo 14:00).");
        }
        return new String[] { entrada, salida };
    }

    /** Texto de la devolución: el saldo a favor se devuelve por el mismo medio con que pagó. */
    public static String devolucion(com.mycompany.myapp.domain.enumeration.MetodoPago medio) {
        if (medio == null) {
            return "por el mismo medio de pago";
        }
        String nombre = switch (medio) {
            case TARJETA -> "tarjeta";
            case YAPE -> "Yape";
            case PLIN -> "Plin";
            case TRANSFERENCIA -> "transferencia";
        };
        return "por el mismo medio de pago (" + nombre + ")";
    }

    /** Agrega una línea al historial de la reserva (campo observacion, máximo 500 caracteres). */
    public static void agregarObservacion(Reserva r, java.time.Instant cuando, String texto) {
        String nota = java.time.LocalDateTime.ofInstant(cuando, ZONA).format(DateTimeFormatter.ofPattern("dd/MM HH:mm")) + " · " + texto;
        String historial = r.getObservacion() == null || r.getObservacion().isBlank() ? nota : r.getObservacion() + " | " + nota;
        r.setObservacion(historial.length() > 500 ? historial.substring(historial.length() - 500) : historial);
    }

    /** Texto sin tildes y en minúsculas, para buscar "garcia" y encontrar "García". */
    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }

    /** ¿La reserva coincide con lo escrito en el buscador (código, cliente, documento, celular, correo, habitación)? */
    public static boolean coincide(ReservaResumen r, String texto) {
        String filtro = normalizar(texto);
        if (filtro.isEmpty()) {
            return true;
        }
        String todo = normalizar(
            String.join(
                " ",
                nvl(r.codigoReserva()),
                nvl(r.cliente()),
                nvl(r.numeroDocumento()),
                nvl(r.celular()),
                nvl(r.correo()),
                nvl(r.habitacion()),
                nvl(r.tipoHabitacion())
            )
        );
        for (String palabra : filtro.split("\\s+")) {
            if (!todo.contains(palabra)) {
                return false;
            }
        }
        return true;
    }

    public static ReservaResumen resumen(
        Reserva r,
        DocumentoPersona documento,
        String celular,
        boolean tieneComprobante,
        java.math.BigDecimal pagado,
        String medioPago
    ) {
        java.math.BigDecimal montoPagado = pagado == null ? java.math.BigDecimal.ZERO : pagado;
        java.math.BigDecimal importe = r.getImporteTotal() == null ? java.math.BigDecimal.ZERO : r.getImporteTotal();
        boolean yaPagada =
            r.getEstado() == EstadoReserva.CONFIRMADA || r.getEstado() == EstadoReserva.ACTIVA;
        java.math.BigDecimal saldo = yaPagada ? importe.subtract(montoPagado) : java.math.BigDecimal.ZERO;
        Usuario u = r.getUsuario();
        Habitacion h = r.getHabitacion();
        EstadoReserva estado = r.getEstado();
        boolean puedePagar = estado == EstadoReserva.PENDIENTE_PAGO;
        boolean puedeCancelar =
            (estado == EstadoReserva.PENDIENTE_PAGO || estado == EstadoReserva.CONFIRMADA) && r.getFechaEntrada().isAfter(hoy());
        return new ReservaResumen(
            r.getId(),
            r.getCodigoReserva(),
            nombreCompleto(u),
            documento == null || documento.getTipoDocumento() == null ? null : documento.getTipoDocumento().name(),
            documento == null ? null : documento.getNumeroDocumento(),
            u == null ? null : u.getCorreo(),
            celular,
            h == null ? null : h.getId(),
            h == null ? null : h.getNumero(),
            h == null ? null : h.getTipoHabitacion(),
            r.getFechaEntrada(),
            r.getHoraEntrada(),
            r.getFechaSalida(),
            r.getHoraSalida(),
            r.getCantidadHuespedes(),
            r.getCantidadNoches(),
            r.getDescuentoAplicado(),
            r.getImporteTotal(),
            estado,
            r.getFechaHoraCheckIn(),
            r.getFechaHoraCheckOut(),
            r.getFechaCreacion(),
            r.getPromocion() == null ? null : r.getPromocion().getCodigoPromocion(),
            puedePagar,
            puedeCancelar,
            tieneComprobante,
            r.getObservacion(),
            montoPagado,
            saldo,
            medioPago
        );
    }
}
