package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PromocionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Promocion getPromocionSample1() {
        return new Promocion()
            .id(1L)
            .codigoPromocion("codigoPromocion1")
            .descripcion("descripcion1")
            .minNoches(1)
            .minHuespedes(1)
            .usuarioCreacion("usuarioCreacion1")
            .usuarioModificacion("usuarioModificacion1");
    }

    public static Promocion getPromocionSample2() {
        return new Promocion()
            .id(2L)
            .codigoPromocion("codigoPromocion2")
            .descripcion("descripcion2")
            .minNoches(2)
            .minHuespedes(2)
            .usuarioCreacion("usuarioCreacion2")
            .usuarioModificacion("usuarioModificacion2");
    }

    public static Promocion getPromocionRandomSampleGenerator() {
        return new Promocion()
            .id(longCount.incrementAndGet())
            .codigoPromocion(UUID.randomUUID().toString())
            .descripcion(UUID.randomUUID().toString())
            .minNoches(intCount.incrementAndGet())
            .minHuespedes(intCount.incrementAndGet())
            .usuarioCreacion(UUID.randomUUID().toString())
            .usuarioModificacion(UUID.randomUUID().toString());
    }
}
