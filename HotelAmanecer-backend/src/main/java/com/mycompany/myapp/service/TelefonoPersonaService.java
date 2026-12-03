package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.TelefonoPersona;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.TelefonoPersona}.
 */
public interface TelefonoPersonaService {
    /**
     * Save a telefonoPersona.
     *
     * @param telefonoPersona the entity to save.
     * @return the persisted entity.
     */
    TelefonoPersona save(TelefonoPersona telefonoPersona);

    /**
     * Updates a telefonoPersona.
     *
     * @param telefonoPersona the entity to update.
     * @return the persisted entity.
     */
    TelefonoPersona update(TelefonoPersona telefonoPersona);

    /**
     * Partially updates a telefonoPersona.
     *
     * @param telefonoPersona the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TelefonoPersona> partialUpdate(TelefonoPersona telefonoPersona);

    /**
     * Get all the telefonoPersonas.
     *
     * @return the list of entities.
     */
    List<TelefonoPersona> findAll();

    /**
     * Get all the telefonoPersonas with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    List<TelefonoPersona> findAllWithEagerRelationships();

    /**
     * Get the "id" telefonoPersona.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TelefonoPersona> findOne(Long id);

    /**
     * Delete the "id" telefonoPersona.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
