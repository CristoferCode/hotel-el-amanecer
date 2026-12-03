package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.hotel.AdminHotelService;
import com.mycompany.myapp.service.hotel.IncidenciaService;
import com.mycompany.myapp.service.hotel.RegistroService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CambiarEstadoIncidenciaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CambiarEstadoUsuarioRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CambiarPerfilRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ClienteResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CuentaCreada;
import com.mycompany.myapp.service.hotel.dto.HotelDto.NuevoUsuarioRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.UsuarioCreadoResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Dashboard;
import com.mycompany.myapp.service.hotel.dto.HotelDto.IncidenciaResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Reportes;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints del rol ADMIN: supervisión, usuarios y roles, incidencias. */
@RestController
@RequestMapping("/api/admin/hotel")
@PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
public class AdminHotelResource {

    private final AdminHotelService service;
    private final IncidenciaService incidenciaService;
    private final RegistroService registroService;

    public AdminHotelResource(AdminHotelService service, IncidenciaService incidenciaService, RegistroService registroService) {
        this.service = service;
        this.incidenciaService = incidenciaService;
        this.registroService = registroService;
    }

    @GetMapping("/dashboard")
    public Dashboard dashboard() {
        return service.dashboard();
    }

    @GetMapping("/reportes")
    public Reportes reportes(@RequestParam(required = false) Integer anio) {
        return service.reportes(anio);
    }

    @GetMapping("/clientes")
    public List<ClienteResumen> clientes(@RequestParam(required = false) String texto) {
        return service.clientes(texto);
    }

    /** Crear usuario (cliente, recepcionista o administrador) ya verificado y activo. */
    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioCreadoResponse crearUsuario(@Valid @RequestBody NuevoUsuarioRequest request) {
        String perfil = request.perfil() == null ? "CLIENTE" : request.perfil();
        CuentaCreada cuenta = registroService.crearPorPersonal(login(), request, perfil);
        return new UsuarioCreadoResponse(service.buscarCliente(cuenta.usuarioId()), cuenta.passwordTemporal());
    }

    /** Gestionar roles: CLIENTE, RECEPCIONISTA o ADMIN. */
    @PutMapping("/usuarios/{id}/perfil")
    public ClienteResumen cambiarPerfil(@PathVariable Long id, @Valid @RequestBody CambiarPerfilRequest request) {
        return service.cambiarPerfil(login(), id, request.perfil());
    }

    /** ACTIVO, INACTIVO o BLOQUEADO (solo ACTIVO puede iniciar sesión). */
    @PutMapping("/usuarios/{id}/estado")
    public ClienteResumen cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoUsuarioRequest request) {
        return service.cambiarEstado(login(), id, request.estado());
    }

    @GetMapping("/pagos")
    public List<PagoResumen> pagos(
        @RequestParam(required = false) String texto,
        @RequestParam(required = false) String metodo,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return service.pagos(texto, metodo, desde, hasta);
    }

    @GetMapping("/incidencias")
    public List<IncidenciaResumen> incidencias() {
        return incidenciaService.listar();
    }

    /** Atender y cerrar incidencias (solo administrador). */
    @PutMapping("/incidencias/{id}/estado")
    public IncidenciaResumen cambiarEstadoIncidencia(@PathVariable Long id, @Valid @RequestBody CambiarEstadoIncidenciaRequest request) {
        return incidenciaService.cambiarEstado(login(), id, request.estadoRevision());
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow();
    }
}
