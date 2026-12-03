package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.UsuarioTemporal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UsuarioTemporal entity.
 */
@Repository
public interface UsuarioTemporalRepository extends JpaRepository<UsuarioTemporal, Long> {
    default Optional<UsuarioTemporal> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<UsuarioTemporal> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<UsuarioTemporal> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select usuarioTemporal from UsuarioTemporal usuarioTemporal left join fetch usuarioTemporal.usuario left join fetch usuarioTemporal.correoValidacion",
        countQuery = "select count(usuarioTemporal) from UsuarioTemporal usuarioTemporal"
    )
    Page<UsuarioTemporal> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select usuarioTemporal from UsuarioTemporal usuarioTemporal left join fetch usuarioTemporal.usuario left join fetch usuarioTemporal.correoValidacion"
    )
    List<UsuarioTemporal> findAllWithToOneRelationships();

    @Query(
        "select usuarioTemporal from UsuarioTemporal usuarioTemporal left join fetch usuarioTemporal.usuario left join fetch usuarioTemporal.correoValidacion where usuarioTemporal.id =:id"
    )
    Optional<UsuarioTemporal> findOneWithToOneRelationships(@Param("id") Long id);
}
