package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.HabitacionAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.repository.HabitacionRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link HabitacionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class HabitacionResourceIT {

    private static final String DEFAULT_TIPO_HABITACION = "AAAAAAAAAA";
    private static final String UPDATED_TIPO_HABITACION = "BBBBBBBBBB";

    private static final String DEFAULT_NUMERO = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO = "BBBBBBBBBB";

    private static final Integer DEFAULT_CAPACIDAD = 1;
    private static final Integer UPDATED_CAPACIDAD = 2;
    private static final Integer SMALLER_CAPACIDAD = 1 - 1;

    private static final BigDecimal DEFAULT_PRECIO_POR_NOCHE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRECIO_POR_NOCHE = new BigDecimal(1);
    private static final BigDecimal SMALLER_PRECIO_POR_NOCHE = new BigDecimal(0 - 1);

    private static final EstadoHabitacion DEFAULT_ESTADO = EstadoHabitacion.DISPONIBLE;
    private static final EstadoHabitacion UPDATED_ESTADO = EstadoHabitacion.OCUPADA;

    private static final Instant DEFAULT_FECHA_FIN_LIMPIEZA = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_FIN_LIMPIEZA = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/habitacions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private HabitacionRepository habitacionRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restHabitacionMockMvc;

    private Habitacion habitacion;

    private Habitacion insertedHabitacion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Habitacion createEntity() {
        return new Habitacion()
            .tipoHabitacion(DEFAULT_TIPO_HABITACION)
            .numero(DEFAULT_NUMERO)
            .capacidad(DEFAULT_CAPACIDAD)
            .precioPorNoche(DEFAULT_PRECIO_POR_NOCHE)
            .estado(DEFAULT_ESTADO)
            .fechaFinLimpieza(DEFAULT_FECHA_FIN_LIMPIEZA)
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
    public static Habitacion createUpdatedEntity() {
        return new Habitacion()
            .tipoHabitacion(UPDATED_TIPO_HABITACION)
            .numero(UPDATED_NUMERO)
            .capacidad(UPDATED_CAPACIDAD)
            .precioPorNoche(UPDATED_PRECIO_POR_NOCHE)
            .estado(UPDATED_ESTADO)
            .fechaFinLimpieza(UPDATED_FECHA_FIN_LIMPIEZA)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        habitacion = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedHabitacion != null) {
            habitacionRepository.delete(insertedHabitacion);
            insertedHabitacion = null;
        }
    }

    @Test
    @Transactional
    void createHabitacion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Habitacion
        var returnedHabitacion = om.readValue(
            restHabitacionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Habitacion.class
        );

        // Validate the Habitacion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertHabitacionUpdatableFieldsEquals(returnedHabitacion, getPersistedHabitacion(returnedHabitacion));

        insertedHabitacion = returnedHabitacion;
    }

    @Test
    @Transactional
    void createHabitacionWithExistingId() throws Exception {
        // Create the Habitacion with an existing ID
        habitacion.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTipoHabitacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        habitacion.setTipoHabitacion(null);

        // Create the Habitacion, which fails.

        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNumeroIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        habitacion.setNumero(null);

        // Create the Habitacion, which fails.

        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCapacidadIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        habitacion.setCapacidad(null);

        // Create the Habitacion, which fails.

        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPrecioPorNocheIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        habitacion.setPrecioPorNoche(null);

        // Create the Habitacion, which fails.

        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        habitacion.setEstado(null);

        // Create the Habitacion, which fails.

        restHabitacionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllHabitacions() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(habitacion.getId().intValue())))
            .andExpect(jsonPath("$.[*].tipoHabitacion").value(hasItem(DEFAULT_TIPO_HABITACION)))
            .andExpect(jsonPath("$.[*].numero").value(hasItem(DEFAULT_NUMERO)))
            .andExpect(jsonPath("$.[*].capacidad").value(hasItem(DEFAULT_CAPACIDAD)))
            .andExpect(jsonPath("$.[*].precioPorNoche").value(hasItem(sameNumber(DEFAULT_PRECIO_POR_NOCHE))))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].fechaFinLimpieza").value(hasItem(DEFAULT_FECHA_FIN_LIMPIEZA.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @Test
    @Transactional
    void getHabitacion() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get the habitacion
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL_ID, habitacion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(habitacion.getId().intValue()))
            .andExpect(jsonPath("$.tipoHabitacion").value(DEFAULT_TIPO_HABITACION))
            .andExpect(jsonPath("$.numero").value(DEFAULT_NUMERO))
            .andExpect(jsonPath("$.capacidad").value(DEFAULT_CAPACIDAD))
            .andExpect(jsonPath("$.precioPorNoche").value(sameNumber(DEFAULT_PRECIO_POR_NOCHE)))
            .andExpect(jsonPath("$.estado").value(DEFAULT_ESTADO.toString()))
            .andExpect(jsonPath("$.fechaFinLimpieza").value(DEFAULT_FECHA_FIN_LIMPIEZA.toString()))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getHabitacionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        Long id = habitacion.getId();

        defaultHabitacionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultHabitacionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultHabitacionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllHabitacionsByTipoHabitacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where tipoHabitacion equals to
        defaultHabitacionFiltering("tipoHabitacion.equals=" + DEFAULT_TIPO_HABITACION, "tipoHabitacion.equals=" + UPDATED_TIPO_HABITACION);
    }

    @Test
    @Transactional
    void getAllHabitacionsByTipoHabitacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where tipoHabitacion in
        defaultHabitacionFiltering(
            "tipoHabitacion.in=" + DEFAULT_TIPO_HABITACION + "," + UPDATED_TIPO_HABITACION,
            "tipoHabitacion.in=" + UPDATED_TIPO_HABITACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByTipoHabitacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where tipoHabitacion is not null
        defaultHabitacionFiltering("tipoHabitacion.specified=true", "tipoHabitacion.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByTipoHabitacionContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where tipoHabitacion contains
        defaultHabitacionFiltering(
            "tipoHabitacion.contains=" + DEFAULT_TIPO_HABITACION,
            "tipoHabitacion.contains=" + UPDATED_TIPO_HABITACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByTipoHabitacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where tipoHabitacion does not contain
        defaultHabitacionFiltering(
            "tipoHabitacion.doesNotContain=" + UPDATED_TIPO_HABITACION,
            "tipoHabitacion.doesNotContain=" + DEFAULT_TIPO_HABITACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByNumeroIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where numero equals to
        defaultHabitacionFiltering("numero.equals=" + DEFAULT_NUMERO, "numero.equals=" + UPDATED_NUMERO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByNumeroIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where numero in
        defaultHabitacionFiltering("numero.in=" + DEFAULT_NUMERO + "," + UPDATED_NUMERO, "numero.in=" + UPDATED_NUMERO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByNumeroIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where numero is not null
        defaultHabitacionFiltering("numero.specified=true", "numero.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByNumeroContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where numero contains
        defaultHabitacionFiltering("numero.contains=" + DEFAULT_NUMERO, "numero.contains=" + UPDATED_NUMERO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByNumeroNotContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where numero does not contain
        defaultHabitacionFiltering("numero.doesNotContain=" + UPDATED_NUMERO, "numero.doesNotContain=" + DEFAULT_NUMERO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad equals to
        defaultHabitacionFiltering("capacidad.equals=" + DEFAULT_CAPACIDAD, "capacidad.equals=" + UPDATED_CAPACIDAD);
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad in
        defaultHabitacionFiltering("capacidad.in=" + DEFAULT_CAPACIDAD + "," + UPDATED_CAPACIDAD, "capacidad.in=" + UPDATED_CAPACIDAD);
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad is not null
        defaultHabitacionFiltering("capacidad.specified=true", "capacidad.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad is greater than or equal to
        defaultHabitacionFiltering(
            "capacidad.greaterThanOrEqual=" + DEFAULT_CAPACIDAD,
            "capacidad.greaterThanOrEqual=" + (DEFAULT_CAPACIDAD + 1)
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad is less than or equal to
        defaultHabitacionFiltering("capacidad.lessThanOrEqual=" + DEFAULT_CAPACIDAD, "capacidad.lessThanOrEqual=" + SMALLER_CAPACIDAD);
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad is less than
        defaultHabitacionFiltering("capacidad.lessThan=" + (DEFAULT_CAPACIDAD + 1), "capacidad.lessThan=" + DEFAULT_CAPACIDAD);
    }

    @Test
    @Transactional
    void getAllHabitacionsByCapacidadIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where capacidad is greater than
        defaultHabitacionFiltering("capacidad.greaterThan=" + SMALLER_CAPACIDAD, "capacidad.greaterThan=" + DEFAULT_CAPACIDAD);
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche equals to
        defaultHabitacionFiltering(
            "precioPorNoche.equals=" + DEFAULT_PRECIO_POR_NOCHE,
            "precioPorNoche.equals=" + UPDATED_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche in
        defaultHabitacionFiltering(
            "precioPorNoche.in=" + DEFAULT_PRECIO_POR_NOCHE + "," + UPDATED_PRECIO_POR_NOCHE,
            "precioPorNoche.in=" + UPDATED_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche is not null
        defaultHabitacionFiltering("precioPorNoche.specified=true", "precioPorNoche.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche is greater than or equal to
        defaultHabitacionFiltering(
            "precioPorNoche.greaterThanOrEqual=" + DEFAULT_PRECIO_POR_NOCHE,
            "precioPorNoche.greaterThanOrEqual=" + UPDATED_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche is less than or equal to
        defaultHabitacionFiltering(
            "precioPorNoche.lessThanOrEqual=" + DEFAULT_PRECIO_POR_NOCHE,
            "precioPorNoche.lessThanOrEqual=" + SMALLER_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche is less than
        defaultHabitacionFiltering(
            "precioPorNoche.lessThan=" + UPDATED_PRECIO_POR_NOCHE,
            "precioPorNoche.lessThan=" + DEFAULT_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByPrecioPorNocheIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where precioPorNoche is greater than
        defaultHabitacionFiltering(
            "precioPorNoche.greaterThan=" + SMALLER_PRECIO_POR_NOCHE,
            "precioPorNoche.greaterThan=" + DEFAULT_PRECIO_POR_NOCHE
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByEstadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where estado equals to
        defaultHabitacionFiltering("estado.equals=" + DEFAULT_ESTADO, "estado.equals=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByEstadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where estado in
        defaultHabitacionFiltering("estado.in=" + DEFAULT_ESTADO + "," + UPDATED_ESTADO, "estado.in=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllHabitacionsByEstadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where estado is not null
        defaultHabitacionFiltering("estado.specified=true", "estado.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaFinLimpiezaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaFinLimpieza equals to
        defaultHabitacionFiltering(
            "fechaFinLimpieza.equals=" + DEFAULT_FECHA_FIN_LIMPIEZA,
            "fechaFinLimpieza.equals=" + UPDATED_FECHA_FIN_LIMPIEZA
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaFinLimpiezaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaFinLimpieza in
        defaultHabitacionFiltering(
            "fechaFinLimpieza.in=" + DEFAULT_FECHA_FIN_LIMPIEZA + "," + UPDATED_FECHA_FIN_LIMPIEZA,
            "fechaFinLimpieza.in=" + UPDATED_FECHA_FIN_LIMPIEZA
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaFinLimpiezaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaFinLimpieza is not null
        defaultHabitacionFiltering("fechaFinLimpieza.specified=true", "fechaFinLimpieza.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioCreacion equals to
        defaultHabitacionFiltering(
            "usuarioCreacion.equals=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.equals=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioCreacion in
        defaultHabitacionFiltering(
            "usuarioCreacion.in=" + DEFAULT_USUARIO_CREACION + "," + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.in=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioCreacion is not null
        defaultHabitacionFiltering("usuarioCreacion.specified=true", "usuarioCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioCreacionContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioCreacion contains
        defaultHabitacionFiltering(
            "usuarioCreacion.contains=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.contains=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioCreacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioCreacion does not contain
        defaultHabitacionFiltering(
            "usuarioCreacion.doesNotContain=" + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.doesNotContain=" + DEFAULT_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaCreacion equals to
        defaultHabitacionFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaCreacion in
        defaultHabitacionFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaCreacion is not null
        defaultHabitacionFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioModificacion equals to
        defaultHabitacionFiltering(
            "usuarioModificacion.equals=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.equals=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioModificacion in
        defaultHabitacionFiltering(
            "usuarioModificacion.in=" + DEFAULT_USUARIO_MODIFICACION + "," + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.in=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioModificacion is not null
        defaultHabitacionFiltering("usuarioModificacion.specified=true", "usuarioModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioModificacionContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioModificacion contains
        defaultHabitacionFiltering(
            "usuarioModificacion.contains=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.contains=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByUsuarioModificacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where usuarioModificacion does not contain
        defaultHabitacionFiltering(
            "usuarioModificacion.doesNotContain=" + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.doesNotContain=" + DEFAULT_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaModificacion equals to
        defaultHabitacionFiltering(
            "fechaModificacion.equals=" + DEFAULT_FECHA_MODIFICACION,
            "fechaModificacion.equals=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaModificacion in
        defaultHabitacionFiltering(
            "fechaModificacion.in=" + DEFAULT_FECHA_MODIFICACION + "," + UPDATED_FECHA_MODIFICACION,
            "fechaModificacion.in=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllHabitacionsByFechaModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        // Get all the habitacionList where fechaModificacion is not null
        defaultHabitacionFiltering("fechaModificacion.specified=true", "fechaModificacion.specified=false");
    }

    private void defaultHabitacionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultHabitacionShouldBeFound(shouldBeFound);
        defaultHabitacionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultHabitacionShouldBeFound(String filter) throws Exception {
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(habitacion.getId().intValue())))
            .andExpect(jsonPath("$.[*].tipoHabitacion").value(hasItem(DEFAULT_TIPO_HABITACION)))
            .andExpect(jsonPath("$.[*].numero").value(hasItem(DEFAULT_NUMERO)))
            .andExpect(jsonPath("$.[*].capacidad").value(hasItem(DEFAULT_CAPACIDAD)))
            .andExpect(jsonPath("$.[*].precioPorNoche").value(hasItem(sameNumber(DEFAULT_PRECIO_POR_NOCHE))))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].fechaFinLimpieza").value(hasItem(DEFAULT_FECHA_FIN_LIMPIEZA.toString())))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));

        // Check, that the count call also returns 1
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultHabitacionShouldNotBeFound(String filter) throws Exception {
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restHabitacionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingHabitacion() throws Exception {
        // Get the habitacion
        restHabitacionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingHabitacion() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the habitacion
        Habitacion updatedHabitacion = habitacionRepository.findById(habitacion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedHabitacion are not directly saved in db
        em.detach(updatedHabitacion);
        updatedHabitacion
            .tipoHabitacion(UPDATED_TIPO_HABITACION)
            .numero(UPDATED_NUMERO)
            .capacidad(UPDATED_CAPACIDAD)
            .precioPorNoche(UPDATED_PRECIO_POR_NOCHE)
            .estado(UPDATED_ESTADO)
            .fechaFinLimpieza(UPDATED_FECHA_FIN_LIMPIEZA)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restHabitacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedHabitacion.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedHabitacion))
            )
            .andExpect(status().isOk());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedHabitacionToMatchAllProperties(updatedHabitacion);
    }

    @Test
    @Transactional
    void putNonExistingHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, habitacion.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(habitacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateHabitacionWithPatch() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the habitacion using partial update
        Habitacion partialUpdatedHabitacion = new Habitacion();
        partialUpdatedHabitacion.setId(habitacion.getId());

        partialUpdatedHabitacion.precioPorNoche(UPDATED_PRECIO_POR_NOCHE).usuarioCreacion(UPDATED_USUARIO_CREACION);

        restHabitacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHabitacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHabitacion))
            )
            .andExpect(status().isOk());

        // Validate the Habitacion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHabitacionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedHabitacion, habitacion),
            getPersistedHabitacion(habitacion)
        );
    }

    @Test
    @Transactional
    void fullUpdateHabitacionWithPatch() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the habitacion using partial update
        Habitacion partialUpdatedHabitacion = new Habitacion();
        partialUpdatedHabitacion.setId(habitacion.getId());

        partialUpdatedHabitacion
            .tipoHabitacion(UPDATED_TIPO_HABITACION)
            .numero(UPDATED_NUMERO)
            .capacidad(UPDATED_CAPACIDAD)
            .precioPorNoche(UPDATED_PRECIO_POR_NOCHE)
            .estado(UPDATED_ESTADO)
            .fechaFinLimpieza(UPDATED_FECHA_FIN_LIMPIEZA)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restHabitacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHabitacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHabitacion))
            )
            .andExpect(status().isOk());

        // Validate the Habitacion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHabitacionUpdatableFieldsEquals(partialUpdatedHabitacion, getPersistedHabitacion(partialUpdatedHabitacion));
    }

    @Test
    @Transactional
    void patchNonExistingHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, habitacion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(habitacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(habitacion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamHabitacion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        habitacion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHabitacionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(habitacion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Habitacion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteHabitacion() throws Exception {
        // Initialize the database
        insertedHabitacion = habitacionRepository.saveAndFlush(habitacion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the habitacion
        restHabitacionMockMvc
            .perform(delete(ENTITY_API_URL_ID, habitacion.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return habitacionRepository.count();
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

    protected Habitacion getPersistedHabitacion(Habitacion habitacion) {
        return habitacionRepository.findById(habitacion.getId()).orElseThrow();
    }

    protected void assertPersistedHabitacionToMatchAllProperties(Habitacion expectedHabitacion) {
        assertHabitacionAllPropertiesEquals(expectedHabitacion, getPersistedHabitacion(expectedHabitacion));
    }

    protected void assertPersistedHabitacionToMatchUpdatableProperties(Habitacion expectedHabitacion) {
        assertHabitacionAllUpdatablePropertiesEquals(expectedHabitacion, getPersistedHabitacion(expectedHabitacion));
    }
}
