package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class CorreoValidacionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static CorreoValidacion getCorreoValidacionSample1() {
        return new CorreoValidacion()
            .id(1L)
            .correo("correo1")
            .codigoVerificacion("codigoVerificacion1")
            .intentos(1)
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static CorreoValidacion getCorreoValidacionSample2() {
        return new CorreoValidacion()
            .id(2L)
            .correo("correo2")
            .codigoVerificacion("codigoVerificacion2")
            .intentos(2)
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static CorreoValidacion getCorreoValidacionRandomSampleGenerator() {
        return new CorreoValidacion()
            .id(longCount.incrementAndGet())
            .correo(UUID.randomUUID().toString())
            .codigoVerificacion(UUID.randomUUID().toString())
            .intentos(intCount.incrementAndGet())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
