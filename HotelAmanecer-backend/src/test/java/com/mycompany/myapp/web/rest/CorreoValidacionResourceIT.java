package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.CorreoValidacionAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.CorreoValidacion;
import com.mycompany.myapp.repository.CorreoValidacionRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link CorreoValidacionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CorreoValidacionResourceIT {

    private static final String DEFAULT_CORREO = "AAAAAAAAAA";
    private static final String UPDATED_CORREO = "BBBBBBBBBB";

    private static final String DEFAULT_CODIGO_VERIFICACION = "AAAAAA";
    private static final String UPDATED_CODIGO_VERIFICACION = "BBBBBB";

    private static final Instant DEFAULT_FECHA_EXPIRACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_EXPIRACION = Instant.ofEpochMilli(1795496909331L);

    private static final Integer DEFAULT_INTENTOS = 0;
    private static final Integer UPDATED_INTENTOS = 1;

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/correo-validacions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CorreoValidacionRepository correoValidacionRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCorreoValidacionMockMvc;

    private CorreoValidacion correoValidacion;

    private CorreoValidacion insertedCorreoValidacion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CorreoValidacion createEntity() {
        return new CorreoValidacion()
            .correo(DEFAULT_CORREO)
            .codigoVerificacion(DEFAULT_CODIGO_VERIFICACION)
            .fechaExpiracion(DEFAULT_FECHA_EXPIRACION)
            .intentos(DEFAULT_INTENTOS)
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
    public static CorreoValidacion createUpdatedEntity() {
        return new CorreoValidacion()
            .correo(UPDATED_CORREO)
            .codigoVerificacion(UPDATED_CODIGO_VERIFICACION)
            .fechaExpiracion(UPDATED_FECHA_EXPIRACION)
            .intentos(UPDATED_INTENTOS)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        correoValidacion = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCorreoValidacion != null) {
            correoValidacionRepository.delete(insertedCorreoValidacion);
            insertedCorreoValidacion = null;
        }
    }

    @Test
    @Transactional
    void createCorreoValidacion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CorreoValidacion
        var returnedCorreoValidacion = om.readValue(
            restCorreoValidacionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CorreoValidacion.class
        );

        // Validate the CorreoValidacion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertCorreoValidacionUpdatableFieldsEquals(returnedCorreoValidacion, getPersistedCorreoValidacion(returnedCorreoValidacion));

        insertedCorreoValidacion = returnedCorreoValidacion;
    }

    @Test
    @Transactional
    void createCorreoValidacionWithExistingId() throws Exception {
        // Create the CorreoValidacion with an existing ID
        correoValidacion.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCorreoValidacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isBadRequest());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCorreoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        correoValidacion.setCorreo(null);

        // Create the CorreoValidacion, which fails.

        restCorreoValidacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCodigoVerificacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        correoValidacion.setCodigoVerificacion(null);

        // Create the CorreoValidacion, which fails.

        restCorreoValidacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaExpiracionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        correoValidacion.setFechaExpiracion(null);

        // Create the CorreoValidacion, which fails.

        restCorreoValidacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCorreoValidacions() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        // Get all the correoValidacionList
        restCorreoValidacionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(correoValidacion.getId().intValue())))
            .andExpect(jsonPath("$.[*].correo").value(hasItem(DEFAULT_CORREO)))
            .andExpect(jsonPath("$.[*].codigoVerificacion").value(hasItem(DEFAULT_CODIGO_VERIFICACION)))
            .andExpect(jsonPath("$.[*].fechaExpiracion").value(hasItem(DEFAULT_FECHA_EXPIRACION.toString())))
            .andExpect(jsonPath("$.[*].intentos").value(hasItem(DEFAULT_INTENTOS)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @Test
    @Transactional
    void getCorreoValidacion() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        // Get the correoValidacion
        restCorreoValidacionMockMvc
            .perform(get(ENTITY_API_URL_ID, correoValidacion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(correoValidacion.getId().intValue()))
            .andExpect(jsonPath("$.correo").value(DEFAULT_CORREO))
            .andExpect(jsonPath("$.codigoVerificacion").value(DEFAULT_CODIGO_VERIFICACION))
            .andExpect(jsonPath("$.fechaExpiracion").value(DEFAULT_FECHA_EXPIRACION.toString()))
            .andExpect(jsonPath("$.intentos").value(DEFAULT_INTENTOS))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCorreoValidacion() throws Exception {
        // Get the correoValidacion
        restCorreoValidacionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCorreoValidacion() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the correoValidacion
        CorreoValidacion updatedCorreoValidacion = correoValidacionRepository.findById(correoValidacion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCorreoValidacion are not directly saved in db
        em.detach(updatedCorreoValidacion);
        updatedCorreoValidacion
            .correo(UPDATED_CORREO)
            .codigoVerificacion(UPDATED_CODIGO_VERIFICACION)
            .fechaExpiracion(UPDATED_FECHA_EXPIRACION)
            .intentos(UPDATED_INTENTOS)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restCorreoValidacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedCorreoValidacion.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedCorreoValidacion))
            )
            .andExpect(status().isOk());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCorreoValidacionToMatchAllProperties(updatedCorreoValidacion);
    }

    @Test
    @Transactional
    void putNonExistingCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, correoValidacion.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(correoValidacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(correoValidacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCorreoValidacionWithPatch() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the correoValidacion using partial update
        CorreoValidacion partialUpdatedCorreoValidacion = new CorreoValidacion();
        partialUpdatedCorreoValidacion.setId(correoValidacion.getId());

        partialUpdatedCorreoValidacion
            .codigoVerificacion(UPDATED_CODIGO_VERIFICACION)
            .intentos(UPDATED_INTENTOS)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restCorreoValidacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCorreoValidacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCorreoValidacion))
            )
            .andExpect(status().isOk());

        // Validate the CorreoValidacion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCorreoValidacionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCorreoValidacion, correoValidacion),
            getPersistedCorreoValidacion(correoValidacion)
        );
    }

    @Test
    @Transactional
    void fullUpdateCorreoValidacionWithPatch() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the correoValidacion using partial update
        CorreoValidacion partialUpdatedCorreoValidacion = new CorreoValidacion();
        partialUpdatedCorreoValidacion.setId(correoValidacion.getId());

        partialUpdatedCorreoValidacion
            .correo(UPDATED_CORREO)
            .codigoVerificacion(UPDATED_CODIGO_VERIFICACION)
            .fechaExpiracion(UPDATED_FECHA_EXPIRACION)
            .intentos(UPDATED_INTENTOS)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restCorreoValidacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCorreoValidacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCorreoValidacion))
            )
            .andExpect(status().isOk());

        // Validate the CorreoValidacion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCorreoValidacionUpdatableFieldsEquals(
            partialUpdatedCorreoValidacion,
            getPersistedCorreoValidacion(partialUpdatedCorreoValidacion)
        );
    }

    @Test
    @Transactional
    void patchNonExistingCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, correoValidacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(correoValidacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(correoValidacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCorreoValidacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        correoValidacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCorreoValidacionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(correoValidacion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CorreoValidacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCorreoValidacion() throws Exception {
        // Initialize the database
        insertedCorreoValidacion = correoValidacionRepository.saveAndFlush(correoValidacion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the correoValidacion
        restCorreoValidacionMockMvc
            .perform(delete(ENTITY_API_URL_ID, correoValidacion.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return correoValidacionRepository.count();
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

    protected CorreoValidacion getPersistedCorreoValidacion(CorreoValidacion correoValidacion) {
        return correoValidacionRepository.findById(correoValidacion.getId()).orElseThrow();
    }

    protected void assertPersistedCorreoValidacionToMatchAllProperties(CorreoValidacion expectedCorreoValidacion) {
        assertCorreoValidacionAllPropertiesEquals(expectedCorreoValidacion, getPersistedCorreoValidacion(expectedCorreoValidacion));
    }

    protected void assertPersistedCorreoValidacionToMatchUpdatableProperties(CorreoValidacion expectedCorreoValidacion) {
        assertCorreoValidacionAllUpdatablePropertiesEquals(
            expectedCorreoValidacion,
            getPersistedCorreoValidacion(expectedCorreoValidacion)
        );
    }
}
