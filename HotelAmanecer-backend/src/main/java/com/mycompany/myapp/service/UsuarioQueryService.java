package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.repository.UsuarioRepository;
import com.mycompany.myapp.service.criteria.UsuarioCriteria;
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
 * Service for executing complex queries for {@link Usuario} entities in the database.
 * The main input is a {@link UsuarioCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Usuario} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class UsuarioQueryService extends QueryService<Usuario> {

    private static final Logger LOG = LoggerFactory.getLogger(UsuarioQueryService.class);

    private final UsuarioRepository usuarioRepository;

    public UsuarioQueryService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Return a {@link Page} of {@link Usuario} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Usuario> findByCriteria(UsuarioCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Usuario> specification = createSpecification(criteria);
        return usuarioRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(UsuarioCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Usuario> specification = createSpecification(criteria);
        return usuarioRepository.count(specification);
    }

    /**
     * Function to convert {@link UsuarioCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Usuario> createSpecification(UsuarioCriteria criteria) {
        Specification<Usuario> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Usuario_.user, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Usuario_.id),
                    buildStringSpecification(criteria.getNombres(), Usuario_.nombres),
                    buildStringSpecification(criteria.getApellidos(), Usuario_.apellidos),
                    buildStringSpecification(criteria.getCorreo(), Usuario_.correo),
                    buildSpecification(criteria.getEstado(), Usuario_.estado),
                    buildRangeSpecification(criteria.getIntentosFallidos(), Usuario_.intentosFallidos),
                    buildStringSpecification(criteria.getUsuarioCreacion(), Usuario_.usuarioCreacion),
                    buildRangeSpecification(criteria.getFechaCreacion(), Usuario_.fechaCreacion),
                    buildStringSpecification(criteria.getUsuarioModificacion(), Usuario_.usuarioModificacion),
                    buildRangeSpecification(criteria.getFechaModificacion(), Usuario_.fechaModificacion),
                    buildSpecification(criteria.getUserId(), root -> root.join(Usuario_.user, JoinType.LEFT).get(User_.id)),
                    buildSpecification(criteria.getDocumentoPersonaId(), root ->
                        root.join(Usuario_.documentoPersonas, JoinType.LEFT).get(DocumentoPersona_.id)
                    ),
                    buildSpecification(criteria.getTelefonoPersonaId(), root ->
                        root.join(Usuario_.telefonoPersonas, JoinType.LEFT).get(TelefonoPersona_.id)
                    ),
                    buildSpecification(criteria.getReporteIncidenciaId(), root ->
                        root.join(Usuario_.reporteIncidencias, JoinType.LEFT).get(ReporteIncidencia_.id)
                    ),
                    buildSpecification(criteria.getUsuarioTemporalId(), root ->
                        root.join(Usuario_.usuarioTemporal, JoinType.LEFT).get(UsuarioTemporal_.id)
                    )
                )
            );
        }
        return specification;
    }
}
