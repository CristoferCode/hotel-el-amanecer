package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.ReporteIncidenciaAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import com.mycompany.myapp.domain.enumeration.TipoIncidencia;
import com.mycompany.myapp.repository.ReporteIncidenciaRepository;
import com.mycompany.myapp.service.ReporteIncidenciaService;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ReporteIncidenciaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ReporteIncidenciaResourceIT {

    private static final TipoIncidencia DEFAULT_TIPO_INCIDENCIA = TipoIncidencia.TECNICA;
    private static final TipoIncidencia UPDATED_TIPO_INCIDENCIA = TipoIncidencia.RESERVA;

    private static final String DEFAULT_MENSAJE = "AAAAAAAAAA";
    private static final String UPDATED_MENSAJE = "BBBBBBBBBB";

    private static final EstadoRevision DEFAULT_ESTADO_REVISION = EstadoRevision.PENDIENTE;
    private static final EstadoRevision UPDATED_ESTADO_REVISION = EstadoRevision.EN_PROCESO;

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/reporte-incidencias";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReporteIncidenciaRepository reporteIncidenciaRepository;

    @Mock
    private ReporteIncidenciaRepository reporteIncidenciaRepositoryMock;

    @Mock
    private ReporteIncidenciaService reporteIncidenciaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReporteIncidenciaMockMvc;

    private ReporteIncidencia reporteIncidencia;

    private ReporteIncidencia insertedReporteIncidencia;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReporteIncidencia createEntity() {
        return new ReporteIncidencia()
            .tipoIncidencia(DEFAULT_TIPO_INCIDENCIA)
            .mensaje(DEFAULT_MENSAJE)
            .estadoRevision(DEFAULT_ESTADO_REVISION)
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
    public static ReporteIncidencia createUpdatedEntity() {
        return new ReporteIncidencia()
            .tipoIncidencia(UPDATED_TIPO_INCIDENCIA)
            .mensaje(UPDATED_MENSAJE)
            .estadoRevision(UPDATED_ESTADO_REVISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        reporteIncidencia = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedReporteIncidencia != null) {
            reporteIncidenciaRepository.delete(insertedReporteIncidencia);
            insertedReporteIncidencia = null;
        }
    }

    @Test
    @Transactional
    void createReporteIncidencia() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ReporteIncidencia
        var returnedReporteIncidencia = om.readValue(
            restReporteIncidenciaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReporteIncidencia.class
        );

        // Validate the ReporteIncidencia in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertReporteIncidenciaUpdatableFieldsEquals(returnedReporteIncidencia, getPersistedReporteIncidencia(returnedReporteIncidencia));

        insertedReporteIncidencia = returnedReporteIncidencia;
    }

    @Test
    @Transactional
    void createReporteIncidenciaWithExistingId() throws Exception {
        // Create the ReporteIncidencia with an existing ID
        reporteIncidencia.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReporteIncidenciaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isBadRequest());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTipoIncidenciaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reporteIncidencia.setTipoIncidencia(null);

        // Create the ReporteIncidencia, which fails.

        restReporteIncidenciaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMensajeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reporteIncidencia.setMensaje(null);

        // Create the ReporteIncidencia, which fails.

        restReporteIncidenciaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoRevisionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reporteIncidencia.setEstadoRevision(null);

        // Create the ReporteIncidencia, which fails.

        restReporteIncidenciaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllReporteIncidencias() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        // Get all the reporteIncidenciaList
        restReporteIncidenciaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reporteIncidencia.getId().intValue())))
            .andExpect(jsonPath("$.[*].tipoIncidencia").value(hasItem(DEFAULT_TIPO_INCIDENCIA.toString())))
            .andExpect(jsonPath("$.[*].mensaje").value(hasItem(DEFAULT_MENSAJE)))
            .andExpect(jsonPath("$.[*].estadoRevision").value(hasItem(DEFAULT_ESTADO_REVISION.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReporteIncidenciasWithEagerRelationshipsIsEnabled() throws Exception {
        when(reporteIncidenciaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReporteIncidenciaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(reporteIncidenciaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReporteIncidenciasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(reporteIncidenciaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReporteIncidenciaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(reporteIncidenciaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getReporteIncidencia() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        // Get the reporteIncidencia
        restReporteIncidenciaMockMvc
            .perform(get(ENTITY_API_URL_ID, reporteIncidencia.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(reporteIncidencia.getId().intValue()))
            .andExpect(jsonPath("$.tipoIncidencia").value(DEFAULT_TIPO_INCIDENCIA.toString()))
            .andExpect(jsonPath("$.mensaje").value(DEFAULT_MENSAJE))
            .andExpect(jsonPath("$.estadoRevision").value(DEFAULT_ESTADO_REVISION.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingReporteIncidencia() throws Exception {
        // Get the reporteIncidencia
        restReporteIncidenciaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReporteIncidencia() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reporteIncidencia
        ReporteIncidencia updatedReporteIncidencia = reporteIncidenciaRepository.findById(reporteIncidencia.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReporteIncidencia are not directly saved in db
        em.detach(updatedReporteIncidencia);
        updatedReporteIncidencia
            .tipoIncidencia(UPDATED_TIPO_INCIDENCIA)
            .mensaje(UPDATED_MENSAJE)
            .estadoRevision(UPDATED_ESTADO_REVISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReporteIncidenciaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedReporteIncidencia.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedReporteIncidencia))
            )
            .andExpect(status().isOk());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReporteIncidenciaToMatchAllProperties(updatedReporteIncidencia);
    }

    @Test
    @Transactional
    void putNonExistingReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reporteIncidencia.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reporteIncidencia))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reporteIncidencia))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReporteIncidenciaWithPatch() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reporteIncidencia using partial update
        ReporteIncidencia partialUpdatedReporteIncidencia = new ReporteIncidencia();
        partialUpdatedReporteIncidencia.setId(reporteIncidencia.getId());

        partialUpdatedReporteIncidencia
            .tipoIncidencia(UPDATED_TIPO_INCIDENCIA)
            .mensaje(UPDATED_MENSAJE)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReporteIncidenciaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReporteIncidencia.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReporteIncidencia))
            )
            .andExpect(status().isOk());

        // Validate the ReporteIncidencia in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReporteIncidenciaUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedReporteIncidencia, reporteIncidencia),
            getPersistedReporteIncidencia(reporteIncidencia)
        );
    }

    @Test
    @Transactional
    void fullUpdateReporteIncidenciaWithPatch() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reporteIncidencia using partial update
        ReporteIncidencia partialUpdatedReporteIncidencia = new ReporteIncidencia();
        partialUpdatedReporteIncidencia.setId(reporteIncidencia.getId());

        partialUpdatedReporteIncidencia
            .tipoIncidencia(UPDATED_TIPO_INCIDENCIA)
            .mensaje(UPDATED_MENSAJE)
            .estadoRevision(UPDATED_ESTADO_REVISION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReporteIncidenciaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReporteIncidencia.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReporteIncidencia))
            )
            .andExpect(status().isOk());

        // Validate the ReporteIncidencia in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReporteIncidenciaUpdatableFieldsEquals(
            partialUpdatedReporteIncidencia,
            getPersistedReporteIncidencia(partialUpdatedReporteIncidencia)
        );
    }

    @Test
    @Transactional
    void patchNonExistingReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reporteIncidencia.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reporteIncidencia))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reporteIncidencia))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReporteIncidencia() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reporteIncidencia.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReporteIncidenciaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reporteIncidencia)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReporteIncidencia in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReporteIncidencia() throws Exception {
        // Initialize the database
        insertedReporteIncidencia = reporteIncidenciaRepository.saveAndFlush(reporteIncidencia);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the reporteIncidencia
        restReporteIncidenciaMockMvc
            .perform(delete(ENTITY_API_URL_ID, reporteIncidencia.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return reporteIncidenciaRepository.count();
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

    protected ReporteIncidencia getPersistedReporteIncidencia(ReporteIncidencia reporteIncidencia) {
        return reporteIncidenciaRepository.findById(reporteIncidencia.getId()).orElseThrow();
    }

    protected void assertPersistedReporteIncidenciaToMatchAllProperties(ReporteIncidencia expectedReporteIncidencia) {
        assertReporteIncidenciaAllPropertiesEquals(expectedReporteIncidencia, getPersistedReporteIncidencia(expectedReporteIncidencia));
    }

    protected void assertPersistedReporteIncidenciaToMatchUpdatableProperties(ReporteIncidencia expectedReporteIncidencia) {
        assertReporteIncidenciaAllUpdatablePropertiesEquals(
            expectedReporteIncidencia,
            getPersistedReporteIncidencia(expectedReporteIncidencia)
        );
    }
}
