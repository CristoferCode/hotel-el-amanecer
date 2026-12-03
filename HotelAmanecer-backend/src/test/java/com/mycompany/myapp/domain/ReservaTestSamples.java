package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ReservaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Reserva getReservaSample1() {
        return new Reserva()
            .id(1L)
            .codigoReserva("codigoReserva1")
            .horaEntrada("horaEntrada1")
            .horaSalida("horaSalida1")
            .cantidadHuespedes(1)
            .cantidadNoches(1)
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static Reserva getReservaSample2() {
        return new Reserva()
            .id(2L)
            .codigoReserva("codigoReserva2")
            .horaEntrada("horaEntrada2")
            .horaSalida("horaSalida2")
            .cantidadHuespedes(2)
            .cantidadNoches(2)
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static Reserva getReservaRandomSampleGenerator() {
        return new Reserva()
            .id(longCount.incrementAndGet())
            .codigoReserva(UUID.randomUUID().toString())
            .horaEntrada(UUID.randomUUID().toString())
            .horaSalida(UUID.randomUUID().toString())
            .cantidadHuespedes(intCount.incrementAndGet())
            .cantidadNoches(intCount.incrementAndGet())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
