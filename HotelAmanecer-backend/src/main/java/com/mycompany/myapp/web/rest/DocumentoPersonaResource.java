package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.repository.DocumentoPersonaRepository;
import com.mycompany.myapp.service.DocumentoPersonaService;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.DocumentoPersona}.
 */
@RestController
@RequestMapping("/api/documento-personas")
public class DocumentoPersonaResource {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentoPersonaResource.class);

    private static final String ENTITY_NAME = "documentoPersona";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final DocumentoPersonaService documentoPersonaService;

    private final DocumentoPersonaRepository documentoPersonaRepository;

    public DocumentoPersonaResource(
        DocumentoPersonaService documentoPersonaService,
        DocumentoPersonaRepository documentoPersonaRepository
    ) {
        this.documentoPersonaService = documentoPersonaService;
        this.documentoPersonaRepository = documentoPersonaRepository;
    }

    /**
     * {@code POST  /documento-personas} : Create a new documentoPersona.
     *
     * @param documentoPersona the documentoPersona to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new documentoPersona, or with status {@code 400 (Bad Request)} if the documentoPersona already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DocumentoPersona> createDocumentoPersona(@Valid @RequestBody DocumentoPersona documentoPersona)
        throws URISyntaxException {
        LOG.debug("REST request to save DocumentoPersona : {}", documentoPersona);
        if (documentoPersona.getId() != null) {
            throw new BadRequestAlertException("A new documentoPersona cannot already have an ID", ENTITY_NAME, "idexists");
        }
        documentoPersona = documentoPersonaService.save(documentoPersona);
        return ResponseEntity.created(new URI("/api/documento-personas/" + documentoPersona.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentoPersona.getId().toString()))
            .body(documentoPersona);
    }

    /**
     * {@code PUT  /documento-personas/:id} : Updates an existing documentoPersona.
     *
     * @param id the id of the documentoPersona to save.
     * @param documentoPersona the documentoPersona to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentoPersona,
     * or with status {@code 400 (Bad Request)} if the documentoPersona is not valid,
     * or with status {@code 500 (Internal Server Error)} if the documentoPersona couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DocumentoPersona> updateDocumentoPersona(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DocumentoPersona documentoPersona
    ) throws URISyntaxException {
        LOG.debug("REST request to update DocumentoPersona : {}, {}", id, documentoPersona);
        if (documentoPersona.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentoPersona.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentoPersonaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        documentoPersona = documentoPersonaService.update(documentoPersona);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentoPersona.getId().toString()))
            .body(documentoPersona);
    }

    /**
     * {@code PATCH  /documento-personas/:id} : Partial updates given fields of an existing documentoPersona, field will ignore if it is null
     *
     * @param id the id of the documentoPersona to save.
     * @param documentoPersona the documentoPersona to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentoPersona,
     * or with status {@code 400 (Bad Request)} if the documentoPersona is not valid,
     * or with status {@code 404 (Not Found)} if the documentoPersona is not found,
     * or with status {@code 500 (Internal Server Error)} if the documentoPersona couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DocumentoPersona> partialUpdateDocumentoPersona(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DocumentoPersona documentoPersona
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update DocumentoPersona : {}, {}", id, documentoPersona);
        if (documentoPersona.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentoPersona.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentoPersonaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DocumentoPersona> result = documentoPersonaService.partialUpdate(documentoPersona);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentoPersona.getId().toString())
        );
    }

    /**
     * {@code GET  /documento-personas} : get all the Documento Personas.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Documento Personas in body.
     */
    @GetMapping("")
    public List<DocumentoPersona> getAllDocumentoPersonas(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all DocumentoPersonas");
        if (eagerload) {
            return documentoPersonaService.findAllWithEagerRelationships();
        } else {
            return documentoPersonaService.findAll();
        }
    }

    /**
     * {@code GET  /documento-personas/:id} : get the "id" documentoPersona.
     *
     * @param id the id of the documentoPersona to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentoPersona, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DocumentoPersona> getDocumentoPersona(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DocumentoPersona : {}", id);
        Optional<DocumentoPersona> documentoPersona = documentoPersonaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(documentoPersona);
    }

    /**
     * {@code DELETE  /documento-personas/:id} : delete the "id" documentoPersona.
     *
     * @param id the id of the documentoPersona to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocumentoPersona(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DocumentoPersona : {}", id);
        documentoPersonaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
