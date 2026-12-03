using System.ComponentModel.DataAnnotations;

namespace HotelAmanecer.Components.Models;

// Modelos C# que reflejan las entidades JSON que devuelve JHipster.
// Los nombres de propiedad coinciden (sin importar mayúsculas) con el JSON camelCase.

/// <summary>Campos de auditoría comunes a todas las entidades del modelo.jdl.</summary>
public abstract class EntidadAuditable
{
    public long? Id { get; set; }
    public string? UsuarioCreacion { get; set; }
    public DateTimeOffset? FechaCreacion { get; set; }
    public string? UsuarioModificacion { get; set; }
    public DateTimeOffset? FechaModificacion { get; set; }
}

public class Habitacion : EntidadAuditable
{
    // Validaciones iguales a las del modelo.jdl
    [Required(ErrorMessage = "Ingresa el tipo de habitación.")]
    public string TipoHabitacion { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingresa el número de habitación.")]
    public string Numero { get; set; } = string.Empty;

    [Range(1, 10, ErrorMessage = "La capacidad debe estar entre 1 y 10.")]
    public int Capacidad { get; set; } = 1;

    [Range(typeof(decimal), "0", "999999", ErrorMessage = "El precio no puede ser negativo.")]
    public decimal PrecioPorNoche { get; set; }
    public EstadoHabitacion Estado { get; set; } = EstadoHabitacion.DISPONIBLE;
    public DateTimeOffset? FechaFinLimpieza { get; set; }
}

public class Promocion : EntidadAuditable
{
    public string CodigoPromocion { get; set; } = string.Empty;
    public string Descripcion { get; set; } = string.Empty;
    public CategoriaPromocion Categoria { get; set; }
    public TipoDescuento TipoDescuento { get; set; }
    public decimal ValorDescuento { get; set; }
    public int? MinNoches { get; set; }
    public int? MinHuespedes { get; set; }
    public DateOnly FechaInicio { get; set; }
    public DateOnly FechaFin { get; set; }
    public bool Activo { get; set; }
}

/// <summary>Usuario de login de JHipster (jhi_user), tal como viene embebido en Usuario.</summary>
public class UserRef
{
    public long? Id { get; set; }
    public string? Login { get; set; }
}

/// <summary>Perfil del hotel (tabla usuario) enlazado a jhi_user.</summary>
public class Usuario : EntidadAuditable
{
    public string Nombres { get; set; } = string.Empty;
    public string Apellidos { get; set; } = string.Empty;
    public string Correo { get; set; } = string.Empty;
    public EstadoUsuario Estado { get; set; } = EstadoUsuario.ACTIVO;
    public int IntentosFallidos { get; set; }
    public UserRef? User { get; set; }

    public string NombreCompleto => $"{Nombres} {Apellidos}".Trim();
}

public class Reserva : EntidadAuditable
{
    public string CodigoReserva { get; set; } = string.Empty;
    public DateOnly FechaEntrada { get; set; }
    public string HoraEntrada { get; set; } = "14:00";
    public DateOnly FechaSalida { get; set; }
    public string HoraSalida { get; set; } = "12:00";
    public int CantidadHuespedes { get; set; } = 1;
    public int CantidadNoches { get; set; } = 1;
    public decimal? DescuentoAplicado { get; set; }
    public decimal ImporteTotal { get; set; }
    public EstadoReserva Estado { get; set; } = EstadoReserva.PENDIENTE_PAGO;
    public DateTimeOffset? FechaHoraCheckIn { get; set; }
    public DateTimeOffset? FechaHoraCheckOut { get; set; }
    public bool? Recordatorio2DiasEnviado { get; set; }
    public bool? Recordatorio1DiaEnviado { get; set; }
    public Usuario? Usuario { get; set; }
    public Habitacion? Habitacion { get; set; }
    public Promocion? Promocion { get; set; }
}

public class Pago : EntidadAuditable
{
    public string CodigoPago { get; set; } = string.Empty;
    public decimal Monto { get; set; }
    public MetodoPago MetodoPago { get; set; }
    public EstadoPago EstadoPago { get; set; }
    public string? NumeroOperacion { get; set; }
    public DateTimeOffset FechaPago { get; set; }
    public Reserva? Reserva { get; set; }
}

public class Comprobante : EntidadAuditable
{
    public string CodigoComprobante { get; set; } = string.Empty;
    public string ContenidoQr { get; set; } = string.Empty;
    public string? PdfUrl { get; set; }
    public DateTimeOffset FechaEmision { get; set; }
    public Reserva? Reserva { get; set; }
}

/// <summary>Resultado paginado: JHipster devuelve el total en la cabecera X-Total-Count.</summary>
public class PaginaResultado<T>
{
    public List<T> Items { get; set; } = new();
    public long Total { get; set; }
}
