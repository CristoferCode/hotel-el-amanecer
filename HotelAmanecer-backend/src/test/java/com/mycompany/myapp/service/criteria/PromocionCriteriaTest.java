package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PromocionCriteriaTest {

    @Test
    void newPromocionCriteriaHasAllFiltersNullTest() {
        var promocionCriteria = new PromocionCriteria();
        assertThat(promocionCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void promocionCriteriaFluentMethodsCreatesFiltersTest() {
        var promocionCriteria = new PromocionCriteria();

        setAllFilters(promocionCriteria);

        assertThat(promocionCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void promocionCriteriaCopyCreatesNullFilterTest() {
        var promocionCriteria = new PromocionCriteria();
        var copy = promocionCriteria.copy();

        assertThat(promocionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(promocionCriteria)
        );
    }

    @Test
    void promocionCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var promocionCriteria = new PromocionCriteria();
        setAllFilters(promocionCriteria);

        var copy = promocionCriteria.copy();

        assertThat(promocionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(promocionCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var promocionCriteria = new PromocionCriteria();

        assertThat(promocionCriteria).hasToString("PromocionCriteria{}");
    }

    private static void setAllFilters(PromocionCriteria promocionCriteria) {
        promocionCriteria.id();
        promocionCriteria.codigoPromocion();
        promocionCriteria.descripcion();
        promocionCriteria.categoria();
        promocionCriteria.tipoDescuento();
        promocionCriteria.valorDescuento();
        promocionCriteria.minNoches();
        promocionCriteria.minHuespedes();
        promocionCriteria.fechaInicio();
        promocionCriteria.fechaFin();
        promocionCriteria.activo();
        promocionCriteria.usuarioCreacion();
        promocionCriteria.fechaCreacion();
        promocionCriteria.usuarioModificacion();
        promocionCriteria.fechaModificacion();
        promocionCriteria.distinct();
    }

    private static Condition<PromocionCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCodigoPromocion()) &&
                condition.apply(criteria.getDescripcion()) &&
                condition.apply(criteria.getCategoria()) &&
                condition.apply(criteria.getTipoDescuento()) &&
                condition.apply(criteria.getValorDescuento()) &&
                condition.apply(criteria.getMinNoches()) &&
                condition.apply(criteria.getMinHuespedes()) &&
                condition.apply(criteria.getFechaInicio()) &&
                condition.apply(criteria.getFechaFin()) &&
                condition.apply(criteria.getActivo()) &&
                condition.apply(criteria.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PromocionCriteria> copyFiltersAre(PromocionCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCodigoPromocion(), copy.getCodigoPromocion()) &&
                condition.apply(criteria.getDescripcion(), copy.getDescripcion()) &&
                condition.apply(criteria.getCategoria(), copy.getCategoria()) &&
                condition.apply(criteria.getTipoDescuento(), copy.getTipoDescuento()) &&
                condition.apply(criteria.getValorDescuento(), copy.getValorDescuento()) &&
                condition.apply(criteria.getMinNoches(), copy.getMinNoches()) &&
                condition.apply(criteria.getMinHuespedes(), copy.getMinHuespedes()) &&
                condition.apply(criteria.getFechaInicio(), copy.getFechaInicio()) &&
                condition.apply(criteria.getFechaFin(), copy.getFechaFin()) &&
                condition.apply(criteria.getActivo(), copy.getActivo()) &&
                condition.apply(criteria.getUsuarioCreacion(), copy.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion(), copy.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion(), copy.getFechaModificacion()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
