package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.Comprobante;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComprobanteHotelRepository extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findFirstByReservaId(Long reservaId);

    long countByCodigoComprobanteStartingWith(String prefijo);
}
