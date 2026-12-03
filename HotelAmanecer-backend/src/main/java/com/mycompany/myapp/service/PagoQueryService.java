package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.repository.PagoRepository;
import com.mycompany.myapp.service.criteria.PagoCriteria;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Pago} entities in the database.
 * The main input is a {@link PagoCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Pago} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PagoQueryService extends QueryService<Pago> {

    private static final Logger LOG = LoggerFactory.getLogger(PagoQueryService.class);

    private final PagoRepository pagoRepository;

    public PagoQueryService(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    /**
     * Return a {@link Page} of {@link Pago} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Pago> findByCriteria(PagoCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Pago> specification = createSpecification(criteria);
        return pagoRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PagoCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Pago> specification = createSpecification(criteria);
        return pagoRepository.count(specification);
    }

    /**
     * Function to convert {@link PagoCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Pago> createSpecification(PagoCriteria criteria) {
        Specification<Pago> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Pago_.reserva, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Pago_.id),
                    buildStringSpecification(criteria.getCodigoPago(), Pago_.codigoPago),
                    buildRangeSpecification(criteria.getMonto(), Pago_.monto),
                    buildSpecification(criteria.getMetodoPago(), Pago_.metodoPago),
                    buildSpecification(criteria.getEstadoPago(), Pago_.estadoPago),
                    buildStringSpecification(criteria.getNumeroOperacion(), Pago_.numeroOperacion),
                    buildRangeSpecification(criteria.getFechaPago(), Pago_.fechaPago),
                    buildStringSpecification(criteria.getUsuarioCreacion(), Pago_.usuarioCreacion),
                    buildRangeSpecification(criteria.getFechaCreacion(), Pago_.fechaCreacion),
                    buildStringSpecification(criteria.getUsuarioModificacion(), Pago_.usuarioModificacion),
                    buildRangeSpecification(criteria.getFechaModificacion(), Pago_.fechaModificacion),
                    buildSpecification(criteria.getReservaId(), root -> root.join(Pago_.reserva, JoinType.LEFT).get(Reserva_.id))
                )
            );
        }
        return specification;
    }
}
