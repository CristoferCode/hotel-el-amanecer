package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.repository.HabitacionRepository;
import com.mycompany.myapp.service.criteria.HabitacionCriteria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Habitacion} entities in the database.
 * The main input is a {@link HabitacionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Habitacion} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class HabitacionQueryService extends QueryService<Habitacion> {

    private static final Logger LOG = LoggerFactory.getLogger(HabitacionQueryService.class);

    private final HabitacionRepository habitacionRepository;

    public HabitacionQueryService(HabitacionRepository habitacionRepository) {
        this.habitacionRepository = habitacionRepository;
    }

    /**
     * Return a {@link Page} of {@link Habitacion} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Habitacion> findByCriteria(HabitacionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Habitacion> specification = createSpecification(criteria);
        return habitacionRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(HabitacionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Habitacion> specification = createSpecification(criteria);
        return habitacionRepository.count(specification);
    }

    /**
     * Function to convert {@link HabitacionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Habitacion> createSpecification(HabitacionCriteria criteria) {
        Specification<Habitacion> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Habitacion_.id),
                    buildStringSpecification(criteria.getTipoHabitacion(), Habitacion_.tipoHabitacion),
                    buildStringSpecification(criteria.getNumero(), Habitacion_.numero),
                    buildRangeSpecification(criteria.getCapacidad(), Habitacion_.capacidad),
                    buildRangeSpecification(criteria.getPrecioPorNoche(), Habitacion_.precioPorNoche),
                    buildSpecification(criteria.getEstado(), Habitacion_.estado),
                    buildRangeSpecification(criteria.getFechaFinLimpieza(), Habitacion_.fechaFinLimpieza),
                    buildStringSpecification(criteria.getUsuarioCreacion(), Habitacion_.usuarioCreacion),
                    buildRangeSpecification(criteria.getFechaCreacion(), Habitacion_.fechaCreacion),
                    buildStringSpecification(criteria.getUsuarioModificacion(), Habitacion_.usuarioModificacion),
                    buildRangeSpecification(criteria.getFechaModificacion(), Habitacion_.fechaModificacion)
                )
            );
        }
        return specification;
    }
}
