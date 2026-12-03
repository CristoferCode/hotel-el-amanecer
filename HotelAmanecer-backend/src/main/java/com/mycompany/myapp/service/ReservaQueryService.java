package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.repository.ReservaRepository;
import com.mycompany.myapp.service.criteria.ReservaCriteria;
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
 * Service for executing complex queries for {@link Reserva} entities in the database.
 * The main input is a {@link ReservaCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Reserva} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ReservaQueryService extends QueryService<Reserva> {

    private static final Logger LOG = LoggerFactory.getLogger(ReservaQueryService.class);

    private final ReservaRepository reservaRepository;

    public ReservaQueryService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * Return a {@link Page} of {@link Reserva} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Reserva> findByCriteria(ReservaCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Reserva> specification = createSpecification(criteria);
        return reservaRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ReservaCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Reserva> specification = createSpecification(criteria);
        return reservaRepository.count(specification);
    }

    /**
     * Function to convert {@link ReservaCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Reserva> createSpecification(ReservaCriteria criteria) {
        Specification<Reserva> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Reserva_.usuario, JoinType.LEFT);
                root.fetch(Reserva_.habitacion, JoinType.LEFT);
                root.fetch(Reserva_.promocion, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Reserva_.id),
                    buildStringSpecification(criteria.getCodigoReserva(), Reserva_.codigoReserva),
                    buildRangeSpecification(criteria.getFechaEntrada(), Reserva_.fechaEntrada),
                    buildStringSpecification(criteria.getHoraEntrada(), Reserva_.horaEntrada),
                    buildRangeSpecification(criteria.getFechaSalida(), Reserva_.fechaSalida),
                    buildStringSpecification(criteria.getHoraSalida(), Reserva_.horaSalida),
                    buildRangeSpecification(criteria.getCantidadHuespedes(), Reserva_.cantidadHuespedes),
                    buildRangeSpecification(criteria.getCantidadNoches(), Reserva_.cantidadNoches),
                    buildRangeSpecification(criteria.getDescuentoAplicado(), Reserva_.descuentoAplicado),
                    buildRangeSpecification(criteria.getImporteTotal(), Reserva_.importeTotal),
                    buildSpecification(criteria.getEstado(), Reserva_.estado),
                    buildRangeSpecification(criteria.getFechaHoraCheckIn(), Reserva_.fechaHoraCheckIn),
                    buildRangeSpecification(criteria.getFechaHoraCheckOut(), Reserva_.fechaHoraCheckOut),
                    buildSpecification(criteria.getRecordatorio2DiasEnviado(), Reserva_.recordatorio2DiasEnviado),
                    buildSpecification(criteria.getRecordatorio1DiaEnviado(), Reserva_.recordatorio1DiaEnviado),
                    buildStringSpecification(criteria.getUsuarioCreacion(), Reserva_.usuarioCreacion),
                    buildRangeSpecification(criteria.getFechaCreacion(), Reserva_.fechaCreacion),
                    buildStringSpecification(criteria.getUsuarioModificacion(), Reserva_.usuarioModificacion),
                    buildRangeSpecification(criteria.getFechaModificacion(), Reserva_.fechaModificacion),
                    buildSpecification(criteria.getPagoId(), root -> root.join(Reserva_.pagos, JoinType.LEFT).get(Pago_.id)),
                    buildSpecification(criteria.getUsuarioId(), root -> root.join(Reserva_.usuario, JoinType.LEFT).get(Usuario_.id)),
                    buildSpecification(criteria.getHabitacionId(), root ->
                        root.join(Reserva_.habitacion, JoinType.LEFT).get(Habitacion_.id)
                    ),
                    buildSpecification(criteria.getPromocionId(), root -> root.join(Reserva_.promocion, JoinType.LEFT).get(Promocion_.id)),
                    buildSpecification(criteria.getComprobanteId(), root ->
                        root.join(Reserva_.comprobante, JoinType.LEFT).get(Comprobante_.id)
                    )
                )
            );
        }
        return specification;
    }
}
