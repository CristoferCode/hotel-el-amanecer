package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.HabitacionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class HabitacionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Habitacion.class);
        Habitacion habitacion1 = getHabitacionSample1();
        Habitacion habitacion2 = new Habitacion();
        assertThat(habitacion1).isNotEqualTo(habitacion2);

        habitacion2.setId(habitacion1.getId());
        assertThat(habitacion1).isEqualTo(habitacion2);

        habitacion2 = getHabitacionSample2();
        assertThat(habitacion1).isNotEqualTo(habitacion2);
    }
}
