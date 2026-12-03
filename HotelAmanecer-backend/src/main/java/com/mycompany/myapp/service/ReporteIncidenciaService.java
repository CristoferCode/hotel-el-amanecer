package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.ReporteIncidencia;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.ReporteIncidencia}.
 */
public interface ReporteIncidenciaService {
    /**
     * Save a reporteIncidencia.
     *
     * @param reporteIncidencia the entity to save.
     * @return the persisted entity.
     */
    ReporteIncidencia save(ReporteIncidencia reporteIncidencia);

    /**
     * Updates a reporteIncidencia.
     *
     * @param reporteIncidencia the entity to update.
     * @return the persisted entity.
     */
    ReporteIncidencia update(ReporteIncidencia reporteIncidencia);

    /**
     * Partially updates a reporteIncidencia.
     *
     * @param reporteIncidencia the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ReporteIncidencia> partialUpdate(ReporteIncidencia reporteIncidencia);

    /**
     * Get all the reporteIncidencias.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ReporteIncidencia> findAll(Pageable pageable);

    /**
     * Get all the reporteIncidencias with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ReporteIncidencia> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" reporteIncidencia.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ReporteIncidencia> findOne(Long id);

    /**
     * Delete the "id" reporteIncidencia.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
