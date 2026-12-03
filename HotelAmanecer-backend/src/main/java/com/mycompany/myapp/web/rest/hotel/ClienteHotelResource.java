package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.hotel.ReservaClienteService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Calendario;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CotizarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Cotizacion;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PromocionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReservaResumen;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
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
 * Endpoints del rol CLIENTE (requiere token con ROLE_CLIENTE).
 * Cada cliente solo puede ver, pagar y cancelar sus propias reservas.
 */
@RestController
@RequestMapping("/api/cliente")
@PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.CLIENTE + "\")")
public class ClienteHotelResource {

    private final ReservaClienteService service;

    public ClienteHotelResource(ReservaClienteService service) {
        this.service = service;
    }

    /** GET /api/cliente/disponibilidad?entrada=2026-11-20&salida=2026-11-22&huespedes=4 */
    @GetMapping("/disponibilidad")
    public List<HabitacionDisponible> disponibilidad(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
        @RequestParam int huespedes
    ) {
        return service.buscarDisponiblesParaCliente(entrada, salida, huespedes);
    }

    /** Calendario: días ocupados de cada habitación. GET /api/cliente/calendario?desde=2026-11-26&dias=14 */
    @GetMapping("/calendario")
    public Calendario calendario(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) Integer dias
    ) {
        return service.calendario(desde, dias);
    }

    /** Promociones vigentes para elegir, indicando si aplican a la búsqueda. */
    @GetMapping("/promociones")
    public List<PromocionDisponible> promociones(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
        @RequestParam(required = false) Integer huespedes,
        @RequestParam(required = false) Long habitacionId
    ) {
        return service.promocionesDisponibles(entrada, salida, huespedes, habitacionId);
    }

    /** Calcula el resumen (noches × precio − descuento) sin guardar. */
    @PostMapping("/reservas/cotizar")
    public Cotizacion cotizar(@Valid @RequestBody CotizarRequest request) {
        return service.cotizar(request);
    }

    /** Guarda la reserva con estado PENDIENTE_PAGO. */
    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResumen crear(@Valid @RequestBody CotizarRequest request) {
        return service.crearReserva(login(), request);
    }

    @GetMapping("/reservas")
    public List<ReservaResumen> misReservas() {
        return service.misReservas(login());
    }

    /** Pago exitoso → CONFIRMADA, genera comprobante PDF + QR y envía el correo de confirmación. */
    @PostMapping("/reservas/{id}/pagar")
    public ReservaResumen pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return service.pagar(login(), id, request);
    }

    @PostMapping("/reservas/{id}/cancelar")
    public ReservaResumen cancelar(@PathVariable Long id) {
        return service.cancelar(login(), id);
    }

    @GetMapping(value = "/reservas/{id}/comprobante", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> comprobante(@PathVariable Long id) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"comprobante-" + id + ".pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.comprobantePdf(login(), id));
    }

    @GetMapping(value = "/reservas/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable Long id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(service.qrPng(login(), id));
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow();
    }
}
