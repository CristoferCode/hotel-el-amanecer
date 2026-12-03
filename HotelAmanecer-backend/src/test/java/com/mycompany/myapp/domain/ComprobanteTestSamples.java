package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ComprobanteTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Comprobante getComprobanteSample1() {
        return new Comprobante()
            .id(1L)
            .codigoComprobante("codigoComprobante1")
            .contenidoQr("contenidoQr1")
            .pdfUrl("pdfUrl1")
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static Comprobante getComprobanteSample2() {
        return new Comprobante()
            .id(2L)
            .codigoComprobante("codigoComprobante2")
            .contenidoQr("contenidoQr2")
            .pdfUrl("pdfUrl2")
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static Comprobante getComprobanteRandomSampleGenerator() {
        return new Comprobante()
            .id(longCount.incrementAndGet())
            .codigoComprobante(UUID.randomUUID().toString())
            .contenidoQr(UUID.randomUUID().toString())
            .pdfUrl(UUID.randomUUID().toString())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
