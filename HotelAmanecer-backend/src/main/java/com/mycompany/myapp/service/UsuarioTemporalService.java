package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.UsuarioTemporal;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.UsuarioTemporal}.
 */
public interface UsuarioTemporalService {
    /**
     * Save a usuarioTemporal.
     *
     * @param usuarioTemporal the entity to save.
     * @return the persisted entity.
     */
    UsuarioTemporal save(UsuarioTemporal usuarioTemporal);

    /**
     * Updates a usuarioTemporal.
     *
     * @param usuarioTemporal the entity to update.
     * @return the persisted entity.
     */
    UsuarioTemporal update(UsuarioTemporal usuarioTemporal);

    /**
     * Partially updates a usuarioTemporal.
     *
     * @param usuarioTemporal the entity to update partially.
     * @return the persisted entity.
     */
    Optional<UsuarioTemporal> partialUpdate(UsuarioTemporal usuarioTemporal);

    /**
     * Get all the usuarioTemporals.
     *
     * @return the list of entities.
     */
    List<UsuarioTemporal> findAll();

    /**
     * Get all the usuarioTemporals with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    List<UsuarioTemporal> findAllWithEagerRelationships();

    /**
     * Get the "id" usuarioTemporal.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<UsuarioTemporal> findOne(Long id);

    /**
     * Delete the "id" usuarioTemporal.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
