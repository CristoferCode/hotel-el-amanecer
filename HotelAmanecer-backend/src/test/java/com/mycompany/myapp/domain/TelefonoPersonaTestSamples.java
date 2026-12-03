package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TelefonoPersonaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static TelefonoPersona getTelefonoPersonaSample1() {
        return new TelefonoPersona()
            .id(1L)
            .codigoPais("codigoPais1")
            .numeroTelefono("numeroTelefono1")
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static TelefonoPersona getTelefonoPersonaSample2() {
        return new TelefonoPersona()
            .id(2L)
            .codigoPais("codigoPais2")
            .numeroTelefono("numeroTelefono2")
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static TelefonoPersona getTelefonoPersonaRandomSampleGenerator() {
        return new TelefonoPersona()
            .id(longCount.incrementAndGet())
            .codigoPais(UUID.randomUUID().toString())
            .numeroTelefono(UUID.randomUUID().toString())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
