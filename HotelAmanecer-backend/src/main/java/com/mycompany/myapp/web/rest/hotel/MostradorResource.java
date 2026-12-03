package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.hotel.AdminHotelService;
import com.mycompany.myapp.service.hotel.RegistroService;
import com.mycompany.myapp.service.hotel.ReservaClienteService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.AdminReservaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.AsignarHabitacionRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Calendario;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ClienteResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CotizarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CuentaCreada;
import com.mycompany.myapp.service.hotel.dto.HotelDto.EditarReservaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.NuevoUsuarioRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.UsuarioCreadoResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Cotizacion;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PromocionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reservas en mostrador: las usan el ADMINISTRADOR y el RECEPCIONISTA (matriz de permisos).
 * Ver y modificar reservas, reservar a nombre de un cliente, cobrar, cancelar y asignar habitación.
 */
@RestController
@RequestMapping("/api/recepcion/mostrador")
@PreAuthorize("hasAnyAuthority(\"" + AuthoritiesConstants.RECEPCIONISTA + "\", \"" + AuthoritiesConstants.ADMIN + "\")")
public class MostradorResource {

    private final ReservaClienteService service;
    private final AdminHotelService adminService;
    private final RegistroService registroService;

    public MostradorResource(ReservaClienteService service, AdminHotelService adminService, RegistroService registroService) {
        this.service = service;
        this.adminService = adminService;
        this.registroService = registroService;
    }

    /** Clientes (solo perfil CLIENTE) para elegir a nombre de quién se reserva. */
    @GetMapping("/clientes")
    public List<ClienteResumen> clientes(@RequestParam(required = false) String texto) {
        return adminService.clientes(texto).stream().filter(c -> c.perfiles().contains(AuthoritiesConstants.CLIENTE)).toList();
    }

    /** Cliente nuevo que llega al mostrador: se registra con perfil CLIENTE, ya verificado y activo. */
    @PostMapping("/clientes")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioCreadoResponse registrarCliente(@Valid @RequestBody NuevoUsuarioRequest request) {
        CuentaCreada cuenta = registroService.crearPorPersonal(login(), request, "CLIENTE");
        return new UsuarioCreadoResponse(adminService.buscarCliente(cuenta.usuarioId()), cuenta.passwordTemporal());
    }

    @GetMapping("/disponibilidad")
    public List<HabitacionDisponible> disponibilidad(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
        @RequestParam int huespedes
    ) {
        return service.buscarDisponibles(entrada, salida, huespedes);
    }

    @GetMapping("/calendario")
    public Calendario calendario(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) Integer dias
    ) {
        return service.calendario(desde, dias);
    }

    @GetMapping("/promociones")
    public List<PromocionDisponible> promociones(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
        @RequestParam(required = false) Integer huespedes,
        @RequestParam(required = false) Long habitacionId
    ) {
        return service.promocionesDisponibles(entrada, salida, huespedes, habitacionId);
    }

    @PostMapping("/reservas/cotizar")
    public Cotizacion cotizar(@Valid @RequestBody CotizarRequest request) {
        return service.cotizar(request);
    }

    /** Todas las reservas, con buscador (DNI, nombre, celular, código...) y filtro por estado. */
    @GetMapping("/reservas")
    public List<ReservaResumen> reservas(@RequestParam(required = false) String texto, @RequestParam(required = false) EstadoReserva estado) {
        return service.reservasMostrador(texto, estado);
    }

    /** Crea la reserva (PENDIENTE_PAGO). Si trae método y n.° de operación, queda CONFIRMADA en el mismo paso. */
    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResumen crear(@Valid @RequestBody AdminReservaRequest request) {
        ReservaResumen reserva = service.crearReservaComoAdmin(login(), request.clienteId(), request.cotizacion());
        if (request.metodoPago() == null) {
            return reserva;
        }
        return service.pagarComoAdmin(login(), reserva.id(), new PagoRequest(request.metodoPago(), request.numeroOperacion()));
    }

    @PostMapping("/reservas/{id}/pagar")
    public ReservaResumen pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return service.pagarComoAdmin(login(), id, request);
    }

    @PostMapping("/reservas/{id}/cancelar")
    public ReservaResumen cancelar(@PathVariable Long id) {
        return service.cancelarComoAdmin(login(), id);
    }

    /** Editar fechas, horas y huéspedes de una reserva (administrador y recepcionista). */
    @PutMapping("/reservas/{id}")
    public ReservaResumen editar(@PathVariable Long id, @Valid @RequestBody EditarReservaRequest request) {
        return service.editarReserva(login(), id, request);
    }

    /** Asignar / cambiar la habitación de una reserva. */
    @PutMapping("/reservas/{id}/habitacion")
    public ReservaResumen asignarHabitacion(@PathVariable Long id, @Valid @RequestBody AsignarHabitacionRequest request) {
        return service.cambiarHabitacion(login(), id, request);
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow();
    }
}
