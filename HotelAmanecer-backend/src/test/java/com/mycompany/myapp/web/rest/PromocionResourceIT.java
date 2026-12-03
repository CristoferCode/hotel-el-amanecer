package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.PromocionAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Promocion;
import com.mycompany.myapp.domain.enumeration.CategoriaPromocion;
import com.mycompany.myapp.domain.enumeration.TipoDescuento;
import com.mycompany.myapp.repository.PromocionRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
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
 * Integration tests for the {@link PromocionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PromocionResourceIT {

    private static final String DEFAULT_CODIGO_PROMOCION = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_PROMOCION = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPCION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPCION = "BBBBBBBBBB";

    private static final CategoriaPromocion DEFAULT_CATEGORIA = CategoriaPromocion.GENERAL_CUPON;
    private static final CategoriaPromocion UPDATED_CATEGORIA = CategoriaPromocion.TEMPORADA;

    private static final TipoDescuento DEFAULT_TIPO_DESCUENTO = TipoDescuento.PORCENTAJE;
    private static final TipoDescuento UPDATED_TIPO_DESCUENTO = TipoDescuento.MONTO_FIJO;

    private static final BigDecimal DEFAULT_VALOR_DESCUENTO = new BigDecimal(0);
    private static final BigDecimal UPDATED_VALOR_DESCUENTO = new BigDecimal(1);
    private static final BigDecimal SMALLER_VALOR_DESCUENTO = new BigDecimal(0 - 1);

    private static final Integer DEFAULT_MIN_NOCHES = 1;
    private static final Integer UPDATED_MIN_NOCHES = 2;
    private static final Integer SMALLER_MIN_NOCHES = 1 - 1;

    private static final Integer DEFAULT_MIN_HUESPEDES = 1;
    private static final Integer UPDATED_MIN_HUESPEDES = 2;
    private static final Integer SMALLER_MIN_HUESPEDES = 1 - 1;

    private static final LocalDate DEFAULT_FECHA_INICIO = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA_INICIO = LocalDate.parse("2026-11-24");
    private static final LocalDate SMALLER_FECHA_INICIO = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_FECHA_FIN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA_FIN = LocalDate.parse("2026-11-24");
    private static final LocalDate SMALLER_FECHA_FIN = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_ACTIVO = false;
    private static final Boolean UPDATED_ACTIVO = true;

    private static final String DEFAULT_USUARIO_CREACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_CREACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_CREACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_CREACION = Instant.ofEpochMilli(1795496909331L);

    private static final String DEFAULT_USUARIO_MODIFICACION = "AAAAAAAAAA";
    private static final String UPDATED_USUARIO_MODIFICACION = "BBBBBBBBBB";

    private static final Instant DEFAULT_FECHA_MODIFICACION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_FECHA_MODIFICACION = Instant.ofEpochMilli(1795496909331L);

    private static final String ENTITY_API_URL = "/api/promocions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PromocionRepository promocionRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPromocionMockMvc;

    private Promocion promocion;

    private Promocion insertedPromocion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Promocion createEntity() {
        return new Promocion()
            .codigoPromocion(DEFAULT_CODIGO_PROMOCION)
            .descripcion(DEFAULT_DESCRIPCION)
            .categoria(DEFAULT_CATEGORIA)
            .tipoDescuento(DEFAULT_TIPO_DESCUENTO)
            .valorDescuento(DEFAULT_VALOR_DESCUENTO)
            .minNoches(DEFAULT_MIN_NOCHES)
            .minHuespedes(DEFAULT_MIN_HUESPEDES)
            .fechaInicio(DEFAULT_FECHA_INICIO)
            .fechaFin(DEFAULT_FECHA_FIN)
            .activo(DEFAULT_ACTIVO)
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
    public static Promocion createUpdatedEntity() {
        return new Promocion()
            .codigoPromocion(UPDATED_CODIGO_PROMOCION)
            .descripcion(UPDATED_DESCRIPCION)
            .categoria(UPDATED_CATEGORIA)
            .tipoDescuento(UPDATED_TIPO_DESCUENTO)
            .valorDescuento(UPDATED_VALOR_DESCUENTO)
            .minNoches(UPDATED_MIN_NOCHES)
            .minHuespedes(UPDATED_MIN_HUESPEDES)
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaFin(UPDATED_FECHA_FIN)
            .activo(UPDATED_ACTIVO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);
    }

    @BeforeEach
    void initTest() {
        promocion = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPromocion != null) {
            promocionRepository.delete(insertedPromocion);
            insertedPromocion = null;
        }
    }

    @Test
    @Transactional
    void createPromocion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Promocion
        var returnedPromocion = om.readValue(
            restPromocionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Promocion.class
        );

        // Validate the Promocion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertPromocionUpdatableFieldsEquals(returnedPromocion, getPersistedPromocion(returnedPromocion));

        insertedPromocion = returnedPromocion;
    }

    @Test
    @Transactional
    void createPromocionWithExistingId() throws Exception {
        // Create the Promocion with an existing ID
        promocion.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoPromocionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setCodigoPromocion(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDescripcionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setDescripcion(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCategoriaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setCategoria(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTipoDescuentoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setTipoDescuento(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkValorDescuentoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setValorDescuento(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaInicioIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setFechaInicio(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFechaFinIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setFechaFin(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkActivoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        promocion.setActivo(null);

        // Create the Promocion, which fails.

        restPromocionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPromocions() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(promocion.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoPromocion").value(hasItem(DEFAULT_CODIGO_PROMOCION)))
            .andExpect(jsonPath("$.[*].descripcion").value(hasItem(DEFAULT_DESCRIPCION)))
            .andExpect(jsonPath("$.[*].categoria").value(hasItem(DEFAULT_CATEGORIA.toString())))
            .andExpect(jsonPath("$.[*].tipoDescuento").value(hasItem(DEFAULT_TIPO_DESCUENTO.toString())))
            .andExpect(jsonPath("$.[*].valorDescuento").value(hasItem(sameNumber(DEFAULT_VALOR_DESCUENTO))))
            .andExpect(jsonPath("$.[*].minNoches").value(hasItem(DEFAULT_MIN_NOCHES)))
            .andExpect(jsonPath("$.[*].minHuespedes").value(hasItem(DEFAULT_MIN_HUESPEDES)))
            .andExpect(jsonPath("$.[*].fechaInicio").value(hasItem(DEFAULT_FECHA_INICIO.toString())))
            .andExpect(jsonPath("$.[*].fechaFin").value(hasItem(DEFAULT_FECHA_FIN.toString())))
            .andExpect(jsonPath("$.[*].activo").value(hasItem(DEFAULT_ACTIVO)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));
    }

    @Test
    @Transactional
    void getPromocion() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get the promocion
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL_ID, promocion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(promocion.getId().intValue()))
            .andExpect(jsonPath("$.codigoPromocion").value(DEFAULT_CODIGO_PROMOCION))
            .andExpect(jsonPath("$.descripcion").value(DEFAULT_DESCRIPCION))
            .andExpect(jsonPath("$.categoria").value(DEFAULT_CATEGORIA.toString()))
            .andExpect(jsonPath("$.tipoDescuento").value(DEFAULT_TIPO_DESCUENTO.toString()))
            .andExpect(jsonPath("$.valorDescuento").value(sameNumber(DEFAULT_VALOR_DESCUENTO)))
            .andExpect(jsonPath("$.minNoches").value(DEFAULT_MIN_NOCHES))
            .andExpect(jsonPath("$.minHuespedes").value(DEFAULT_MIN_HUESPEDES))
            .andExpect(jsonPath("$.fechaInicio").value(DEFAULT_FECHA_INICIO.toString()))
            .andExpect(jsonPath("$.fechaFin").value(DEFAULT_FECHA_FIN.toString()))
            .andExpect(jsonPath("$.activo").value(DEFAULT_ACTIVO))
            .andExpect(jsonPath("$.usuarioCreacion").value(DEFAULT_USUARIO_CREACION))
            .andExpect(jsonPath("$.fechaCreacion").value(DEFAULT_FECHA_CREACION.toString()))
            .andExpect(jsonPath("$.usuarioModificacion").value(DEFAULT_USUARIO_MODIFICACION))
            .andExpect(jsonPath("$.fechaModificacion").value(DEFAULT_FECHA_MODIFICACION.toString()));
    }

    @Test
    @Transactional
    void getPromocionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        Long id = promocion.getId();

        defaultPromocionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPromocionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPromocionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPromocionsByCodigoPromocionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where codigoPromocion equals to
        defaultPromocionFiltering(
            "codigoPromocion.equals=" + DEFAULT_CODIGO_PROMOCION,
            "codigoPromocion.equals=" + UPDATED_CODIGO_PROMOCION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByCodigoPromocionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where codigoPromocion in
        defaultPromocionFiltering(
            "codigoPromocion.in=" + DEFAULT_CODIGO_PROMOCION + "," + UPDATED_CODIGO_PROMOCION,
            "codigoPromocion.in=" + UPDATED_CODIGO_PROMOCION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByCodigoPromocionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where codigoPromocion is not null
        defaultPromocionFiltering("codigoPromocion.specified=true", "codigoPromocion.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByCodigoPromocionContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where codigoPromocion contains
        defaultPromocionFiltering(
            "codigoPromocion.contains=" + DEFAULT_CODIGO_PROMOCION,
            "codigoPromocion.contains=" + UPDATED_CODIGO_PROMOCION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByCodigoPromocionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where codigoPromocion does not contain
        defaultPromocionFiltering(
            "codigoPromocion.doesNotContain=" + UPDATED_CODIGO_PROMOCION,
            "codigoPromocion.doesNotContain=" + DEFAULT_CODIGO_PROMOCION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByDescripcionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where descripcion equals to
        defaultPromocionFiltering("descripcion.equals=" + DEFAULT_DESCRIPCION, "descripcion.equals=" + UPDATED_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllPromocionsByDescripcionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where descripcion in
        defaultPromocionFiltering(
            "descripcion.in=" + DEFAULT_DESCRIPCION + "," + UPDATED_DESCRIPCION,
            "descripcion.in=" + UPDATED_DESCRIPCION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByDescripcionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where descripcion is not null
        defaultPromocionFiltering("descripcion.specified=true", "descripcion.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByDescripcionContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where descripcion contains
        defaultPromocionFiltering("descripcion.contains=" + DEFAULT_DESCRIPCION, "descripcion.contains=" + UPDATED_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllPromocionsByDescripcionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where descripcion does not contain
        defaultPromocionFiltering("descripcion.doesNotContain=" + UPDATED_DESCRIPCION, "descripcion.doesNotContain=" + DEFAULT_DESCRIPCION);
    }

    @Test
    @Transactional
    void getAllPromocionsByCategoriaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where categoria equals to
        defaultPromocionFiltering("categoria.equals=" + DEFAULT_CATEGORIA, "categoria.equals=" + UPDATED_CATEGORIA);
    }

    @Test
    @Transactional
    void getAllPromocionsByCategoriaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where categoria in
        defaultPromocionFiltering("categoria.in=" + DEFAULT_CATEGORIA + "," + UPDATED_CATEGORIA, "categoria.in=" + UPDATED_CATEGORIA);
    }

    @Test
    @Transactional
    void getAllPromocionsByCategoriaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where categoria is not null
        defaultPromocionFiltering("categoria.specified=true", "categoria.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByTipoDescuentoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where tipoDescuento equals to
        defaultPromocionFiltering("tipoDescuento.equals=" + DEFAULT_TIPO_DESCUENTO, "tipoDescuento.equals=" + UPDATED_TIPO_DESCUENTO);
    }

    @Test
    @Transactional
    void getAllPromocionsByTipoDescuentoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where tipoDescuento in
        defaultPromocionFiltering(
            "tipoDescuento.in=" + DEFAULT_TIPO_DESCUENTO + "," + UPDATED_TIPO_DESCUENTO,
            "tipoDescuento.in=" + UPDATED_TIPO_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByTipoDescuentoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where tipoDescuento is not null
        defaultPromocionFiltering("tipoDescuento.specified=true", "tipoDescuento.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento equals to
        defaultPromocionFiltering("valorDescuento.equals=" + DEFAULT_VALOR_DESCUENTO, "valorDescuento.equals=" + UPDATED_VALOR_DESCUENTO);
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento in
        defaultPromocionFiltering(
            "valorDescuento.in=" + DEFAULT_VALOR_DESCUENTO + "," + UPDATED_VALOR_DESCUENTO,
            "valorDescuento.in=" + UPDATED_VALOR_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento is not null
        defaultPromocionFiltering("valorDescuento.specified=true", "valorDescuento.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento is greater than or equal to
        defaultPromocionFiltering(
            "valorDescuento.greaterThanOrEqual=" + DEFAULT_VALOR_DESCUENTO,
            "valorDescuento.greaterThanOrEqual=" + UPDATED_VALOR_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento is less than or equal to
        defaultPromocionFiltering(
            "valorDescuento.lessThanOrEqual=" + DEFAULT_VALOR_DESCUENTO,
            "valorDescuento.lessThanOrEqual=" + SMALLER_VALOR_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento is less than
        defaultPromocionFiltering(
            "valorDescuento.lessThan=" + UPDATED_VALOR_DESCUENTO,
            "valorDescuento.lessThan=" + DEFAULT_VALOR_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByValorDescuentoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where valorDescuento is greater than
        defaultPromocionFiltering(
            "valorDescuento.greaterThan=" + SMALLER_VALOR_DESCUENTO,
            "valorDescuento.greaterThan=" + DEFAULT_VALOR_DESCUENTO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches equals to
        defaultPromocionFiltering("minNoches.equals=" + DEFAULT_MIN_NOCHES, "minNoches.equals=" + UPDATED_MIN_NOCHES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches in
        defaultPromocionFiltering("minNoches.in=" + DEFAULT_MIN_NOCHES + "," + UPDATED_MIN_NOCHES, "minNoches.in=" + UPDATED_MIN_NOCHES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches is not null
        defaultPromocionFiltering("minNoches.specified=true", "minNoches.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches is greater than or equal to
        defaultPromocionFiltering(
            "minNoches.greaterThanOrEqual=" + DEFAULT_MIN_NOCHES,
            "minNoches.greaterThanOrEqual=" + UPDATED_MIN_NOCHES
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches is less than or equal to
        defaultPromocionFiltering("minNoches.lessThanOrEqual=" + DEFAULT_MIN_NOCHES, "minNoches.lessThanOrEqual=" + SMALLER_MIN_NOCHES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches is less than
        defaultPromocionFiltering("minNoches.lessThan=" + UPDATED_MIN_NOCHES, "minNoches.lessThan=" + DEFAULT_MIN_NOCHES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinNochesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minNoches is greater than
        defaultPromocionFiltering("minNoches.greaterThan=" + SMALLER_MIN_NOCHES, "minNoches.greaterThan=" + DEFAULT_MIN_NOCHES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes equals to
        defaultPromocionFiltering("minHuespedes.equals=" + DEFAULT_MIN_HUESPEDES, "minHuespedes.equals=" + UPDATED_MIN_HUESPEDES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes in
        defaultPromocionFiltering(
            "minHuespedes.in=" + DEFAULT_MIN_HUESPEDES + "," + UPDATED_MIN_HUESPEDES,
            "minHuespedes.in=" + UPDATED_MIN_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes is not null
        defaultPromocionFiltering("minHuespedes.specified=true", "minHuespedes.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes is greater than or equal to
        defaultPromocionFiltering(
            "minHuespedes.greaterThanOrEqual=" + DEFAULT_MIN_HUESPEDES,
            "minHuespedes.greaterThanOrEqual=" + UPDATED_MIN_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes is less than or equal to
        defaultPromocionFiltering(
            "minHuespedes.lessThanOrEqual=" + DEFAULT_MIN_HUESPEDES,
            "minHuespedes.lessThanOrEqual=" + SMALLER_MIN_HUESPEDES
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes is less than
        defaultPromocionFiltering("minHuespedes.lessThan=" + UPDATED_MIN_HUESPEDES, "minHuespedes.lessThan=" + DEFAULT_MIN_HUESPEDES);
    }

    @Test
    @Transactional
    void getAllPromocionsByMinHuespedesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where minHuespedes is greater than
        defaultPromocionFiltering("minHuespedes.greaterThan=" + SMALLER_MIN_HUESPEDES, "minHuespedes.greaterThan=" + DEFAULT_MIN_HUESPEDES);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio equals to
        defaultPromocionFiltering("fechaInicio.equals=" + DEFAULT_FECHA_INICIO, "fechaInicio.equals=" + UPDATED_FECHA_INICIO);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio in
        defaultPromocionFiltering(
            "fechaInicio.in=" + DEFAULT_FECHA_INICIO + "," + UPDATED_FECHA_INICIO,
            "fechaInicio.in=" + UPDATED_FECHA_INICIO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio is not null
        defaultPromocionFiltering("fechaInicio.specified=true", "fechaInicio.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio is greater than or equal to
        defaultPromocionFiltering(
            "fechaInicio.greaterThanOrEqual=" + DEFAULT_FECHA_INICIO,
            "fechaInicio.greaterThanOrEqual=" + UPDATED_FECHA_INICIO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio is less than or equal to
        defaultPromocionFiltering(
            "fechaInicio.lessThanOrEqual=" + DEFAULT_FECHA_INICIO,
            "fechaInicio.lessThanOrEqual=" + SMALLER_FECHA_INICIO
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio is less than
        defaultPromocionFiltering("fechaInicio.lessThan=" + UPDATED_FECHA_INICIO, "fechaInicio.lessThan=" + DEFAULT_FECHA_INICIO);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaInicioIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaInicio is greater than
        defaultPromocionFiltering("fechaInicio.greaterThan=" + SMALLER_FECHA_INICIO, "fechaInicio.greaterThan=" + DEFAULT_FECHA_INICIO);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin equals to
        defaultPromocionFiltering("fechaFin.equals=" + DEFAULT_FECHA_FIN, "fechaFin.equals=" + UPDATED_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin in
        defaultPromocionFiltering("fechaFin.in=" + DEFAULT_FECHA_FIN + "," + UPDATED_FECHA_FIN, "fechaFin.in=" + UPDATED_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin is not null
        defaultPromocionFiltering("fechaFin.specified=true", "fechaFin.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin is greater than or equal to
        defaultPromocionFiltering("fechaFin.greaterThanOrEqual=" + DEFAULT_FECHA_FIN, "fechaFin.greaterThanOrEqual=" + UPDATED_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin is less than or equal to
        defaultPromocionFiltering("fechaFin.lessThanOrEqual=" + DEFAULT_FECHA_FIN, "fechaFin.lessThanOrEqual=" + SMALLER_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin is less than
        defaultPromocionFiltering("fechaFin.lessThan=" + UPDATED_FECHA_FIN, "fechaFin.lessThan=" + DEFAULT_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaFinIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaFin is greater than
        defaultPromocionFiltering("fechaFin.greaterThan=" + SMALLER_FECHA_FIN, "fechaFin.greaterThan=" + DEFAULT_FECHA_FIN);
    }

    @Test
    @Transactional
    void getAllPromocionsByActivoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where activo equals to
        defaultPromocionFiltering("activo.equals=" + DEFAULT_ACTIVO, "activo.equals=" + UPDATED_ACTIVO);
    }

    @Test
    @Transactional
    void getAllPromocionsByActivoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where activo in
        defaultPromocionFiltering("activo.in=" + DEFAULT_ACTIVO + "," + UPDATED_ACTIVO, "activo.in=" + UPDATED_ACTIVO);
    }

    @Test
    @Transactional
    void getAllPromocionsByActivoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where activo is not null
        defaultPromocionFiltering("activo.specified=true", "activo.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioCreacion equals to
        defaultPromocionFiltering(
            "usuarioCreacion.equals=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.equals=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioCreacion in
        defaultPromocionFiltering(
            "usuarioCreacion.in=" + DEFAULT_USUARIO_CREACION + "," + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.in=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioCreacion is not null
        defaultPromocionFiltering("usuarioCreacion.specified=true", "usuarioCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioCreacionContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioCreacion contains
        defaultPromocionFiltering(
            "usuarioCreacion.contains=" + DEFAULT_USUARIO_CREACION,
            "usuarioCreacion.contains=" + UPDATED_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioCreacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioCreacion does not contain
        defaultPromocionFiltering(
            "usuarioCreacion.doesNotContain=" + UPDATED_USUARIO_CREACION,
            "usuarioCreacion.doesNotContain=" + DEFAULT_USUARIO_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaCreacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaCreacion equals to
        defaultPromocionFiltering("fechaCreacion.equals=" + DEFAULT_FECHA_CREACION, "fechaCreacion.equals=" + UPDATED_FECHA_CREACION);
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaCreacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaCreacion in
        defaultPromocionFiltering(
            "fechaCreacion.in=" + DEFAULT_FECHA_CREACION + "," + UPDATED_FECHA_CREACION,
            "fechaCreacion.in=" + UPDATED_FECHA_CREACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaCreacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaCreacion is not null
        defaultPromocionFiltering("fechaCreacion.specified=true", "fechaCreacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioModificacion equals to
        defaultPromocionFiltering(
            "usuarioModificacion.equals=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.equals=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioModificacion in
        defaultPromocionFiltering(
            "usuarioModificacion.in=" + DEFAULT_USUARIO_MODIFICACION + "," + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.in=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioModificacion is not null
        defaultPromocionFiltering("usuarioModificacion.specified=true", "usuarioModificacion.specified=false");
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioModificacionContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioModificacion contains
        defaultPromocionFiltering(
            "usuarioModificacion.contains=" + DEFAULT_USUARIO_MODIFICACION,
            "usuarioModificacion.contains=" + UPDATED_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByUsuarioModificacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where usuarioModificacion does not contain
        defaultPromocionFiltering(
            "usuarioModificacion.doesNotContain=" + UPDATED_USUARIO_MODIFICACION,
            "usuarioModificacion.doesNotContain=" + DEFAULT_USUARIO_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaModificacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaModificacion equals to
        defaultPromocionFiltering(
            "fechaModificacion.equals=" + DEFAULT_FECHA_MODIFICACION,
            "fechaModificacion.equals=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaModificacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaModificacion in
        defaultPromocionFiltering(
            "fechaModificacion.in=" + DEFAULT_FECHA_MODIFICACION + "," + UPDATED_FECHA_MODIFICACION,
            "fechaModificacion.in=" + UPDATED_FECHA_MODIFICACION
        );
    }

    @Test
    @Transactional
    void getAllPromocionsByFechaModificacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        // Get all the promocionList where fechaModificacion is not null
        defaultPromocionFiltering("fechaModificacion.specified=true", "fechaModificacion.specified=false");
    }

    private void defaultPromocionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPromocionShouldBeFound(shouldBeFound);
        defaultPromocionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPromocionShouldBeFound(String filter) throws Exception {
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(promocion.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoPromocion").value(hasItem(DEFAULT_CODIGO_PROMOCION)))
            .andExpect(jsonPath("$.[*].descripcion").value(hasItem(DEFAULT_DESCRIPCION)))
            .andExpect(jsonPath("$.[*].categoria").value(hasItem(DEFAULT_CATEGORIA.toString())))
            .andExpect(jsonPath("$.[*].tipoDescuento").value(hasItem(DEFAULT_TIPO_DESCUENTO.toString())))
            .andExpect(jsonPath("$.[*].valorDescuento").value(hasItem(sameNumber(DEFAULT_VALOR_DESCUENTO))))
            .andExpect(jsonPath("$.[*].minNoches").value(hasItem(DEFAULT_MIN_NOCHES)))
            .andExpect(jsonPath("$.[*].minHuespedes").value(hasItem(DEFAULT_MIN_HUESPEDES)))
            .andExpect(jsonPath("$.[*].fechaInicio").value(hasItem(DEFAULT_FECHA_INICIO.toString())))
            .andExpect(jsonPath("$.[*].fechaFin").value(hasItem(DEFAULT_FECHA_FIN.toString())))
            .andExpect(jsonPath("$.[*].activo").value(hasItem(DEFAULT_ACTIVO)))
            .andExpect(jsonPath("$.[*].usuarioCreacion").value(hasItem(DEFAULT_USUARIO_CREACION)))
            .andExpect(jsonPath("$.[*].fechaCreacion").value(hasItem(DEFAULT_FECHA_CREACION.toString())))
            .andExpect(jsonPath("$.[*].usuarioModificacion").value(hasItem(DEFAULT_USUARIO_MODIFICACION)))
            .andExpect(jsonPath("$.[*].fechaModificacion").value(hasItem(DEFAULT_FECHA_MODIFICACION.toString())));

        // Check, that the count call also returns 1
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPromocionShouldNotBeFound(String filter) throws Exception {
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPromocionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPromocion() throws Exception {
        // Get the promocion
        restPromocionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPromocion() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the promocion
        Promocion updatedPromocion = promocionRepository.findById(promocion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPromocion are not directly saved in db
        em.detach(updatedPromocion);
        updatedPromocion
            .codigoPromocion(UPDATED_CODIGO_PROMOCION)
            .descripcion(UPDATED_DESCRIPCION)
            .categoria(UPDATED_CATEGORIA)
            .tipoDescuento(UPDATED_TIPO_DESCUENTO)
            .valorDescuento(UPDATED_VALOR_DESCUENTO)
            .minNoches(UPDATED_MIN_NOCHES)
            .minHuespedes(UPDATED_MIN_HUESPEDES)
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaFin(UPDATED_FECHA_FIN)
            .activo(UPDATED_ACTIVO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restPromocionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedPromocion.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedPromocion))
            )
            .andExpect(status().isOk());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPromocionToMatchAllProperties(updatedPromocion);
    }

    @Test
    @Transactional
    void putNonExistingPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, promocion.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(promocion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePromocionWithPatch() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the promocion using partial update
        Promocion partialUpdatedPromocion = new Promocion();
        partialUpdatedPromocion.setId(promocion.getId());

        partialUpdatedPromocion
            .categoria(UPDATED_CATEGORIA)
            .tipoDescuento(UPDATED_TIPO_DESCUENTO)
            .valorDescuento(UPDATED_VALOR_DESCUENTO)
            .minHuespedes(UPDATED_MIN_HUESPEDES)
            .fechaFin(UPDATED_FECHA_FIN)
            .activo(UPDATED_ACTIVO)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION);

        restPromocionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPromocion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPromocion))
            )
            .andExpect(status().isOk());

        // Validate the Promocion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPromocionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPromocion, promocion),
            getPersistedPromocion(promocion)
        );
    }

    @Test
    @Transactional
    void fullUpdatePromocionWithPatch() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the promocion using partial update
        Promocion partialUpdatedPromocion = new Promocion();
        partialUpdatedPromocion.setId(promocion.getId());

        partialUpdatedPromocion
            .codigoPromocion(UPDATED_CODIGO_PROMOCION)
            .descripcion(UPDATED_DESCRIPCION)
            .categoria(UPDATED_CATEGORIA)
            .tipoDescuento(UPDATED_TIPO_DESCUENTO)
            .valorDescuento(UPDATED_VALOR_DESCUENTO)
            .minNoches(UPDATED_MIN_NOCHES)
            .minHuespedes(UPDATED_MIN_HUESPEDES)
            .fechaInicio(UPDATED_FECHA_INICIO)
            .fechaFin(UPDATED_FECHA_FIN)
            .activo(UPDATED_ACTIVO)
            .usuarioCreacion(UPDATED_USUARIO_CREACION)
            .fechaCreacion(UPDATED_FECHA_CREACION)
            .usuarioModificacion(UPDATED_USUARIO_MODIFICACION)
            .fechaModificacion(UPDATED_FECHA_MODIFICACION);

        restPromocionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPromocion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPromocion))
            )
            .andExpect(status().isOk());

        // Validate the Promocion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPromocionUpdatableFieldsEquals(partialUpdatedPromocion, getPersistedPromocion(partialUpdatedPromocion));
    }

    @Test
    @Transactional
    void patchNonExistingPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, promocion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(promocion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(promocion))
            )
            .andExpect(status().isBadRequest());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPromocion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        promocion.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPromocionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(promocion)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Promocion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePromocion() throws Exception {
        // Initialize the database
        insertedPromocion = promocionRepository.saveAndFlush(promocion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the promocion
        restPromocionMockMvc
            .perform(delete(ENTITY_API_URL_ID, promocion.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return promocionRepository.count();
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

    protected Promocion getPersistedPromocion(Promocion promocion) {
        return promocionRepository.findById(promocion.getId()).orElseThrow();
    }

    protected void assertPersistedPromocionToMatchAllProperties(Promocion expectedPromocion) {
        assertPromocionAllPropertiesEquals(expectedPromocion, getPersistedPromocion(expectedPromocion));
    }

    protected void assertPersistedPromocionToMatchUpdatableProperties(Promocion expectedPromocion) {
        assertPromocionAllUpdatablePropertiesEquals(expectedPromocion, getPersistedPromocion(expectedPromocion));
    }
}
