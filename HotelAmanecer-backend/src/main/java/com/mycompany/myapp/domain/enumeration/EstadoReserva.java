package com.mycompany.myapp.domain.enumeration;

/**
 * PENDIENTE_PAGO -> se guardó la reserva, falta pagar
 * CONFIRMADA     -> pago exitoso
 * ACTIVA         -> check-in registrado por recepción
 * CERRADA        -> check-out registrado por recepción
 * CANCELADA      -> reserva anulada
 */
public enum EstadoReserva {
    PENDIENTE_PAGO,
    CONFIRMADA,
    ACTIVA,
    CERRADA,
    CANCELADA,
}
