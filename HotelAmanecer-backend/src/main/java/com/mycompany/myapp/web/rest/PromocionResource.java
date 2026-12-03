package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.repository.PromocionRepository;
import com.mycompany.myapp.service.PromocionQueryService;
import com.mycompany.myapp.service.PromocionService;
import com.mycompany.myapp.service.criteria.PromocionCriteria;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.Promocion}.
 */
@RestController
@RequestMapping("/api/promocions")
public class PromocionResource {

    private static final Logger LOG = LoggerFactory.getLogger(PromocionResource.class);

    private static final String ENTITY_NAME = "promocion";

    @Value("${jhipster.clientApp.name:elHotelAmanecer}")
    private String applicationName;

    private final PromocionService promocionService;

    private final PromocionRepository promocionRepository;

    private final PromocionQueryService promocionQueryService;

    public PromocionResource(
        PromocionService promocionService,
        PromocionRepository promocionRepository,
        PromocionQueryService promocionQueryService
    ) {
        this.promocionService = promocionService;
        this.promocionRepository = promocionRepository;
        this.promocionQueryService = promocionQueryService;
    }

    /**
     * {@code POST  /promocions} : Create a new promocion.
     *
     * @param promocion the promocion to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new promocion, or with status {@code 400 (Bad Request)} if the promocion already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Promocion> createPromocion(@Valid @RequestBody Promocion promocion) throws URISyntaxException {
        LOG.debug("REST request to save Promocion : {}", promocion);
        if (promocion.getId() != null) {
            throw new BadRequestAlertException("A new promocion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        promocion = promocionService.save(promocion);
        return ResponseEntity.created(new URI("/api/promocions/" + promocion.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, promocion.getId().toString()))
            .body(promocion);
    }

    /**
     * {@code PUT  /promocions/:id} : Updates an existing promocion.
     *
     * @param id the id of the promocion to save.
     * @param promocion the promocion to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated promocion,
     * or with status {@code 400 (Bad Request)} if the promocion is not valid,
     * or with status {@code 500 (Internal Server Error)} if the promocion couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Promocion> updatePromocion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Promocion promocion
    ) throws URISyntaxException {
        LOG.debug("REST request to update Promocion : {}, {}", id, promocion);
        if (promocion.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, promocion.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!promocionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        promocion = promocionService.update(promocion);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, promocion.getId().toString()))
            .body(promocion);
    }

    /**
     * {@code PATCH  /promocions/:id} : Partial updates given fields of an existing promocion, field will ignore if it is null
     *
     * @param id the id of the promocion to save.
     * @param promocion the promocion to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated promocion,
     * or with status {@code 400 (Bad Request)} if the promocion is not valid,
     * or with status {@code 404 (Not Found)} if the promocion is not found,
     * or with status {@code 500 (Internal Server Error)} if the promocion couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Promocion> partialUpdatePromocion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Promocion promocion
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Promocion : {}, {}", id, promocion);
        if (promocion.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, promocion.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!promocionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Promocion> result = promocionService.partialUpdate(promocion);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, promocion.getId().toString())
        );
    }

    /**
     * {@code GET  /promocions} : get all the Promocions.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Promocions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Promocion>> getAllPromocions(
        PromocionCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Promocions by criteria: {}", criteria);

        Page<Promocion> page = promocionQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /promocions/count} : count all the promocions.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countPromocions(PromocionCriteria criteria) {
        LOG.debug("REST request to count Promocions by criteria: {}", criteria);
        return ResponseEntity.ok().body(promocionQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /promocions/:id} : get the "id" promocion.
     *
     * @param id the id of the promocion to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the promocion, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Promocion> getPromocion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Promocion : {}", id);
        Optional<Promocion> promocion = promocionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(promocion);
    }

    /**
     * {@code DELETE  /promocions/:id} : delete the "id" promocion.
     *
     * @param id the id of the promocion to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePromocion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Promocion : {}", id);
        promocionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
