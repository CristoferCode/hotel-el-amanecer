package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.ComprobanteTestSamples.*;
import static com.mycompany.myapp.domain.ReservaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ComprobanteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Comprobante.class);
        Comprobante comprobante1 = getComprobanteSample1();
        Comprobante comprobante2 = new Comprobante();
        assertThat(comprobante1).isNotEqualTo(comprobante2);

        comprobante2.setId(comprobante1.getId());
        assertThat(comprobante1).isEqualTo(comprobante2);

        comprobante2 = getComprobanteSample2();
        assertThat(comprobante1).isNotEqualTo(comprobante2);
    }

    @Test
    void reservaTest() {
        Comprobante comprobante = getComprobanteRandomSampleGenerator();
        Reserva reservaBack = getReservaRandomSampleGenerator();

        comprobante.setReserva(reservaBack);
        assertThat(comprobante.getReserva()).isEqualTo(reservaBack);

        comprobante.reserva(null);
        assertThat(comprobante.getReserva()).isNull();
    }
}
