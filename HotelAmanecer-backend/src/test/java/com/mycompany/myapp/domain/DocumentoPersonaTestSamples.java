package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DocumentoPersonaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static DocumentoPersona getDocumentoPersonaSample1() {
        return new DocumentoPersona()
            .id(1L)
            .numeroDocumento("numeroDocumento1")
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static DocumentoPersona getDocumentoPersonaSample2() {
        return new DocumentoPersona()
            .id(2L)
            .numeroDocumento("numeroDocumento2")
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static DocumentoPersona getDocumentoPersonaRandomSampleGenerator() {
        return new DocumentoPersona()
            .id(longCount.incrementAndGet())
            .numeroDocumento(UUID.randomUUID().toString())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
