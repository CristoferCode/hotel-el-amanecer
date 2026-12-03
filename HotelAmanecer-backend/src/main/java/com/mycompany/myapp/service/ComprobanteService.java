package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Comprobante;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.Comprobante}.
 */
public interface ComprobanteService {
    /**
     * Save a comprobante.
     *
     * @param comprobante the entity to save.
     * @return the persisted entity.
     */
    Comprobante save(Comprobante comprobante);

    /**
     * Updates a comprobante.
     *
     * @param comprobante the entity to update.
     * @return the persisted entity.
     */
    Comprobante update(Comprobante comprobante);

    /**
     * Partially updates a comprobante.
     *
     * @param comprobante the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Comprobante> partialUpdate(Comprobante comprobante);

    /**
     * Get all the comprobantes.
     *
     * @return the list of entities.
     */
    List<Comprobante> findAll();

    /**
     * Get all the comprobantes with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    List<Comprobante> findAllWithEagerRelationships();

    /**
     * Get the "id" comprobante.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Comprobante> findOne(Long id);

    /**
     * Delete the "id" comprobante.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
