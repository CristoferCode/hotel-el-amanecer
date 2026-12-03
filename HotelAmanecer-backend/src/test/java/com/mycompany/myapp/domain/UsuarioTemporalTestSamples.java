package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UsuarioTemporalTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static UsuarioTemporal getUsuarioTemporalSample1() {
        return new UsuarioTemporal()
            .id(1L)
            .nombres("nombres1")
            .apellidos("apellidos1")
            .correo("correo1")
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static UsuarioTemporal getUsuarioTemporalSample2() {
        return new UsuarioTemporal()
            .id(2L)
            .nombres("nombres2")
            .apellidos("apellidos2")
            .correo("correo2")
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static UsuarioTemporal getUsuarioTemporalRandomSampleGenerator() {
        return new UsuarioTemporal()
            .id(longCount.incrementAndGet())
            .nombres(UUID.randomUUID().toString())
            .apellidos(UUID.randomUUID().toString())
            .correo(UUID.randomUUID().toString())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
