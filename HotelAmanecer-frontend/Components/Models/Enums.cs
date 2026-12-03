namespace HotelAmanecer.Components.Models;

// Enumeraciones del modelo.jdl. Los nombres deben coincidir exactamente con JHipster.

public enum EstadoHabitacion { DISPONIBLE, OCUPADA, LIMPIEZA, MANTENIMIENTO }

public enum EstadoReserva { PENDIENTE_PAGO, CONFIRMADA, ACTIVA, CERRADA, CANCELADA }

public enum MetodoPago { TARJETA, YAPE, PLIN, TRANSFERENCIA }

public enum EstadoPago { PENDIENTE, EXITOSO, FALLIDO }

public enum EstadoUsuario { ACTIVO, INACTIVO, BLOQUEADO }

public enum TipoDocumento { DNI, PASAPORTE, CARNET_EXTRANJERIA }

public enum CategoriaPromocion { GENERAL_CUPON, TEMPORADA, ESTANCIA_PROLONGADA, GRUPO_HUESPEDES }

public enum TipoDescuento { PORCENTAJE, MONTO_FIJO }
