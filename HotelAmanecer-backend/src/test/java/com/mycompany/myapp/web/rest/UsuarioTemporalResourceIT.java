package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.UsuarioTemporalAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.UsuarioTemporal;
import com.mycompany.myapp.domain.enumeration.EstadoVerificacion;
import com.mycompany.myapp.repository.UsuarioTemporalRepository;
import com.mycompany.myapp.service.UsuarioTemporalService;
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
 * Integration tests for the {@link UsuarioTemporalResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class UsuarioTemporalResourceIT {

    private static final String DEFAULT_NOMBRES = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRES = "BBBBBBBBBB";

    private static final String DEFAULT_APELLIDOS = "AAAAAAAAAA";
    private static final String UPDATED_APELLIDOS = "BBBBBBBBBB";

    private static final String DEFAULT_CORREO = "AAAAAAAAAA";
    private static final String UPDATED_CORREO = "BBBBBBBBBB";

    private static final EstadoVerificacion DEFAULT_ESTADO_VERIFICACION = EstadoVerificacion.PENDIENTE;
    private static final EstadoVerificacion UPDATED_ESTADO_VERIFICACION = EstadoVerificacion.VERIFICADO;

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/usuario-temporals";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UsuarioTemporalRepository usuarioTemporalRepository;

    @Mock
    private UsuarioTemporalRepository usuarioTemporalRepositoryMock;

    @Mock
    private UsuarioTemporalService usuarioTemporalServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUsuarioTemporalMockMvc;

    private UsuarioTemporal usuarioTemporal;

    private UsuarioTemporal insertedUsuarioTemporal;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UsuarioTemporal createEntity() {
        return new UsuarioTemporal()
            .nombres(DEFAULT_NOMBRES)
            .apellidos(DEFAULT_APELLIDOS)
            .correo(DEFAULT_CORREO)
            .estadoVerificacion(DEFAULT_ESTADO_VERIFICACION)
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
    public static UsuarioTemporal createUpdatedEntity() {
        return new UsuarioTemporal()
            .nombres(UPDATED_NOMBRES)
            .apellidos(UPDATED_APELLIDOS)
            .correo(UPDATED_CORREO)
            .estadoVerificacion(UPDATED_ESTADO_VERIFICACION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        usuarioTemporal = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUsuarioTemporal != null) {
            usuarioTemporalRepository.delete(insertedUsuarioTemporal);
            insertedUsuarioTemporal = null;
        }
    }

    @Test
    @Transactional
    void createUsuarioTemporal() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UsuarioTemporal
        var returnedUsuarioTemporal = om.readValue(
            restUsuarioTemporalMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UsuarioTemporal.class
        );

        // Validate the UsuarioTemporal in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertUsuarioTemporalUpdatableFieldsEquals(returnedUsuarioTemporal, getPersistedUsuarioTemporal(returnedUsuarioTemporal));

        insertedUsuarioTemporal = returnedUsuarioTemporal;
    }

    @Test
    @Transactional
    void createUsuarioTemporalWithExistingId() throws Exception {
        // Create the UsuarioTemporal with an existing ID
        usuarioTemporal.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUsuarioTemporalMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isBadRequest());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNombresIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        usuarioTemporal.setNombres(null);

        // Create the UsuarioTemporal, which fails.

        restUsuarioTemporalMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkApellidosIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        usuarioTemporal.setApellidos(null);

        // Create the UsuarioTemporal, which fails.

        restUsuarioTemporalMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCorreoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        usuarioTemporal.setCorreo(null);

        // Create the UsuarioTemporal, which fails.

        restUsuarioTemporalMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoVerificacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        usuarioTemporal.setEstadoVerificacion(null);

        // Create the UsuarioTemporal, which fails.

        restUsuarioTemporalMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllUsuarioTemporals() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        // Get all the usuarioTemporalList
        restUsuarioTemporalMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(usuarioTemporal.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombres").value(hasItem(DEFAULT_NOMBRES)))
            .andExpect(jsonPath("$.[*].apellidos").value(hasItem(DEFAULT_APELLIDOS)))
            .andExpect(jsonPath("$.[*].correo").value(hasItem(DEFAULT_CORREO)))
            .andExpect(jsonPath("$.[*].estadoVerificacion").value(hasItem(DEFAULT_ESTADO_VERIFICACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUsuarioTemporalsWithEagerRelationshipsIsEnabled() throws Exception {
        when(usuarioTemporalServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restUsuarioTemporalMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(usuarioTemporalServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUsuarioTemporalsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(usuarioTemporalServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restUsuarioTemporalMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(usuarioTemporalRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getUsuarioTemporal() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        // Get the usuarioTemporal
        restUsuarioTemporalMockMvc
            .perform(get(ENTITY_API_URL_ID, usuarioTemporal.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(usuarioTemporal.getId().intValue()))
            .andExpect(jsonPath("$.nombres").value(DEFAULT_NOMBRES))
            .andExpect(jsonPath("$.apellidos").value(DEFAULT_APELLIDOS))
            .andExpect(jsonPath("$.correo").value(DEFAULT_CORREO))
            .andExpect(jsonPath("$.estadoVerificacion").value(DEFAULT_ESTADO_VERIFICACION.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUsuarioTemporal() throws Exception {
        // Get the usuarioTemporal
        restUsuarioTemporalMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUsuarioTemporal() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the usuarioTemporal
        UsuarioTemporal updatedUsuarioTemporal = usuarioTemporalRepository.findById(usuarioTemporal.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUsuarioTemporal are not directly saved in db
        em.detach(updatedUsuarioTemporal);
        updatedUsuarioTemporal
            .nombres(UPDATED_NOMBRES)
            .apellidos(UPDATED_APELLIDOS)
            .correo(UPDATED_CORREO)
            .estadoVerificacion(UPDATED_ESTADO_VERIFICACION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restUsuarioTemporalMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedUsuarioTemporal.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedUsuarioTemporal))
            )
            .andExpect(status().isOk());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUsuarioTemporalToMatchAllProperties(updatedUsuarioTemporal);
    }

    @Test
    @Transactional
    void putNonExistingUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(
                put(ENTITY_API_URL_ID, usuarioTemporal.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(usuarioTemporal))
            )
            .andExpect(status().isBadRequest());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(usuarioTemporal))
            )
            .andExpect(status().isBadRequest());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUsuarioTemporalWithPatch() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the usuarioTemporal using partial update
        UsuarioTemporal partialUpdatedUsuarioTemporal = new UsuarioTemporal();
        partialUpdatedUsuarioTemporal.setId(usuarioTemporal.getId());

        partialUpdatedUsuarioTemporal
            .nombres(UPDATED_NOMBRES)
            .apellidos(UPDATED_APELLIDOS)
            .correo(UPDATED_CORREO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restUsuarioTemporalMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUsuarioTemporal.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUsuarioTemporal))
            )
            .andExpect(status().isOk());

        // Validate the UsuarioTemporal in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUsuarioTemporalUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUsuarioTemporal, usuarioTemporal),
            getPersistedUsuarioTemporal(usuarioTemporal)
        );
    }

    @Test
    @Transactional
    void fullUpdateUsuarioTemporalWithPatch() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the usuarioTemporal using partial update
        UsuarioTemporal partialUpdatedUsuarioTemporal = new UsuarioTemporal();
        partialUpdatedUsuarioTemporal.setId(usuarioTemporal.getId());

        partialUpdatedUsuarioTemporal
            .nombres(UPDATED_NOMBRES)
            .apellidos(UPDATED_APELLIDOS)
            .correo(UPDATED_CORREO)
            .estadoVerificacion(UPDATED_ESTADO_VERIFICACION)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restUsuarioTemporalMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUsuarioTemporal.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUsuarioTemporal))
            )
            .andExpect(status().isOk());

        // Validate the UsuarioTemporal in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUsuarioTemporalUpdatableFieldsEquals(
            partialUpdatedUsuarioTemporal,
            getPersistedUsuarioTemporal(partialUpdatedUsuarioTemporal)
        );
    }

    @Test
    @Transactional
    void patchNonExistingUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, usuarioTemporal.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(usuarioTemporal))
            )
            .andExpect(status().isBadRequest());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(usuarioTemporal))
            )
            .andExpect(status().isBadRequest());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUsuarioTemporal() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        usuarioTemporal.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUsuarioTemporalMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(usuarioTemporal)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UsuarioTemporal in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUsuarioTemporal() throws Exception {
        // Initialize the database
        insertedUsuarioTemporal = usuarioTemporalRepository.saveAndFlush(usuarioTemporal);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the usuarioTemporal
        restUsuarioTemporalMockMvc
            .perform(delete(ENTITY_API_URL_ID, usuarioTemporal.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return usuarioTemporalRepository.count();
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

    protected UsuarioTemporal getPersistedUsuarioTemporal(UsuarioTemporal usuarioTemporal) {
        return usuarioTemporalRepository.findById(usuarioTemporal.getId()).orElseThrow();
    }

    protected void assertPersistedUsuarioTemporalToMatchAllProperties(UsuarioTemporal expectedUsuarioTemporal) {
        assertUsuarioTemporalAllPropertiesEquals(expectedUsuarioTemporal, getPersistedUsuarioTemporal(expectedUsuarioTemporal));
    }

    protected void assertPersistedUsuarioTemporalToMatchUpdatableProperties(UsuarioTemporal expectedUsuarioTemporal) {
        assertUsuarioTemporalAllUpdatablePropertiesEquals(expectedUsuarioTemporal, getPersistedUsuarioTemporal(expectedUsuarioTemporal));
    }
}
