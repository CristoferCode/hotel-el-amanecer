package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.Authority;
import com.mycompany.myapp.domain.DocumentoPersona;
import com.mycompany.myapp.domain.Pago;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.TelefonoPersona;
import com.mycompany.myapp.domain.User;
import com.mycompany.myapp.domain.Usuario;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import com.mycompany.myapp.repository.AuthorityRepository;
import com.mycompany.myapp.repository.hotel.DocumentoHotelRepository;
import com.mycompany.myapp.repository.hotel.HabitacionHotelRepository;
import com.mycompany.myapp.repository.hotel.PagoHotelRepository;
import com.mycompany.myapp.repository.hotel.ReservaHotelRepository;
import com.mycompany.myapp.repository.hotel.TelefonoHotelRepository;
import com.mycompany.myapp.repository.hotel.UsuarioHotelRepository;
import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ClienteResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Dashboard;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionRanking;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Reportes;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ValorMes;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Flujos 1 a 5 del Administrador: estado general, reservas, pagos, usuarios (con sus roles) y reportes. */
@Service
@Transactional(readOnly = true)
public class AdminHotelService {

    private static final Locale ES = Locale.forLanguageTag("es-PE");

    private final ReservaHotelRepository reservaRepository;
    private final HabitacionHotelRepository habitacionRepository;
    private final PagoHotelRepository pagoRepository;
    private final UsuarioHotelRepository usuarioRepository;
    private final DocumentoHotelRepository documentoRepository;
    private final TelefonoHotelRepository telefonoRepository;
    private final AuthorityRepository authorityRepository;

    public AdminHotelService(
        ReservaHotelRepository reservaRepository,
        HabitacionHotelRepository habitacionRepository,
        PagoHotelRepository pagoRepository,
        UsuarioHotelRepository usuarioRepository,
        DocumentoHotelRepository documentoRepository,
        TelefonoHotelRepository telefonoRepository,
        AuthorityRepository authorityRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.habitacionRepository = habitacionRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.documentoRepository = documentoRepository;
        this.telefonoRepository = telefonoRepository;
        this.authorityRepository = authorityRepository;
    }

    /** Flujo 1: panel principal. */
    public Dashboard dashboard() {
        long totalHabitaciones = habitacionRepository.count();
        long ocupadas = habitacionRepository.countByEstado(EstadoHabitacion.OCUPADA);
        double ocupacion = totalHabitaciones == 0 ? 0 : Math.round(ocupadas * 1000.0 / totalHabitaciones) / 10.0;
        return new Dashboard(
            reservaRepository.count(),
            reservaRepository.countByEstado(EstadoReserva.PENDIENTE_PAGO),
            reservaRepository.countByEstado(EstadoReserva.CONFIRMADA),
            reservaRepository.countByEstado(EstadoReserva.ACTIVA),
            reservaRepository.countByEstado(EstadoReserva.CERRADA),
            reservaRepository.countByEstado(EstadoReserva.CANCELADA),
            totalHabitaciones,
            habitacionRepository.countByEstado(EstadoHabitacion.DISPONIBLE),
            ocupadas,
            habitacionRepository.countByEstado(EstadoHabitacion.LIMPIEZA),
            habitacionRepository.countByEstado(EstadoHabitacion.MANTENIMIENTO),
            pagoRepository.sumarPorEstado(EstadoPago.EXITOSO),
            ocupacion
        );
    }

    /** Flujo 5: reservas e ingresos por mes y habitaciones más reservadas. */
    public Reportes reportes(Integer anioSolicitado) {
        int anio = anioSolicitado == null ? HotelSoporte.hoy().getYear() : anioSolicitado;
        List<Reserva> reservas = reservaRepository.findTodasConDetalle();
        List<Pago> pagos = pagoRepository.findTodosConDetalle();

        Map<Integer, Long> reservasPorMes = reservas
            .stream()
            .filter(r -> r.getEstado() != EstadoReserva.CANCELADA && r.getFechaEntrada().getYear() == anio)
            .collect(Collectors.groupingBy(r -> r.getFechaEntrada().getMonthValue(), Collectors.counting()));

        Map<Integer, BigDecimal> ingresosPorMes = new HashMap<>();
        for (Pago p : pagos) {
            if (p.getEstadoPago() != EstadoPago.EXITOSO) {
                continue;
            }
            LocalDate fecha = p.getFechaPago().atZone(HotelSoporte.ZONA).toLocalDate();
            if (fecha.getYear() == anio) {
                ingresosPorMes.merge(fecha.getMonthValue(), p.getMonto(), BigDecimal::add);
            }
        }

        List<ValorMes> porMes = new ArrayList<>();
        for (int mes = 1; mes <= 12; mes++) {
            porMes.add(
                new ValorMes(
                    mes,
                    Month.of(mes).getDisplayName(TextStyle.SHORT, ES),
                    reservasPorMes.getOrDefault(mes, 0L),
                    ingresosPorMes.getOrDefault(mes, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
                )
            );
        }

        Map<String, List<Reserva>> porHabitacion = reservas
            .stream()
            .filter(r -> r.getEstado() != EstadoReserva.CANCELADA && r.getHabitacion() != null)
            .collect(Collectors.groupingBy(r -> r.getHabitacion().getNumero()));
        List<HabitacionRanking> ranking = porHabitacion
            .values()
            .stream()
            .map(lista ->
                new HabitacionRanking(
                    lista.get(0).getHabitacion().getNumero(),
                    lista.get(0).getHabitacion().getTipoHabitacion(),
                    lista.size(),
                    lista
                        .stream()
                        .filter(r -> r.getEstado() != EstadoReserva.PENDIENTE_PAGO)
                        .map(Reserva::getImporteTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                )
            )
            .sorted(Comparator.comparingLong(HabitacionRanking::reservas).reversed().thenComparing(HabitacionRanking::numero))
            .limit(5)
            .toList();

        return new Reportes(anio, porMes, ranking, dashboard());
    }

    /** Flujo 4: usuarios con documento, celular, perfil y cantidad de reservas. */
    public List<ClienteResumen> clientes(String texto) {
        List<Usuario> usuarios = usuarioRepository.findTodosConUser();
        Map<Long, Long> reservasPorUsuario = new HashMap<>();
        for (Object[] fila : reservaRepository.contarPorUsuario()) {
            reservasPorUsuario.put((Long) fila[0], (Long) fila[1]);
        }
        List<Long> ids = usuarios.stream().map(Usuario::getId).toList();
        Map<Long, DocumentoPersona> documentos = ids.isEmpty()
            ? Map.of()
            : documentoRepository
                .findPorUsuarios(ids)
                .stream()
                .collect(Collectors.toMap(d -> d.getUsuario().getId(), Function.identity(), (a, b) -> a));
        Map<Long, String> celulares = ids.isEmpty()
            ? Map.of()
            : telefonoRepository
                .findPorUsuarios(ids)
                .stream()
                .collect(Collectors.toMap(t -> t.getUsuario().getId(), TelefonoPersona::getNumeroTelefono, (a, b) -> a));

        String filtro = HotelSoporte.normalizar(texto);
        return usuarios
            .stream()
            .map(u -> {
                DocumentoPersona d = documentos.get(u.getId());
                List<String> perfiles = u.getUser() == null
                    ? List.of()
                    : u.getUser().getAuthorities().stream().map(Authority::getName).sorted().toList();
                return new ClienteResumen(
                    u.getId(),
                    u.getNombres(),
                    u.getApellidos(),
                    u.getCorreo(),
                    d == null ? null : d.getTipoDocumento().name(),
                    d == null ? null : d.getNumeroDocumento(),
                    celulares.get(u.getId()),
                    u.getEstado(),
                    u.getUser() != null && u.getUser().isActivated(),
                    perfiles,
                    reservasPorUsuario.getOrDefault(u.getId(), 0L),
                    u.getFechaCreacion()
                );
            })
            .filter(c ->
                filtro.isEmpty() ||
                HotelSoporte.normalizar(
                    c.nombres() +
                    " " +
                    c.apellidos() +
                    " " +
                    c.correo() +
                    " " +
                    HotelSoporte.nvl(c.numeroDocumento()) +
                    " " +
                    HotelSoporte.nvl(c.celular())
                ).contains(filtro)
            )
            .toList();
    }

    /** Gestionar usuarios y roles: deja al usuario con ROLE_USER + el perfil elegido. */
    @Transactional
    public ClienteResumen cambiarPerfil(String adminLogin, Long usuarioId, String perfil) {
        Usuario u = usuarioRepository.findById(usuarioId).orElseThrow(() -> HotelSoporte.noEncontrado("El usuario no existe."));
        User user = u.getUser();
        if (user == null) {
            throw HotelSoporte.error("El usuario no tiene una cuenta de acceso.");
        }
        if (user.getLogin().equalsIgnoreCase(adminLogin)) {
            throw HotelSoporte.error("No puedes cambiar tu propio perfil.");
        }
        String rol = switch (perfil) {
            case "ADMIN" -> AuthoritiesConstants.ADMIN;
            case "RECEPCIONISTA" -> AuthoritiesConstants.RECEPCIONISTA;
            default -> AuthoritiesConstants.CLIENTE;
        };
        Set<Authority> nuevos = new HashSet<>();
        authorityRepository.findById(AuthoritiesConstants.USER).ifPresent(nuevos::add);
        nuevos.add(authorityRepository.findById(rol).orElseThrow(() -> HotelSoporte.error("El perfil " + rol + " no existe.")));
        user.setAuthorities(nuevos);
        u.setUsuarioModificacion(adminLogin);
        u.setFechaModificacion(Instant.now());
        return buscarCliente(u.getId());
    }

    /** Activar, inactivar o bloquear una cuenta (bloqueada o inactiva no puede iniciar sesión). */
    @Transactional
    public ClienteResumen cambiarEstado(String adminLogin, Long usuarioId, EstadoUsuario estado) {
        Usuario u = usuarioRepository.findById(usuarioId).orElseThrow(() -> HotelSoporte.noEncontrado("El usuario no existe."));
        if (u.getUser() != null && u.getUser().getLogin().equalsIgnoreCase(adminLogin)) {
            throw HotelSoporte.error("No puedes bloquear tu propia cuenta.");
        }
        u.setEstado(estado);
        if (u.getUser() != null) {
            u.getUser().setActivated(estado == EstadoUsuario.ACTIVO);
        }
        u.setUsuarioModificacion(adminLogin);
        u.setFechaModificacion(Instant.now());
        return buscarCliente(u.getId());
    }

    public ClienteResumen buscarCliente(Long id) {
        return clientes(null).stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
    }

    /** Flujo 3: supervisar pagos. */
    public List<PagoResumen> pagos(String texto, String metodo, LocalDate desde, LocalDate hasta) {
        String filtro = HotelSoporte.normalizar(texto);
        return pagoRepository
            .findTodosConDetalle()
            .stream()
            .filter(p -> metodo == null || metodo.isBlank() || p.getMetodoPago().name().equals(metodo))
            .filter(p -> {
                LocalDate f = p.getFechaPago().atZone(HotelSoporte.ZONA).toLocalDate();
                return (desde == null || !f.isBefore(desde)) && (hasta == null || !f.isAfter(hasta));
            })
            .map(p -> {
                Reserva r = p.getReserva();
                return new PagoResumen(
                    p.getId(),
                    p.getCodigoPago(),
                    r == null ? null : r.getCodigoReserva(),
                    r == null ? "—" : HotelSoporte.nombreCompleto(r.getUsuario()),
                    r == null ? "—" : HotelSoporte.descripcionHabitacion(r.getHabitacion()),
                    p.getMonto(),
                    p.getMetodoPago(),
                    p.getEstadoPago(),
                    p.getNumeroOperacion(),
                    p.getFechaPago()
                );
            })
            .filter(p ->
                filtro.isEmpty() ||
                HotelSoporte.normalizar(
                    p.codigoPago() + " " + HotelSoporte.nvl(p.codigoReserva()) + " " + p.cliente() + " " + HotelSoporte.nvl(p.numeroOperacion())
                ).contains(filtro)
            )
            .toList();
    }
}
