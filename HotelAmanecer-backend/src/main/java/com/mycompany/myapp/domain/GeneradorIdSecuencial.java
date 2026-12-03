package com.mycompany.myapp.domain;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.hibernate.FlushMode;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

/**
 * Genera el siguiente id de cada tabla como MAX(id) + 1.
 * Recuerda el último id entregado por entidad para no repetir ids cuando se guardan
 * varios registros de la misma tabla antes de confirmar la transacción.
 */
public class GeneradorIdSecuencial implements IdentifierGenerator {

    private static final Map<String, Long> ULTIMO_ENTREGADO = new ConcurrentHashMap<>();

    @Override
    public Object generate(SharedSessionContractImplementor session, Object entidad) {
        String nombreEntidad = entidad.getClass().getSimpleName();
        synchronized (ULTIMO_ENTREGADO) {
            Long maximoEnBd = session
                .createSelectionQuery("select max(e.id) from " + nombreEntidad + " e", Long.class)
                .setHibernateFlushMode(FlushMode.MANUAL)
                .getSingleResultOrNull();
            long base = Math.max(maximoEnBd == null ? 0L : maximoEnBd, ULTIMO_ENTREGADO.getOrDefault(nombreEntidad, 0L));
            long siguiente = base + 1;
            ULTIMO_ENTREGADO.put(nombreEntidad, siguiente);
            return siguiente;
        }
    }
}
