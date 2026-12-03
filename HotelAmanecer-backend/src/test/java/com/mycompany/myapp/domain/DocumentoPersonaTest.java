package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.DocumentoPersonaTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTemporalTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DocumentoPersonaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentoPersona.class);
        DocumentoPersona documentoPersona1 = getDocumentoPersonaSample1();
        DocumentoPersona documentoPersona2 = new DocumentoPersona();
        assertThat(documentoPersona1).isNotEqualTo(documentoPersona2);

        documentoPersona2.setId(documentoPersona1.getId());
        assertThat(documentoPersona1).isEqualTo(documentoPersona2);

        documentoPersona2 = getDocumentoPersonaSample2();
        assertThat(documentoPersona1).isNotEqualTo(documentoPersona2);
    }

    @Test
    void usuarioTemporalTest() {
        DocumentoPersona documentoPersona = getDocumentoPersonaRandomSampleGenerator();
        UsuarioTemporal usuarioTemporalBack = getUsuarioTemporalRandomSampleGenerator();

        documentoPersona.setUsuarioTemporal(usuarioTemporalBack);
        assertThat(documentoPersona.getUsuarioTemporal()).isEqualTo(usuarioTemporalBack);

        documentoPersona.usuarioTemporal(null);
        assertThat(documentoPersona.getUsuarioTemporal()).isNull();
    }

    @Test
    void usuarioTest() {
        DocumentoPersona documentoPersona = getDocumentoPersonaRandomSampleGenerator();
        Usuario usuarioBack = getUsuarioRandomSampleGenerator();

        documentoPersona.setUsuario(usuarioBack);
        assertThat(documentoPersona.getUsuario()).isEqualTo(usuarioBack);

        documentoPersona.usuario(null);
        assertThat(documentoPersona.getUsuario()).isNull();
    }
}
