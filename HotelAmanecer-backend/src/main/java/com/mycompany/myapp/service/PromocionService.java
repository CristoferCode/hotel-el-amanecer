package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Promocion;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.Promocion}.
 */
public interface PromocionService {
    /**
     * Save a promocion.
     *
     * @param promocion the entity to save.
     * @return the persisted entity.
     */
    Promocion save(Promocion promocion);

    /**
     * Updates a promocion.
     *
     * @param promocion the entity to update.
     * @return the persisted entity.
     */
    Promocion update(Promocion promocion);

    /**
     * Partially updates a promocion.
     *
     * @param promocion the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Promocion> partialUpdate(Promocion promocion);

    /**
     * Get the "id" promocion.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Promocion> findOne(Long id);

    /**
     * Delete the "id" promocion.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
