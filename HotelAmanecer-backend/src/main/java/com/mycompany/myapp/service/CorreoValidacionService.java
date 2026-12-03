package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.CorreoValidacion;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.CorreoValidacion}.
 */
public interface CorreoValidacionService {
    /**
     * Save a correoValidacion.
     *
     * @param correoValidacion the entity to save.
     * @return the persisted entity.
     */
    CorreoValidacion save(CorreoValidacion correoValidacion);

    /**
     * Updates a correoValidacion.
     *
     * @param correoValidacion the entity to update.
     * @return the persisted entity.
     */
    CorreoValidacion update(CorreoValidacion correoValidacion);

    /**
     * Partially updates a correoValidacion.
     *
     * @param correoValidacion the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CorreoValidacion> partialUpdate(CorreoValidacion correoValidacion);

    /**
     * Get all the correoValidacions.
     *
     * @return the list of entities.
     */
    List<CorreoValidacion> findAll();

    /**
     * Get all the CorreoValidacion where UsuarioTemporal is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<CorreoValidacion> findAllWhereUsuarioTemporalIsNull();

    /**
     * Get the "id" correoValidacion.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CorreoValidacion> findOne(Long id);

    /**
     * Delete the "id" correoValidacion.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
