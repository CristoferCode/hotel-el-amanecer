package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import com.mycompany.myapp.repository.hotel.DocumentoHotelRepository;
import com.mycompany.myapp.repository.hotel.HabitacionHotelRepository;
import com.mycompany.myapp.repository.hotel.IncidenciaHotelRepository;
import com.mycompany.myapp.repository.hotel.PagoHotelRepository;
import com.mycompany.myapp.repository.hotel.ReservaHotelRepository;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionEstado;
import com.mycompany.myapp.service.hotel.dto.HotelDto.LiquidacionSalida;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ResumenDia;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Flujos del Recepcionista:
 * 1. Llegada: listado de reservas por llegar con buscador (DNI, nombre, celular...) o QR →
 *    validar CONFIRMADA y documento → reserva ACTIVA, habitación OCUPADA.
 * 2. Salida: listado de huéspedes alojados con buscador o QR → reserva CERRADA, habitación LIMPIEZA.
 * 3. Limpieza: tiempo de preparación (hotel.limpieza.minutos) → habitación DISPONIBLE.
 *    El recepcionista solo la ve; iniciarla o terminarla a mano es del administrador.
 * 4. Reporte del día.
 */
@Service
@Transactional
public class RecepcionService {

    private final ReservaHotelRepository reservaRepository;
    private final HabitacionHotelRepository habitacionRepository;
    private final DocumentoHotelRepository documentoRepository;
    private final IncidenciaHotelRepository incidenciaRepository;
    private final ComprobanteGenerator generator;
    private final ReservaClienteService reservaClienteService;
    private final ReservaMapper mapper;
    private final PagoHotelRepository pagoRepository;
    private final int minutosLimpieza;

    public RecepcionService(
        ReservaHotelRepository reservaRepository,
        HabitacionHotelRepository habitacionRepository,
        DocumentoHotelRepository documentoRepository,
        IncidenciaHotelRepository incidenciaRepository,
        ComprobanteGenerator generator,
        ReservaClienteService reservaClienteService,
        ReservaMapper mapper,
        PagoHotelRepository pagoRepository,
        @Value("${hotel.limpieza.minutos:30}") int minutosLimpieza
    ) {
        this.reservaRepository = reservaRepository;
        this.habitacionRepository = habitacionRepository;
        this.documentoRepository = documentoRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.generator = generator;
        this.reservaClienteService = reservaClienteService;
        this.mapper = mapper;
        this.pagoRepository = pagoRepository;
        this.minutosLimpieza = minutosLimpieza;
    }

    @Transactional(readOnly = true)
    public ReservaResumen buscar(String codigo) {
        return mapper.resumen(porCodigo(codigo));
    }

    /** Reservas CONFIRMADAS que aún no ingresan (primero las de hoy), filtradas por cualquier dato del cliente. */
    @Transactional(readOnly = true)
    public List<ReservaResumen> llegadas(String texto) {
        LocalDate hoy = HotelSoporte.hoy();
        List<Reserva> confirmadas = reservaRepository
            .findPorEstados(EnumSet.of(EstadoReserva.CONFIRMADA))
            .stream()
            .filter(r -> r.getFechaSalida().isAfter(hoy))
            .toList();
        return mapper.resumenes(confirmadas).stream().filter(r -> HotelSoporte.coincide(r, texto)).toList();
    }

    /** Huéspedes alojados (reservas ACTIVAS), primero los que salen hoy, filtrados por cualquier dato del cliente. */
    @Transactional(readOnly = true)
    public List<ReservaResumen> salidas(String texto) {
        List<Reserva> activas = reservaRepository
            .findPorEstados(EnumSet.of(EstadoReserva.ACTIVA))
            .stream()
            .sorted(Comparator.comparing(Reserva::getFechaSalida).thenComparing(Reserva::getId))
            .toList();
        return mapper.resumenes(activas).stream().filter(r -> HotelSoporte.coincide(r, texto)).toList();
    }

    /** Reporte del día para el recepcionista. */
    @Transactional(readOnly = true)
    public ResumenDia resumenDia() {
        LocalDate hoy = HotelSoporte.hoy();
        List<Reserva> todas = reservaRepository.findTodasConDetalle();
        long llegadasPendientes = todas
            .stream()
            .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA && !r.getFechaEntrada().isAfter(hoy) && r.getFechaSalida().isAfter(hoy))
            .count();
        long llegadasRealizadas = todas.stream().filter(r -> esDeHoy(r.getFechaHoraCheckIn(), hoy)).count();
        long salidasPendientes = todas
            .stream()
            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA && !r.getFechaSalida().isAfter(hoy))
            .count();
        long salidasRealizadas = todas.stream().filter(r -> esDeHoy(r.getFechaHoraCheckOut(), hoy)).count();
        long nuevas = todas.stream().filter(r -> esDeHoy(r.getFechaCreacion(), hoy)).count();
        return new ResumenDia(
            hoy,
            llegadasPendientes,
            llegadasRealizadas,
            salidasPendientes,
            salidasRealizadas,
            nuevas,
            habitacionRepository.countByEstado(EstadoHabitacion.DISPONIBLE),
            habitacionRepository.countByEstado(EstadoHabitacion.OCUPADA),
            habitacionRepository.countByEstado(EstadoHabitacion.LIMPIEZA),
            habitacionRepository.countByEstado(EstadoHabitacion.MANTENIMIENTO),
            incidenciaRepository.countByEstadoRevisionIn(EnumSet.of(EstadoRevision.PENDIENTE, EstadoRevision.EN_PROCESO))
        );
    }

    /** Lee el QR desde una foto y devuelve el código de reserva que contiene. */
    public String leerQr(String imagenBase64) {
        return generator.leerQr(imagenBase64);
    }

    public ReservaResumen registrarIngreso(String login, String codigo, String numeroDocumento) {
        Reserva r = porCodigo(codigo);
        if (r.getEstado() != EstadoReserva.CONFIRMADA) {
            throw HotelSoporte.error(
                "No se puede registrar el ingreso: la reserva está " + r.getEstado().name().replace('_', ' ') + " (debe estar CONFIRMADA)."
            );
        }
        DocumentoPersona doc = documento(r);
        String ingresado = numeroDocumento == null ? "" : numeroDocumento.trim().toUpperCase(Locale.ROOT);
        if (doc == null || !doc.getNumeroDocumento().equalsIgnoreCase(ingresado)) {
            throw HotelSoporte.error("El documento " + ingresado + " no coincide con el titular de la reserva.");
        }
        if (HotelSoporte.hoy().isBefore(r.getFechaEntrada())) {
            throw HotelSoporte.error(
                "La reserva inicia el " + HotelSoporte.FECHA.format(r.getFechaEntrada()) + ". Aún no se puede registrar el ingreso."
            );
        }
        if (!HotelSoporte.hoy().isBefore(r.getFechaSalida())) {
            throw HotelSoporte.error("La fecha de salida de esta reserva ya pasó.");
        }
        Habitacion h = r.getHabitacion();
        if (h.getEstado() == EstadoHabitacion.OCUPADA) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " figura OCUPADA. Registra primero la salida del huésped anterior.");
        }
        if (h.getEstado() == EstadoHabitacion.LIMPIEZA) {
            throw HotelSoporte.error(
                "La habitación " + h.getNumero() + " aún está en limpieza. Espera a que termine o asigna otra habitación disponible."
            );
        }
        if (h.getEstado() == EstadoHabitacion.MANTENIMIENTO) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " está en mantenimiento. Asigna otra habitación.");
        }

        Instant ahora = Instant.now();
        r.setEstado(EstadoReserva.ACTIVA);
        r.setFechaHoraCheckIn(ahora);
        r.setUsuarioModificacion(login);
        r.setFechaModificacion(ahora);
        h.setEstado(EstadoHabitacion.OCUPADA);
        h.setFechaFinLimpieza(null);
        h.setUsuarioModificacion(login);
        h.setFechaModificacion(ahora);
        return mapper.resumen(r);
    }

    /** Vista previa de la salida: noches usadas, importe recalculado y saldo (devolver o cobrar). */
    @Transactional(readOnly = true)
    public LiquidacionSalida liquidacion(String codigo) {
        return calcularLiquidacion(porCodigo(codigo));
    }

    /**
     * Si el huésped sale antes de la fecha de salida, se cobran solo las noches usadas (mínimo 1).
     * Los descuentos anteriores (promoción, incidencia...) se prorratean igual que el precio, así
     * el cliente conserva el mismo porcentaje de descuento. Luego se compara con lo pagado.
     */
    private LiquidacionSalida calcularLiquidacion(Reserva r) {
        int reservadas = r.getCantidadNoches() == null || r.getCantidadNoches() < 1 ? 1 : r.getCantidadNoches();
        long transcurridas = ChronoUnit.DAYS.between(r.getFechaEntrada(), HotelSoporte.hoy());
        int usadas = (int) Math.max(1, Math.min(reservadas, transcurridas));
        boolean anticipada = usadas < reservadas;

        BigDecimal vigente = r.getImporteTotal() == null ? BigDecimal.ZERO : r.getImporteTotal();
        BigDecimal descuentos = r.getDescuentoAplicado() == null ? BigDecimal.ZERO : r.getDescuentoAplicado();
        BigDecimal sinDescuentos = vigente.add(descuentos);

        BigDecimal sinDescuentosRecalculado = anticipada ? prorratear(sinDescuentos, usadas, reservadas) : sinDescuentos;
        BigDecimal descuentosRecalculados = anticipada ? prorratear(descuentos, usadas, reservadas) : descuentos;
        BigDecimal recalculado = sinDescuentosRecalculado.subtract(descuentosRecalculados);

        BigDecimal pagado = pagoRepository
            .findPorReservaYEstado(r.getId(), EstadoPago.EXITOSO)
            .stream()
            .map(Pago::getMonto)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldo = pagado.subtract(recalculado);

        return new LiquidacionSalida(
            r.getCodigoReserva(),
            r.getFechaEntrada(),
            r.getFechaSalida(),
            anticipada ? r.getFechaEntrada().plusDays(usadas) : r.getFechaSalida(),
            reservadas,
            usadas,
            anticipada,
            sinDescuentos,
            descuentos,
            vigente,
            sinDescuentosRecalculado,
            descuentosRecalculados,
            recalculado,
            pagado,
            saldo.max(BigDecimal.ZERO),
            saldo.negate().max(BigDecimal.ZERO)
        );
    }

    private static BigDecimal prorratear(BigDecimal monto, int usadas, int reservadas) {
        return monto.multiply(BigDecimal.valueOf(usadas)).divide(BigDecimal.valueOf(reservadas), 2, RoundingMode.HALF_UP);
    }

    public ReservaResumen registrarSalida(String login, String codigo) {
        Reserva r = porCodigo(codigo);
        if (r.getEstado() != EstadoReserva.ACTIVA) {
            throw HotelSoporte.error(
                "No se puede registrar la salida: la reserva está " + r.getEstado().name().replace('_', ' ') + " (debe estar ACTIVA)."
            );
        }
        Instant ahora = Instant.now();
        LiquidacionSalida liq = calcularLiquidacion(r);
        if (liq.anticipada()) {
            // Salida anticipada: la reserva queda con las noches realmente usadas y el importe recalculado.
            r.setFechaSalida(liq.fechaSalidaReal());
            r.setCantidadNoches(liq.nochesUsadas());
            r.setImporteTotal(liq.importeRecalculado());
            r.setDescuentoAplicado(liq.descuentosRecalculados());
        }
        if (liq.anticipada() || liq.devolver().signum() > 0 || liq.porCobrar().signum() > 0) {
            StringBuilder nota = new StringBuilder(liq.anticipada() ? "Salida anticipada: usó " + liq.nochesUsadas() + " de " + liq.nochesReservadas() + " noches" : "Salida");
            nota.append(" · Importe S/ ").append(liq.importeVigente()).append(" → S/ ").append(liq.importeRecalculado());
            if (liq.descuentos().signum() > 0) {
                nota.append(" · Descuentos S/ ").append(liq.descuentos()).append(" → S/ ").append(liq.descuentosRecalculados());
            }
            nota.append(" · Pagado S/ ").append(liq.pagado());
            if (liq.devolver().signum() > 0) {
                nota.append(" · Devolver S/ ").append(liq.devolver()).append(" al cliente ")
                    .append(HotelSoporte.devolucion(pagoRepository.findUltimoExitoso(r.getId()).map(p -> p.getMetodoPago()).orElse(null)));
            }
            if (liq.porCobrar().signum() > 0) {
                nota.append(" · Cobrar S/ ").append(liq.porCobrar());
            }
            nota.append(" · Por: ").append(login);
            HotelSoporte.agregarObservacion(r, ahora, nota.toString());
        }
        r.setEstado(EstadoReserva.CERRADA);
        r.setFechaHoraCheckOut(ahora);
        r.setUsuarioModificacion(login);
        r.setFechaModificacion(ahora);
        iniciarLimpieza(r.getHabitacion(), login, ahora);
        return mapper.resumen(r);
    }

    @Transactional(readOnly = true)
    public List<HabitacionEstado> habitaciones() {
        return habitacionRepository
            .findAllByOrderByNumeroAsc()
            .stream()
            .map(h -> {
                Reserva activa = h.getEstado() == EstadoHabitacion.OCUPADA
                    ? reservaRepository.findPorHabitacionYEstado(h.getId(), EstadoReserva.ACTIVA).stream().findFirst().orElse(null)
                    : null;
                return new HabitacionEstado(
                    h.getId(),
                    h.getNumero(),
                    h.getTipoHabitacion(),
                    h.getCapacidad(),
                    h.getPrecioPorNoche(),
                    h.getEstado(),
                    h.getFechaFinLimpieza(),
                    activa == null ? null : HotelSoporte.nombreCompleto(activa.getUsuario()),
                    activa == null ? null : activa.getCodigoReserva(),
                    activa == null ? null : activa.getFechaSalida()
                );
            })
            .toList();
    }

    /** Solo administrador: inicio manual de limpieza (por ejemplo, una habitación que necesita repaso). */
    public void iniciarLimpieza(String login, Long habitacionId) {
        Habitacion h = habitacion(habitacionId);
        if (h.getEstado() != EstadoHabitacion.DISPONIBLE) {
            throw HotelSoporte.error("Solo se puede enviar a limpieza una habitación DISPONIBLE.");
        }
        iniciarLimpieza(h, login, Instant.now());
    }

    /** Solo administrador: marcar la limpieza como terminada antes de tiempo. */
    public void terminarLimpieza(String login, Long habitacionId) {
        Habitacion h = habitacion(habitacionId);
        if (h.getEstado() != EstadoHabitacion.LIMPIEZA) {
            throw HotelSoporte.error("La habitación " + h.getNumero() + " no está en limpieza.");
        }
        h.setEstado(EstadoHabitacion.DISPONIBLE);
        h.setFechaFinLimpieza(null);
        h.setUsuarioModificacion(login);
        h.setFechaModificacion(Instant.now());
    }

    @Transactional(readOnly = true)
    public byte[] comprobantePdf(String codigo) {
        return reservaClienteService.comprobantePdf(porCodigo(codigo));
    }

    private static boolean esDeHoy(Instant instante, LocalDate hoy) {
        return instante != null && instante.atZone(HotelSoporte.ZONA).toLocalDate().equals(hoy);
    }

    private void iniciarLimpieza(Habitacion h, String login, Instant ahora) {
        h.setEstado(EstadoHabitacion.LIMPIEZA);
        h.setFechaFinLimpieza(ahora.plus(minutosLimpieza, ChronoUnit.MINUTES));
        h.setUsuarioModificacion(login);
        h.setFechaModificacion(ahora);
    }

    private Habitacion habitacion(Long id) {
        return habitacionRepository.findById(id).orElseThrow(() -> HotelSoporte.noEncontrado("La habitación no existe."));
    }

    private Reserva porCodigo(String codigo) {
        String limpio = codigo == null ? "" : codigo.trim();
        if (limpio.isEmpty()) {
            throw HotelSoporte.error("Ingresa o escanea el código de reserva.");
        }
        return reservaRepository
            .findPorCodigo(limpio)
            .orElseThrow(() -> HotelSoporte.noEncontrado("No existe una reserva con el código " + limpio + "."));
    }

    private DocumentoPersona documento(Reserva r) {
        return r.getUsuario() == null ? null : documentoRepository.findFirstByUsuarioIdOrderByIdAsc(r.getUsuario().getId()).orElse(null);
    }
}
