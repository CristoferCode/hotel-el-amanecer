package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.hotel.HotelSoporte;
import com.mycompany.myapp.service.hotel.ReservaClienteService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.AdminReservaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.CotizarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.Cotizacion;
import com.mycompany.myapp.service.hotel.dto.HotelDto.HabitacionDisponible;
import com.mycompany.myapp.service.hotel.dto.HotelDto.PagoRequest;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * El administrador registra reservas a nombre de un cliente (en mostrador o por teléfono),
 * cobra reservas pendientes y puede cancelarlas. Usa las mismas reglas que el cliente
 * (disponibilidad, capacidad, promociones), pero sin exigir que la reserva le pertenezca.
 */
@RestController
@RequestMapping("/api/admin/hotel")
@PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
public class AdminReservaResource {

    private final ReservaClienteService service;

    public AdminReservaResource(ReservaClienteService service) {
        this.service = service;
    }

    @GetMapping("/disponibilidad")
    public List<HabitacionDisponible> disponibilidad(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
        @RequestParam int huespedes
    ) {
        return service.buscarDisponibles(entrada, salida, huespedes);
    }

    @PostMapping("/reservas/cotizar")
    public Cotizacion cotizar(@Valid @RequestBody CotizarRequest request) {
        return service.cotizar(request);
    }

    /** Crea la reserva (PENDIENTE_PAGO). Si trae método y n.° de operación, la deja CONFIRMADA en el mismo paso. */
    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResumen crear(@Valid @RequestBody AdminReservaRequest request) {
        boolean conPago = request.metodoPago() != null;
        if (conPago && (request.numeroOperacion() == null || request.numeroOperacion().trim().length() < 4)) {
            throw HotelSoporte.error("Para registrar el pago ingresa el n.° de operación o voucher (mínimo 4 caracteres).");
        }
        ReservaResumen reserva = service.crearReservaComoAdmin(login(), request.clienteId(), request.cotizacion());
        if (!conPago) {
            return reserva;
        }
        return service.pagarComoAdmin(login(), reserva.id(), new PagoRequest(request.metodoPago(), request.numeroOperacion().trim()));
    }

    @PostMapping("/reservas/{id}/pagar")
    public ReservaResumen pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return service.pagarComoAdmin(login(), id, request);
    }

    @PostMapping("/reservas/{id}/cancelar")
    public ReservaResumen cancelar(@PathVariable Long id) {
        return service.cancelarComoAdmin(login(), id);
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow();
    }
}
