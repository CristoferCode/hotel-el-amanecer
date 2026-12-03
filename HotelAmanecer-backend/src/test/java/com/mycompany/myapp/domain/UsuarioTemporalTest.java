package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.CorreoValidacionTestSamples.*;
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

class UsuarioTemporalTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UsuarioTemporal.class);
        UsuarioTemporal usuarioTemporal1 = getUsuarioTemporalSample1();
        UsuarioTemporal usuarioTemporal2 = new UsuarioTemporal();
        assertThat(usuarioTemporal1).isNotEqualTo(usuarioTemporal2);

        usuarioTemporal2.setId(usuarioTemporal1.getId());
        assertThat(usuarioTemporal1).isEqualTo(usuarioTemporal2);

        usuarioTemporal2 = getUsuarioTemporalSample2();
        assertThat(usuarioTemporal1).isNotEqualTo(usuarioTemporal2);
    }

    @Test
    void usuarioTest() {
        UsuarioTemporal usuarioTemporal = getUsuarioTemporalRandomSampleGenerator();
        Usuario usuarioBack = getUsuarioRandomSampleGenerator();

        usuarioTemporal.setUsuario(usuarioBack);
        assertThat(usuarioTemporal.getUsuario()).isEqualTo(usuarioBack);

        usuarioTemporal.usuario(null);
        assertThat(usuarioTemporal.getUsuario()).isNull();
    }

    @Test
    void correoValidacionTest() {
        UsuarioTemporal usuarioTemporal = getUsuarioTemporalRandomSampleGenerator();
        CorreoValidacion correoValidacionBack = getCorreoValidacionRandomSampleGenerator();

        usuarioTemporal.setCorreoValidacion(correoValidacionBack);
        assertThat(usuarioTemporal.getCorreoValidacion()).isEqualTo(correoValidacionBack);

        usuarioTemporal.correoValidacion(null);
        assertThat(usuarioTemporal.getCorreoValidacion()).isNull();
    }

    @Test
    void documentoPersonaTest() {
        UsuarioTemporal usuarioTemporal = getUsuarioTemporalRandomSampleGenerator();
        DocumentoPersona documentoPersonaBack = getDocumentoPersonaRandomSampleGenerator();

        usuarioTemporal.addDocumentoPersona(documentoPersonaBack);
        assertThat(usuarioTemporal.getDocumentoPersonas()).containsOnly(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.removeDocumentoPersona(documentoPersonaBack);
        assertThat(usuarioTemporal.getDocumentoPersonas()).doesNotContain(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuarioTemporal()).isNull();

        usuarioTemporal.documentoPersonas(new HashSet<>(Set.of(documentoPersonaBack)));
        assertThat(usuarioTemporal.getDocumentoPersonas()).containsOnly(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.setDocumentoPersonas(new HashSet<>());
        assertThat(usuarioTemporal.getDocumentoPersonas()).doesNotContain(documentoPersonaBack);
        assertThat(documentoPersonaBack.getUsuarioTemporal()).isNull();
    }

    @Test
    void telefonoPersonaTest() {
        UsuarioTemporal usuarioTemporal = getUsuarioTemporalRandomSampleGenerator();
        TelefonoPersona telefonoPersonaBack = getTelefonoPersonaRandomSampleGenerator();

        usuarioTemporal.addTelefonoPersona(telefonoPersonaBack);
        assertThat(usuarioTemporal.getTelefonoPersonas()).containsOnly(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.removeTelefonoPersona(telefonoPersonaBack);
        assertThat(usuarioTemporal.getTelefonoPersonas()).doesNotContain(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuarioTemporal()).isNull();

        usuarioTemporal.telefonoPersonas(new HashSet<>(Set.of(telefonoPersonaBack)));
        assertThat(usuarioTemporal.getTelefonoPersonas()).containsOnly(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.setTelefonoPersonas(new HashSet<>());
        assertThat(usuarioTemporal.getTelefonoPersonas()).doesNotContain(telefonoPersonaBack);
        assertThat(telefonoPersonaBack.getUsuarioTemporal()).isNull();
    }

    @Test
    void reporteIncidenciaTest() {
        UsuarioTemporal usuarioTemporal = getUsuarioTemporalRandomSampleGenerator();
        ReporteIncidencia reporteIncidenciaBack = getReporteIncidenciaRandomSampleGenerator();

        usuarioTemporal.addReporteIncidencia(reporteIncidenciaBack);
        assertThat(usuarioTemporal.getReporteIncidencias()).containsOnly(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.removeReporteIncidencia(reporteIncidenciaBack);
        assertThat(usuarioTemporal.getReporteIncidencias()).doesNotContain(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuarioTemporal()).isNull();

        usuarioTemporal.reporteIncidencias(new HashSet<>(Set.of(reporteIncidenciaBack)));
        assertThat(usuarioTemporal.getReporteIncidencias()).containsOnly(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuarioTemporal()).isEqualTo(usuarioTemporal);

        usuarioTemporal.setReporteIncidencias(new HashSet<>());
        assertThat(usuarioTemporal.getReporteIncidencias()).doesNotContain(reporteIncidenciaBack);
        assertThat(reporteIncidenciaBack.getUsuarioTemporal()).isNull();
    }
}
