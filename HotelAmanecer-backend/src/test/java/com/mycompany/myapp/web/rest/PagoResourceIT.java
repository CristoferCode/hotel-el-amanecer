package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.PagoAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.MetodoPago;
import com.mycompany.myapp.repository.PagoRepository;
import com.mycompany.myapp.service.PagoService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link PagoResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PagoResourceIT {

    private static final String DEFAULT_CODIGO_PAGO = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_PAGO = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MONTO = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTO = new BigDecimal(1);
    private static final BigDecimal SMALLER_MONTO = new BigDecimal(0 - 1);

    private static final MetodoPago DEFAULT_METODO_PAGO = MetodoPago.TARJETA;
    private static final MetodoPago UPDATED_METODO_PAGO = MetodoPago.YAPE;

    private static final EstadoPago DEFAULT_ESTADO_PAGO = EstadoPago.PENDIENTE;
    private static final EstadoPago UPDATED_ESTADO_PAGO = EstadoPago.EXITOSO;

    private static final String DEFAULT_NUMERO_OPERACION = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_OPERACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_PAGO = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_PAGO = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/pagos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PagoRepository pagoRepository;

    @Mock
    private PagoRepository pagoRepositoryMock;

    @Mock
    private PagoService pagoServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPagoMockMvc;

    private Pago pago;

    private Pago insertedPago;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pago createEntity(EntityManager em) {
        Pago pago = new Pago()
            .codigoPago(DEFAULT_CODIGO_PAGO)
            .monto(DEFAULT_MONTO)
            .metodoPago(DEFAULT_METODO_PAGO)
            .estadoPago(DEFAULT_ESTADO_PAGO)
            .numeroOperacion(DEFAULT_NUMERO_OPERACION)
            .fechaPago(DEFAULT_FECHA_PAGO)
            .usuarioCreacion(DEFAULT_USUARIO_CREACION)
            .fechaCreacion(DEFAULT_FECHA_CREACION)
            .usuarioModificacion(DEFAULT_USUARIO_MODIFICACION)
            .fechaModificacion(DEFAULT_FECHA_MODIFICACION);
        // Add required entity
        Reserva reserva;
        if (TestUtil.findAll(em, Reserva.class).isEmpty()) {
            reserva = ReservaResourceIT.createEntity();
            em.persist(reserva);
            em.flush();
        } else {
            reserva = TestUtil.findAll(em, Reserva.class).getFirst();
        }
        pago.setReserva(reserva);
        return pago;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pago createUpdatedEntity(EntityManager em) {
        Pago updatedPago = new Pago()
            .codigoPago(UPDATED_CODIGO_PAGO)
            .monto(UPDATED_MONTO)
            .metodoPago(UPDATED_METODO_PAGO)
            .estadoPago(UPDATED_ESTADO_PAGO)
            .numeroOperacion(UPDATED_NUMERO_OPERACION)
            .fechaPago(UPDATED_FECHA_PAGO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
        // Add required entity
        Reserva reserva;
        if (TestUtil.findAll(em, Reserva.class).isEmpty()) {
            reserva = ReservaResourceIT.createUpdatedEntity();
            em.persist(reserva);
            em.flush();
        } else {
            reserva = TestUtil.findAll(em, Reserva.class).getFirst();
        }
        updatedPago.setReserva(reserva);
        return updatedPago;
    }

    @BeforeEach
    void initTest() {
        pago = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPago != null) {
            pagoRepository.delete(insertedPago);
            insertedPago = null;
        }
    }

    @Test
    @Transactional
    void createPago() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Pago
        var returnedPago = om.readValue(
            restPagoMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Pago.class
        );

        // Validate the Pago in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertPagoUpdatableFieldsEquals(returnedPago, getPersistedPago(returnedPago));

        insertedPago = returnedPago;
    }

    @Test
    @Transactional
    void createPagoWithExistingId() throws Exception {
        // Create the Pago with an existing ID
        pago.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoPagoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pago.setCodigoPago(null);

        // Create the Pago, which fails.

        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMontoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pago.setMonto(null);

        // Create the Pago, which fails.

        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMetodoPagoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pago.setMetodoPago(null);

        // Create the Pago, which fails.

        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoPagoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pago.setEstadoPago(null);

        // Create the Pago, which fails.

        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaPagoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pago.setFechaPago(null);

        // Create the Pago, which fails.

        restPagoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPagos() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList
        restPagoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pago.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoPago").value(hasItem(DEFAULT_CODIGO_PAGO)))
            .andExpect(jsonPath("$.[*].monto").value(hasItem(sameNumber(DEFAULT_MONTO))))
            .andExpect(jsonPath("$.[*].metodoPago").value(hasItem(DEFAULT_METODO_PAGO.toString())))
            .andExpect(jsonPath("$.[*].estadoPago").value(hasItem(DEFAULT_ESTADO_PAGO.toString())))
            .andExpect(jsonPath("$.[*].numeroOperacion").value(hasItem(DEFAULT_NUMERO_OPERACION)))
            .andExpect(jsonPath("$.[*].fechaPago").value(hasItem(DEFAULT_FECHA_PAGO.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPagosWithEagerRelationshipsIsEnabled() throws Exception {
        when(pagoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPagoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(pagoServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPagosWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(pagoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPagoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(pagoRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPago() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get the pago
        restPagoMockMvc
            .perform(get(ENTITY_API_URL_ID, pago.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(pago.getId().intValue()))
            .andExpect(jsonPath("$.codigoPago").value(DEFAULT_CODIGO_PAGO))
            .andExpect(jsonPath("$.monto").value(sameNumber(DEFAULT_MONTO)))
            .andExpect(jsonPath("$.metodoPago").value(DEFAULT_METODO_PAGO.toString()))
            .andExpect(jsonPath("$.estadoPago").value(DEFAULT_ESTADO_PAGO.toString()))
            .andExpect(jsonPath("$.numeroOperacion").value(DEFAULT_NUMERO_OPERACION))
            .andExpect(jsonPath("$.fechaPago").value(DEFAULT_FECHA_PAGO.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getPagosByIdFiltering() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        Long id = pago.getId();

        defaultPagoFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPagoFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPagoFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPagosByCodigoPagoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where codigoPago equals to
        defaultPagoFiltering("codigoPago.equals=" + DEFAULT_CODIGO_PAGO, "codigoPago.equals=" + UPDATED_CODIGO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByCodigoPagoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where codigoPago in
        defaultPagoFiltering("codigoPago.in=" + DEFAULT_CODIGO_PAGO + "," + UPDATED_CODIGO_PAGO, "codigoPago.in=" + UPDATED_CODIGO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByCodigoPagoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where codigoPago is not null
        defaultPagoFiltering("codigoPago.specified=true", "codigoPago.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByCodigoPagoContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where codigoPago contains
        defaultPagoFiltering("codigoPago.contains=" + DEFAULT_CODIGO_PAGO, "codigoPago.contains=" + UPDATED_CODIGO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByCodigoPagoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where codigoPago does not contain
        defaultPagoFiltering("codigoPago.doesNotContain=" + UPDATED_CODIGO_PAGO, "codigoPago.doesNotContain=" + DEFAULT_CODIGO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto equals to
        defaultPagoFiltering("monto.equals=" + DEFAULT_MONTO, "monto.equals=" + UPDATED_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto in
        defaultPagoFiltering("monto.in=" + DEFAULT_MONTO + "," + UPDATED_MONTO, "monto.in=" + UPDATED_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto is not null
        defaultPagoFiltering("monto.specified=true", "monto.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto is greater than or equal to
        defaultPagoFiltering("monto.greaterThanOrEqual=" + DEFAULT_MONTO, "monto.greaterThanOrEqual=" + UPDATED_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto is less than or equal to
        defaultPagoFiltering("monto.lessThanOrEqual=" + DEFAULT_MONTO, "monto.lessThanOrEqual=" + SMALLER_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto is less than
        defaultPagoFiltering("monto.lessThan=" + UPDATED_MONTO, "monto.lessThan=" + DEFAULT_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMontoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where monto is greater than
        defaultPagoFiltering("monto.greaterThan=" + SMALLER_MONTO, "monto.greaterThan=" + DEFAULT_MONTO);
    }

    @Test
    @Transactional
    void getAllPagosByMetodoPagoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where metodoPago equals to
        defaultPagoFiltering("metodoPago.equals=" + DEFAULT_METODO_PAGO, "metodoPago.equals=" + UPDATED_METODO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByMetodoPagoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where metodoPago in
        defaultPagoFiltering("metodoPago.in=" + DEFAULT_METODO_PAGO + "," + UPDATED_METODO_PAGO, "metodoPago.in=" + UPDATED_METODO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByMetodoPagoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where metodoPago is not null
        defaultPagoFiltering("metodoPago.specified=true", "metodoPago.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByEstadoPagoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where estadoPago equals to
        defaultPagoFiltering("estadoPago.equals=" + DEFAULT_ESTADO_PAGO, "estadoPago.equals=" + UPDATED_ESTADO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByEstadoPagoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where estadoPago in
        defaultPagoFiltering("estadoPago.in=" + DEFAULT_ESTADO_PAGO + "," + UPDATED_ESTADO_PAGO, "estadoPago.in=" + UPDATED_ESTADO_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByEstadoPagoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where estadoPago is not null
        defaultPagoFiltering("estadoPago.specified=true", "estadoPago.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByNumeroOperacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where numeroOperacion equals to
        defaultPagoFiltering("numeroOperacion.equals=" + DEFAULT_NUMERO_OPERACION, "numeroOperacion.equals=" + UPDATED_NUMERO_OPERACION);
    }

    @Test
    @Transactional
    void getAllPagosByNumeroOperacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where numeroOperacion in
        defaultPagoFiltering(
            "numeroOperacion.in=" + DEFAULT_NUMERO_OPERACION + "," + UPDATED_NUMERO_OPERACION,
            "numeroOperacion.in=" + UPDATED_NUMERO_OPERACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByNumeroOperacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where numeroOperacion is not null
        defaultPagoFiltering("numeroOperacion.specified=true", "numeroOperacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByNumeroOperacionContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where numeroOperacion contains
        defaultPagoFiltering(
            "numeroOperacion.contains=" + DEFAULT_NUMERO_OPERACION,
            "numeroOperacion.contains=" + UPDATED_NUMERO_OPERACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByNumeroOperacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where numeroOperacion does not contain
        defaultPagoFiltering(
            "numeroOperacion.doesNotContain=" + UPDATED_NUMERO_OPERACION,
            "numeroOperacion.doesNotContain=" + DEFAULT_NUMERO_OPERACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaPagoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaPago equals to
        defaultPagoFiltering("fechaPago.equals=" + DEFAULT_FECHA_PAGO, "fechaPago.equals=" + UPDATED_FECHA_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByFechaPagoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaPago in
        defaultPagoFiltering("fechaPago.in=" + DEFAULT_FECHA_PAGO + "," + UPDATED_FECHA_PAGO, "fechaPago.in=" + UPDATED_FECHA_PAGO);
    }

    @Test
    @Transactional
    void getAllPagosByFechaPagoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaPago is not null
        defaultPagoFiltering("fechaPago.specified=true", "fechaPago.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioCreacion equals to
        defaultPagoFiltering("usuarioCreacion.equals=" + DEFAULT_USUARIO_CREACION, "usuarioCreacion.equals=" + UPDATED_USUARIO_CREACION);
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioCreacion in
        defaultPagoFiltering(
            "usuarioCreacion.in=" + DEFAULT_USUARIO_CREACION + "," + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.in=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioCreacion is not null
        defaultPagoFiltering("usuarioCreacion.specified=true", "usuarioCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioCreacionContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioCreacion contains
        defaultPagoFiltering(
            "usuarioCreacion.contains=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.contains=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioCreacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioCreacion does not contain
        defaultPagoFiltering(
            "usuarioCreacion.doesNotContain=" + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.doesNotContain=" + DEFAULT_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaCreacion equals to
        defaultPagoFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllPagosByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaCreacion in
        defaultPagoFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaCreacion is not null
        defaultPagoFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioModificacion equals to
        defaultPagoFiltering(
            "usuarioModificacion.equals=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.equals=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioModificacion in
        defaultPagoFiltering(
            "usuarioModificacion.in=" + DEFAULT_USUARIO_MODIFICACION + "," + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.in=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioModificacion is not null
        defaultPagoFiltering("usuarioModificacion.specified=true", "usuarioModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioModificacionContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioModificacion contains
        defaultPagoFiltering(
            "usuarioModificacion.contains=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.contains=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByUsuarioModificacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where usuarioModificacion does not contain
        defaultPagoFiltering(
            "usuarioModificacion.doesNotContain=" + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.doesNotContain=" + DEFAULT_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaModificacion equals to
        defaultPagoFiltering(
            "fechaModificacion.equals=" + DEFAULT_FECHA_MODIFICACION,
            "fechaModificacion.equals=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaModificacion in
        defaultPagoFiltering(
            "fechaModificacion.in=" + DEFAULT_FECHA_MODIFICACION + "," + UPDATED_FECHA_MODIFICACION,
            "fechaModificacion.in=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPagosByFechaModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        // Get all the pagoList where fechaModificacion is not null
        defaultPagoFiltering("fechaModificacion.specified=true", "fechaModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPagosByReservaIsEqualToSomething() throws Exception {
        Reserva reserva;
        if (TestUtil.findAll(em, Reserva.class).isEmpty()) {
            pagoRepository.saveAndFlush(pago);
            reserva = ReservaResourceIT.createEntity();
        } else {
            reserva = TestUtil.findAll(em, Reserva.class).getFirst();
        }
        em.persist(reserva);
        em.flush();
        pago.setReserva(reserva);
        pagoRepository.saveAndFlush(pago);
        Long reservaId = reserva.getId();
        // Get all the pagoList where reserva equals to reservaId
        defaultPagoShouldBeFound("reservaId.equals=" + reservaId);

        // Get all the pagoList where reserva equals to (reservaId + 1)
        defaultPagoShouldNotBeFound("reservaId.equals=" + (reservaId + 1));
    }

    private void defaultPagoFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPagoShouldBeFound(shouldBeFound);
        defaultPagoShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPagoShouldBeFound(String filter) throws Exception {
        restPagoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pago.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoPago").value(hasItem(DEFAULT_CODIGO_PAGO)))
            .andExpect(jsonPath("$.[*].monto").value(hasItem(sameNumber(DEFAULT_MONTO))))
            .andExpect(jsonPath("$.[*].metodoPago").value(hasItem(DEFAULT_METODO_PAGO.toString())))
            .andExpect(jsonPath("$.[*].estadoPago").value(hasItem(DEFAULT_ESTADO_PAGO.toString())))
            .andExpect(jsonPath("$.[*].numeroOperacion").value(hasItem(DEFAULT_NUMERO_OPERACION)))
            .andExpect(jsonPath("$.[*].fechaPago").value(hasItem(DEFAULT_FECHA_PAGO.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));

        // Check, that the count call also returns 1
        restPagoMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPagoShouldNotBeFound(String filter) throws Exception {
        restPagoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPagoMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPago() throws Exception {
        // Get the pago
        restPagoMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPago() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pago
        Pago updatedPago = pagoRepository.findById(pago.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPago are not directly saved in db
        em.detach(updatedPago);
        updatedPago
            .codigoPago(UPDATED_CODIGO_PAGO)
            .monto(UPDATED_MONTO)
            .metodoPago(UPDATED_METODO_PAGO)
            .estadoPago(UPDATED_ESTADO_PAGO)
            .numeroOperacion(UPDATED_NUMERO_OPERACION)
            .fechaPago(UPDATED_FECHA_PAGO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restPagoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedPago.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedPago))
            )
            .andExpect(status().isOk());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPagoToMatchAllProperties(updatedPago);
    }

    @Test
    @Transactional
    void putNonExistingPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(put(ENTITY_API_URL_ID, pago.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(pago))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pago)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePagoWithPatch() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pago using partial update
        Pago partialUpdatedPago = new Pago();
        partialUpdatedPago.setId(pago.getId());

        partialUpdatedPago
            .codigoPago(UPDATED_CODIGO_PAGO)
            .numeroOperacion(UPDATED_NUMERO_OPERACION)
            .fechaPago(UPDATED_FECHA_PAGO)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restPagoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPago.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPago))
            )
            .andExpect(status().isOk());

        // Validate the Pago in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPagoUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPago, pago), getPersistedPago(pago));
    }

    @Test
    @Transactional
    void fullUpdatePagoWithPatch() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pago using partial update
        Pago partialUpdatedPago = new Pago();
        partialUpdatedPago.setId(pago.getId());

        partialUpdatedPago
            .codigoPago(UPDATED_CODIGO_PAGO)
            .monto(UPDATED_MONTO)
            .metodoPago(UPDATED_METODO_PAGO)
            .estadoPago(UPDATED_ESTADO_PAGO)
            .numeroOperacion(UPDATED_NUMERO_OPERACION)
            .fechaPago(UPDATED_FECHA_PAGO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restPagoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPago.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPago))
            )
            .andExpect(status().isOk());

        // Validate the Pago in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPagoUpdatableFieldsEquals(partialUpdatedPago, getPersistedPago(partialUpdatedPago));
    }

    @Test
    @Transactional
    void patchNonExistingPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(patch(ENTITY_API_URL_ID, pago.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(pago)))
            .andExpect(status().isBadRequest());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(pago))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPago() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pago.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPagoMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(pago)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pago in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePago() throws Exception {
        // Initialize the database
        insertedPago = pagoRepository.saveAndFlush(pago);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the pago
        restPagoMockMvc
            .perform(delete(ENTITY_API_URL_ID, pago.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return pagoRepository.count();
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

    protected Pago getPersistedPago(Pago pago) {
        return pagoRepository.findById(pago.getId()).orElseThrow();
    }

    protected void assertPersistedPagoToMatchAllProperties(Pago expectedPago) {
        assertPagoAllPropertiesEquals(expectedPago, getPersistedPago(expectedPago));
    }

    protected void assertPersistedPagoToMatchUpdatableProperties(Pago expectedPago) {
        assertPagoAllUpdatablePropertiesEquals(expectedPago, getPersistedPago(expectedPago));
    }
}
