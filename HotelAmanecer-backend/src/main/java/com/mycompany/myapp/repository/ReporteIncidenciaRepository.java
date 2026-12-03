package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.ReporteIncidencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ReporteIncidencia entity.
 */
@Repository
public interface ReporteIncidenciaRepository extends JpaRepository<ReporteIncidencia, Long> {
    default Optional<ReporteIncidencia> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ReporteIncidencia> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ReporteIncidencia> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select reporteIncidencia from ReporteIncidencia reporteIncidencia left join fetch reporteIncidencia.usuario",
        countQuery = "select count(reporteIncidencia) from ReporteIncidencia reporteIncidencia"
    )
    Page<ReporteIncidencia> findAllWithToOneRelationships(Pageable pageable);

    @Query("select reporteIncidencia from ReporteIncidencia reporteIncidencia left join fetch reporteIncidencia.usuario")
    List<ReporteIncidencia> findAllWithToOneRelationships();

    @Query(
        "select reporteIncidencia from ReporteIncidencia reporteIncidencia left join fetch reporteIncidencia.usuario where reporteIncidencia.id =:id"
    )
    Optional<ReporteIncidencia> findOneWithToOneRelationships(@Param("id") Long id);
}
