package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.DocumentoPersona;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.DocumentoPersona}.
 */
public interface DocumentoPersonaService {
    /**
     * Save a documentoPersona.
     *
     * @param documentoPersona the entity to save.
     * @return the persisted entity.
     */
    DocumentoPersona save(DocumentoPersona documentoPersona);

    /**
     * Updates a documentoPersona.
     *
     * @param documentoPersona the entity to update.
     * @return the persisted entity.
     */
    DocumentoPersona update(DocumentoPersona documentoPersona);

    /**
     * Partially updates a documentoPersona.
     *
     * @param documentoPersona the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentoPersona> partialUpdate(DocumentoPersona documentoPersona);

    /**
     * Get all the documentoPersonas.
     *
     * @return the list of entities.
     */
    List<DocumentoPersona> findAll();

    /**
     * Get all the documentoPersonas with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    List<DocumentoPersona> findAllWithEagerRelationships();

    /**
     * Get the "id" documentoPersona.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentoPersona> findOne(Long id);

    /**
     * Delete the "id" documentoPersona.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
