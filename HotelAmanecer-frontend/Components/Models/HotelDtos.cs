using System.ComponentModel.DataAnnotations;
using System.Text.Json.Serialization;

namespace HotelAmanecer.Components.Models;

// Objetos que intercambia Blazor con los endpoints del hotel en JHipster
// (/api/registro, /api/cliente, /api/recepcion, /api/admin/hotel).
// Coinciden con los records de HotelDto.java.

// ---------------------------------------------------------------- Registro

public class RegistroRequest : IValidatableObject
{
    // Mismas reglas que HotelDto.java (el backend vuelve a validar todo).
    public const string RegexNombre = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ][A-Za-zÁÉÍÓÚÜÑáéíóúüñ' -]{1,79}$";
    public const string RegexCorreo = @"^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$";
    public const string RegexPassword = @"^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9]).{6,100}$";
    public const string RegexCelular = @"^9\d{8}$";

    [Required(ErrorMessage = "Ingresa tus nombres.")]
    [RegularExpression(RegexNombre, ErrorMessage = "Los nombres solo pueden contener letras.")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa tus apellidos.")]
    [RegularExpression(RegexNombre, ErrorMessage = "Los apellidos solo pueden contener letras.")]
    public string Apellidos { get; set; } = string.Empty;

    public TipoDocumento TipoDocumento { get; set; } = TipoDocumento.DNI;

    [Required(ErrorMessage = "Ingresa tu número de documento.")]
    public string NumeroDocumento { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa tu correo.")]
    [StringLength(50, ErrorMessage = "Máximo 50 caracteres.")]
    [RegularExpression(RegexCorreo, ErrorMessage = "Correo inválido: debe tener un dominio completo, por ejemplo nombre@gmail.com.")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa tu celular.")]
    [RegularExpression(RegexCelular, ErrorMessage = "El celular debe tener 9 dígitos y empezar con 9.")]
    public string Celular { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa una contraseña.")]
    [RegularExpression(RegexPassword, ErrorMessage = "Mínimo 6 caracteres, con al menos una letra, un número y un carácter especial (!@#$%...).")]
    public string Password { get; set; } = string.Empty;

    /// <summary>Solo se valida en Blazor, no se envía al backend.</summary>
    [JsonIgnore]
    [Compare(nameof(Password), ErrorMessage = "Las contraseñas no coinciden.")]
    public string ConfirmarPassword { get; set; } = string.Empty;

    /// <summary>Cantidad exacta de dígitos de cada documento (igual que el backend).</summary>
    public static int DigitosDe(TipoDocumento tipo) => tipo switch
    {
        TipoDocumento.DNI => 8,
        TipoDocumento.CARNET_EXTRANJERIA => 9,
        TipoDocumento.PASAPORTE => 9,
        _ => 8
    };

    public static string NombreDe(TipoDocumento tipo) => tipo switch
    {
        TipoDocumento.DNI => "DNI",
        TipoDocumento.CARNET_EXTRANJERIA => "Carné de extranjería",
        TipoDocumento.PASAPORTE => "Pasaporte",
        _ => tipo.ToString()
    };

    public IEnumerable<ValidationResult> Validate(ValidationContext validationContext)
    {
        var digitos = DigitosDe(TipoDocumento);
        if (!string.IsNullOrEmpty(NumeroDocumento) &&
            (NumeroDocumento.Length != digitos || !NumeroDocumento.All(char.IsDigit)))
        {
            yield return new ValidationResult(
                $"El {NombreDe(TipoDocumento)} debe tener exactamente {digitos} dígitos (solo números).",
                new[] { nameof(NumeroDocumento) });
        }
    }
}

/// <summary>Usuario creado por el personal (admin: cualquier perfil · recepción: cliente nuevo en mostrador).</summary>
public class NuevoUsuarioRequest
{
    public NuevoUsuarioRequest() { }

    public NuevoUsuarioRequest(RegistroRequest datos, string perfil)
    {
        Nombres = datos.Nombres.Trim();
        Apellidos = datos.Apellidos.Trim();
        TipoDocumento = datos.TipoDocumento;
        NumeroDocumento = datos.NumeroDocumento;
        Correo = datos.Correo.Trim().ToLowerInvariant();
        Celular = datos.Celular;
        Password = string.IsNullOrWhiteSpace(datos.Password) ? null : datos.Password;
        Perfil = perfil;
    }

    public string Nombres { get; set; } = string.Empty;
    public string Apellidos { get; set; } = string.Empty;
    public TipoDocumento TipoDocumento { get; set; } = TipoDocumento.DNI;
    public string NumeroDocumento { get; set; } = string.Empty;
    public string Correo { get; set; } = string.Empty;
    public string Celular { get; set; } = string.Empty;
    /// <summary>Opcional: si va vacío, el backend genera una contraseña temporal.</summary>
    public string? Password { get; set; }
    public string Perfil { get; set; } = "CLIENTE";
}

public class UsuarioCreadoResponse
{
    public ClienteResumen? Usuario { get; set; }
    public string? PasswordTemporal { get; set; }
}

public class DisponibilidadRegistro
{
    public bool CorreoRegistrado { get; set; }
    public bool DocumentoRegistrado { get; set; }
    public bool CelularRegistrado { get; set; }
}

public class RestablecerRequest
{
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa el código.")]
    [RegularExpression("^[0-9]{6}$", ErrorMessage = "El código tiene 6 dígitos.")]
    public string Codigo { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa la nueva contraseña.")]
    [RegularExpression(RegistroRequest.RegexPassword, ErrorMessage = "Mínimo 6 caracteres, con al menos una letra, un número y un carácter especial (!@#$%...).")]
    public string Password { get; set; } = string.Empty;

    [JsonIgnore]
    [Compare(nameof(Password), ErrorMessage = "Las contraseñas no coinciden.")]
    public string ConfirmarPassword { get; set; } = string.Empty;
}

public class VerificarRequest
{
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa el código.")]
    [RegularExpression("^[0-9]{6}$", ErrorMessage = "El código tiene 6 dígitos.")]
    public string Codigo { get; set; } = string.Empty;
}

public class RegistroResponse
{
    public string Mensaje { get; set; } = string.Empty;
    public string Correo { get; set; } = string.Empty;
    public DateTimeOffset? ExpiraEn { get; set; }
    public string? CodigoDemo { get; set; }
}

public class MensajeResponse
{
    public string Mensaje { get; set; } = string.Empty;
}

// ---------------------------------------------------------------- Cliente

public class HabitacionDisponible
{
    public long Id { get; set; }
    public string Numero { get; set; } = string.Empty;
    public string TipoHabitacion { get; set; } = string.Empty;
    public int Capacidad { get; set; }
    public decimal PrecioPorNoche { get; set; }
    public int Noches { get; set; }
    public decimal Importe { get; set; }
}

public class CotizarRequest
{
    public long HabitacionId { get; set; }
    public DateOnly FechaEntrada { get; set; }
    public DateOnly FechaSalida { get; set; }
    public int CantidadHuespedes { get; set; }
    public string? CodigoPromocion { get; set; }
    public string? HoraEntrada { get; set; }
    public string? HoraSalida { get; set; }
}

/// <summary>Promoción que el cliente puede elegir; Aplicable indica si cumple las condiciones.</summary>
public class PromocionDisponible
{
    public string CodigoPromocion { get; set; } = string.Empty;
    public string Descripcion { get; set; } = string.Empty;
    public CategoriaPromocion Categoria { get; set; }
    public TipoDescuento TipoDescuento { get; set; }
    public decimal ValorDescuento { get; set; }
    public int? MinNoches { get; set; }
    public int? MinHuespedes { get; set; }
    public DateOnly FechaFin { get; set; }
    public bool Aplicable { get; set; }
    public string? Motivo { get; set; }
    public decimal? DescuentoEstimado { get; set; }

    public string ValorTexto => TipoDescuento == TipoDescuento.PORCENTAJE ? $"{ValorDescuento:0.##}% dscto." : $"S/ {ValorDescuento:N0} dscto.";
}

public class CalendarioHabitacion
{
    public long Id { get; set; }
    public string Numero { get; set; } = string.Empty;
    public string TipoHabitacion { get; set; } = string.Empty;
    public int Capacidad { get; set; }
    public decimal PrecioPorNoche { get; set; }
    public EstadoHabitacion Estado { get; set; }
    public List<DateOnly> DiasOcupados { get; set; } = new();
}

public class Calendario
{
    public DateOnly Desde { get; set; }
    public DateOnly Hasta { get; set; }
    public List<DateOnly> Dias { get; set; } = new();
    public List<CalendarioHabitacion> Habitaciones { get; set; } = new();
}

public class Cotizacion
{
    public long HabitacionId { get; set; }
    public string Habitacion { get; set; } = string.Empty;
    public string TipoHabitacion { get; set; } = string.Empty;
    public DateOnly FechaEntrada { get; set; }
    public string HoraEntrada { get; set; } = "14:00";
    public DateOnly FechaSalida { get; set; }
    public string HoraSalida { get; set; } = "12:00";
    public int CantidadNoches { get; set; }
    public int CantidadHuespedes { get; set; }
    public decimal PrecioPorNoche { get; set; }
    public decimal Subtotal { get; set; }
    public string? CodigoPromocion { get; set; }
    public string? DescripcionPromocion { get; set; }
    public decimal Descuento { get; set; }
    public decimal ImporteTotal { get; set; }
}

/// <summary>Reserva creada por el administrador a nombre de un cliente; el pago es opcional.</summary>
public class AdminReservaRequest
{
    public long ClienteId { get; set; }
    public long HabitacionId { get; set; }
    public DateOnly FechaEntrada { get; set; }
    public DateOnly FechaSalida { get; set; }
    public int CantidadHuespedes { get; set; }
    public string? CodigoPromocion { get; set; }
    public string? HoraEntrada { get; set; }
    public string? HoraSalida { get; set; }
    public MetodoPago? MetodoPago { get; set; }
    public string? NumeroOperacion { get; set; }
}

public class PagoRequest
{
    public MetodoPago MetodoPago { get; set; } = MetodoPago.YAPE;

    /// <summary>Con prefijo: PT-123456 (tarjeta), PY-123456 (Yape), PP-123456 (Plin).</summary>
    public string NumeroOperacion { get; set; } = string.Empty;

    /// <summary>Métodos disponibles para el cliente (se retiró Transferencia).</summary>
    public static readonly MetodoPago[] Disponibles = { MetodoPago.TARJETA, MetodoPago.YAPE, MetodoPago.PLIN };

    public static string PrefijoDe(MetodoPago metodo) => metodo switch
    {
        MetodoPago.TARJETA => "PT",
        MetodoPago.YAPE => "PY",
        MetodoPago.PLIN => "PP",
        _ => "TR"
    };

    public static string NombreDe(MetodoPago metodo) => metodo switch
    {
        MetodoPago.TARJETA => "Tarjeta",
        MetodoPago.YAPE => "Yape",
        MetodoPago.PLIN => "Plin",
        MetodoPago.TRANSFERENCIA => "Transferencia",
        _ => metodo.ToString()
    };
}

/// <summary>Editar fechas, horas y huéspedes de una reserva (administrador y recepcionista).</summary>
public class EditarReservaRequest
{
    public DateOnly? FechaEntrada { get; set; }
    public string? HoraEntrada { get; set; }
    public DateOnly FechaSalida { get; set; }
    public string? HoraSalida { get; set; }
    public int CantidadHuespedes { get; set; }
    public string? Motivo { get; set; }
}

public class AsignarHabitacionRequest
{
    public long HabitacionId { get; set; }

    /// <summary>Incidencia que motiva el cambio (queda RESUELTA y enlazada a la reserva).</summary>
    public long? IncidenciaId { get; set; }

    /// <summary>Descuento adicional por las molestias: PORCENTAJE o MONTO_FIJO (null = sin descuento).</summary>
    public TipoDescuento? TipoDescuento { get; set; }
    public decimal? ValorDescuento { get; set; }
    public string? Motivo { get; set; }
}

/// <summary>Reserva tal como la muestran el cliente, la recepción y el administrador.</summary>
public class ReservaResumen
{
    public long Id { get; set; }
    public string CodigoReserva { get; set; } = string.Empty;
    public string Cliente { get; set; } = string.Empty;
    public string? TipoDocumento { get; set; }
    public string? NumeroDocumento { get; set; }
    public string? Correo { get; set; }
    public string? Celular { get; set; }
    public long? HabitacionId { get; set; }
    public string? Habitacion { get; set; }
    public string? TipoHabitacion { get; set; }
    public DateOnly FechaEntrada { get; set; }
    public string? HoraEntrada { get; set; }
    public DateOnly FechaSalida { get; set; }
    public string? HoraSalida { get; set; }
    public int CantidadHuespedes { get; set; }
    public int CantidadNoches { get; set; }
    public decimal? DescuentoAplicado { get; set; }
    public decimal ImporteTotal { get; set; }
    public EstadoReserva Estado { get; set; }
    public DateTimeOffset? FechaHoraCheckIn { get; set; }
    public DateTimeOffset? FechaHoraCheckOut { get; set; }
    public DateTimeOffset? FechaCreacion { get; set; }
    public string? CodigoPromocion { get; set; }
    public bool PuedePagar { get; set; }
    public bool PuedeCancelar { get; set; }
    public bool TieneComprobante { get; set; }

    /// <summary>Historial de cambios del hotel (cambio de habitación, descuento por incidencia...).</summary>
    public string? Observacion { get; set; }

    /// <summary>Total pagado (pago inicial + cobros de saldo).</summary>
    public decimal MontoPagado { get; set; }

    /// <summary>Positivo: falta cobrar (ej. se agregaron noches). Negativo: hay que devolver.</summary>
    public decimal SaldoPendiente { get; set; }

    /// <summary>Medio del último pago (TARJETA, YAPE, PLIN): el saldo a favor se devuelve por ese medio.</summary>
    public string? MedioPago { get; set; }

    public string MedioPagoTexto => MedioPago switch
    {
        "TARJETA" => "tarjeta",
        "YAPE" => "Yape",
        "PLIN" => "Plin",
        "TRANSFERENCIA" => "transferencia",
        _ => "medio de pago"
    };

    /// <summary>Ej.: "por el mismo medio de pago (Yape)".</summary>
    public string DevolucionTexto => MedioPago is null ? "por el mismo medio de pago" : $"por el mismo medio de pago ({MedioPagoTexto})";

    public bool TieneSaldoPorCobrar => SaldoPendiente > 0 && Estado is EstadoReserva.CONFIRMADA or EstadoReserva.ACTIVA;

    public string HabitacionTexto => Habitacion is null ? "—" : $"{Habitacion} · {TipoHabitacion}";
    public string DocumentoTexto => NumeroDocumento is null ? "—" : $"{TipoDocumento?.Replace('_', ' ')} {NumeroDocumento}";
    public bool LlegaHoyOAntes => FechaEntrada <= DateOnly.FromDateTime(DateTime.Today);
    public bool SaleHoyOAntes => FechaSalida <= DateOnly.FromDateTime(DateTime.Today);
}

// ---------------------------------------------------------------- Recepción

public class CheckInRequest
{
    public string CodigoReserva { get; set; } = string.Empty;
    public string NumeroDocumento { get; set; } = string.Empty;
}

public class CheckOutRequest
{
    public string CodigoReserva { get; set; } = string.Empty;
}

public class LeerQrRequest
{
    public string ImagenBase64 { get; set; } = string.Empty;
}

public class LeerQrResponse
{
    public string Contenido { get; set; } = string.Empty;
}

public class HabitacionEstado
{
    public long Id { get; set; }
    public string Numero { get; set; } = string.Empty;
    public string TipoHabitacion { get; set; } = string.Empty;
    public int Capacidad { get; set; }
    public decimal PrecioPorNoche { get; set; }
    public EstadoHabitacion Estado { get; set; }
    public DateTimeOffset? FechaFinLimpieza { get; set; }
    public string? Huesped { get; set; }
    public string? CodigoReserva { get; set; }
    public DateOnly? FechaSalida { get; set; }
}

/// <summary>Liquidación al registrar la salida (recalcula si el huésped se va antes).</summary>
public class LiquidacionSalida
{
    public string CodigoReserva { get; set; } = string.Empty;
    public DateOnly FechaEntrada { get; set; }
    public DateOnly FechaSalidaReservada { get; set; }
    public DateOnly FechaSalidaReal { get; set; }
    public int NochesReservadas { get; set; }
    public int NochesUsadas { get; set; }
    public bool Anticipada { get; set; }
    public decimal ImporteSinDescuentos { get; set; }
    public decimal Descuentos { get; set; }
    public decimal ImporteVigente { get; set; }
    public decimal ImporteSinDescuentosRecalculado { get; set; }
    public decimal DescuentosRecalculados { get; set; }
    public decimal ImporteRecalculado { get; set; }
    public decimal Pagado { get; set; }
    public decimal Devolver { get; set; }
    public decimal PorCobrar { get; set; }
}

public class ResumenDia
{
    public DateOnly Fecha { get; set; }
    public long LlegadasPendientes { get; set; }
    public long LlegadasRealizadas { get; set; }
    public long SalidasPendientes { get; set; }
    public long SalidasRealizadas { get; set; }
    public long ReservasNuevas { get; set; }
    public long HabitacionesDisponibles { get; set; }
    public long HabitacionesOcupadas { get; set; }
    public long HabitacionesLimpieza { get; set; }
    public long HabitacionesMantenimiento { get; set; }
    public long IncidenciasAbiertas { get; set; }
}

public enum TipoIncidencia { TECNICA, RESERVA, SISTEMA, OTRO }

public enum EstadoRevision { PENDIENTE, EN_PROCESO, RESUELTO, RECHAZADO }

public class IncidenciaRequest
{
    public TipoIncidencia TipoIncidencia { get; set; } = TipoIncidencia.TECNICA;

    [Required(ErrorMessage = "Describe la incidencia.")]
    [StringLength(230, MinimumLength = 10, ErrorMessage = "Describe la incidencia en 10 a 230 caracteres.")]
    public string Mensaje { get; set; } = string.Empty;

    /// <summary>Opcional: la habitación afectada (el backend antepone "Habitación 104: " al mensaje).</summary>
    public long? HabitacionId { get; set; }
}

public class IncidenciaResumen
{
    public long Id { get; set; }
    public TipoIncidencia TipoIncidencia { get; set; }
    public string Mensaje { get; set; } = string.Empty;
    public EstadoRevision EstadoRevision { get; set; }
    public string? ReportadoPor { get; set; }
    public DateTimeOffset? FechaCreacion { get; set; }
    public string? AtendidoPor { get; set; }
    public DateTimeOffset? FechaModificacion { get; set; }

    // Reserva del huésped afectado (se enlaza sola si la habitación estaba ocupada al reportar).
    public long? ReservaId { get; set; }
    public string? CodigoReserva { get; set; }
    public string? Cliente { get; set; }
    public string? Habitacion { get; set; }
}

// ---------------------------------------------------------------- Administrador

public class Dashboard
{
    public long TotalReservas { get; set; }
    public long ReservasPendientesPago { get; set; }
    public long ReservasConfirmadas { get; set; }
    public long ReservasActivas { get; set; }
    public long ReservasCerradas { get; set; }
    public long ReservasCanceladas { get; set; }
    public long TotalHabitaciones { get; set; }
    public long HabitacionesDisponibles { get; set; }
    public long HabitacionesOcupadas { get; set; }
    public long HabitacionesLimpieza { get; set; }
    public long HabitacionesMantenimiento { get; set; }
    public decimal Ingresos { get; set; }
    public double PorcentajeOcupacion { get; set; }
}

public class ValorMes
{
    public int Mes { get; set; }
    public string NombreMes { get; set; } = string.Empty;
    public long Reservas { get; set; }
    public decimal Ingresos { get; set; }
}

public class HabitacionRanking
{
    public string Numero { get; set; } = string.Empty;
    public string TipoHabitacion { get; set; } = string.Empty;
    public long Reservas { get; set; }
    public decimal Ingresos { get; set; }
}

public class ReporteAnual
{
    public int Anio { get; set; }
    public List<ValorMes> PorMes { get; set; } = new();
    public List<HabitacionRanking> HabitacionesMasReservadas { get; set; } = new();
    public Dashboard Resumen { get; set; } = new();
}

public class ClienteResumen
{
    public long Id { get; set; }
    public string Nombres { get; set; } = string.Empty;
    public string Apellidos { get; set; } = string.Empty;
    public string Correo { get; set; } = string.Empty;
    public string? TipoDocumento { get; set; }
    public string? NumeroDocumento { get; set; }
    public string? Celular { get; set; }
    public EstadoUsuario Estado { get; set; }
    public bool CuentaVerificada { get; set; }
    public List<string> Perfiles { get; set; } = new();
    public long CantidadReservas { get; set; }
    public DateTimeOffset? FechaCreacion { get; set; }
}

public class PagoResumen
{
    public long Id { get; set; }
    public string CodigoPago { get; set; } = string.Empty;
    public string? CodigoReserva { get; set; }
    public string Cliente { get; set; } = string.Empty;
    public string Habitacion { get; set; } = string.Empty;
    public decimal Monto { get; set; }
    public MetodoPago MetodoPago { get; set; }
    public EstadoPago EstadoPago { get; set; }
    public string? NumeroOperacion { get; set; }
    public DateTimeOffset FechaPago { get; set; }
}
