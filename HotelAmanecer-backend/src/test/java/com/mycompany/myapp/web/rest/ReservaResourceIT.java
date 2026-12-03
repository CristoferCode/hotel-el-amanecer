package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.ReservaAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.repository.ReservaRepository;
import com.mycompany.myapp.service.ReservaService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ReservaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ReservaResourceIT {

    private static final String DEFAULT_CODIGO_RESERVA = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_RESERVA = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_FECHA_ENTRADA = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA_ENTRADA = LocalDate.parse("2026-11-24");
    private static final LocalDate SMALLER_FECHA_ENTRADA = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_HORA_ENTRADA = "AAAAAAAAAA";
    private static final String UPDATED_HORA_ENTRADA = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_FECHA_SALIDA = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA_SALIDA = LocalDate.parse("2026-11-24");
    private static final LocalDate SMALLER_FECHA_SALIDA = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_HORA_SALIDA = "AAAAAAAAAA";
    private static final String UPDATED_HORA_SALIDA = "BBBBBBBBBB";

    private static final Integer DEFAULT_CANTIDAD_HUESPEDES = 1;
    private static final Integer UPDATED_CANTIDAD_HUESPEDES = 2;
    private static final Integer SMALLER_CANTIDAD_HUESPEDES = 1 - 1;

    private static final Integer DEFAULT_CANTIDAD_NOCHES = 1;
    private static final Integer UPDATED_CANTIDAD_NOCHES = 2;
    private static final Integer SMALLER_CANTIDAD_NOCHES = 1 - 1;

    private static final BigDecimal DEFAULT_DESCUENTO_APLICADO = new BigDecimal(0);
    private static final BigDecimal UPDATED_DESCUENTO_APLICADO = new BigDecimal(1);
    private static final BigDecimal SMALLER_DESCUENTO_APLICADO = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_IMPORTE_TOTAL = new BigDecimal(0);
    private static final BigDecimal UPDATED_IMPORTE_TOTAL = new BigDecimal(1);
    private static final BigDecimal SMALLER_IMPORTE_TOTAL = new BigDecimal(0 - 1);

    private static final EstadoReserva DEFAULT_ESTADO = EstadoReserva.PENDIENTE_PAGO;
    private static final EstadoReserva UPDATED_ESTADO = EstadoReserva.CONFIRMADA;

    private static final Instant DEFAULT_FECHA_HORA_CHECK_IN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_HORA_CHECK_IN = Instant.ofEpochMilli(1795496909331L);

    private static final Instant DEFAULT_FECHA_HORA_CHECK_OUT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_HORA_CHECK_OUT = Instant.ofEpochMilli(1795496909331L);

    private static final Boolean DEFAULT_RECORDATORIO_2_DIAS_ENVIADO = false;
    private static final Boolean UPDATED_RECORDATORIO_2_DIAS_ENVIADO = true;

    private static final Boolean DEFAULT_RECORDATORIO_1_DIA_ENVIADO = false;
    private static final Boolean UPDATED_RECORDATORIO_1_DIA_ENVIADO = true;

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/reservas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReservaRepository reservaRepository;

    @Mock
    private ReservaRepository reservaRepositoryMock;

    @Mock
    private ReservaService reservaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReservaMockMvc;

    private Reserva reserva;

    private Reserva insertedReserva;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Reserva createEntity() {
        return new Reserva()
            .codigoReserva(DEFAULT_CODIGO_RESERVA)
            .fechaEntrada(DEFAULT_FECHA_ENTRADA)
            .horaEntrada(DEFAULT_HORA_ENTRADA)
            .fechaSalida(DEFAULT_FECHA_SALIDA)
            .horaSalida(DEFAULT_HORA_SALIDA)
            .cantidadHuespedes(DEFAULT_CANTIDAD_HUESPEDES)
            .cantidadNoches(DEFAULT_CANTIDAD_NOCHES)
            .descuentoAplicado(DEFAULT_DESCUENTO_APLICADO)
            .importeTotal(DEFAULT_IMPORTE_TOTAL)
            .estado(DEFAULT_ESTADO)
            .fechaHoraCheckIn(DEFAULT_FECHA_HORA_CHECK_IN)
            .fechaHoraCheckOut(DEFAULT_FECHA_HORA_CHECK_OUT)
            .recordatorio2DiasEnviado(DEFAULT_RECORDATORIO_2_DIAS_ENVIADO)
            .recordatorio1DiaEnviado(DEFAULT_RECORDATORIO_1_DIA_ENVIADO)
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
    public static Reserva createUpdatedEntity() {
        return new Reserva()
            .codigoReserva(UPDATED_CODIGO_RESERVA)
            .fechaEntrada(UPDATED_FECHA_ENTRADA)
            .horaEntrada(UPDATED_HORA_ENTRADA)
            .fechaSalida(UPDATED_FECHA_SALIDA)
            .horaSalida(UPDATED_HORA_SALIDA)
            .cantidadHuespedes(UPDATED_CANTIDAD_HUESPEDES)
            .cantidadNoches(UPDATED_CANTIDAD_NOCHES)
            .descuentoAplicado(UPDATED_DESCUENTO_APLICADO)
            .importeTotal(UPDATED_IMPORTE_TOTAL)
            .estado(UPDATED_ESTADO)
            .fechaHoraCheckIn(UPDATED_FECHA_HORA_CHECK_IN)
            .fechaHoraCheckOut(UPDATED_FECHA_HORA_CHECK_OUT)
            .recordatorio2DiasEnviado(UPDATED_RECORDATORIO_2_DIAS_ENVIADO)
            .recordatorio1DiaEnviado(UPDATED_RECORDATORIO_1_DIA_ENVIADO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        reserva = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedReserva != null) {
            reservaRepository.delete(insertedReserva);
            insertedReserva = null;
        }
    }

    @Test
    @Transactional
    void createReserva() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Reserva
        var returnedReserva = om.readValue(
            restReservaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Reserva.class
        );

        // Validate the Reserva in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertReservaUpdatableFieldsEquals(returnedReserva, getPersistedReserva(returnedReserva));

        insertedReserva = returnedReserva;
    }

    @Test
    @Transactional
    void createReservaWithExistingId() throws Exception {
        // Create the Reserva with an existing ID
        reserva.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoReservaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setCodigoReserva(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaEntradaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setFechaEntrada(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHoraEntradaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setHoraEntrada(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaSalidaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setFechaSalida(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHoraSalidaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setHoraSalida(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCantidadHuespedesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setCantidadHuespedes(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCantidadNochesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setCantidadNoches(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkImporteTotalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setImporteTotal(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reserva.setEstado(null);

        // Create the Reserva, which fails.

        restReservaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllReservas() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList
        restReservaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reserva.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoReserva").value(hasItem(DEFAULT_CODIGO_RESERVA)))
            .andExpect(jsonPath("$.[*].fechaEntrada").value(hasItem(DEFAULT_FECHA_ENTRADA.toString())))
            .andExpect(jsonPath("$.[*].horaEntrada").value(hasItem(DEFAULT_HORA_ENTRADA)))
            .andExpect(jsonPath("$.[*].fechaSalida").value(hasItem(DEFAULT_FECHA_SALIDA.toString())))
            .andExpect(jsonPath("$.[*].horaSalida").value(hasItem(DEFAULT_HORA_SALIDA)))
            .andExpect(jsonPath("$.[*].cantidadHuespedes").value(hasItem(DEFAULT_CANTIDAD_HUESPEDES)))
            .andExpect(jsonPath("$.[*].cantidadNoches").value(hasItem(DEFAULT_CANTIDAD_NOCHES)))
            .andExpect(jsonPath("$.[*].descuentoAplicado").value(hasItem(sameNumber(DEFAULT_DESCUENTO_APLICADO))))
            .andExpect(jsonPath("$.[*].importeTotal").value(hasItem(sameNumber(DEFAULT_IMPORTE_TOTAL))))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].fechaHoraCheckIn").value(hasItem(DEFAULT_FECHA_HORA_CHECK_IN.toString())))
            .andExpect(jsonPath("$.[*].fechaHoraCheckOut").value(hasItem(DEFAULT_FECHA_HORA_CHECK_OUT.toString())))
            .andExpect(jsonPath("$.[*].recordatorio2DiasEnviado").value(hasItem(DEFAULT_RECORDATORIO_2_DIAS_ENVIADO)))
            .andExpect(jsonPath("$.[*].recordatorio1DiaEnviado").value(hasItem(DEFAULT_RECORDATORIO_1_DIA_ENVIADO)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReservasWithEagerRelationshipsIsEnabled() throws Exception {
        when(reservaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReservaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(reservaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReservasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(reservaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReservaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(reservaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getReserva() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get the reserva
        restReservaMockMvc
            .perform(get(ENTITY_API_URL_ID, reserva.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(reserva.getId().intValue()))
            .andExpect(jsonPath("$.codigoReserva").value(DEFAULT_CODIGO_RESERVA))
            .andExpect(jsonPath("$.fechaEntrada").value(DEFAULT_FECHA_ENTRADA.toString()))
            .andExpect(jsonPath("$.horaEntrada").value(DEFAULT_HORA_ENTRADA))
            .andExpect(jsonPath("$.fechaSalida").value(DEFAULT_FECHA_SALIDA.toString()))
            .andExpect(jsonPath("$.horaSalida").value(DEFAULT_HORA_SALIDA))
            .andExpect(jsonPath("$.cantidadHuespedes").value(DEFAULT_CANTIDAD_HUESPEDES))
            .andExpect(jsonPath("$.cantidadNoches").value(DEFAULT_CANTIDAD_NOCHES))
            .andExpect(jsonPath("$.descuentoAplicado").value(sameNumber(DEFAULT_DESCUENTO_APLICADO)))
            .andExpect(jsonPath("$.importeTotal").value(sameNumber(DEFAULT_IMPORTE_TOTAL)))
            .andExpect(jsonPath("$.estado").value(DEFAULT_ESTADO.toString()))
            .andExpect(jsonPath("$.fechaHoraCheckIn").value(DEFAULT_FECHA_HORA_CHECK_IN.toString()))
            .andExpect(jsonPath("$.fechaHoraCheckOut").value(DEFAULT_FECHA_HORA_CHECK_OUT.toString()))
            .andExpect(jsonPath("$.recordatorio2DiasEnviado").value(DEFAULT_RECORDATORIO_2_DIAS_ENVIADO))
            .andExpect(jsonPath("$.recordatorio1DiaEnviado").value(DEFAULT_RECORDATORIO_1_DIA_ENVIADO))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getReservasByIdFiltering() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        Long id = reserva.getId();

        defaultReservaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultReservaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultReservaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllReservasByCodigoReservaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where codigoReserva equals to
        defaultReservaFiltering("codigoReserva.equals=" + DEFAULT_CODIGO_RESERVA, "codigoReserva.equals=" + UPDATED_CODIGO_RESERVA);
    }

    @Test
    @Transactional
    void getAllReservasByCodigoReservaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where codigoReserva in
        defaultReservaFiltering(
            "codigoReserva.in=" + DEFAULT_CODIGO_RESERVA + "," + UPDATED_CODIGO_RESERVA,
            "codigoReserva.in=" + UPDATED_CODIGO_RESERVA
        );
    }

    @Test
    @Transactional
    void getAllReservasByCodigoReservaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where codigoReserva is not null
        defaultReservaFiltering("codigoReserva.specified=true", "codigoReserva.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByCodigoReservaContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where codigoReserva contains
        defaultReservaFiltering("codigoReserva.contains=" + DEFAULT_CODIGO_RESERVA, "codigoReserva.contains=" + UPDATED_CODIGO_RESERVA);
    }

    @Test
    @Transactional
    void getAllReservasByCodigoReservaNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where codigoReserva does not contain
        defaultReservaFiltering(
            "codigoReserva.doesNotContain=" + UPDATED_CODIGO_RESERVA,
            "codigoReserva.doesNotContain=" + DEFAULT_CODIGO_RESERVA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada equals to
        defaultReservaFiltering("fechaEntrada.equals=" + DEFAULT_FECHA_ENTRADA, "fechaEntrada.equals=" + UPDATED_FECHA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada in
        defaultReservaFiltering(
            "fechaEntrada.in=" + DEFAULT_FECHA_ENTRADA + "," + UPDATED_FECHA_ENTRADA,
            "fechaEntrada.in=" + UPDATED_FECHA_ENTRADA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada is not null
        defaultReservaFiltering("fechaEntrada.specified=true", "fechaEntrada.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada is greater than or equal to
        defaultReservaFiltering(
            "fechaEntrada.greaterThanOrEqual=" + DEFAULT_FECHA_ENTRADA,
            "fechaEntrada.greaterThanOrEqual=" + UPDATED_FECHA_ENTRADA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada is less than or equal to
        defaultReservaFiltering(
            "fechaEntrada.lessThanOrEqual=" + DEFAULT_FECHA_ENTRADA,
            "fechaEntrada.lessThanOrEqual=" + SMALLER_FECHA_ENTRADA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada is less than
        defaultReservaFiltering("fechaEntrada.lessThan=" + UPDATED_FECHA_ENTRADA, "fechaEntrada.lessThan=" + DEFAULT_FECHA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByFechaEntradaIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaEntrada is greater than
        defaultReservaFiltering("fechaEntrada.greaterThan=" + SMALLER_FECHA_ENTRADA, "fechaEntrada.greaterThan=" + DEFAULT_FECHA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraEntradaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaEntrada equals to
        defaultReservaFiltering("horaEntrada.equals=" + DEFAULT_HORA_ENTRADA, "horaEntrada.equals=" + UPDATED_HORA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraEntradaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaEntrada in
        defaultReservaFiltering(
            "horaEntrada.in=" + DEFAULT_HORA_ENTRADA + "," + UPDATED_HORA_ENTRADA,
            "horaEntrada.in=" + UPDATED_HORA_ENTRADA
        );
    }

    @Test
    @Transactional
    void getAllReservasByHoraEntradaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaEntrada is not null
        defaultReservaFiltering("horaEntrada.specified=true", "horaEntrada.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByHoraEntradaContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaEntrada contains
        defaultReservaFiltering("horaEntrada.contains=" + DEFAULT_HORA_ENTRADA, "horaEntrada.contains=" + UPDATED_HORA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraEntradaNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaEntrada does not contain
        defaultReservaFiltering("horaEntrada.doesNotContain=" + UPDATED_HORA_ENTRADA, "horaEntrada.doesNotContain=" + DEFAULT_HORA_ENTRADA);
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida equals to
        defaultReservaFiltering("fechaSalida.equals=" + DEFAULT_FECHA_SALIDA, "fechaSalida.equals=" + UPDATED_FECHA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida in
        defaultReservaFiltering(
            "fechaSalida.in=" + DEFAULT_FECHA_SALIDA + "," + UPDATED_FECHA_SALIDA,
            "fechaSalida.in=" + UPDATED_FECHA_SALIDA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida is not null
        defaultReservaFiltering("fechaSalida.specified=true", "fechaSalida.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida is greater than or equal to
        defaultReservaFiltering(
            "fechaSalida.greaterThanOrEqual=" + DEFAULT_FECHA_SALIDA,
            "fechaSalida.greaterThanOrEqual=" + UPDATED_FECHA_SALIDA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida is less than or equal to
        defaultReservaFiltering(
            "fechaSalida.lessThanOrEqual=" + DEFAULT_FECHA_SALIDA,
            "fechaSalida.lessThanOrEqual=" + SMALLER_FECHA_SALIDA
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida is less than
        defaultReservaFiltering("fechaSalida.lessThan=" + UPDATED_FECHA_SALIDA, "fechaSalida.lessThan=" + DEFAULT_FECHA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByFechaSalidaIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaSalida is greater than
        defaultReservaFiltering("fechaSalida.greaterThan=" + SMALLER_FECHA_SALIDA, "fechaSalida.greaterThan=" + DEFAULT_FECHA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraSalidaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaSalida equals to
        defaultReservaFiltering("horaSalida.equals=" + DEFAULT_HORA_SALIDA, "horaSalida.equals=" + UPDATED_HORA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraSalidaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaSalida in
        defaultReservaFiltering("horaSalida.in=" + DEFAULT_HORA_SALIDA + "," + UPDATED_HORA_SALIDA, "horaSalida.in=" + UPDATED_HORA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraSalidaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaSalida is not null
        defaultReservaFiltering("horaSalida.specified=true", "horaSalida.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByHoraSalidaContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaSalida contains
        defaultReservaFiltering("horaSalida.contains=" + DEFAULT_HORA_SALIDA, "horaSalida.contains=" + UPDATED_HORA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByHoraSalidaNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where horaSalida does not contain
        defaultReservaFiltering("horaSalida.doesNotContain=" + UPDATED_HORA_SALIDA, "horaSalida.doesNotContain=" + DEFAULT_HORA_SALIDA);
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes equals to
        defaultReservaFiltering(
            "cantidadHuespedes.equals=" + DEFAULT_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.equals=" + UPDATED_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes in
        defaultReservaFiltering(
            "cantidadHuespedes.in=" + DEFAULT_CANTIDAD_HUESPEDES + "," + UPDATED_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.in=" + UPDATED_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes is not null
        defaultReservaFiltering("cantidadHuespedes.specified=true", "cantidadHuespedes.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes is greater than or equal to
        defaultReservaFiltering(
            "cantidadHuespedes.greaterThanOrEqual=" + DEFAULT_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.greaterThanOrEqual=" + UPDATED_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes is less than or equal to
        defaultReservaFiltering(
            "cantidadHuespedes.lessThanOrEqual=" + DEFAULT_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.lessThanOrEqual=" + SMALLER_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes is less than
        defaultReservaFiltering(
            "cantidadHuespedes.lessThan=" + UPDATED_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.lessThan=" + DEFAULT_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadHuespedesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadHuespedes is greater than
        defaultReservaFiltering(
            "cantidadHuespedes.greaterThan=" + SMALLER_CANTIDAD_HUESPEDES,
            "cantidadHuespedes.greaterThan=" + DEFAULT_CANTIDAD_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches equals to
        defaultReservaFiltering("cantidadNoches.equals=" + DEFAULT_CANTIDAD_NOCHES, "cantidadNoches.equals=" + UPDATED_CANTIDAD_NOCHES);
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches in
        defaultReservaFiltering(
            "cantidadNoches.in=" + DEFAULT_CANTIDAD_NOCHES + "," + UPDATED_CANTIDAD_NOCHES,
            "cantidadNoches.in=" + UPDATED_CANTIDAD_NOCHES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches is not null
        defaultReservaFiltering("cantidadNoches.specified=true", "cantidadNoches.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches is greater than or equal to
        defaultReservaFiltering(
            "cantidadNoches.greaterThanOrEqual=" + DEFAULT_CANTIDAD_NOCHES,
            "cantidadNoches.greaterThanOrEqual=" + UPDATED_CANTIDAD_NOCHES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches is less than or equal to
        defaultReservaFiltering(
            "cantidadNoches.lessThanOrEqual=" + DEFAULT_CANTIDAD_NOCHES,
            "cantidadNoches.lessThanOrEqual=" + SMALLER_CANTIDAD_NOCHES
        );
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches is less than
        defaultReservaFiltering("cantidadNoches.lessThan=" + UPDATED_CANTIDAD_NOCHES, "cantidadNoches.lessThan=" + DEFAULT_CANTIDAD_NOCHES);
    }

    @Test
    @Transactional
    void getAllReservasByCantidadNochesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where cantidadNoches is greater than
        defaultReservaFiltering(
            "cantidadNoches.greaterThan=" + SMALLER_CANTIDAD_NOCHES,
            "cantidadNoches.greaterThan=" + DEFAULT_CANTIDAD_NOCHES
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado equals to
        defaultReservaFiltering(
            "descuentoAplicado.equals=" + DEFAULT_DESCUENTO_APLICADO,
            "descuentoAplicado.equals=" + UPDATED_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado in
        defaultReservaFiltering(
            "descuentoAplicado.in=" + DEFAULT_DESCUENTO_APLICADO + "," + UPDATED_DESCUENTO_APLICADO,
            "descuentoAplicado.in=" + UPDATED_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado is not null
        defaultReservaFiltering("descuentoAplicado.specified=true", "descuentoAplicado.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado is greater than or equal to
        defaultReservaFiltering(
            "descuentoAplicado.greaterThanOrEqual=" + DEFAULT_DESCUENTO_APLICADO,
            "descuentoAplicado.greaterThanOrEqual=" + UPDATED_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado is less than or equal to
        defaultReservaFiltering(
            "descuentoAplicado.lessThanOrEqual=" + DEFAULT_DESCUENTO_APLICADO,
            "descuentoAplicado.lessThanOrEqual=" + SMALLER_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado is less than
        defaultReservaFiltering(
            "descuentoAplicado.lessThan=" + UPDATED_DESCUENTO_APLICADO,
            "descuentoAplicado.lessThan=" + DEFAULT_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByDescuentoAplicadoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where descuentoAplicado is greater than
        defaultReservaFiltering(
            "descuentoAplicado.greaterThan=" + SMALLER_DESCUENTO_APLICADO,
            "descuentoAplicado.greaterThan=" + DEFAULT_DESCUENTO_APLICADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal equals to
        defaultReservaFiltering("importeTotal.equals=" + DEFAULT_IMPORTE_TOTAL, "importeTotal.equals=" + UPDATED_IMPORTE_TOTAL);
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal in
        defaultReservaFiltering(
            "importeTotal.in=" + DEFAULT_IMPORTE_TOTAL + "," + UPDATED_IMPORTE_TOTAL,
            "importeTotal.in=" + UPDATED_IMPORTE_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal is not null
        defaultReservaFiltering("importeTotal.specified=true", "importeTotal.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal is greater than or equal to
        defaultReservaFiltering(
            "importeTotal.greaterThanOrEqual=" + DEFAULT_IMPORTE_TOTAL,
            "importeTotal.greaterThanOrEqual=" + UPDATED_IMPORTE_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal is less than or equal to
        defaultReservaFiltering(
            "importeTotal.lessThanOrEqual=" + DEFAULT_IMPORTE_TOTAL,
            "importeTotal.lessThanOrEqual=" + SMALLER_IMPORTE_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal is less than
        defaultReservaFiltering("importeTotal.lessThan=" + UPDATED_IMPORTE_TOTAL, "importeTotal.lessThan=" + DEFAULT_IMPORTE_TOTAL);
    }

    @Test
    @Transactional
    void getAllReservasByImporteTotalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where importeTotal is greater than
        defaultReservaFiltering("importeTotal.greaterThan=" + SMALLER_IMPORTE_TOTAL, "importeTotal.greaterThan=" + DEFAULT_IMPORTE_TOTAL);
    }

    @Test
    @Transactional
    void getAllReservasByEstadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where estado equals to
        defaultReservaFiltering("estado.equals=" + DEFAULT_ESTADO, "estado.equals=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllReservasByEstadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where estado in
        defaultReservaFiltering("estado.in=" + DEFAULT_ESTADO + "," + UPDATED_ESTADO, "estado.in=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllReservasByEstadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where estado is not null
        defaultReservaFiltering("estado.specified=true", "estado.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckInIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckIn equals to
        defaultReservaFiltering(
            "fechaHoraCheckIn.equals=" + DEFAULT_FECHA_HORA_CHECK_IN,
            "fechaHoraCheckIn.equals=" + UPDATED_FECHA_HORA_CHECK_IN
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckInIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckIn in
        defaultReservaFiltering(
            "fechaHoraCheckIn.in=" + DEFAULT_FECHA_HORA_CHECK_IN + "," + UPDATED_FECHA_HORA_CHECK_IN,
            "fechaHoraCheckIn.in=" + UPDATED_FECHA_HORA_CHECK_IN
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckInIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckIn is not null
        defaultReservaFiltering("fechaHoraCheckIn.specified=true", "fechaHoraCheckIn.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckOutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckOut equals to
        defaultReservaFiltering(
            "fechaHoraCheckOut.equals=" + DEFAULT_FECHA_HORA_CHECK_OUT,
            "fechaHoraCheckOut.equals=" + UPDATED_FECHA_HORA_CHECK_OUT
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckOutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckOut in
        defaultReservaFiltering(
            "fechaHoraCheckOut.in=" + DEFAULT_FECHA_HORA_CHECK_OUT + "," + UPDATED_FECHA_HORA_CHECK_OUT,
            "fechaHoraCheckOut.in=" + UPDATED_FECHA_HORA_CHECK_OUT
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaHoraCheckOutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaHoraCheckOut is not null
        defaultReservaFiltering("fechaHoraCheckOut.specified=true", "fechaHoraCheckOut.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio2DiasEnviadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio2DiasEnviado equals to
        defaultReservaFiltering(
            "recordatorio2DiasEnviado.equals=" + DEFAULT_RECORDATORIO_2_DIAS_ENVIADO,
            "recordatorio2DiasEnviado.equals=" + UPDATED_RECORDATORIO_2_DIAS_ENVIADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio2DiasEnviadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio2DiasEnviado in
        defaultReservaFiltering(
            "recordatorio2DiasEnviado.in=" + DEFAULT_RECORDATORIO_2_DIAS_ENVIADO + "," + UPDATED_RECORDATORIO_2_DIAS_ENVIADO,
            "recordatorio2DiasEnviado.in=" + UPDATED_RECORDATORIO_2_DIAS_ENVIADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio2DiasEnviadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio2DiasEnviado is not null
        defaultReservaFiltering("recordatorio2DiasEnviado.specified=true", "recordatorio2DiasEnviado.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio1DiaEnviadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio1DiaEnviado equals to
        defaultReservaFiltering(
            "recordatorio1DiaEnviado.equals=" + DEFAULT_RECORDATORIO_1_DIA_ENVIADO,
            "recordatorio1DiaEnviado.equals=" + UPDATED_RECORDATORIO_1_DIA_ENVIADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio1DiaEnviadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio1DiaEnviado in
        defaultReservaFiltering(
            "recordatorio1DiaEnviado.in=" + DEFAULT_RECORDATORIO_1_DIA_ENVIADO + "," + UPDATED_RECORDATORIO_1_DIA_ENVIADO,
            "recordatorio1DiaEnviado.in=" + UPDATED_RECORDATORIO_1_DIA_ENVIADO
        );
    }

    @Test
    @Transactional
    void getAllReservasByRecordatorio1DiaEnviadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where recordatorio1DiaEnviado is not null
        defaultReservaFiltering("recordatorio1DiaEnviado.specified=true", "recordatorio1DiaEnviado.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioCreacion equals to
        defaultReservaFiltering("usuarioCreacion.equals=" + DEFAULT_USUARIO_CREACION, "usuarioCreacion.equals=" + UPDATED_USUARIO_CREACION);
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioCreacion in
        defaultReservaFiltering(
            "usuarioCreacion.in=" + DEFAULT_USUARIO_CREACION + "," + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.in=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioCreacion is not null
        defaultReservaFiltering("usuarioCreacion.specified=true", "usuarioCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioCreacionContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioCreacion contains
        defaultReservaFiltering(
            "usuarioCreacion.contains=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.contains=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioCreacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioCreacion does not contain
        defaultReservaFiltering(
            "usuarioCreacion.doesNotContain=" + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.doesNotContain=" + DEFAULT_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaCreacion equals to
        defaultReservaFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllReservasByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaCreacion in
        defaultReservaFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaCreacion is not null
        defaultReservaFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioModificacion equals to
        defaultReservaFiltering(
            "usuarioModificacion.equals=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.equals=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioModificacion in
        defaultReservaFiltering(
            "usuarioModificacion.in=" + DEFAULT_USUARIO_MODIFICACION + "," + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.in=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioModificacion is not null
        defaultReservaFiltering("usuarioModificacion.specified=true", "usuarioModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioModificacionContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioModificacion contains
        defaultReservaFiltering(
            "usuarioModificacion.contains=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.contains=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioModificacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where usuarioModificacion does not contain
        defaultReservaFiltering(
            "usuarioModificacion.doesNotContain=" + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.doesNotContain=" + DEFAULT_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaModificacion equals to
        defaultReservaFiltering(
            "fechaModificacion.equals=" + DEFAULT_FECHA_MODIFICACION,
            "fechaModificacion.equals=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaModificacion in
        defaultReservaFiltering(
            "fechaModificacion.in=" + DEFAULT_FECHA_MODIFICACION + "," + UPDATED_FECHA_MODIFICACION,
            "fechaModificacion.in=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllReservasByFechaModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        // Get all the reservaList where fechaModificacion is not null
        defaultReservaFiltering("fechaModificacion.specified=true", "fechaModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllReservasByUsuarioIsEqualToSomething() throws Exception {
        Usuario usuario;
        if (TestUtil.findAll(em, Usuario.class).isEmpty()) {
            reservaRepository.saveAndFlush(reserva);
            usuario = UsuarioResourceIT.createEntity();
        } else {
            usuario = TestUtil.findAll(em, Usuario.class).getFirst();
        }
        em.persist(usuario);
        em.flush();
        reserva.setUsuario(usuario);
        reservaRepository.saveAndFlush(reserva);
        Long usuarioId = usuario.getId();
        // Get all the reservaList where usuario equals to usuarioId
        defaultReservaShouldBeFound("usuarioId.equals=" + usuarioId);

        // Get all the reservaList where usuario equals to (usuarioId + 1)
        defaultReservaShouldNotBeFound("usuarioId.equals=" + (usuarioId + 1));
    }

    @Test
    @Transactional
    void getAllReservasByHabitacionIsEqualToSomething() throws Exception {
        Habitacion habitacion;
        if (TestUtil.findAll(em, Habitacion.class).isEmpty()) {
            reservaRepository.saveAndFlush(reserva);
            habitacion = HabitacionResourceIT.createEntity();
        } else {
            habitacion = TestUtil.findAll(em, Habitacion.class).getFirst();
        }
        em.persist(habitacion);
        em.flush();
        reserva.setHabitacion(habitacion);
        reservaRepository.saveAndFlush(reserva);
        Long habitacionId = habitacion.getId();
        // Get all the reservaList where habitacion equals to habitacionId
        defaultReservaShouldBeFound("habitacionId.equals=" + habitacionId);

        // Get all the reservaList where habitacion equals to (habitacionId + 1)
        defaultReservaShouldNotBeFound("habitacionId.equals=" + (habitacionId + 1));
    }

    @Test
    @Transactional
    void getAllReservasByPromocionIsEqualToSomething() throws Exception {
        Promocion promocion;
        if (TestUtil.findAll(em, Promocion.class).isEmpty()) {
            reservaRepository.saveAndFlush(reserva);
            promocion = PromocionResourceIT.createEntity();
        } else {
            promocion = TestUtil.findAll(em, Promocion.class).getFirst();
        }
        em.persist(promocion);
        em.flush();
        reserva.setPromocion(promocion);
        reservaRepository.saveAndFlush(reserva);
        Long promocionId = promocion.getId();
        // Get all the reservaList where promocion equals to promocionId
        defaultReservaShouldBeFound("promocionId.equals=" + promocionId);

        // Get all the reservaList where promocion equals to (promocionId + 1)
        defaultReservaShouldNotBeFound("promocionId.equals=" + (promocionId + 1));
    }

    private void defaultReservaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultReservaShouldBeFound(shouldBeFound);
        defaultReservaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultReservaShouldBeFound(String filter) throws Exception {
        restReservaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reserva.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoReserva").value(hasItem(DEFAULT_CODIGO_RESERVA)))
            .andExpect(jsonPath("$.[*].fechaEntrada").value(hasItem(DEFAULT_FECHA_ENTRADA.toString())))
            .andExpect(jsonPath("$.[*].horaEntrada").value(hasItem(DEFAULT_HORA_ENTRADA)))
            .andExpect(jsonPath("$.[*].fechaSalida").value(hasItem(DEFAULT_FECHA_SALIDA.toString())))
            .andExpect(jsonPath("$.[*].horaSalida").value(hasItem(DEFAULT_HORA_SALIDA)))
            .andExpect(jsonPath("$.[*].cantidadHuespedes").value(hasItem(DEFAULT_CANTIDAD_HUESPEDES)))
            .andExpect(jsonPath("$.[*].cantidadNoches").value(hasItem(DEFAULT_CANTIDAD_NOCHES)))
            .andExpect(jsonPath("$.[*].descuentoAplicado").value(hasItem(sameNumber(DEFAULT_DESCUENTO_APLICADO))))
            .andExpect(jsonPath("$.[*].importeTotal").value(hasItem(sameNumber(DEFAULT_IMPORTE_TOTAL))))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].fechaHoraCheckIn").value(hasItem(DEFAULT_FECHA_HORA_CHECK_IN.toString())))
            .andExpect(jsonPath("$.[*].fechaHoraCheckOut").value(hasItem(DEFAULT_FECHA_HORA_CHECK_OUT.toString())))
            .andExpect(jsonPath("$.[*].recordatorio2DiasEnviado").value(hasItem(DEFAULT_RECORDATORIO_2_DIAS_ENVIADO)))
            .andExpect(jsonPath("$.[*].recordatorio1DiaEnviado").value(hasItem(DEFAULT_RECORDATORIO_1_DIA_ENVIADO)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));

        // Check, that the count call also returns 1
        restReservaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultReservaShouldNotBeFound(String filter) throws Exception {
        restReservaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restReservaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingReserva() throws Exception {
        // Get the reserva
        restReservaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReserva() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reserva
        Reserva updatedReserva = reservaRepository.findById(reserva.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReserva are not directly saved in db
        em.detach(updatedReserva);
        updatedReserva
            .codigoReserva(UPDATED_CODIGO_RESERVA)
            .fechaEntrada(UPDATED_FECHA_ENTRADA)
            .horaEntrada(UPDATED_HORA_ENTRADA)
            .fechaSalida(UPDATED_FECHA_SALIDA)
            .horaSalida(UPDATED_HORA_SALIDA)
            .cantidadHuespedes(UPDATED_CANTIDAD_HUESPEDES)
            .cantidadNoches(UPDATED_CANTIDAD_NOCHES)
            .descuentoAplicado(UPDATED_DESCUENTO_APLICADO)
            .importeTotal(UPDATED_IMPORTE_TOTAL)
            .estado(UPDATED_ESTADO)
            .fechaHoraCheckIn(UPDATED_FECHA_HORA_CHECK_IN)
            .fechaHoraCheckOut(UPDATED_FECHA_HORA_CHECK_OUT)
            .recordatorio2DiasEnviado(UPDATED_RECORDATORIO_2_DIAS_ENVIADO)
            .recordatorio1DiaEnviado(UPDATED_RECORDATORIO_1_DIA_ENVIADO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReservaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedReserva.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedReserva))
            )
            .andExpect(status().isOk());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReservaToMatchAllProperties(updatedReserva);
    }

    @Test
    @Transactional
    void putNonExistingReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(put(ENTITY_API_URL_ID, reserva.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isBadRequest());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reserva))
            )
            .andExpect(status().isBadRequest());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReservaWithPatch() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reserva using partial update
        Reserva partialUpdatedReserva = new Reserva();
        partialUpdatedReserva.setId(reserva.getId());

        partialUpdatedReserva
            .codigoReserva(UPDATED_CODIGO_RESERVA)
            .fechaEntrada(UPDATED_FECHA_ENTRADA)
            .horaEntrada(UPDATED_HORA_ENTRADA)
            .fechaSalida(UPDATED_FECHA_SALIDA)
            .cantidadNoches(UPDATED_CANTIDAD_NOCHES)
            .descuentoAplicado(UPDATED_DESCUENTO_APLICADO)
            .estado(UPDATED_ESTADO)
            .fechaHoraCheckIn(UPDATED_FECHA_HORA_CHECK_IN)
            .fechaHoraCheckOut(UPDATED_FECHA_HORA_CHECK_OUT)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReservaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReserva.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReserva))
            )
            .andExpect(status().isOk());

        // Validate the Reserva in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReservaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedReserva, reserva), getPersistedReserva(reserva));
    }

    @Test
    @Transactional
    void fullUpdateReservaWithPatch() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reserva using partial update
        Reserva partialUpdatedReserva = new Reserva();
        partialUpdatedReserva.setId(reserva.getId());

        partialUpdatedReserva
            .codigoReserva(UPDATED_CODIGO_RESERVA)
            .fechaEntrada(UPDATED_FECHA_ENTRADA)
            .horaEntrada(UPDATED_HORA_ENTRADA)
            .fechaSalida(UPDATED_FECHA_SALIDA)
            .horaSalida(UPDATED_HORA_SALIDA)
            .cantidadHuespedes(UPDATED_CANTIDAD_HUESPEDES)
            .cantidadNoches(UPDATED_CANTIDAD_NOCHES)
            .descuentoAplicado(UPDATED_DESCUENTO_APLICADO)
            .importeTotal(UPDATED_IMPORTE_TOTAL)
            .estado(UPDATED_ESTADO)
            .fechaHoraCheckIn(UPDATED_FECHA_HORA_CHECK_IN)
            .fechaHoraCheckOut(UPDATED_FECHA_HORA_CHECK_OUT)
            .recordatorio2DiasEnviado(UPDATED_RECORDATORIO_2_DIAS_ENVIADO)
            .recordatorio1DiaEnviado(UPDATED_RECORDATORIO_1_DIA_ENVIADO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restReservaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReserva.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReserva))
            )
            .andExpect(status().isOk());

        // Validate the Reserva in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReservaUpdatableFieldsEquals(partialUpdatedReserva, getPersistedReserva(partialUpdatedReserva));
    }

    @Test
    @Transactional
    void patchNonExistingReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reserva.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reserva))
            )
            .andExpect(status().isBadRequest());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reserva))
            )
            .andExpect(status().isBadRequest());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReserva() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reserva.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReservaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reserva)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Reserva in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReserva() throws Exception {
        // Initialize the database
        insertedReserva = reservaRepository.saveAndFlush(reserva);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the reserva
        restReservaMockMvc
            .perform(delete(ENTITY_API_URL_ID, reserva.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return reservaRepository.count();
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

    protected Reserva getPersistedReserva(Reserva reserva) {
        return reservaRepository.findById(reserva.getId()).orElseThrow();
    }

    protected void assertPersistedReservaToMatchAllProperties(Reserva expectedReserva) {
        assertReservaAllPropertiesEquals(expectedReserva, getPersistedReserva(expectedReserva));
    }

    protected void assertPersistedReservaToMatchUpdatableProperties(Reserva expectedReserva) {
        assertReservaAllUpdatablePropertiesEquals(expectedReserva, getPersistedReserva(expectedReserva));
    }
}
