package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.DocumentoPersonaAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.enumeration.TipoDocumento;
import com.mycompany.myapp.repository.DocumentoPersonaRepository;
import com.mycompany.myapp.service.DocumentoPersonaService;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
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
 * Integration tests for the {@link DocumentoPersonaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DocumentoPersonaResourceIT {

    private static final TipoDocumento DEFAULT_TIPO_DOCUMENTO = TipoDocumento.DNI;
    private static final TipoDocumento UPDATED_TIPO_DOCUMENTO = TipoDocumento.PASAPORTE;

    private static final String DEFAULT_NUMERO_DOCUMENTO = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_DOCUMENTO = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_FECHA_VENCIMIENTO = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA_VENCIMIENTO = LocalDate.parse("2026-11-24");

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/documento-personas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DocumentoPersonaRepository documentoPersonaRepository;

    @Mock
    private DocumentoPersonaRepository documentoPersonaRepositoryMock;

    @Mock
    private DocumentoPersonaService documentoPersonaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDocumentoPersonaMockMvc;

    private DocumentoPersona documentoPersona;

    private DocumentoPersona insertedDocumentoPersona;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DocumentoPersona createEntity() {
        return new DocumentoPersona()
            .tipoDocumento(DEFAULT_TIPO_DOCUMENTO)
            .numeroDocumento(DEFAULT_NUMERO_DOCUMENTO)
            .fechaVencimiento(DEFAULT_FECHA_VENCIMIENTO)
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
    public static DocumentoPersona createUpdatedEntity() {
        return new DocumentoPersona()
            .tipoDocumento(UPDATED_TIPO_DOCUMENTO)
            .numeroDocumento(UPDATED_NUMERO_DOCUMENTO)
            .fechaVencimiento(UPDATED_FECHA_VENCIMIENTO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        documentoPersona = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDocumentoPersona != null) {
            documentoPersonaRepository.delete(insertedDocumentoPersona);
            insertedDocumentoPersona = null;
        }
    }

    @Test
    @Transactional
    void createDocumentoPersona() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DocumentoPersona
        var returnedDocumentoPersona = om.readValue(
            restDocumentoPersonaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentoPersona)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DocumentoPersona.class
        );

        // Validate the DocumentoPersona in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertDocumentoPersonaUpdatableFieldsEquals(returnedDocumentoPersona, getPersistedDocumentoPersona(returnedDocumentoPersona));

        insertedDocumentoPersona = returnedDocumentoPersona;
    }

    @Test
    @Transactional
    void createDocumentoPersonaWithExistingId() throws Exception {
        // Create the DocumentoPersona with an existing ID
        documentoPersona.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDocumentoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentoPersona)))
            .andExpect(status().isBadRequest());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTipoDocumentoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        documentoPersona.setTipoDocumento(null);

        // Create the DocumentoPersona, which fails.

        restDocumentoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentoPersona)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNumeroDocumentoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        documentoPersona.setNumeroDocumento(null);

        // Create the DocumentoPersona, which fails.

        restDocumentoPersonaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentoPersona)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDocumentoPersonas() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        // Get all the documentoPersonaList
        restDocumentoPersonaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(documentoPersona.getId().intValue())))
            .andExpect(jsonPath("$.[*].tipoDocumento").value(hasItem(DEFAULT_TIPO_DOCUMENTO.toString())))
            .andExpect(jsonPath("$.[*].numeroDocumento").value(hasItem(DEFAULT_NUMERO_DOCUMENTO)))
            .andExpect(jsonPath("$.[*].fechaVencimiento").value(hasItem(DEFAULT_FECHA_VENCIMIENTO.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDocumentoPersonasWithEagerRelationshipsIsEnabled() throws Exception {
        when(documentoPersonaServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restDocumentoPersonaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(documentoPersonaServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDocumentoPersonasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(documentoPersonaServiceMock.findAllWithEagerRelationships()).thenReturn(new ArrayList<>());

        restDocumentoPersonaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(documentoPersonaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDocumentoPersona() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        // Get the documentoPersona
        restDocumentoPersonaMockMvc
            .perform(get(ENTITY_API_URL_ID, documentoPersona.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(documentoPersona.getId().intValue()))
            .andExpect(jsonPath("$.tipoDocumento").value(DEFAULT_TIPO_DOCUMENTO.toString()))
            .andExpect(jsonPath("$.numeroDocumento").value(DEFAULT_NUMERO_DOCUMENTO))
            .andExpect(jsonPath("$.fechaVencimiento").value(DEFAULT_FECHA_VENCIMIENTO.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingDocumentoPersona() throws Exception {
        // Get the documentoPersona
        restDocumentoPersonaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDocumentoPersona() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentoPersona
        DocumentoPersona updatedDocumentoPersona = documentoPersonaRepository.findById(documentoPersona.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDocumentoPersona are not directly saved in db
        em.detach(updatedDocumentoPersona);
        updatedDocumentoPersona
            .tipoDocumento(UPDATED_TIPO_DOCUMENTO)
            .numeroDocumento(UPDATED_NUMERO_DOCUMENTO)
            .fechaVencimiento(UPDATED_FECHA_VENCIMIENTO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restDocumentoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedDocumentoPersona.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedDocumentoPersona))
            )
            .andExpect(status().isOk());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDocumentoPersonaToMatchAllProperties(updatedDocumentoPersona);
    }

    @Test
    @Transactional
    void putNonExistingDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, documentoPersona.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(documentoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(documentoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(documentoPersona)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDocumentoPersonaWithPatch() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentoPersona using partial update
        DocumentoPersona partialUpdatedDocumentoPersona = new DocumentoPersona();
        partialUpdatedDocumentoPersona.setId(documentoPersona.getId());

        partialUpdatedDocumentoPersona
            .fechaVencimiento(UPDATED_FECHA_VENCIMIENTO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION);

        restDocumentoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDocumentoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDocumentoPersona))
            )
            .andExpect(status().isOk());

        // Validate the DocumentoPersona in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDocumentoPersonaUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDocumentoPersona, documentoPersona),
            getPersistedDocumentoPersona(documentoPersona)
        );
    }

    @Test
    @Transactional
    void fullUpdateDocumentoPersonaWithPatch() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the documentoPersona using partial update
        DocumentoPersona partialUpdatedDocumentoPersona = new DocumentoPersona();
        partialUpdatedDocumentoPersona.setId(documentoPersona.getId());

        partialUpdatedDocumentoPersona
            .tipoDocumento(UPDATED_TIPO_DOCUMENTO)
            .numeroDocumento(UPDATED_NUMERO_DOCUMENTO)
            .fechaVencimiento(UPDATED_FECHA_VENCIMIENTO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restDocumentoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDocumentoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDocumentoPersona))
            )
            .andExpect(status().isOk());

        // Validate the DocumentoPersona in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDocumentoPersonaUpdatableFieldsEquals(
            partialUpdatedDocumentoPersona,
            getPersistedDocumentoPersona(partialUpdatedDocumentoPersona)
        );
    }

    @Test
    @Transactional
    void patchNonExistingDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, documentoPersona.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(documentoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(documentoPersona))
            )
            .andExpect(status().isBadRequest());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDocumentoPersona() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        documentoPersona.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDocumentoPersonaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(documentoPersona)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DocumentoPersona in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDocumentoPersona() throws Exception {
        // Initialize the database
        insertedDocumentoPersona = documentoPersonaRepository.saveAndFlush(documentoPersona);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the documentoPersona
        restDocumentoPersonaMockMvc
            .perform(delete(ENTITY_API_URL_ID, documentoPersona.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return documentoPersonaRepository.count();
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

    protected DocumentoPersona getPersistedDocumentoPersona(DocumentoPersona documentoPersona) {
        return documentoPersonaRepository.findById(documentoPersona.getId()).orElseThrow();
    }

    protected void assertPersistedDocumentoPersonaToMatchAllProperties(DocumentoPersona expectedDocumentoPersona) {
        assertDocumentoPersonaAllPropertiesEquals(expectedDocumentoPersona, getPersistedDocumentoPersona(expectedDocumentoPersona));
    }

    protected void assertPersistedDocumentoPersonaToMatchUpdatableProperties(DocumentoPersona expectedDocumentoPersona) {
        assertDocumentoPersonaAllUpdatablePropertiesEquals(
            expectedDocumentoPersona,
            getPersistedDocumentoPersona(expectedDocumentoPersona)
        );
    }
}
