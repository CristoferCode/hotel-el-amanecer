package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class HabitacionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Habitacion getHabitacionSample1() {
        return new Habitacion()
            .id(1L)
            .tipoHabitacion("tipoHabitacion1")
            .numero("numero1")
            .capacidad(1)
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static Habitacion getHabitacionSample2() {
        return new Habitacion()
            .id(2L)
            .tipoHabitacion("tipoHabitacion2")
            .numero("numero2")
            .capacidad(2)
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static Habitacion getHabitacionRandomSampleGenerator() {
        return new Habitacion()
            .id(longCount.incrementAndGet())
            .tipoHabitacion(UUID.randomUUID().toString())
            .numero(UUID.randomUUID().toString())
            .capacidad(intCount.incrementAndGet())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
