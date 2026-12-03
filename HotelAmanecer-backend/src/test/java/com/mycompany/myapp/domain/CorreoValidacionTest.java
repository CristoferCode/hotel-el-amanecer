package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.CorreoValidacionTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTemporalTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CorreoValidacionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CorreoValidacion.class);
        CorreoValidacion correoValidacion1 = getCorreoValidacionSample1();
        CorreoValidacion correoValidacion2 = new CorreoValidacion();
        assertThat(correoValidacion1).isNotEqualTo(correoValidacion2);

        correoValidacion2.setId(correoValidacion1.getId());
        assertThat(correoValidacion1).isEqualTo(correoValidacion2);

        correoValidacion2 = getCorreoValidacionSample2();
        assertThat(correoValidacion1).isNotEqualTo(correoValidacion2);
    }

    @Test
    void usuarioTemporalTest() {
        CorreoValidacion correoValidacion = getCorreoValidacionRandomSampleGenerator();
        UsuarioTemporal usuarioTemporalBack = getUsuarioTemporalRandomSampleGenerator();

        correoValidacion.setUsuarioTemporal(usuarioTemporalBack);
        assertThat(correoValidacion.getUsuarioTemporal()).isEqualTo(usuarioTemporalBack);
        assertThat(usuarioTemporalBack.getCorreoValidacion()).isEqualTo(correoValidacion);

        correoValidacion.usuarioTemporal(null);
        assertThat(correoValidacion.getUsuarioTemporal()).isNull();
        assertThat(usuarioTemporalBack.getCorreoValidacion()).isNull();
    }
}
