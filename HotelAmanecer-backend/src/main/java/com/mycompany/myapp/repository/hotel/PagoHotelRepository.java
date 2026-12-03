package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PagoHotelRepository extends JpaRepository<Pago, Long> {
    @Query(
        "select p from Pago p join fetch p.reserva r left join fetch r.usuario left join fetch r.habitacion order by p.fechaPago desc"
    )
    List<Pago> findTodosConDetalle();

    @Query("select p from Pago p where p.reserva.id = :reservaId and p.estadoPago = :estado order by p.fechaPago desc")
    List<Pago> findPorReservaYEstado(@Param("reservaId") Long reservaId, @Param("estado") EstadoPago estado);

    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.estadoPago = :estado")
    BigDecimal sumarPorEstado(@Param("estado") EstadoPago estado);

    long countByCodigoPagoStartingWith(String prefijo);

    /** Total pagado de una reserva (suma de todos sus pagos EXITOSOS: pago inicial + cobros de saldo). */
    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.reserva.id = :reservaId and p.estadoPago = :estado")
    BigDecimal sumarPorReserva(@Param("reservaId") Long reservaId, @Param("estado") EstadoPago estado);

    default Optional<Pago> findUltimoExitoso(Long reservaId) {
        return findPorReservaYEstado(reservaId, EstadoPago.EXITOSO).stream().findFirst();
    }
}
