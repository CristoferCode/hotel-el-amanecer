package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ReservaCriteriaTest {

    @Test
    void newReservaCriteriaHasAllFiltersNullTest() {
        var reservaCriteria = new ReservaCriteria();
        assertThat(reservaCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void reservaCriteriaFluentMethodsCreatesFiltersTest() {
        var reservaCriteria = new ReservaCriteria();

        setAllFilters(reservaCriteria);

        assertThat(reservaCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void reservaCriteriaCopyCreatesNullFilterTest() {
        var reservaCriteria = new ReservaCriteria();
        var copy = reservaCriteria.copy();

        assertThat(reservaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(reservaCriteria)
        );
    }

    @Test
    void reservaCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var reservaCriteria = new ReservaCriteria();
        setAllFilters(reservaCriteria);

        var copy = reservaCriteria.copy();

        assertThat(reservaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(reservaCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var reservaCriteria = new ReservaCriteria();

        assertThat(reservaCriteria).hasToString("ReservaCriteria{}");
    }

    private static void setAllFilters(ReservaCriteria reservaCriteria) {
        reservaCriteria.id();
        reservaCriteria.codigoReserva();
        reservaCriteria.fechaEntrada();
        reservaCriteria.horaEntrada();
        reservaCriteria.fechaSalida();
        reservaCriteria.horaSalida();
        reservaCriteria.cantidadHuespedes();
        reservaCriteria.cantidadNoches();
        reservaCriteria.descuentoAplicado();
        reservaCriteria.importeTotal();
        reservaCriteria.estado();
        reservaCriteria.fechaHoraCheckIn();
        reservaCriteria.fechaHoraCheckOut();
        reservaCriteria.recordatorio2DiasEnviado();
        reservaCriteria.recordatorio1DiaEnviado();
        reservaCriteria.usuarioCreacion();
        reservaCriteria.fechaCreacion();
        reservaCriteria.usuarioModificacion();
        reservaCriteria.fechaModificacion();
        reservaCriteria.pagoId();
        reservaCriteria.usuarioId();
        reservaCriteria.habitacionId();
        reservaCriteria.promocionId();
        reservaCriteria.comprobanteId();
        reservaCriteria.distinct();
    }

    private static Condition<ReservaCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCodigoReserva()) &&
                condition.apply(criteria.getFechaEntrada()) &&
                condition.apply(criteria.getHoraEntrada()) &&
                condition.apply(criteria.getFechaSalida()) &&
                condition.apply(criteria.getHoraSalida()) &&
                condition.apply(criteria.getCantidadHuespedes()) &&
                condition.apply(criteria.getCantidadNoches()) &&
                condition.apply(criteria.getDescuentoAplicado()) &&
                condition.apply(criteria.getImporteTotal()) &&
                condition.apply(criteria.getEstado()) &&
                condition.apply(criteria.getFechaHoraCheckIn()) &&
                condition.apply(criteria.getFechaHoraCheckOut()) &&
                condition.apply(criteria.getRecordatorio2DiasEnviado()) &&
                condition.apply(criteria.getRecordatorio1DiaEnviado()) &&
                condition.apply(criteria.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion()) &&
                condition.apply(criteria.getPagoId()) &&
                condition.apply(criteria.getUsuarioId()) &&
                condition.apply(criteria.getHabitacionId()) &&
                condition.apply(criteria.getPromocionId()) &&
                condition.apply(criteria.getComprobanteId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ReservaCriteria> copyFiltersAre(ReservaCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCodigoReserva(), copy.getCodigoReserva()) &&
                condition.apply(criteria.getFechaEntrada(), copy.getFechaEntrada()) &&
                condition.apply(criteria.getHoraEntrada(), copy.getHoraEntrada()) &&
                condition.apply(criteria.getFechaSalida(), copy.getFechaSalida()) &&
                condition.apply(criteria.getHoraSalida(), copy.getHoraSalida()) &&
                condition.apply(criteria.getCantidadHuespedes(), copy.getCantidadHuespedes()) &&
                condition.apply(criteria.getCantidadNoches(), copy.getCantidadNoches()) &&
                condition.apply(criteria.getDescuentoAplicado(), copy.getDescuentoAplicado()) &&
                condition.apply(criteria.getImporteTotal(), copy.getImporteTotal()) &&
                condition.apply(criteria.getEstado(), copy.getEstado()) &&
                condition.apply(criteria.getFechaHoraCheckIn(), copy.getFechaHoraCheckIn()) &&
                condition.apply(criteria.getFechaHoraCheckOut(), copy.getFechaHoraCheckOut()) &&
                condition.apply(criteria.getRecordatorio2DiasEnviado(), copy.getRecordatorio2DiasEnviado()) &&
                condition.apply(criteria.getRecordatorio1DiaEnviado(), copy.getRecordatorio1DiaEnviado()) &&
                condition.apply(criteria.getUsuarioCreacion(), copy.getUsuarioCreacion()) &&
                condition.apply(criteria.getFechaCreacion(), copy.getFechaCreacion()) &&
                condition.apply(criteria.getUsuarioModificacion(), copy.getUsuarioModificacion()) &&
                condition.apply(criteria.getFechaModificacion(), copy.getFechaModificacion()) &&
                condition.apply(criteria.getPagoId(), copy.getPagoId()) &&
                condition.apply(criteria.getUsuarioId(), copy.getUsuarioId()) &&
                condition.apply(criteria.getHabitacionId(), copy.getHabitacionId()) &&
                condition.apply(criteria.getPromocionId(), copy.getPromocionId()) &&
                condition.apply(criteria.getComprobanteId(), copy.getComprobanteId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
