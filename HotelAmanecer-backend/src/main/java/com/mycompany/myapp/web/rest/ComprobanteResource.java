package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Comprobante;
import com.mycompany.myapp.repository.ComprobanteRepository;
import com.mycompany.myapp.service.ComprobanteService;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.Comprobante}.
 */
@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteResource {

    private static final Logger LOG = LoggerFactory.getLogger(ComprobanteResource.class);

    private static final String ENTITY_NAME = "comprobante";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final ComprobanteService comprobanteService;

    private final ComprobanteRepository comprobanteRepository;

    public ComprobanteResource(ComprobanteService comprobanteService, ComprobanteRepository comprobanteRepository) {
        this.comprobanteService = comprobanteService;
        this.comprobanteRepository = comprobanteRepository;
    }

    /**
     * {@code POST  /comprobantes} : Create a new comprobante.
     *
     * @param comprobante the comprobante to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new comprobante, or with status {@code 400 (Bad Request)} if the comprobante already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Comprobante> createComprobante(@Valid @RequestBody Comprobante comprobante) throws URISyntaxException {
        LOG.debug("REST request to save Comprobante : {}", comprobante);
        if (comprobante.getId() != null) {
            throw new BadRequestAlertException("A new comprobante cannot already have an ID", ENTITY_NAME, "idexists");
        }
        comprobante = comprobanteService.save(comprobante);
        return ResponseEntity.created(new URI("/api/comprobantes/" + comprobante.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, comprobante.getId().toString()))
            .body(comprobante);
    }

    /**
     * {@code PUT  /comprobantes/:id} : Updates an existing comprobante.
     *
     * @param id the id of the comprobante to save.
     * @param comprobante the comprobante to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated comprobante,
     * or with status {@code 400 (Bad Request)} if the comprobante is not valid,
     * or with status {@code 500 (Internal Server Error)} if the comprobante couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Comprobante> updateComprobante(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Comprobante comprobante
    ) throws URISyntaxException {
        LOG.debug("REST request to update Comprobante : {}, {}", id, comprobante);
        if (comprobante.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, comprobante.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!comprobanteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        comprobante = comprobanteService.update(comprobante);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, comprobante.getId().toString()))
            .body(comprobante);
    }

    /**
     * {@code PATCH  /comprobantes/:id} : Partial updates given fields of an existing comprobante, field will ignore if it is null
     *
     * @param id the id of the comprobante to save.
     * @param comprobante the comprobante to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated comprobante,
     * or with status {@code 400 (Bad Request)} if the comprobante is not valid,
     * or with status {@code 404 (Not Found)} if the comprobante is not found,
     * or with status {@code 500 (Internal Server Error)} if the comprobante couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Comprobante> partialUpdateComprobante(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Comprobante comprobante
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Comprobante : {}, {}", id, comprobante);
        if (comprobante.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, comprobante.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!comprobanteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Comprobante> result = comprobanteService.partialUpdate(comprobante);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, comprobante.getId().toString())
        );
    }

    /**
     * {@code GET  /comprobantes} : get all the Comprobantes.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Comprobantes in body.
     */
    @GetMapping("")
    public List<Comprobante> getAllComprobantes(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all Comprobantes");
        if (eagerload) {
            return comprobanteService.findAllWithEagerRelationships();
        } else {
            return comprobanteService.findAll();
        }
    }

    /**
     * {@code GET  /comprobantes/:id} : get the "id" comprobante.
     *
     * @param id the id of the comprobante to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the comprobante, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Comprobante> getComprobante(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Comprobante : {}", id);
        Optional<Comprobante> comprobante = comprobanteService.findOne(id);
        return ResponseUtil.wrapOrNotFound(comprobante);
    }

    /**
     * {@code DELETE  /comprobantes/:id} : delete the "id" comprobante.
     *
     * @param id the id of the comprobante to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComprobante(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Comprobante : {}", id);
        comprobanteService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
