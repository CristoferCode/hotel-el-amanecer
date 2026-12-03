package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ReporteIncidenciaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ReporteIncidencia getReporteIncidenciaSample1() {
        return new ReporteIncidencia()
            .id(1L)
            .mensaje("mensaje1")
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static ReporteIncidencia getReporteIncidenciaSample2() {
        return new ReporteIncidencia()
            .id(2L)
            .mensaje("mensaje2")
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static ReporteIncidencia getReporteIncidenciaRandomSampleGenerator() {
        return new ReporteIncidencia()
            .id(longCount.incrementAndGet())
            .mensaje(UUID.randomUUID().toString())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
