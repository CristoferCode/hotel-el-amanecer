package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.hotel.IncidenciaService;
import com.mycompany.myapp.service.hotel.RecepcionService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CheckInRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CheckOutRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionEstado;
import com.mycompany.myapp.service.hotel.dto.HotelDto.IncidenciaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.IncidenciaResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.LeerQrRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.LeerQrResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.LiquidacionSalida;
import com.mycompany.myapp.service.hotel.dto.HotelDto.MensajeResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ResumenDia;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints del RECEPCIONISTA (el ADMIN también puede usarlos).
 * El recepcionista y el administrador cambian el estado de limpieza (iniciar / terminar).
 */
@RestController
@RequestMapping("/api/recepcion")
@PreAuthorize("hasAnyAuthority(\"" + AuthoritiesConstants.RECEPCIONISTA + "\", \"" + AuthoritiesConstants.ADMIN + "\")")
public class RecepcionResource {

    private final RecepcionService service;
    private final IncidenciaService incidenciaService;

    public RecepcionResource(RecepcionService service, IncidenciaService incidenciaService) {
        this.service = service;
        this.incidenciaService = incidenciaService;
    }

    /** Reporte del día: llegadas, salidas, reservas nuevas, habitaciones e incidencias abiertas. */
    @GetMapping("/resumen-dia")
    public ResumenDia resumenDia() {
        return service.resumenDia();
    }

    /** Listado para el check-in con buscador: DNI, nombre, celular, correo, código o habitación. */
    @GetMapping("/llegadas")
    public List<ReservaResumen> llegadas(@RequestParam(required = false) String texto) {
        return service.llegadas(texto);
    }

    /** Listado para el check-out (huéspedes alojados) con el mismo buscador. */
    @GetMapping("/salidas")
    public List<ReservaResumen> salidas(@RequestParam(required = false) String texto) {
        return service.salidas(texto);
    }

    /** El QR contiene el código de reserva: GET /api/recepcion/reservas/RES-20261120-0001 */
    @GetMapping("/reservas/{codigo}")
    public ReservaResumen buscar(@PathVariable String codigo) {
        return service.buscar(codigo);
    }

    /** Lee un QR desde una foto (base64) y devuelve el código que contiene. */
    @PostMapping("/leer-qr")
    public LeerQrResponse leerQr(@Valid @RequestBody LeerQrRequest request) {
        return new LeerQrResponse(service.leerQr(request.imagenBase64()));
    }

    /** Flujo 1: CONFIRMADA + documento correcto → ACTIVA y habitación OCUPADA. */
    @PostMapping("/check-in")
    public ReservaResumen checkIn(@Valid @RequestBody CheckInRequest request) {
        return service.registrarIngreso(login(), request.codigoReserva(), request.numeroDocumento());
    }

    /** Vista previa de la salida: noches usadas, importe recalculado y cuánto devolver o cobrar. */
    @GetMapping("/salidas/{codigo}/liquidacion")
    public LiquidacionSalida liquidacion(@PathVariable String codigo) {
        return service.liquidacion(codigo);
    }

    /** Flujo 2: ACTIVA → CERRADA y habitación LIMPIEZA (si sale antes, se recalcula el importe). */
    @PostMapping("/check-out")
    public ReservaResumen checkOut(@Valid @RequestBody CheckOutRequest request) {
        return service.registrarSalida(login(), request.codigoReserva());
    }

    @GetMapping("/habitaciones")
    public List<HabitacionEstado> habitaciones() {
        return service.habitaciones();
    }

    /** Recepcionista o administrador: enviar una habitación disponible a limpieza. */
    @PostMapping("/habitaciones/{id}/iniciar-limpieza")
    public MensajeResponse iniciarLimpieza(@PathVariable Long id) {
        service.iniciarLimpieza(login(), id);
        return new MensajeResponse("La habitación pasó a LIMPIEZA.");
    }

    /** Recepcionista o administrador: marcar la limpieza como terminada. */
    @PostMapping("/habitaciones/{id}/terminar-limpieza")
    public MensajeResponse terminarLimpieza(@PathVariable Long id) {
        service.terminarLimpieza(login(), id);
        return new MensajeResponse("La habitación quedó DISPONIBLE.");
    }

    @GetMapping(value = "/reservas/{codigo}/comprobante", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> comprobante(@PathVariable String codigo) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"comprobante-" + codigo + ".pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.comprobantePdf(codigo));
    }

    /** Reportar una incidencia (habitación, sistema, reserva...). */
    @PostMapping("/incidencias")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaResumen reportarIncidencia(@Valid @RequestBody IncidenciaRequest request) {
        return incidenciaService.reportar(login(), request);
    }

    @GetMapping("/incidencias")
    public List<IncidenciaResumen> incidencias() {
        return incidenciaService.listar();
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow();
    }
}
