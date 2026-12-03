package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class UsuarioCriteriaTest {

    @Test
    void newUsuarioCriteriaHasAllFiltersNullTest() {
        var usuarioCriteria = new UsuarioCriteria();
        assertThat(usuarioCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void usuarioCriteriaFluentMethodsCreatesFiltersTest() {
        var usuarioCriteria = new UsuarioCriteria();

        setAllFilters(usuarioCriteria);

        assertThat(usuarioCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void usuarioCriteriaCopyCreatesNullFilterTest() {
        var usuarioCriteria = new UsuarioCriteria();
        var copy = usuarioCriteria.copy();

        assertThat(usuarioCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(usuarioCriteria)
        );
    }

    @Test
    void usuarioCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var usuarioCriteria = new UsuarioCriteria();
        setAllFilters(usuarioCriteria);

        var copy = usuarioCriteria.copy();

        assertThat(usuarioCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(usuarioCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var usuarioCriteria = new UsuarioCriteria();

        assertThat(usuarioCriteria).hasToString("UsuarioCriteria{}");
    }

    private static void setAllFilters(UsuarioCriteria usuarioCriteria) {
        usuarioCriteria.id();
        usuarioCriteria.nombres();
        usuarioCriteria.apellidos();
        usuarioCriteria.correo();
        usuarioCriteria.estado();
        usuarioCriteria.intentosFallidos();
        usuarioCriteria.usuarioCreacion();
        usuarioCriteria.fechaCreacion();
        usuarioCriteria.usuarioModificacion();
        usuarioCriteria.fechaModificacion();
        usuarioCriteria.userId();
        usuarioCriteria.documentoPersonaId();
        usuarioCriteria.telefonoPersonaId();
        usuarioCriteria.reporteIncidenciaId();
        usuarioCriteria.usuarioTemporalId();
        usuarioCriteria.distinct();
    }

    private static Condition<UsuarioCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNombres()) &&
                condition.apply(criteria.getApellidos()) &&
                condition.apply(criteria.getCorreo()) &&
                condition.apply(criteria.getEstado()) &&
                condition.apply(criteria.getIntentosFallidos()) &&
                condition.apply(criteria.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion()) &&
                condition.apply(criteria.getUserId()) &&
                condition.apply(criteria.getDocumentoPersonaId()) &&
                condition.apply(criteria.getTelefonoPersonaId()) &&
                condition.apply(criteria.getReporteIncidenciaId()) &&
                condition.apply(criteria.getUsuarioTemporalId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<UsuarioCriteria> copyFiltersAre(UsuarioCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNombres(), copy.getNombres()) &&
                condition.apply(criteria.getApellidos(), copy.getApellidos()) &&
                condition.apply(criteria.getCorreo(), copy.getCorreo()) &&
                condition.apply(criteria.getEstado(), copy.getEstado()) &&
                condition.apply(criteria.getIntentosFallidos(), copy.getIntentosFallidos()) &&
                condition.apply(criteria.getUsuarioCreacion(), copy.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion(), copy.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion(), copy.getFechaModificacion()) &&
                condition.apply(criteria.getUserId(), copy.getUserId()) &&
                condition.apply(criteria.getDocumentoPersonaId(), copy.getDocumentoPersonaId()) &&
                condition.apply(criteria.getTelefonoPersonaId(), copy.getTelefonoPersonaId()) &&
                condition.apply(criteria.getReporteIncidenciaId(), copy.getReporteIncidenciaId()) &&
                condition.apply(criteria.getUsuarioTemporalId(), copy.getUsuarioTemporalId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
