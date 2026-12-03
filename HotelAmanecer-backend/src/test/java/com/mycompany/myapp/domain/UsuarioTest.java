package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.DocumentoPersonaTestSamples.*;
import static com.mycompany.myapp.domain.ReporteIncidenciaTestSamples.*;
import static com.mycompany.myapp.domain.TelefonoPersonaTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTemporalTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UsuarioTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Usuario.class);
        Usuario usuario1 = getUsuarioSample1();
        Usuario usuario2 = new Usuario();
        assertThat(usuario1).isNotEqualTo(usuario2);

        usuario2.setId(usuario1.getId());
        assertThat(usuario1).isEqualTo(usuario2);

        usuario2 = getUsuarioSample2();
        assertThat(usuario1).isNotEqualTo(usuario2);
    }

    @Test
    void documentoPersonaTest() {
        Usuario usuario = getUsuarioRandomSampleGenerator();
        DocumentoPersona documentoPersonaBack = getDocumentoPersonaRandomSampleGenerator();

        usuario.addDocumentoPersona(documentoPersonaBack);
        assertThat(usuario.getDocumentoPersonas()).containsOnly(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuario()).isEqualTo(usuario);

        usuario.removeDocumentoPersona(documentoPersonaBack);
        assertThat(usuario.getDocumentoPersonas()).doesNotContain(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuario()).isNull();

        usuario.documentoPersonas(new HashSet<>(Set.of(documentoPersonaBack)));
        assertThat(usuario.getDocumentoPersonas()).containsOnly(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuario()).isEqualTo(usuario);

        usuario.setDocumentoPersonas(new HashSet<>());
        assertThat(usuario.getDocumentoPersonas()).doesNotContain(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuario()).isNull();
    }

    @Test
    void telefonoPersonaTest() {
        Usuario usuario = getUsuarioRandomSampleGenerator();
        TelefonoPersona telefonoPersonaBack = getTelefonoPersonaRandomSampleGenerator();

        usuario.addTelefonoPersona(telefonoPersonaBack);
        assertThat(usuario.getTelefonoPersonas()).containsOnly(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuario()).isEqualTo(usuario);

        usuario.removeTelefonoPersona(telefonoPersonaBack);
        assertThat(usuario.getTelefonoPersonas()).doesNotContain(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuario()).isNull();

        usuario.telefonoPersonas(new HashSet<>(Set.of(telefonoPersonaBack)));
        assertThat(usuario.getTelefonoPersonas()).containsOnly(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuario()).isEqualTo(usuario);

        usuario.setTelefonoPersonas(new HashSet<>());
        assertThat(usuario.getTelefonoPersonas()).doesNotContain(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuario()).isNull();
    }

    @Test
    void reporteIncidenciaTest() {
        Usuario usuario = getUsuarioRandomSampleGenerator();
        ReporteIncidencia reporteIncidenciaBack = getReporteIncidenciaRandomSampleGenerator();

        usuario.addReporteIncidencia(reporteIncidenciaBack);
        assertThat(usuario.getReporteIncidencias()).containsOnly(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuario()).isEqualTo(usuario);

        usuario.removeReporteIncidencia(reporteIncidenciaBack);
        assertThat(usuario.getReporteIncidencias()).doesNotContain(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuario()).isNull();

        usuario.reporteIncidencias(new HashSet<>(Set.of(reporteIncidenciaBack)));
        assertThat(usuario.getReporteIncidencias()).containsOnly(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuario()).isEqualTo(usuario);

        usuario.setReporteIncidencias(new HashSet<>());
        assertThat(usuario.getReporteIncidencias()).doesNotContain(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuario()).isNull();
    }

    @Test
    void usuarioTemporalTest() {
        Usuario usuario = getUsuarioRandomSampleGenerator();
        UsuarioTemporal usuarioTemporalBack = getUsuarioTemporalRandomSampleGenerator();

        usuario.setUsuarioTemporal(usuarioTemporalBack);
        assertThat(usuario.getUsuarioTemporal()).isEqualTo(usuarioTemporalBack);
        assertThat(usuarioTemporalBack.getUsuario()).isEqualTo(usuario);

        usuario.usuarioTemporal(null);
        assertThat(usuario.getUsuarioTemporal()).isNull();
        assertThat(usuarioTemporalBack.getUsuario()).isNull();
    }
}
