package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.repository.PromocionRepository;
import com.mycompany.myapp.service.criteria.PromocionCriteria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Promocion} entities in the database.
 * The main input is a {@link PromocionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Promocion} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PromocionQueryService extends QueryService<Promocion> {

    private static final Logger LOG = LoggerFactory.getLogger(PromocionQueryService.class);

    private final PromocionRepository promocionRepository;

    public PromocionQueryService(PromocionRepository promocionRepository) {
        this.promocionRepository = promocionRepository;
    }

    /**
     * Return a {@link Page} of {@link Promocion} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Promocion> findByCriteria(PromocionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Promocion> specification = createSpecification(criteria);
        return promocionRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PromocionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Promocion> specification = createSpecification(criteria);
        return promocionRepository.count(specification);
    }

    /**
     * Function to convert {@link PromocionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Promocion> createSpecification(PromocionCriteria criteria) {
        Specification<Promocion> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Promocion_.id),
                    buildStringSpecification(criteria.getCodigoPromocion(), Promocion_.codigoPromocion),
                    buildStringSpecification(criteria.getDescripcion(), Promocion_.descripcion),
                    buildSpecification(criteria.getCategoria(), Promocion_.categoria),
                    buildSpecification(criteria.getTipoDescuento(), Promocion_.tipoDescuento),
                    buildRangeSpecification(criteria.getValorDescuento(), Promocion_.valorDescuento),
                    buildRangeSpecification(criteria.getMinNoches(), Promocion_.minNoches),
                    buildRangeSpecification(criteria.getMinHuespedes(), Promocion_.minHuespedes),
                    buildRangeSpecification(criteria.getFechaInicio(), Promocion_.fechaInicio),
                    buildRangeSpecification(criteria.getFechaFin(), Promocion_.fechaFin),
                    buildSpecification(criteria.getActivo(), Promocion_.activo),
                    buildStringSpecification(criteria.getUsuarioCreacion(), Promocion_.usuarioCreacion),
                    buildRangeSpecification(criteria.getFechaCreacion(), Promocion_.fechaCreacion),
                    buildStringSpecification(criteria.getUsuarioModificacion(), Promocion_.usuarioModificacion),
                    buildRangeSpecification(criteria.getFechaModificacion(), Promocion_.fechaModificacion)
                )
            );
        }
        return specification;
    }
}
