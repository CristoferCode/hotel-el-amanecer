package com.mycompany.myapp.domain;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import org.hibernate.annotations.IdGeneratorType;

/**
 * Id correlativo por tabla (1, 2, 3...), en lugar de la secuencia compartida de JHipster
 * que reserva bloques de 50 y deja saltos (1051, 1751, 3351...) cada vez que se reinicia el backend.
 */
@IdGeneratorType(GeneradorIdSecuencial.class)
@Retention(RUNTIME)
@Target({ FIELD, METHOD })
public @interface IdSecuencial {
}
