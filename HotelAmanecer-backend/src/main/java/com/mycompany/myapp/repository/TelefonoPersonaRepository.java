package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.TelefonoPersona;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TelefonoPersona entity.
 */
@Repository
public interface TelefonoPersonaRepository extends JpaRepository<TelefonoPersona, Long> {
    default Optional<TelefonoPersona> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<TelefonoPersona> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<TelefonoPersona> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select telefonoPersona from TelefonoPersona telefonoPersona left join fetch telefonoPersona.usuario",
        countQuery = "select count(telefonoPersona) from TelefonoPersona telefonoPersona"
    )
    Page<TelefonoPersona> findAllWithToOneRelationships(Pageable pageable);

    @Query("select telefonoPersona from TelefonoPersona telefonoPersona left join fetch telefonoPersona.usuario")
    List<TelefonoPersona> findAllWithToOneRelationships();

    @Query(
        "select telefonoPersona from TelefonoPersona telefonoPersona left join fetch telefonoPersona.usuario where telefonoPersona.id =:id"
    )
    Optional<TelefonoPersona> findOneWithToOneRelationships(@Param("id") Long id);
}
