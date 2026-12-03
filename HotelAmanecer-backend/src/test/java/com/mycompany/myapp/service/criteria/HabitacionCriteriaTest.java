package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class HabitacionCriteriaTest {

    @Test
    void newHabitacionCriteriaHasAllFiltersNullTest() {
        var habitacionCriteria = new HabitacionCriteria();
        assertThat(habitacionCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void habitacionCriteriaFluentMethodsCreatesFiltersTest() {
        var habitacionCriteria = new HabitacionCriteria();

        setAllFilters(habitacionCriteria);

        assertThat(habitacionCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void habitacionCriteriaCopyCreatesNullFilterTest() {
        var habitacionCriteria = new HabitacionCriteria();
        var copy = habitacionCriteria.copy();

        assertThat(habitacionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(habitacionCriteria)
        );
    }

    @Test
    void habitacionCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var habitacionCriteria = new HabitacionCriteria();
        setAllFilters(habitacionCriteria);

        var copy = habitacionCriteria.copy();

        assertThat(habitacionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(habitacionCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var habitacionCriteria = new HabitacionCriteria();

        assertThat(habitacionCriteria).hasToString("HabitacionCriteria{}");
    }

    private static void setAllFilters(HabitacionCriteria habitacionCriteria) {
        habitacionCriteria.id();
        habitacionCriteria.tipoHabitacion();
        habitacionCriteria.numero();
        habitacionCriteria.capacidad();
        habitacionCriteria.precioPorNoche();
        habitacionCriteria.estado();
        habitacionCriteria.fechaFinLimpieza();
        habitacionCriteria.usuarioCreacion();
        habitacionCriteria.fechaCreacion();
        habitacionCriteria.usuarioModificacion();
        habitacionCriteria.fechaModificacion();
        habitacionCriteria.distinct();
    }

    private static Condition<HabitacionCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTipoHabitacion()) &&
                condition.apply(criteria.getNumero()) &&
                condition.apply(criteria.getCapacidad()) &&
                condition.apply(criteria.getPrecioPorNoche()) &&
                condition.apply(criteria.getEstado()) &&
                condition.apply(criteria.getFechaFinLimpieza()) &&
                condition.apply(criteria.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<HabitacionCriteria> copyFiltersAre(HabitacionCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTipoHabitacion(), copy.getTipoHabitacion()) &&
                condition.apply(criteria.getNumero(), copy.getNumero()) &&
                condition.apply(criteria.getCapacidad(), copy.getCapacidad()) &&
                condition.apply(criteria.getPrecioPorNoche(), copy.getPrecioPorNoche()) &&
                condition.apply(criteria.getEstado(), copy.getEstado()) &&
                condition.apply(criteria.getFechaFinLimpieza(), copy.getFechaFinLimpieza()) &&
                condition.apply(criteria.getUsuarioCreacion(), copy.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion(), copy.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion(), copy.getFechaModificacion()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
