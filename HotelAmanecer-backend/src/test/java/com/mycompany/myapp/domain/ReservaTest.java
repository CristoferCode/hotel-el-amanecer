package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.ComprobanteTestSamples.*;
import static com.mycompany.myapp.domain.HabitacionTestSamples.*;
import static com.mycompany.myapp.domain.PagoTestSamples.*;
import static com.mycompany.myapp.domain.PromocionTestSamples.*;
import static com.mycompany.myapp.domain.ReservaTestSamples.*;
import static com.mycompany.myapp.domain.UsuarioTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReservaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Reserva.class);
        Reserva reserva1 = getReservaSample1();
        Reserva reserva2 = new Reserva();
        assertThat(reserva1).isNotEqualTo(reserva2);

        reserva2.setId(reserva1.getId());
        assertThat(reserva1).isEqualTo(reserva2);

        reserva2 = getReservaSample2();
        assertThat(reserva1).isNotEqualTo(reserva2);
    }

    @Test
    void pagoTest() {
        Reserva reserva = getReservaRandomSampleGenerator();
        Pago pagoBack = getPagoRandomSampleGenerator();

        reserva.addPago(pagoBack);
        assertThat(reserva.getPagos()).containsOnly(pagoBack);
        assertThat(pagoBack.getReserva()).isEqualTo(reserva);

        reserva.removePago(pagoBack);
        assertThat(reserva.getPagos()).doesNotContain(pagoBack);
        assertThat(pagoBack.getReserva()).isNull();

        reserva.pagos(new HashSet<>(Set.of(pagoBack)));
        assertThat(reserva.getPagos()).containsOnly(pagoBack);
        assertThat(pagoBack.getReserva()).isEqualTo(reserva);

        reserva.setPagos(new HashSet<>());
        assertThat(reserva.getPagos()).doesNotContain(pagoBack);
        assertThat(pagoBack.getReserva()).isNull();
    }

    @Test
    void usuarioTest() {
        Reserva reserva = getReservaRandomSampleGenerator();
        Usuario usuarioBack = getUsuarioRandomSampleGenerator();

        reserva.setUsuario(usuarioBack);
        assertThat(reserva.getUsuario()).isEqualTo(usuarioBack);

        reserva.usuario(null);
        assertThat(reserva.getUsuario()).isNull();
    }

    @Test
    void habitacionTest() {
        Reserva reserva = getReservaRandomSampleGenerator();
        Habitacion habitacionBack = getHabitacionRandomSampleGenerator();

        reserva.setHabitacion(habitacionBack);
        assertThat(reserva.getHabitacion()).isEqualTo(habitacionBack);

        reserva.habitacion(null);
        assertThat(reserva.getHabitacion()).isNull();
    }

    @Test
    void promocionTest() {
        Reserva reserva = getReservaRandomSampleGenerator();
        Promocion promocionBack = getPromocionRandomSampleGenerator();

        reserva.setPromocion(promocionBack);
        assertThat(reserva.getPromocion()).isEqualTo(promocionBack);

        reserva.promocion(null);
        assertThat(reserva.getPromocion()).isNull();
    }

    @Test
    void comprobanteTest() {
        Reserva reserva = getReservaRandomSampleGenerator();
        Comprobante comprobanteBack = getComprobanteRandomSampleGenerator();

        reserva.setComprobante(comprobanteBack);
        assertThat(reserva.getComprobante()).isEqualTo(comprobanteBack);
        assertThat(comprobanteBack.getReserva()).isEqualTo(reserva);

        reserva.comprobante(null);
        assertThat(reserva.getComprobante()).isNull();
        assertThat(comprobanteBack.getReserva()).isNull();
    }
}
