package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.repository.TelefonoPersonaRepository;
import com.mycompany.myapp.service.TelefonoPersonaService;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.TelefonoPersona}.
 */
@RestController
@RequestMapping("/api/telefono-personas")
public class TelefonoPersonaResource {

    private static final Logger LOG = LoggerFactory.getLogger(TelefonoPersonaResource.class);

    private static final String ENTITY_NAME = "telefonoPersona";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final TelefonoPersonaService telefonoPersonaService;

    private final TelefonoPersonaRepository telefonoPersonaRepository;

    public TelefonoPersonaResource(TelefonoPersonaService telefonoPersonaService, TelefonoPersonaRepository telefonoPersonaRepository) {
        this.telefonoPersonaService = telefonoPersonaService;
        this.telefonoPersonaRepository = telefonoPersonaRepository;
    }

    /**
     * {@code POST  /telefono-personas} : Create a new telefonoPersona.
     *
     * @param telefonoPersona the telefonoPersona to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new telefonoPersona, or with status {@code 400 (Bad Request)} if the telefonoPersona already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TelefonoPersona> createTelefonoPersona(@Valid @RequestBody TelefonoPersona telefonoPersona)
        throws URISyntaxException {
        LOG.debug("REST request to save TelefonoPersona : {}", telefonoPersona);
        if (telefonoPersona.getId() != null) {
            throw new BadRequestAlertException("A new telefonoPersona cannot already have an ID", ENTITY_NAME, "idexists");
        }
        telefonoPersona = telefonoPersonaService.save(telefonoPersona);
        return ResponseEntity.created(new URI("/api/telefono-personas/" + telefonoPersona.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, telefonoPersona.getId().toString()))
            .body(telefonoPersona);
    }

    /**
     * {@code PUT  /telefono-personas/:id} : Updates an existing telefonoPersona.
     *
     * @param id the id of the telefonoPersona to save.
     * @param telefonoPersona the telefonoPersona to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated telefonoPersona,
     * or with status {@code 400 (Bad Request)} if the telefonoPersona is not valid,
     * or with status {@code 500 (Internal Server Error)} if the telefonoPersona couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TelefonoPersona> updateTelefonoPersona(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TelefonoPersona telefonoPersona
    ) throws URISyntaxException {
        LOG.debug("REST request to update TelefonoPersona : {}, {}", id, telefonoPersona);
        if (telefonoPersona.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, telefonoPersona.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!telefonoPersonaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        telefonoPersona = telefonoPersonaService.update(telefonoPersona);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, telefonoPersona.getId().toString()))
            .body(telefonoPersona);
    }

    /**
     * {@code PATCH  /telefono-personas/:id} : Partial updates given fields of an existing telefonoPersona, field will ignore if it is null
     *
     * @param id the id of the telefonoPersona to save.
     * @param telefonoPersona the telefonoPersona to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated telefonoPersona,
     * or with status {@code 400 (Bad Request)} if the telefonoPersona is not valid,
     * or with status {@code 404 (Not Found)} if the telefonoPersona is not found,
     * or with status {@code 500 (Internal Server Error)} if the telefonoPersona couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TelefonoPersona> partialUpdateTelefonoPersona(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TelefonoPersona telefonoPersona
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update TelefonoPersona : {}, {}", id, telefonoPersona);
        if (telefonoPersona.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, telefonoPersona.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!telefonoPersonaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TelefonoPersona> result = telefonoPersonaService.partialUpdate(telefonoPersona);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, telefonoPersona.getId().toString())
        );
    }

    /**
     * {@code GET  /telefono-personas} : get all the Telefono Personas.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Telefono Personas in body.
     */
    @GetMapping("")
    public List<TelefonoPersona> getAllTelefonoPersonas(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all TelefonoPersonas");
        if (eagerload) {
            return telefonoPersonaService.findAllWithEagerRelationships();
        } else {
            return telefonoPersonaService.findAll();
        }
    }

    /**
     * {@code GET  /telefono-personas/:id} : get the "id" telefonoPersona.
     *
     * @param id the id of the telefonoPersona to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the telefonoPersona, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TelefonoPersona> getTelefonoPersona(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TelefonoPersona : {}", id);
        Optional<TelefonoPersona> telefonoPersona = telefonoPersonaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(telefonoPersona);
    }

    /**
     * {@code DELETE  /telefono-personas/:id} : delete the "id" telefonoPersona.
     *
     * @param id the id of the telefonoPersona to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTelefonoPersona(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TelefonoPersona : {}", id);
        telefonoPersonaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
