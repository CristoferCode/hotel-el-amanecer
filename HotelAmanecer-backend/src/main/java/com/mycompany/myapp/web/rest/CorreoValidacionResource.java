package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.CorreoValidacion;
import com.mycompany.myapp.repository.CorreoValidacionRepository;
import com.mycompany.myapp.service.CorreoValidacionService;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.CorreoValidacion}.
 */
@RestController
@RequestMapping("/api/correo-validacions")
public class CorreoValidacionResource {

    private static final Logger LOG = LoggerFactory.getLogger(CorreoValidacionResource.class);

    private static final String ENTITY_NAME = "correoValidacion";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final CorreoValidacionService correoValidacionService;

    private final CorreoValidacionRepository correoValidacionRepository;

    public CorreoValidacionResource(
        CorreoValidacionService correoValidacionService,
        CorreoValidacionRepository correoValidacionRepository
    ) {
        this.correoValidacionService = correoValidacionService;
        this.correoValidacionRepository = correoValidacionRepository;
    }

    /**
     * {@code POST  /correo-validacions} : Create a new correoValidacion.
     *
     * @param correoValidacion the correoValidacion to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new correoValidacion, or with status {@code 400 (Bad Request)} if the correoValidacion already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CorreoValidacion> createCorreoValidacion(@Valid @RequestBody CorreoValidacion correoValidacion)
        throws URISyntaxException {
        LOG.debug("REST request to save CorreoValidacion : {}", correoValidacion);
        if (correoValidacion.getId() != null) {
            throw new BadRequestAlertException("A new correoValidacion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        correoValidacion = correoValidacionService.save(correoValidacion);
        return ResponseEntity.created(new URI("/api/correo-validacions/" + correoValidacion.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, correoValidacion.getId().toString()))
            .body(correoValidacion);
    }

    /**
     * {@code PUT  /correo-validacions/:id} : Updates an existing correoValidacion.
     *
     * @param id the id of the correoValidacion to save.
     * @param correoValidacion the correoValidacion to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated correoValidacion,
     * or with status {@code 400 (Bad Request)} if the correoValidacion is not valid,
     * or with status {@code 500 (Internal Server Error)} if the correoValidacion couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CorreoValidacion> updateCorreoValidacion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CorreoValidacion correoValidacion
    ) throws URISyntaxException {
        LOG.debug("REST request to update CorreoValidacion : {}, {}", id, correoValidacion);
        if (correoValidacion.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, correoValidacion.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!correoValidacionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        correoValidacion = correoValidacionService.update(correoValidacion);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, correoValidacion.getId().toString()))
            .body(correoValidacion);
    }

    /**
     * {@code PATCH  /correo-validacions/:id} : Partial updates given fields of an existing correoValidacion, field will ignore if it is null
     *
     * @param id the id of the correoValidacion to save.
     * @param correoValidacion the correoValidacion to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated correoValidacion,
     * or with status {@code 400 (Bad Request)} if the correoValidacion is not valid,
     * or with status {@code 404 (Not Found)} if the correoValidacion is not found,
     * or with status {@code 500 (Internal Server Error)} if the correoValidacion couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CorreoValidacion> partialUpdateCorreoValidacion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CorreoValidacion correoValidacion
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update CorreoValidacion : {}, {}", id, correoValidacion);
        if (correoValidacion.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, correoValidacion.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!correoValidacionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CorreoValidacion> result = correoValidacionService.partialUpdate(correoValidacion);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, correoValidacion.getId().toString())
        );
    }

    /**
     * {@code GET  /correo-validacions} : get all the Correo Validacions.
     *
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Correo Validacions in body.
     */
    @GetMapping("")
    public List<CorreoValidacion> getAllCorreoValidacions(@RequestParam(name = "filter", required = false) String filter) {
        if ("usuariotemporal-is-null".equals(filter)) {
            LOG.debug("REST request to get all CorreoValidacions where usuarioTemporal is null");
            return correoValidacionService.findAllWhereUsuarioTemporalIsNull();
        }
        LOG.debug("REST request to get all CorreoValidacions");
        return correoValidacionService.findAll();
    }

    /**
     * {@code GET  /correo-validacions/:id} : get the "id" correoValidacion.
     *
     * @param id the id of the correoValidacion to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the correoValidacion, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CorreoValidacion> getCorreoValidacion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CorreoValidacion : {}", id);
        Optional<CorreoValidacion> correoValidacion = correoValidacionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(correoValidacion);
    }

    /**
     * {@code DELETE  /correo-validacions/:id} : delete the "id" correoValidacion.
     *
     * @param id the id of the correoValidacion to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCorreoValidacion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CorreoValidacion : {}", id);
        correoValidacionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
