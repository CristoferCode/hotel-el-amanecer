package com.mycompany.myapp.service.hotel.dto;

import com.mycompany.myapp.domain.enumeration.CategoriaPromocion;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import com.mycompany.myapp.domain.enumeration.MetodoPago;
import com.mycompany.myapp.domain.enumeration.TipoDescuento;
import com.mycompany.myapp.domain.enumeration.TipoDocumento;
import com.mycompany.myapp.domain.enumeration.TipoIncidencia;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Objetos de entrada y salida de los endpoints del Hotel Amanecer.
 * Se usan records para no exponer las entidades JPA (y sus relaciones lazy) directamente.
 */
public final class HotelDto {

    /** Solo letras (con tildes y ñ), espacios, apóstrofo y guion. */
    public static final String REGEX_NOMBRE = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ][A-Za-zÁÉÍÓÚÜÑáéíóúüñ' -]{1,79}$";
    /** Correo con dominio completo: usuario@dominio.ext (ej. prueba@gmail.com). */
    public static final String REGEX_CORREO = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";
    /** Mínimo 6 caracteres con al menos una letra, un número y un carácter especial. */
    public static final String REGEX_PASSWORD = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{6,100}$";
    /** Celular peruano: 9 dígitos que empiezan con 9. */
    public static final String REGEX_CELULAR = "^9\\d{8}$";
    public static final String REGEX_HORA = "^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$";

    private HotelDto() {}

    // ------------------------------------------------------------------
    // Registro y recuperación de contraseña
    // ------------------------------------------------------------------

    public record RegistroRequest(
        @NotBlank @Pattern(regexp = REGEX_NOMBRE, message = "Los nombres solo pueden contener letras") String nombres,
        @NotBlank @Pattern(regexp = REGEX_NOMBRE, message = "Los apellidos solo pueden contener letras") String apellidos,
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank @Pattern(regexp = "^\\d{8,12}$", message = "El documento solo puede contener números") String numeroDocumento,
        @NotBlank @Size(max = 50) @Pattern(regexp = REGEX_CORREO, message = "Correo inválido") String correo,
        @NotBlank @Pattern(regexp = REGEX_CELULAR, message = "Celular inválido") String celular,
        @NotBlank @Pattern(regexp = REGEX_PASSWORD, message = "Contraseña insegura") String password
    ) {}

    public record VerificarRequest(@NotBlank String correo, @NotBlank @Pattern(regexp = "^[0-9]{6}$") String codigo) {}

    public record ReenviarRequest(@NotBlank String correo) {}

    /** codigoDemo solo se llena si hotel.registro.mostrar-codigo=true (modo demostración sin servidor de correo). */
    public record RegistroResponse(String mensaje, String correo, Instant expiraEn, String codigoDemo) {}

    public record MensajeResponse(String mensaje) {}

    /** Respuesta de la validación en vivo del formulario de registro. */
    public record DisponibilidadRegistro(boolean correoRegistrado, boolean documentoRegistrado, boolean celularRegistrado) {}

    public record RecuperarRequest(@NotBlank String correo) {}

    public record RestablecerRequest(
        @NotBlank String correo,
        @NotBlank @Pattern(regexp = "^[0-9]{6}$") String codigo,
        @NotBlank @Pattern(regexp = REGEX_PASSWORD, message = "Contraseña insegura") String password
    ) {}

    // ------------------------------------------------------------------
    // Cliente: disponibilidad, reservas y pago
    // ------------------------------------------------------------------

    public record HabitacionDisponible(
        Long id,
        String numero,
        String tipoHabitacion,
        Integer capacidad,
        BigDecimal precioPorNoche,
        int noches,
        BigDecimal importe
    ) {}

    public record CotizarRequest(
        @NotNull Long habitacionId,
        @NotNull LocalDate fechaEntrada,
        @NotNull LocalDate fechaSalida,
        @NotNull @Min(1) @Max(10) Integer cantidadHuespedes,
        @Size(max = 30) String codigoPromocion,
        @Pattern(regexp = REGEX_HORA) String horaEntrada,
        @Pattern(regexp = REGEX_HORA) String horaSalida
    ) {}

    public record Cotizacion(
        Long habitacionId,
        String habitacion,
        String tipoHabitacion,
        LocalDate fechaEntrada,
        String horaEntrada,
        LocalDate fechaSalida,
        String horaSalida,
        int cantidadNoches,
        int cantidadHuespedes,
        BigDecimal precioPorNoche,
        BigDecimal subtotal,
        String codigoPromocion,
        String descripcionPromocion,
        BigDecimal descuento,
        BigDecimal importeTotal
    ) {}

    /** Promoción que el cliente puede elegir; "aplicable" indica si cumple las condiciones para su búsqueda. */
    public record PromocionDisponible(
        String codigoPromocion,
        String descripcion,
        CategoriaPromocion categoria,
        TipoDescuento tipoDescuento,
        BigDecimal valorDescuento,
        Integer minNoches,
        Integer minHuespedes,
        LocalDate fechaFin,
        boolean aplicable,
        String motivo,
        BigDecimal descuentoEstimado
    ) {}

    /** Calendario de ocupación: por cada habitación, los días ocupados dentro del rango consultado. */
    public record CalendarioHabitacion(
        Long id,
        String numero,
        String tipoHabitacion,
        Integer capacidad,
        BigDecimal precioPorNoche,
        EstadoHabitacion estado,
        List<LocalDate> diasOcupados
    ) {}

    public record Calendario(LocalDate desde, LocalDate hasta, List<LocalDate> dias, List<CalendarioHabitacion> habitaciones) {}

    /**
     * Pago simulado. El número de operación lleva el prefijo del método:
     * Tarjeta PT-000000, Yape PY-000000, Plin PP-000000 (6 a 12 dígitos).
     */
    public record PagoRequest(
        @NotNull MetodoPago metodoPago,
        @NotBlank @Pattern(regexp = "^(PT|PY|PP|pt|py|pp)-\\d{6,12}$", message = "Formato: PT-, PY- o PP- seguido de 6 a 12 dígitos")
        String numeroOperacion
    ) {}

    /** Reserva registrada en mostrador (administrador o recepcionista) a nombre de un cliente; el pago es opcional. */
    public record AdminReservaRequest(
        @NotNull Long clienteId,
        @NotNull Long habitacionId,
        @NotNull LocalDate fechaEntrada,
        @NotNull LocalDate fechaSalida,
        @NotNull @Min(1) @Max(10) Integer cantidadHuespedes,
        @Size(max = 30) String codigoPromocion,
        @Pattern(regexp = REGEX_HORA) String horaEntrada,
        @Pattern(regexp = REGEX_HORA) String horaSalida,
        MetodoPago metodoPago,
        @Size(max = 30) String numeroOperacion
    ) {
        public CotizarRequest cotizacion() {
            return new CotizarRequest(habitacionId, fechaEntrada, fechaSalida, cantidadHuespedes, codigoPromocion, horaEntrada, horaSalida);
        }
    }

    /**
     * Cambio de habitación. Opcionalmente indica la incidencia que lo motiva y un descuento adicional
     * (PORCENTAJE o MONTO_FIJO) por las molestias. Lo pueden hacer el administrador y el recepcionista.
     */
    /**
     * Editar una reserva desde el mostrador (administrador y recepcionista):
     * fechas, horas y cantidad de huéspedes. Si el huésped ya ingresó (ACTIVA) no se cambia la fecha de entrada.
     */
    public record EditarReservaRequest(
        LocalDate fechaEntrada,
        @Pattern(regexp = REGEX_HORA) String horaEntrada,
        @NotNull LocalDate fechaSalida,
        @Pattern(regexp = REGEX_HORA) String horaSalida,
        @NotNull @Min(1) @Max(10) Integer cantidadHuespedes,
        @Size(max = 200) String motivo
    ) {}

    public record AsignarHabitacionRequest(
        @NotNull Long habitacionId,
        Long incidenciaId,
        TipoDescuento tipoDescuento,
        @DecimalMin("0") BigDecimal valorDescuento,
        @Size(max = 200) String motivo
    ) {}

    public record ReservaResumen(
        Long id,
        String codigoReserva,
        String cliente,
        String tipoDocumento,
        String numeroDocumento,
        String correo,
        String celular,
        Long habitacionId,
        String habitacion,
        String tipoHabitacion,
        LocalDate fechaEntrada,
        String horaEntrada,
        LocalDate fechaSalida,
        String horaSalida,
        Integer cantidadHuespedes,
        Integer cantidadNoches,
        BigDecimal descuentoAplicado,
        BigDecimal importeTotal,
        EstadoReserva estado,
        Instant fechaHoraCheckIn,
        Instant fechaHoraCheckOut,
        Instant fechaCreacion,
        String codigoPromocion,
        boolean puedePagar,
        boolean puedeCancelar,
        boolean tieneComprobante,
        String observacion,
        // Total pagado y lo que falta cobrar (positivo) o devolver (negativo) tras editar la reserva.
        BigDecimal montoPagado,
        BigDecimal saldoPendiente,
        // Medio del último pago (TARJETA, YAPE, PLIN): el saldo a favor se devuelve por ese mismo medio.
        String medioPago
    ) {}

    // ------------------------------------------------------------------
    // Recepción
    // ------------------------------------------------------------------

    public record CheckInRequest(@NotBlank String codigoReserva, @NotBlank String numeroDocumento) {}

    public record CheckOutRequest(@NotBlank String codigoReserva) {}

    /**
     * Liquidación al registrar la salida. Si el huésped se va antes de la fecha de salida,
     * el importe se recalcula por las noches usadas (los descuentos anteriores también se prorratean)
     * y se compara con lo pagado para saber cuánto devolver o cobrar.
     */
    public record LiquidacionSalida(
        String codigoReserva,
        LocalDate fechaEntrada,
        LocalDate fechaSalidaReservada,
        LocalDate fechaSalidaReal,
        int nochesReservadas,
        int nochesUsadas,
        boolean anticipada,
        BigDecimal importeSinDescuentos,
        BigDecimal descuentos,
        BigDecimal importeVigente,
        BigDecimal importeSinDescuentosRecalculado,
        BigDecimal descuentosRecalculados,
        BigDecimal importeRecalculado,
        BigDecimal pagado,
        BigDecimal devolver,
        BigDecimal porCobrar
    ) {}

    /** Imagen del QR en base64 (foto tomada con el celular o captura). */
    public record LeerQrRequest(@NotBlank String imagenBase64) {}

    public record LeerQrResponse(String contenido) {}

    public record HabitacionEstado(
        Long id,
        String numero,
        String tipoHabitacion,
        Integer capacidad,
        BigDecimal precioPorNoche,
        EstadoHabitacion estado,
        Instant fechaFinLimpieza,
        String huesped,
        String codigoReserva,
        LocalDate fechaSalida
    ) {}

    /** Reporte del día para el recepcionista. */
    public record ResumenDia(
        LocalDate fecha,
        long llegadasPendientes,
        long llegadasRealizadas,
        long salidasPendientes,
        long salidasRealizadas,
        long reservasNuevas,
        long habitacionesDisponibles,
        long habitacionesOcupadas,
        long habitacionesLimpieza,
        long habitacionesMantenimiento,
        long incidenciasAbiertas
    ) {}

    // ------------------------------------------------------------------
    // Incidencias
    // ------------------------------------------------------------------

    /** habitacionId es opcional: se indica cuando la incidencia es de una habitación. */
    public record IncidenciaRequest(
        @NotNull TipoIncidencia tipoIncidencia,
        @NotBlank @Size(min = 10, max = 230) String mensaje,
        Long habitacionId
    ) {}

    public record CambiarEstadoIncidenciaRequest(@NotNull EstadoRevision estadoRevision) {}

    public record IncidenciaResumen(
        Long id,
        TipoIncidencia tipoIncidencia,
        String mensaje,
        EstadoRevision estadoRevision,
        String reportadoPor,
        Instant fechaCreacion,
        String atendidoPor,
        Instant fechaModificacion,
        Long reservaId,
        String codigoReserva,
        String cliente,
        String habitacion
    ) {}

    // ------------------------------------------------------------------
    // Administrador
    // ------------------------------------------------------------------

    public record Dashboard(
        long totalReservas,
        long reservasPendientesPago,
        long reservasConfirmadas,
        long reservasActivas,
        long reservasCerradas,
        long reservasCanceladas,
        long totalHabitaciones,
        long habitacionesDisponibles,
        long habitacionesOcupadas,
        long habitacionesLimpieza,
        long habitacionesMantenimiento,
        BigDecimal ingresos,
        double porcentajeOcupacion
    ) {}

    public record ValorMes(int mes, String nombreMes, long reservas, BigDecimal ingresos) {}

    public record HabitacionRanking(String numero, String tipoHabitacion, long reservas, BigDecimal ingresos) {}

    public record Reportes(int anio, List<ValorMes> porMes, List<HabitacionRanking> habitacionesMasReservadas, Dashboard resumen) {}

    public record ClienteResumen(
        Long id,
        String nombres,
        String apellidos,
        String correo,
        String tipoDocumento,
        String numeroDocumento,
        String celular,
        EstadoUsuario estado,
        boolean cuentaVerificada,
        List<String> perfiles,
        long cantidadReservas,
        Instant fechaCreacion
    ) {}

    /** perfil: CLIENTE, RECEPCIONISTA o ADMIN. */
    /**
     * Usuario creado por el personal (administrador: cualquier perfil; recepcionista: cliente nuevo en mostrador).
     * La contraseña es opcional: si no se envía, se genera una temporal.
     */
    public record NuevoUsuarioRequest(
        @NotBlank @Pattern(regexp = REGEX_NOMBRE, message = "Los nombres solo pueden contener letras") String nombres,
        @NotBlank @Pattern(regexp = REGEX_NOMBRE, message = "Los apellidos solo pueden contener letras") String apellidos,
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank @Pattern(regexp = "^\\d{8,12}$", message = "El documento solo puede contener números") String numeroDocumento,
        @NotBlank @Size(max = 50) @Pattern(regexp = REGEX_CORREO, message = "Correo inválido") String correo,
        @NotBlank @Pattern(regexp = REGEX_CELULAR, message = "Celular inválido") String celular,
        String password,
        @Pattern(regexp = "^(CLIENTE|RECEPCIONISTA|ADMIN)$") String perfil
    ) {}

    public record CuentaCreada(Long usuarioId, String passwordTemporal) {}

    public record UsuarioCreadoResponse(ClienteResumen usuario, String passwordTemporal) {}

    public record CambiarPerfilRequest(@NotBlank @Pattern(regexp = "^(CLIENTE|RECEPCIONISTA|ADMIN)$") String perfil) {}

    public record CambiarEstadoUsuarioRequest(@NotNull EstadoUsuario estado) {}

    public record PagoResumen(
        Long id,
        String codigoPago,
        String codigoReserva,
        String cliente,
        String habitacion,
        BigDecimal monto,
        MetodoPago metodoPago,
        EstadoPago estadoPago,
        String numeroOperacion,
        Instant fechaPago
    ) {}
}
