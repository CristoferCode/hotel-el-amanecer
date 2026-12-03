package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.TelefonoPersonaAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.repository.TelefonoPersonaRepository;
import com.mycompany.myapp.service.TelefonoPersonaService;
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
 * Integration tests for the {@link TelefonoPersonaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TelefonoPersonaResourceIT {

    private static final String DEFAULT_CODIGO_PAIS = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_PAIS = "BBBBBBBBBB";

    private static final String DEFAULT_NUMERO_TELEFONO = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_TELEFONO = "BBBBBBBBBB";

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/telefono-personas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TelefonoPersonaRepository telefonoPersonaRepository;

    @Mock
    private TelefonoPersonaRepository telefonoPersonaRepositoryMock;

    @Mock
    private TelefonoPersonaService telefonoPersonaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTelefonoPersonaMockMvc;

    private TelefonoPersona telefonoPersona;

    private TelefonoPersona insertedTelefonoPersona;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TelefonoPersona createEntity() {
        return new TelefonoPersona()
            .codigoPais(DEFAULT_CODIGO_PAIS)
            .numeroTelefono(DEFAULT_NUMERO_TELEFONO)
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
    public static TelefonoPersona createUpdatedEntity() {
        return new TelefonoPersona()
            .codigoPais(UPDATED_CODIGO_PAIS)
            .numeroTelefono(UPDATED_NUMERO_TELEFONO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        telefonoPersona = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTelefonoPersona != null) {
            telefonoPersonaRepository.delete(insertedTelefonoPersona);
            insertedTelefonoPersona = null;
        }
    }

    @Test
    @Transactional
    void createTelefonoPersona() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TelefonoPersona
        var returnedTelefonoPersona = om.readValue(
            restTelefonoPersonaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(telefonoPersona)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TelefonoPersona.class
        );

        // Validate the TelefonoPersona in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertTelefonoPersonaUpdatableFieldsEquals(returnedTelefonoPersona, getPersistedTelefonoPersona(returnedTelefonoPersona));

        insertedTelefonoPersona = returnedTelefonoPersona;
    }

    @Test
    @Transactional
    void createTelefonoPersonaWithExistingId() throws Exception {
        // Create the TelefonoPersona with an existing ID
        telefonoPersona.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTelefonoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(telefonoPersona)))
            .andExpect(status().isBadRequest());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoPaisIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        telefonoPersona.setCodigoPais(null);

        // Create the TelefonoPersona, which fails.

        restTelefonoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(telefonoPersona)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNumeroTelefonoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        telefonoPersona.setNumeroTelefono(null);

        // Create the TelefonoPersona, which fails.

        restTelefonoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(telefonoPersona)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTelefonoPersonas() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        // Get all the telefonoPersonaList
        restTelefonoPersonaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(telefonoPersona.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoPais").value(hasItem(DEFAULT_CODIGO_PAIS)))
            .andExpect(jsonPath("$.[*].numeroTelefono").value(hasItem(DEFAULT_NUMERO_TELEFONO)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTelefonoPersonasWithEagerRelationshipsIsEnabled() throws Exception {
        when(telefonoPersonaServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restTelefonoPersonaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(telefonoPersonaServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTelefonoPersonasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(telefonoPersonaServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restTelefonoPersonaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(telefonoPersonaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTelefonoPersona() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        // Get the telefonoPersona
        restTelefonoPersonaMockMvc
            .perform(get(ENTITY_API_URL_ID, telefonoPersona.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(telefonoPersona.getId().intValue()))
            .andExpect(jsonPath("$.codigoPais").value(DEFAULT_CODIGO_PAIS))
            .andExpect(jsonPath("$.numeroTelefono").value(DEFAULT_NUMERO_TELEFONO))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingTelefonoPersona() throws Exception {
        // Get the telefonoPersona
        restTelefonoPersonaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTelefonoPersona() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the telefonoPersona
        TelefonoPersona updatedTelefonoPersona = telefonoPersonaRepository.findById(telefonoPersona.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTelefonoPersona are not directly saved in db
        em.detach(updatedTelefonoPersona);
        updatedTelefonoPersona
            .codigoPais(UPDATED_CODIGO_PAIS)
            .numeroTelefono(UPDATED_NUMERO_TELEFONO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restTelefonoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedTelefonoPersona.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedTelefonoPersona))
            )
            .andExpect(status().isOk());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTelefonoPersonaToMatchAllProperties(updatedTelefonoPersona);
    }

    @Test
    @Transactional
    void putNonExistingTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, telefonoPersona.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(telefonoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(telefonoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(telefonoPersona)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTelefonoPersonaWithPatch() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the telefonoPersona using partial update
        TelefonoPersona partialUpdatedTelefonoPersona = new TelefonoPersona();
        partialUpdatedTelefonoPersona.setId(telefonoPersona.getId());

        partialUpdatedTelefonoPersona.fechaCreacion(UPDATED_FECHA_CREACION).fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restTelefonoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTelefonoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTelefonoPersona))
            )
            .andExpect(status().isOk());

        // Validate the TelefonoPersona in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTelefonoPersonaUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTelefonoPersona, telefonoPersona),
            getPersistedTelefonoPersona(telefonoPersona)
        );
    }

    @Test
    @Transactional
    void fullUpdateTelefonoPersonaWithPatch() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the telefonoPersona using partial update
        TelefonoPersona partialUpdatedTelefonoPersona = new TelefonoPersona();
        partialUpdatedTelefonoPersona.setId(telefonoPersona.getId());

        partialUpdatedTelefonoPersona
            .codigoPais(UPDATED_CODIGO_PAIS)
            .numeroTelefono(UPDATED_NUMERO_TELEFONO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restTelefonoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTelefonoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTelefonoPersona))
            )
            .andExpect(status().isOk());

        // Validate the TelefonoPersona in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTelefonoPersonaUpdatableFieldsEquals(
            partialUpdatedTelefonoPersona,
            getPersistedTelefonoPersona(partialUpdatedTelefonoPersona)
        );
    }

    @Test
    @Transactional
    void patchNonExistingTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, telefonoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(telefonoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(telefonoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTelefonoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        telefonoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTelefonoPersonaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(telefonoPersona)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TelefonoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTelefonoPersona() throws Exception {
        // Initialize the database
        insertedTelefonoPersona = telefonoPersonaRepository.saveAndFlush(telefonoPersona);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the telefonoPersona
        restTelefonoPersonaMockMvc
            .perform(delete(ENTITY_API_URL_ID, telefonoPersona.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return telefonoPersonaRepository.count();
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

    protected TelefonoPersona getPersistedTelefonoPersona(TelefonoPersona telefonoPersona) {
        return telefonoPersonaRepository.findById(telefonoPersona.getId()).orElseThrow();
    }

    protected void assertPersistedTelefonoPersonaToMatchAllProperties(TelefonoPersona expectedTelefonoPersona) {
        assertTelefonoPersonaAllPropertiesEquals(expectedTelefonoPersona, getPersistedTelefonoPersona(expectedTelefonoPersona));
    }

    protected void assertPersistedTelefonoPersonaToMatchUpdatableProperties(TelefonoPersona expectedTelefonoPersona) {
        assertTelefonoPersonaAllUpdatablePropertiesEquals(expectedTelefonoPersona, getPersistedTelefonoPersona(expectedTelefonoPersona));
    }
}
