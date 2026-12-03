package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.repository.ReporteIncidenciaRepository;
import com.mycompany.myapp.service.ReporteIncidenciaService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.ReporteIncidencia}.
 */
@RestController
@RequestMapping("/api/reporte-incidencias")
public class ReporteIncidenciaResource {

    private static final Logger LOG = LoggerFactory.getLogger(ReporteIncidenciaResource.class);

    private static final String ENTITY_NAME = "reporteIncidencia";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final ReporteIncidenciaService reporteIncidenciaService;

    private final ReporteIncidenciaRepository reporteIncidenciaRepository;

    public ReporteIncidenciaResource(
        ReporteIncidenciaService reporteIncidenciaService,
        ReporteIncidenciaRepository reporteIncidenciaRepository
    ) {
        this.reporteIncidenciaService = reporteIncidenciaService;
        this.reporteIncidenciaRepository = reporteIncidenciaRepository;
    }

    /**
     * {@code POST  /reporte-incidencias} : Create a new reporteIncidencia.
     *
     * @param reporteIncidencia the reporteIncidencia to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new reporteIncidencia, or with status {@code 400 (Bad Request)} if the reporteIncidencia already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ReporteIncidencia> createReporteIncidencia(@Valid @RequestBody ReporteIncidencia reporteIncidencia)
        throws URISyntaxException {
        LOG.debug("REST request to save ReporteIncidencia : {}", reporteIncidencia);
        if (reporteIncidencia.getId() != null) {
            throw new BadRequestAlertException("A new reporteIncidencia cannot already have an ID", ENTITY_NAME, "idexists");
        }
        reporteIncidencia = reporteIncidenciaService.save(reporteIncidencia);
        return ResponseEntity.created(new URI("/api/reporte-incidencias/" + reporteIncidencia.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, reporteIncidencia.getId().toString()))
            .body(reporteIncidencia);
    }

    /**
     * {@code PUT  /reporte-incidencias/:id} : Updates an existing reporteIncidencia.
     *
     * @param id the id of the reporteIncidencia to save.
     * @param reporteIncidencia the reporteIncidencia to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reporteIncidencia,
     * or with status {@code 400 (Bad Request)} if the reporteIncidencia is not valid,
     * or with status {@code 500 (Internal Server Error)} if the reporteIncidencia couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReporteIncidencia> updateReporteIncidencia(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ReporteIncidencia reporteIncidencia
    ) throws URISyntaxException {
        LOG.debug("REST request to update ReporteIncidencia : {}, {}", id, reporteIncidencia);
        if (reporteIncidencia.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reporteIncidencia.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reporteIncidenciaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        reporteIncidencia = reporteIncidenciaService.update(reporteIncidencia);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reporteIncidencia.getId().toString()))
            .body(reporteIncidencia);
    }

    /**
     * {@code PATCH  /reporte-incidencias/:id} : Partial updates given fields of an existing reporteIncidencia, field will ignore if it is null
     *
     * @param id the id of the reporteIncidencia to save.
     * @param reporteIncidencia the reporteIncidencia to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reporteIncidencia,
     * or with status {@code 400 (Bad Request)} if the reporteIncidencia is not valid,
     * or with status {@code 404 (Not Found)} if the reporteIncidencia is not found,
     * or with status {@code 500 (Internal Server Error)} if the reporteIncidencia couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ReporteIncidencia> partialUpdateReporteIncidencia(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ReporteIncidencia reporteIncidencia
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update ReporteIncidencia : {}, {}", id, reporteIncidencia);
        if (reporteIncidencia.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reporteIncidencia.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reporteIncidenciaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ReporteIncidencia> result = reporteIncidenciaService.partialUpdate(reporteIncidencia);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reporteIncidencia.getId().toString())
        );
    }

    /**
     * {@code GET  /reporte-incidencias} : get all the Reporte Incidencias.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Reporte Incidencias in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ReporteIncidencia>> getAllReporteIncidencias(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of ReporteIncidencias");
        Page<ReporteIncidencia> page;
        if (eagerload) {
            page = reporteIncidenciaService.findAllWithEagerRelationships(pageable);
        } else {
            page = reporteIncidenciaService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /reporte-incidencias/:id} : get the "id" reporteIncidencia.
     *
     * @param id the id of the reporteIncidencia to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the reporteIncidencia, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReporteIncidencia> getReporteIncidencia(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ReporteIncidencia : {}", id);
        Optional<ReporteIncidencia> reporteIncidencia = reporteIncidenciaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(reporteIncidencia);
    }

    /**
     * {@code DELETE  /reporte-incidencias/:id} : delete the "id" reporteIncidencia.
     *
     * @param id the id of the reporteIncidencia to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReporteIncidencia(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ReporteIncidencia : {}", id);
        reporteIncidenciaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
