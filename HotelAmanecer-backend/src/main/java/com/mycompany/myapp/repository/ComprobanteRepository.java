package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Comprobante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Comprobante entity.
 */
@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    default Optional<Comprobante> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Comprobante> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Comprobante> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select comprobante from Comprobante comprobante left join fetch comprobante.reserva",
        countQuery = "select count(comprobante) from Comprobante comprobante"
    )
    Page<Comprobante> findAllWithToOneRelationships(Pageable pageable);

    @Query("select comprobante from Comprobante comprobante left join fetch comprobante.reserva")
    List<Comprobante> findAllWithToOneRelationships();

    @Query("select comprobante from Comprobante comprobante left join fetch comprobante.reserva where comprobante.id =:id")
    Optional<Comprobante> findOneWithToOneRelationships(@Param("id") Long id);
}
