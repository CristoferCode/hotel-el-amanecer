package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.ReporteIncidenciaTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTemporalTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReporteIncidenciaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReporteIncidencia.class);
        ReporteIncidencia reporteIncidencia1 = getReporteIncidenciaSample1();
        ReporteIncidencia reporteIncidencia2 = new ReporteIncidencia();
        assertThat(reporteIncidencia1).isNotEqualTo(reporteIncidencia2);

        reporteIncidencia2.setId(reporteIncidencia1.getId());
        assertThat(reporteIncidencia1).isEqualTo(reporteIncidencia2);

        reporteIncidencia2 = getReporteIncidenciaSample2();
        assertThat(reporteIncidencia1).isNotEqualTo(reporteIncidencia2);
    }

    @Test
    void usuarioTemporalTest() {
        ReporteIncidencia reporteIncidencia = getReporteIncidenciaRandomSampleGenerator();
        UsuarioTemporal usuarioTemporalBack = getUsuarioTemporalRandomSampleGenerator();

        reporteIncidencia.setUsuarioTemporal(usuarioTemporalBack);
        assertThat(reporteIncidencia.getUsuarioTemporal()).isEqualTo(usuarioTemporalBack);

        reporteIncidencia.usuarioTemporal(null);
        assertThat(reporteIncidencia.getUsuarioTemporal()).isNull();
    }

    @Test
    void usuarioTest() {
        ReporteIncidencia reporteIncidencia = getReporteIncidenciaRandomSampleGenerator();
        Usuario usuarioBack = getUsuarioRandomSampleGenerator();

        reporteIncidencia.setUsuario(usuarioBack);
        assertThat(reporteIncidencia.getUsuario()).isEqualTo(usuarioBack);

        reporteIncidencia.usuario(null);
        assertThat(reporteIncidencia.getUsuario()).isNull();
    }
}
