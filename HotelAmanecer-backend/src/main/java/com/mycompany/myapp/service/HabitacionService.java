package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Habitacion;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.Habitacion}.
 */
public interface HabitacionService {
    /**
     * Save a habitacion.
     *
     * @param habitacion the entity to save.
     * @return the persisted entity.
     */
    Habitacion save(Habitacion habitacion);

    /**
     * Updates a habitacion.
     *
     * @param habitacion the entity to update.
     * @return the persisted entity.
     */
    Habitacion update(Habitacion habitacion);

    /**
     * Partially updates a habitacion.
     *
     * @param habitacion the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Habitacion> partialUpdate(Habitacion habitacion);

    /**
     * Get the "id" habitacion.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Habitacion> findOne(Long id);

    /**
     * Delete the "id" habitacion.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
