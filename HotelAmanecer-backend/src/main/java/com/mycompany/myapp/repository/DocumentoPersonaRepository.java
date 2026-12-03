package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.DocumentoPersona;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DocumentoPersona entity.
 */
@Repository
public interface DocumentoPersonaRepository extends JpaRepository<DocumentoPersona, Long> {
    default Optional<DocumentoPersona> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DocumentoPersona> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DocumentoPersona> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select documentoPersona from DocumentoPersona documentoPersona left join fetch documentoPersona.usuario",
        countQuery = "select count(documentoPersona) from DocumentoPersona documentoPersona"
    )
    Page<DocumentoPersona> findAllWithToOneRelationships(Pageable pageable);

    @Query("select documentoPersona from DocumentoPersona documentoPersona left join fetch documentoPersona.usuario")
    List<DocumentoPersona> findAllWithToOneRelationships();

    @Query(
        "select documentoPersona from DocumentoPersona documentoPersona left join fetch documentoPersona.usuario where documentoPersona.id =:id"
    )
    Optional<DocumentoPersona> findOneWithToOneRelationships(@Param("id") Long id);
}
