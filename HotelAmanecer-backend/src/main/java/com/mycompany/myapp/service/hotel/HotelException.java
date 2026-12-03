package com.mycompany.myapp.service.hotel;

import java.io.Serial;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;
import tech.jhipster.web.rest.errors.ProblemDetailWithCause;
import tech.jhipster.web.rest.errors.ProblemDetailWithCause.ProblemDetailWithCauseBuilder;

/**
 * Error de una regla del negocio del hotel. El ExceptionTranslator de JHipster lo responde como
 * ProblemDetail con el mensaje en "detail", que Blazor muestra tal cual al usuario.
 */
public class HotelException extends ErrorResponseException {

    @Serial
    private static final long serialVersionUID = 1L;

    public HotelException(HttpStatus status, String mensaje) {
        super(status, problema(status, mensaje), null);
    }

    private static ProblemDetailWithCause problema(HttpStatus status, String mensaje) {
        ProblemDetailWithCause problema = ProblemDetailWithCauseBuilder.instance().withStatus(status.value()).withTitle(mensaje).build();
        problema.setDetail(mensaje);
        return problema;
    }

    @Override
    public String getMessage() {
        return getBody().getDetail();
    }
}
