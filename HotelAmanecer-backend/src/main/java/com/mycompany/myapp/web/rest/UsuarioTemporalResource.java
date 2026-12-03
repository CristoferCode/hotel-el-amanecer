package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.UsuarioTemporal;
import com.mycompany.myapp.repository.UsuarioTemporalRepository;
import com.mycompany.myapp.service.UsuarioTemporalService;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.UsuarioTemporal}.
 */
@RestController
@RequestMapping("/api/usuario-temporals")
public class UsuarioTemporalResource {

    private static final Logger LOG = LoggerFactory.getLogger(UsuarioTemporalResource.class);

    private static final String ENTITY_NAME = "usuarioTemporal";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final UsuarioTemporalService usuarioTemporalService;

    private final UsuarioTemporalRepository usuarioTemporalRepository;

    public UsuarioTemporalResource(UsuarioTemporalService usuarioTemporalService, UsuarioTemporalRepository usuarioTemporalRepository) {
        this.usuarioTemporalService = usuarioTemporalService;
        this.usuarioTemporalRepository = usuarioTemporalRepository;
    }

    /**
     * {@code POST  /usuario-temporals} : Create a new usuarioTemporal.
     *
     * @param usuarioTemporal the usuarioTemporal to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new usuarioTemporal, or with status {@code 400 (Bad Request)} if the usuarioTemporal already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<UsuarioTemporal> createUsuarioTemporal(@Valid @RequestBody UsuarioTemporal usuarioTemporal)
        throws URISyntaxException {
        LOG.debug("REST request to save UsuarioTemporal : {}", usuarioTemporal);
        if (usuarioTemporal.getId() != null) {
            throw new BadRequestAlertException("A new usuarioTemporal cannot already have an ID", ENTITY_NAME, "idexists");
        }
        usuarioTemporal = usuarioTemporalService.save(usuarioTemporal);
        return ResponseEntity.created(new URI("/api/usuario-temporals/" + usuarioTemporal.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, usuarioTemporal.getId().toString()))
            .body(usuarioTemporal);
    }

    /**
     * {@code PUT  /usuario-temporals/:id} : Updates an existing usuarioTemporal.
     *
     * @param id the id of the usuarioTemporal to save.
     * @param usuarioTemporal the usuarioTemporal to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated usuarioTemporal,
     * or with status {@code 400 (Bad Request)} if the usuarioTemporal is not valid,
     * or with status {@code 500 (Internal Server Error)} if the usuarioTemporal couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioTemporal> updateUsuarioTemporal(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody UsuarioTemporal usuarioTemporal
    ) throws URISyntaxException {
        LOG.debug("REST request to update UsuarioTemporal : {}, {}", id, usuarioTemporal);
        if (usuarioTemporal.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, usuarioTemporal.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!usuarioTemporalRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        usuarioTemporal = usuarioTemporalService.update(usuarioTemporal);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, usuarioTemporal.getId().toString()))
            .body(usuarioTemporal);
    }

    /**
     * {@code PATCH  /usuario-temporals/:id} : Partial updates given fields of an existing usuarioTemporal, field will ignore if it is null
     *
     * @param id the id of the usuarioTemporal to save.
     * @param usuarioTemporal the usuarioTemporal to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated usuarioTemporal,
     * or with status {@code 400 (Bad Request)} if the usuarioTemporal is not valid,
     * or with status {@code 404 (Not Found)} if the usuarioTemporal is not found,
     * or with status {@code 500 (Internal Server Error)} if the usuarioTemporal couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<UsuarioTemporal> partialUpdateUsuarioTemporal(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody UsuarioTemporal usuarioTemporal
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update UsuarioTemporal : {}, {}", id, usuarioTemporal);
        if (usuarioTemporal.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, usuarioTemporal.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!usuarioTemporalRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UsuarioTemporal> result = usuarioTemporalService.partialUpdate(usuarioTemporal);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, usuarioTemporal.getId().toString())
        );
    }

    /**
     * {@code GET  /usuario-temporals} : get all the Usuario Temporals.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Usuario Temporals in body.
     */
    @GetMapping("")
    public List<UsuarioTemporal> getAllUsuarioTemporals(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all UsuarioTemporals");
        if (eagerload) {
            return usuarioTemporalService.findAllWithEagerRelationships();
        } else {
            return usuarioTemporalService.findAll();
        }
    }

    /**
     * {@code GET  /usuario-temporals/:id} : get the "id" usuarioTemporal.
     *
     * @param id the id of the usuarioTemporal to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the usuarioTemporal, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioTemporal> getUsuarioTemporal(@PathVariable("id") Long id) {
        LOG.debug("REST request to get UsuarioTemporal : {}", id);
        Optional<UsuarioTemporal> usuarioTemporal = usuarioTemporalService.findOne(id);
        return ResponseUtil.wrapOrNotFound(usuarioTemporal);
    }

    /**
     * {@code DELETE  /usuario-temporals/:id} : delete the "id" usuarioTemporal.
     *
     * @param id the id of the usuarioTemporal to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuarioTemporal(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete UsuarioTemporal : {}", id);
        usuarioTemporalService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
