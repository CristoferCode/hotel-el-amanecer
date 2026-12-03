package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.Authority;
import com.mycompany.myapp.domain.CorreoValidacion;
import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.domain.User;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.UsuarioTemporal;
import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import com.mycompany.myapp.domain.enumeration.EstadoVerificacion;
import com.mycompany.myapp.repository.AuthorityRepository;
import com.mycompany.myapp.repository.UserRepository;
import com.mycompany.myapp.repository.hotel.CorreoValidacionHotelRepository;
import com.mycompany.myapp.repository.hotel.DocumentoHotelRepository;
import com.mycompany.myapp.repository.hotel.TelefonoHotelRepository;
import com.mycompany.myapp.repository.hotel.UsuarioHotelRepository;
import com.mycompany.myapp.repository.hotel.UsuarioTemporalHotelRepository;
import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.service.hotel.dto.HotelDto;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CuentaCreada;
import com.mycompany.myapp.service.hotel.dto.HotelDto.DisponibilidadRegistro;
import com.mycompany.myapp.service.hotel.dto.HotelDto.NuevoUsuarioRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.MensajeResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RegistroRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RegistroResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RestablecerRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.VerificarRequest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Paso 1 del Cliente: registro con verificación por código enviado al correo, y recuperación de contraseña.
 *
 * registrar   → valida los datos, avisa si el correo, documento o celular ya están registrados y crea
 *               jhi_user (inactivo, ROLE_CLIENTE), Usuario, DocumentoPersona, TelefonoPersona,
 *               UsuarioTemporal (PENDIENTE) y CorreoValidacion (código de 6 dígitos, 15 min).
 * verificar   → activa la cuenta. El login de JHipster rechaza cuentas no activadas.
 * recuperar   → envía un código para cambiar la contraseña ("¿Olvidaste tu contraseña?").
 * restablecer → valida el código y guarda la nueva contraseña cifrada con BCrypt.
 */
@Service
@Transactional
public class RegistroService {

    private static final Logger LOG = LoggerFactory.getLogger(RegistroService.class);
    private static final int MINUTOS_VIGENCIA = 15;
    private static final int MAX_INTENTOS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioHotelRepository usuarioRepository;
    private final DocumentoHotelRepository documentoRepository;
    private final TelefonoHotelRepository telefonoRepository;
    private final UsuarioTemporalHotelRepository usuarioTemporalRepository;
    private final CorreoValidacionHotelRepository correoValidacionRepository;
    private final HotelCorreoService correoService;
    private final boolean mostrarCodigo;

    public RegistroService(
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        UsuarioHotelRepository usuarioRepository,
        DocumentoHotelRepository documentoRepository,
        TelefonoHotelRepository telefonoRepository,
        UsuarioTemporalHotelRepository usuarioTemporalRepository,
        CorreoValidacionHotelRepository correoValidacionRepository,
        HotelCorreoService correoService,
        @Value("${hotel.registro.mostrar-codigo:false}") boolean mostrarCodigo
    ) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioRepository = usuarioRepository;
        this.documentoRepository = documentoRepository;
        this.telefonoRepository = telefonoRepository;
        this.usuarioTemporalRepository = usuarioTemporalRepository;
        this.correoValidacionRepository = correoValidacionRepository;
        this.correoService = correoService;
        this.mostrarCodigo = mostrarCodigo;
    }

    /** Validación en vivo del formulario: ¿ya existe ese correo, documento o celular en otra cuenta verificada? */
    @Transactional(readOnly = true)
    public DisponibilidadRegistro disponibilidad(String correoIngresado, String documento, String celular) {
        String correo = correoIngresado == null ? "" : correoIngresado.trim().toLowerCase(Locale.ROOT);
        boolean correoRegistrado = !correo.isEmpty() && userRepository.findOneByLogin(correo).map(User::isActivated).orElse(false);
        boolean documentoRegistrado =
            documento != null &&
            !documento.isBlank() &&
            documentoRepository
                .findFirstByNumeroDocumento(documento.trim())
                .filter(d -> d.getUsuario() != null && !correo.equalsIgnoreCase(d.getUsuario().getCorreo()))
                .isPresent();
        boolean celularRegistrado =
            celular != null &&
            !celular.isBlank() &&
            telefonoRepository
                .findFirstByNumeroTelefono(celular.trim())
                .filter(t -> t.getUsuario() != null && !correo.equalsIgnoreCase(t.getUsuario().getCorreo()))
                .isPresent();
        return new DisponibilidadRegistro(correoRegistrado, documentoRegistrado, celularRegistrado);
    }

    /**
     * Crea o actualiza la cuenta: jhi_user, Usuario, DocumentoPersona y TelefonoPersona.
     * Valida el documento según su tipo y que el correo, documento y celular no pertenezcan a otra cuenta.
     */
    private Usuario guardarCuenta(RegistroRequest req, String perfil, boolean activa, String creadoPor) {
        String correo = req.correo().trim().toLowerCase(Locale.ROOT);
        String numeroDocumento = req.numeroDocumento().trim();
        String celular = req.celular().trim();
        String nombres = capitalizar(req.nombres());
        String apellidos = capitalizar(req.apellidos());
        Instant ahora = Instant.now();

        HotelSoporte.validarDocumento(req.tipoDocumento(), numeroDocumento);

        Optional<User> existente = userRepository.findOneByLogin(correo);
        if (existente.isPresent() && existente.get().isActivated()) {
            throw HotelSoporte.error("El correo " + correo + " ya está registrado. Inicia sesión o recupera tu contraseña.");
        }
        Optional<DocumentoPersona> docExistente = documentoRepository.findFirstByNumeroDocumento(numeroDocumento);
        if (docExistente.isPresent() && docExistente.get().getUsuario() != null && !correo.equalsIgnoreCase(docExistente.get().getUsuario().getCorreo())) {
            throw HotelSoporte.error("El documento " + numeroDocumento + " ya está registrado con otra cuenta.");
        }
        Optional<TelefonoPersona> celExistente = telefonoRepository.findFirstByNumeroTelefono(celular);
        if (celExistente.isPresent() && celExistente.get().getUsuario() != null && !correo.equalsIgnoreCase(celExistente.get().getUsuario().getCorreo())) {
            throw HotelSoporte.error("El celular " + celular + " ya está registrado con otra cuenta.");
        }

        // Si el registro anterior no se verificó, se reutiliza y se actualizan los datos.
        User user = existente.orElseGet(User::new);
        user.setLogin(correo);
        user.setEmail(correo);
        user.setFirstName(nombres);
        user.setLastName(apellidos);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setActivated(activa);
        user.setLangKey("es");
        Set<Authority> perfiles = new HashSet<>();
        authorityRepository.findById(autoridadDe(perfil)).ifPresent(perfiles::add);
        authorityRepository.findById(AuthoritiesConstants.USER).ifPresent(perfiles::add);
        user.setAuthorities(perfiles);
        user = userRepository.save(user);

        Usuario usuario = usuarioRepository.findPorLogin(correo).orElseGet(Usuario::new);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setEstado(activa ? EstadoUsuario.ACTIVO : EstadoUsuario.INACTIVO);
        usuario.setIntentosFallidos(0);
        usuario.setUser(user);
        if (usuario.getId() == null) {
            usuario.setUsuarioCreacion(creadoPor);
            usuario.setFechaCreacion(ahora);
        }
        usuario.setUsuarioModificacion(creadoPor);
        usuario.setFechaModificacion(ahora);
        usuario = usuarioRepository.save(usuario);

        DocumentoPersona documento = documentoRepository.findFirstByUsuarioIdOrderByIdAsc(usuario.getId()).orElseGet(DocumentoPersona::new);
        documento.setTipoDocumento(req.tipoDocumento());
        documento.setNumeroDocumento(numeroDocumento);
        documento.setUsuario(usuario);
        if (documento.getId() == null) {
            documento.setUsuarioCreacion(creadoPor);
            documento.setFechaCreacion(ahora);
        }
        documentoRepository.save(documento);

        TelefonoPersona telefono = telefonoRepository.findFirstByUsuarioIdOrderByIdAsc(usuario.getId()).orElseGet(TelefonoPersona::new);
        telefono.setCodigoPais("+51");
        telefono.setNumeroTelefono(celular);
        telefono.setUsuario(usuario);
        if (telefono.getId() == null) {
            telefono.setUsuarioCreacion(creadoPor);
            telefono.setFechaCreacion(ahora);
        }
        telefonoRepository.save(telefono);
        return usuario;
    }


    /**
     * Cuenta creada por el personal del hotel, ya verificada y ACTIVA (sin código):
     * - el administrador crea usuarios con cualquier perfil (Gestionar usuarios y roles);
     * - el recepcionista registra al cliente nuevo que llega al mostrador.
     * Si no se indica contraseña, se genera una temporal que se entrega al usuario.
     */
    public CuentaCreada crearPorPersonal(String staffLogin, NuevoUsuarioRequest req, String perfil) {
        boolean generada = req.password() == null || req.password().isBlank();
        String password = generada ? passwordTemporal() : req.password();
        if (!passwordValida(password)) {
            throw HotelSoporte.error("La contraseña debe tener mínimo 6 caracteres, una letra, un número y un carácter especial.");
        }
        RegistroRequest datos = new RegistroRequest(
            req.nombres(),
            req.apellidos(),
            req.tipoDocumento(),
            req.numeroDocumento(),
            req.correo(),
            req.celular(),
            password
        );
        Usuario usuario = guardarCuenta(datos, perfil, true, staffLogin);
        LOG.info("{} creó la cuenta {} con perfil {}", staffLogin, usuario.getCorreo(), perfil);
        return new CuentaCreada(usuario.getId(), generada ? password : null);
    }

    private static String autoridadDe(String perfil) {
        return switch (perfil == null ? "CLIENTE" : perfil) {
            case "ADMIN" -> AuthoritiesConstants.ADMIN;
            case "RECEPCIONISTA" -> AuthoritiesConstants.RECEPCIONISTA;
            default -> AuthoritiesConstants.CLIENTE;
        };
    }

    /** Ej.: Hotel#4821 (cumple la regla: letra, número y carácter especial). */
    private static String passwordTemporal() {
        return "Hotel#" + String.format("%04d", RANDOM.nextInt(10_000));
    }

    public RegistroResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase(Locale.ROOT);
        String nombres = capitalizar(req.nombres());
        String apellidos = capitalizar(req.apellidos());
        Instant ahora = Instant.now();
        Usuario usuario = guardarCuenta(req, "CLIENTE", false, correo);

        CorreoValidacion validacion = nuevoCodigo(correo, ahora);

        UsuarioTemporal temporal = usuarioTemporalRepository.findOneByCorreoIgnoreCase(correo).orElseGet(UsuarioTemporal::new);
        temporal.setNombres(nombres);
        temporal.setApellidos(apellidos);
        temporal.setCorreo(correo);
        temporal.setEstadoVerificacion(EstadoVerificacion.PENDIENTE);
        temporal.setUsuario(usuario);
        temporal.setCorreoValidacion(validacion);
        temporal.setUsuarioCreacion(correo);
        temporal.setFechaCreacion(ahora);
        usuarioTemporalRepository.save(temporal);

        LOG.info("Código de verificación para {}: {}", correo, validacion.getCodigoVerificacion());
        correoService.enviarCodigoVerificacion(correo, nombres, validacion.getCodigoVerificacion());

        return new RegistroResponse(
            "Te enviamos un código de 6 dígitos a " + correo + ". Ingrésalo para activar tu cuenta.",
            correo,
            validacion.getFechaExpiracion(),
            mostrarCodigo ? validacion.getCodigoVerificacion() : null
        );
    }

    /** No hace rollback con los errores de código incorrecto para que el contador de intentos se guarde. */
    @Transactional(noRollbackFor = HotelException.class)
    public MensajeResponse verificar(VerificarRequest req) {
        String correo = req.correo().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findOneByLogin(correo).orElseThrow(() -> HotelSoporte.error("No existe la cuenta " + correo + "."));
        if (user.isActivated()) {
            return new MensajeResponse("Tu cuenta ya estaba verificada. Puedes iniciar sesión.");
        }
        UsuarioTemporal temporal = usuarioTemporalRepository.findOneByCorreoIgnoreCase(correo).orElse(null);
        try {
            validarCodigo(correo, req.codigo());
        } catch (HotelException e) {
            if (temporal != null && e.getMessage().contains("venció")) {
                temporal.setEstadoVerificacion(EstadoVerificacion.EXPIRADO);
            }
            throw e;
        }

        Instant ahora = Instant.now();
        user.setActivated(true);
        user.setActivationKey(null);
        usuarioRepository
            .findPorLogin(correo)
            .ifPresent(u -> {
                u.setEstado(EstadoUsuario.ACTIVO);
                u.setUsuarioModificacion(correo);
                u.setFechaModificacion(ahora);
            });
        if (temporal != null) {
            temporal.setEstadoVerificacion(EstadoVerificacion.VERIFICADO);
            temporal.setUsuarioModificacion(correo);
            temporal.setFechaModificacion(ahora);
        }
        return new MensajeResponse("¡Cuenta verificada! Ya puedes iniciar sesión.");
    }

    public RegistroResponse reenviarCodigo(String correoIngresado) {
        String correo = correoIngresado.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findOneByLogin(correo).orElseThrow(() -> HotelSoporte.error("No existe la cuenta " + correo + "."));
        if (user.isActivated()) {
            throw HotelSoporte.error("Tu cuenta ya está verificada. Inicia sesión.");
        }
        CorreoValidacion validacion = nuevoCodigo(correo, Instant.now());
        usuarioTemporalRepository.findOneByCorreoIgnoreCase(correo).ifPresent(t -> t.setEstadoVerificacion(EstadoVerificacion.PENDIENTE));
        LOG.info("Nuevo código de verificación para {}: {}", correo, validacion.getCodigoVerificacion());
        correoService.enviarCodigoVerificacion(correo, user.getFirstName(), validacion.getCodigoVerificacion());
        return new RegistroResponse(
            "Te enviamos un nuevo código a " + correo + ".",
            correo,
            validacion.getFechaExpiracion(),
            mostrarCodigo ? validacion.getCodigoVerificacion() : null
        );
    }

    // ------------------------------------------------------------------
    // ¿Olvidaste tu contraseña?
    // ------------------------------------------------------------------

    public RegistroResponse recuperar(String correoIngresado) {
        String correo = correoIngresado.trim().toLowerCase(Locale.ROOT);
        Optional<User> user = userRepository.findOneByLogin(correo).filter(User::isActivated);
        if (user.isEmpty()) {
            user = userRepository.findOneByEmailIgnoreCase(correo).filter(User::isActivated);
        }
        if (user.isEmpty()) {
            throw HotelSoporte.error("No encontramos una cuenta verificada con el correo " + correo + ".");
        }
        CorreoValidacion validacion = nuevoCodigo(correo, Instant.now());
        LOG.info("Código para restablecer la contraseña de {}: {}", correo, validacion.getCodigoVerificacion());
        correoService.enviarCodigoVerificacion(correo, user.get().getFirstName(), validacion.getCodigoVerificacion());
        return new RegistroResponse(
            "Te enviamos un código de 6 dígitos a " + correo + " para cambiar tu contraseña.",
            correo,
            validacion.getFechaExpiracion(),
            mostrarCodigo ? validacion.getCodigoVerificacion() : null
        );
    }

    @Transactional(noRollbackFor = HotelException.class)
    public MensajeResponse restablecer(RestablecerRequest req) {
        String correo = req.correo().trim().toLowerCase(Locale.ROOT);
        User user = userRepository
            .findOneByLogin(correo)
            .or(() -> userRepository.findOneByEmailIgnoreCase(correo))
            .orElseThrow(() -> HotelSoporte.error("No existe la cuenta " + correo + "."));
        CorreoValidacion validacion = validarCodigo(correo, req.codigo());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setResetKey(null);
        user.setResetDate(Instant.now());
        // El código ya no se puede volver a usar.
        validacion.setFechaExpiracion(Instant.now());
        validacion.setFechaModificacion(Instant.now());
        return new MensajeResponse("Tu contraseña fue actualizada. Ya puedes iniciar sesión.");
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    private CorreoValidacion nuevoCodigo(String correo, Instant ahora) {
        CorreoValidacion validacion = correoValidacionRepository.findOneByCorreoIgnoreCase(correo).orElseGet(CorreoValidacion::new);
        validacion.setCorreo(correo);
        validacion.setCodigoVerificacion(String.format("%06d", RANDOM.nextInt(1_000_000)));
        validacion.setFechaExpiracion(ahora.plus(MINUTOS_VIGENCIA, ChronoUnit.MINUTES));
        validacion.setIntentos(0);
        if (validacion.getId() == null) {
            validacion.setUsuarioCreacion(correo);
            validacion.setFechaCreacion(ahora);
        }
        validacion.setFechaModificacion(ahora);
        return correoValidacionRepository.save(validacion);
    }

    private CorreoValidacion validarCodigo(String correo, String codigo) {
        CorreoValidacion validacion = correoValidacionRepository
            .findOneByCorreoIgnoreCase(correo)
            .orElseThrow(() -> HotelSoporte.error("No hay un código pendiente para " + correo + ". Solicita uno nuevo."));
        int intentos = validacion.getIntentos() == null ? 0 : validacion.getIntentos();
        if (intentos >= MAX_INTENTOS) {
            throw HotelSoporte.error("Superaste el máximo de intentos. Solicita un nuevo código.");
        }
        if (Instant.now().isAfter(validacion.getFechaExpiracion())) {
            throw HotelSoporte.error("El código venció. Solicita uno nuevo.");
        }
        if (!validacion.getCodigoVerificacion().equals(codigo.trim())) {
            validacion.setIntentos(intentos + 1);
            validacion.setFechaModificacion(Instant.now());
            throw HotelSoporte.error("Código incorrecto. Te quedan " + (MAX_INTENTOS - intentos - 1) + " intento(s).");
        }
        return validacion;
    }

    /** "  ana   MARÍA " → "Ana María" */
    private static String capitalizar(String texto) {
        String limpio = texto.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();
        for (String parte : limpio.split(" ")) {
            if (!parte.isEmpty()) {
                sb.append(Character.toUpperCase(parte.charAt(0))).append(parte.substring(1)).append(' ');
            }
        }
        return sb.toString().trim();
    }

    /** Expuesto para pruebas: la misma regla de contraseña que usa el DTO. */
    public static boolean passwordValida(String password) {
        return password != null && password.matches(HotelDto.REGEX_PASSWORD);
    }
}
