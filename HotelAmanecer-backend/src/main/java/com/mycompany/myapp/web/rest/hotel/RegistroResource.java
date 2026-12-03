package com.mycompany.myapp.web.rest.hotel;

import com.mycompany.myapp.service.hotel.RegistroService;
import com.mycompany.myapp.service.hotel.dto.HotelDto.DisponibilidadRegistro;
import com.mycompany.myapp.service.hotel.dto.HotelDto.MensajeResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RecuperarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.ReenviarRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RegistroRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RegistroResponse;
import com.mycompany.myapp.service.hotel.dto.HotelDto.RestablecerRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.VerificarRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints públicos (no requieren token):
 * POST /api/registro                 → crea la cuenta y envía el código al correo
 * GET  /api/registro/disponibilidad  → ¿el correo, documento o celular ya están registrados?
 * POST /api/registro/verificar       → valida el código y activa la cuenta
 * POST /api/registro/reenviar        → genera y envía un nuevo código
 * POST /api/registro/recuperar       → "¿Olvidaste tu contraseña?": envía un código
 * POST /api/registro/restablecer     → valida el código y cambia la contraseña
 */
@RestController
@RequestMapping("/api/registro")
public class RegistroResource {

    private final RegistroService registroService;

    public RegistroResource(RegistroService registroService) {
        this.registroService = registroService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return registroService.registrar(request);
    }

    @GetMapping("/disponibilidad")
    public DisponibilidadRegistro disponibilidad(
        @RequestParam(required = false) String correo,
        @RequestParam(required = false) String documento,
        @RequestParam(required = false) String celular
    ) {
        return registroService.disponibilidad(correo, documento, celular);
    }

    @PostMapping("/verificar")
    public MensajeResponse verificar(@Valid @RequestBody VerificarRequest request) {
        return registroService.verificar(request);
    }

    @PostMapping("/reenviar")
    public RegistroResponse reenviar(@Valid @RequestBody ReenviarRequest request) {
        return registroService.reenviarCodigo(request.correo());
    }

    @PostMapping("/recuperar")
    public RegistroResponse recuperar(@Valid @RequestBody RecuperarRequest request) {
        return registroService.recuperar(request.correo());
    }

    @PostMapping("/restablecer")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerRequest request) {
        return registroService.restablecer(request);
    }
}
