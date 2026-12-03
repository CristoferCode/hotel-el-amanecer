package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.TelefonoPersonaTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTemporalTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TelefonoPersonaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TelefonoPersona.class);
        TelefonoPersona telefonoPersona1 = getTelefonoPersonaSample1();
        TelefonoPersona telefonoPersona2 = new TelefonoPersona();
        assertThat(telefonoPersona1).isNotEqualTo(telefonoPersona2);

        telefonoPersona2.setId(telefonoPersona1.getId());
        assertThat(telefonoPersona1).isEqualTo(telefonoPersona2);

        telefonoPersona2 = getTelefonoPersonaSample2();
        assertThat(telefonoPersona1).isNotEqualTo(telefonoPersona2);
    }

    @Test
    void usuarioTemporalTest() {
        TelefonoPersona telefonoPersona = getTelefonoPersonaRandomSampleGenerator();
        UsuarioTemporal usuarioTemporalBack = getUsuarioTemporalRandomSampleGenerator();

        telefonoPersona.setUsuarioTemporal(usuarioTemporalBack);
        assertThat(telefonoPersona.getUsuarioTemporal()).isEqualTo(usuarioTemporalBack);

        telefonoPersona.usuarioTemporal(null);
        assertThat(telefonoPersona.getUsuarioTemporal()).isNull();
    }

    @Test
    void usuarioTest() {
        TelefonoPersona telefonoPersona = getTelefonoPersonaRandomSampleGenerator();
        Usuario usuarioBack = getUsuarioRandomSampleGenerator();

        telefonoPersona.setUsuario(usuarioBack);
        assertThat(telefonoPersona.getUsuario()).isEqualTo(usuarioBack);

        telefonoPersona.usuario(null);
        assertThat(telefonoPersona.getUsuario()).isNull();
    }
}
