package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.ComprobanteAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Comprobante;
import com.mycompany.myapp.repository.ComprobanteRepository;
import com.mycompany.myapp.service.ComprobanteService;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ComprobanteResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ComprobanteResourceIT {

    private static final String DEFAULT_CODIGO_COMPROBANTE = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_COMPROBANTE = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENIDO_QR = "AAAAAAAAAA";
    private static final String UPDATED_CONTENIDO_QR = "BBBBBBBBBB";

    private static final String DEFAULT_PDF_URL = "AAAAAAAAAA";
    private static final String UPDATED_PDF_URL = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_EMISION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_EMISION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/comprobantes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Mock
    private ComprobanteRepository comprobanteRepositoryMock;

    @Mock
    private ComprobanteService comprobanteServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restComprobanteMockMvc;

    private Comprobante comprobante;

    private Comprobante insertedComprobante;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Comprobante createEntity() {
        return new Comprobante()
            .codigoComprobante(DEFAULT_CODIGO_COMPROBANTE)
            .contenidoQr(DEFAULT_CONTENIDO_QR)
            .pdfUrl(DEFAULT_PDF_URL)
            .fechaEmision(DEFAULT_FECHA_EMISION)
            .usuarioCreacion(DEFAULT_USUARIO_CREACION)
            .fechaCreacion(DEFAULT_FECHA_CREACION)
            .usuarioModificacion(DEFAULT_USUARIO_MODIFICACION)
            .fechaModificacion(DEFAULT_FECHA_MODIFICACION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Comprobante createUpdatedEntity() {
        return new Comprobante()
            .codigoComprobante(UPDATED_CODIGO_COMPROBANTE)
            .contenidoQr(UPDATED_CONTENIDO_QR)
            .pdfUrl(UPDATED_PDF_URL)
            .fechaEmision(UPDATED_FECHA_EMISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        comprobante = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedComprobante != null) {
            comprobanteRepository.delete(insertedComprobante);
            insertedComprobante = null;
        }
    }

    @Test
    @Transactional
    void createComprobante() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Comprobante
        var returnedComprobante = om.readValue(
            restComprobanteMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Comprobante.class
        );

        // Validate the Comprobante in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertComprobanteUpdatableFieldsEquals(returnedComprobante, getPersistedComprobante(returnedComprobante));

        insertedComprobante = returnedComprobante;
    }

    @Test
    @Transactional
    void createComprobanteWithExistingId() throws Exception {
        // Create the Comprobante with an existing ID
        comprobante.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restComprobanteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isBadRequest());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoComprobanteIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        comprobante.setCodigoComprobante(null);

        // Create the Comprobante, which fails.

        restComprobanteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkContenidoQrIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        comprobante.setContenidoQr(null);

        // Create the Comprobante, which fails.

        restComprobanteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaEmisionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        comprobante.setFechaEmision(null);

        // Create the Comprobante, which fails.

        restComprobanteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllComprobantes() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        // Get all the comprobanteList
        restComprobanteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(comprobante.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoComprobante").value(hasItem(DEFAULT_CODIGO_COMPROBANTE)))
            .andExpect(jsonPath("$.[*].contenidoQr").value(hasItem(DEFAULT_CONTENIDO_QR)))
            .andExpect(jsonPath("$.[*].pdfUrl").value(hasItem(DEFAULT_PDF_URL)))
            .andExpect(jsonPath("$.[*].fechaEmision").value(hasItem(DEFAULT_FECHA_EMISION.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComprobantesWithEagerRelationshipsIsEnabled() throws Exception {
        when(comprobanteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restComprobanteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(comprobanteServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComprobantesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(comprobanteServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restComprobanteMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(comprobanteRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getComprobante() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        // Get the comprobante
        restComprobanteMockMvc
            .perform(get(ENTITY_API_URL_ID, comprobante.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(comprobante.getId().intValue()))
            .andExpect(jsonPath("$.codigoComprobante").value(DEFAULT_CODIGO_COMPROBANTE))
            .andExpect(jsonPath("$.contenidoQr").value(DEFAULT_CONTENIDO_QR))
            .andExpect(jsonPath("$.pdfUrl").value(DEFAULT_PDF_URL))
            .andExpect(jsonPath("$.fechaEmision").value(DEFAULT_FECHA_EMISION.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingComprobante() throws Exception {
        // Get the comprobante
        restComprobanteMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingComprobante() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comprobante
        Comprobante updatedComprobante = comprobanteRepository.findById(comprobante.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedComprobante are not directly saved in db
        em.detach(updatedComprobante);
        updatedComprobante
            .codigoComprobante(UPDATED_CODIGO_COMPROBANTE)
            .contenidoQr(UPDATED_CONTENIDO_QR)
            .pdfUrl(UPDATED_PDF_URL)
            .fechaEmision(UPDATED_FECHA_EMISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restComprobanteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedComprobante.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedComprobante))
            )
            .andExpect(status().isOk());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedComprobanteToMatchAllProperties(updatedComprobante);
    }

    @Test
    @Transactional
    void putNonExistingComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, comprobante.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(comprobante))
            )
            .andExpect(status().isBadRequest());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(comprobante))
            )
            .andExpect(status().isBadRequest());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateComprobanteWithPatch() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comprobante using partial update
        Comprobante partialUpdatedComprobante = new Comprobante();
        partialUpdatedComprobante.setId(comprobante.getId());

        partialUpdatedComprobante
            .pdfUrl(UPDATED_PDF_URL)
            .fechaEmision(UPDATED_FECHA_EMISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restComprobanteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComprobante.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComprobante))
            )
            .andExpect(status().isOk());

        // Validate the Comprobante in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComprobanteUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedComprobante, comprobante),
            getPersistedComprobante(comprobante)
        );
    }

    @Test
    @Transactional
    void fullUpdateComprobanteWithPatch() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the comprobante using partial update
        Comprobante partialUpdatedComprobante = new Comprobante();
        partialUpdatedComprobante.setId(comprobante.getId());

        partialUpdatedComprobante
            .codigoComprobante(UPDATED_CODIGO_COMPROBANTE)
            .contenidoQr(UPDATED_CONTENIDO_QR)
            .pdfUrl(UPDATED_PDF_URL)
            .fechaEmision(UPDATED_FECHA_EMISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restComprobanteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComprobante.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComprobante))
            )
            .andExpect(status().isOk());

        // Validate the Comprobante in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComprobanteUpdatableFieldsEquals(partialUpdatedComprobante, getPersistedComprobante(partialUpdatedComprobante));
    }

    @Test
    @Transactional
    void patchNonExistingComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, comprobante.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(comprobante))
            )
            .andExpect(status().isBadRequest());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(comprobante))
            )
            .andExpect(status().isBadRequest());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamComprobante() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        comprobante.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComprobanteMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(comprobante)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Comprobante in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteComprobante() throws Exception {
        // Initialize the database
        insertedComprobante = comprobanteRepository.saveAndFlush(comprobante);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the comprobante
        restComprobanteMockMvc
            .perform(delete(ENTITY_API_URL_ID, comprobante.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return comprobanteRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Comprobante getPersistedComprobante(Comprobante comprobante) {
        return comprobanteRepository.findById(comprobante.getId()).orElseThrow();
    }

    protected void assertPersistedComprobanteToMatchAllProperties(Comprobante expectedComprobante) {
        assertComprobanteAllPropertiesEquals(expectedComprobante, getPersistedComprobante(expectedComprobante));
    }

    protected void assertPersistedComprobanteToMatchUpdatableProperties(Comprobante expectedComprobante) {
        assertComprobanteAllUpdatablePropertiesEquals(expectedComprobante, getPersistedComprobante(expectedComprobante));
    }
}
