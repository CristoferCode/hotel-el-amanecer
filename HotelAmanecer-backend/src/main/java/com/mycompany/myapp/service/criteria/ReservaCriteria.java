package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Reserva} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.ReservaResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /reservas?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReservaCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EstadoReserva
     */
    public static class EstadoReservaFilter extends Filter<EstadoReserva> {

        public EstadoReservaFilter() {}

        public EstadoReservaFilter(EstadoReservaFilter filter) {
            super(filter);
        }

        @Override
        public EstadoReservaFilter copy() {
            return new EstadoReservaFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter codigoReserva;

    private LocalDateFilter fechaEntrada;

    private StringFilter horaEntrada;

    private LocalDateFilter fechaSalida;

    private StringFilter horaSalida;

    private IntegerFilter cantidadHuespedes;

    private IntegerFilter cantidadNoches;

    private BigDecimalFilter descuentoAplicado;

    private BigDecimalFilter importeTotal;

    private EstadoReservaFilter estado;

    private InstantFilter fechaHoraCheckIn;

    private InstantFilter fechaHoraCheckOut;

    private BooleanFilter recordatorio2DiasEnviado;

    private BooleanFilter recordatorio1DiaEnviado;

    private StringFilter usuarioCreacion;

    private InstantFilter fechaCreacion;

    private StringFilter usuarioModificacion;

    private InstantFilter fechaModificacion;

    private LongFilter pagoId;

    private LongFilter usuarioId;

    private LongFilter habitacionId;

    private LongFilter promocionId;

    private LongFilter comprobanteId;

    private Boolean distinct;

    public ReservaCriteria() {}

    public ReservaCriteria(ReservaCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.codigoReserva = other.optionalCodigoReserva().map(StringFilter::copy).orElse(null);
        this.fechaEntrada = other.optionalFechaEntrada().map(LocalDateFilter::copy).orElse(null);
        this.horaEntrada = other.optionalHoraEntrada().map(StringFilter::copy).orElse(null);
        this.fechaSalida = other.optionalFechaSalida().map(LocalDateFilter::copy).orElse(null);
        this.horaSalida = other.optionalHoraSalida().map(StringFilter::copy).orElse(null);
        this.cantidadHuespedes = other.optionalCantidadHuespedes().map(IntegerFilter::copy).orElse(null);
        this.cantidadNoches = other.optionalCantidadNoches().map(IntegerFilter::copy).orElse(null);
        this.descuentoAplicado = other.optionalDescuentoAplicado().map(BigDecimalFilter::copy).orElse(null);
        this.importeTotal = other.optionalImporteTotal().map(BigDecimalFilter::copy).orElse(null);
        this.estado = other.optionalEstado().map(EstadoReservaFilter::copy).orElse(null);
        this.fechaHoraCheckIn = other.optionalFechaHoraCheckIn().map(InstantFilter::copy).orElse(null);
        this.fechaHoraCheckOut = other.optionalFechaHoraCheckOut().map(InstantFilter::copy).orElse(null);
        this.recordatorio2DiasEnviado = other.optionalRecordatorio2DiasEnviado().map(BooleanFilter::copy).orElse(null);
        this.recordatorio1DiaEnviado = other.optionalRecordatorio1DiaEnviado().map(BooleanFilter::copy).orElse(null);
        this.usuarioCreacion = other.optionalUsuarioCreacion().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.usuarioModificacion = other.optionalUsuarioModificacion().map(StringFilter::copy).orElse(null);
        this.fechaModificacion = other.optionalFechaModificacion().map(InstantFilter::copy).orElse(null);
        this.pagoId = other.optionalPagoId().map(LongFilter::copy).orElse(null);
        this.usuarioId = other.optionalUsuarioId().map(LongFilter::copy).orElse(null);
        this.habitacionId = other.optionalHabitacionId().map(LongFilter::copy).orElse(null);
        this.promocionId = other.optionalPromocionId().map(LongFilter::copy).orElse(null);
        this.comprobanteId = other.optionalComprobanteId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ReservaCriteria copy() {
        return new ReservaCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getCodigoReserva() {
        return codigoReserva;
    }

    public Optional<StringFilter> optionalCodigoReserva() {
        return Optional.ofNullable(codigoReserva);
    }

    public StringFilter codigoReserva() {
        if (codigoReserva == null) {
            setCodigoReserva(new StringFilter());
        }
        return codigoReserva;
    }

    public void setCodigoReserva(StringFilter codigoReserva) {
        this.codigoReserva = codigoReserva;
    }

    public LocalDateFilter getFechaEntrada() {
        return fechaEntrada;
    }

    public Optional<LocalDateFilter> optionalFechaEntrada() {
        return Optional.ofNullable(fechaEntrada);
    }

    public LocalDateFilter fechaEntrada() {
        if (fechaEntrada == null) {
            setFechaEntrada(new LocalDateFilter());
        }
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDateFilter fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public StringFilter getHoraEntrada() {
        return horaEntrada;
    }

    public Optional<StringFilter> optionalHoraEntrada() {
        return Optional.ofNullable(horaEntrada);
    }

    public StringFilter horaEntrada() {
        if (horaEntrada == null) {
            setHoraEntrada(new StringFilter());
        }
        return horaEntrada;
    }

    public void setHoraEntrada(StringFilter horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalDateFilter getFechaSalida() {
        return fechaSalida;
    }

    public Optional<LocalDateFilter> optionalFechaSalida() {
        return Optional.ofNullable(fechaSalida);
    }

    public LocalDateFilter fechaSalida() {
        if (fechaSalida == null) {
            setFechaSalida(new LocalDateFilter());
        }
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateFilter fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public StringFilter getHoraSalida() {
        return horaSalida;
    }

    public Optional<StringFilter> optionalHoraSalida() {
        return Optional.ofNullable(horaSalida);
    }

    public StringFilter horaSalida() {
        if (horaSalida == null) {
            setHoraSalida(new StringFilter());
        }
        return horaSalida;
    }

    public void setHoraSalida(StringFilter horaSalida) {
        this.horaSalida = horaSalida;
    }

    public IntegerFilter getCantidadHuespedes() {
        return cantidadHuespedes;
    }

    public Optional<IntegerFilter> optionalCantidadHuespedes() {
        return Optional.ofNullable(cantidadHuespedes);
    }

    public IntegerFilter cantidadHuespedes() {
        if (cantidadHuespedes == null) {
            setCantidadHuespedes(new IntegerFilter());
        }
        return cantidadHuespedes;
    }

    public void setCantidadHuespedes(IntegerFilter cantidadHuespedes) {
        this.cantidadHuespedes = cantidadHuespedes;
    }

    public IntegerFilter getCantidadNoches() {
        return cantidadNoches;
    }

    public Optional<IntegerFilter> optionalCantidadNoches() {
        return Optional.ofNullable(cantidadNoches);
    }

    public IntegerFilter cantidadNoches() {
        if (cantidadNoches == null) {
            setCantidadNoches(new IntegerFilter());
        }
        return cantidadNoches;
    }

    public void setCantidadNoches(IntegerFilter cantidadNoches) {
        this.cantidadNoches = cantidadNoches;
    }

    public BigDecimalFilter getDescuentoAplicado() {
        return descuentoAplicado;
    }

    public Optional<BigDecimalFilter> optionalDescuentoAplicado() {
        return Optional.ofNullable(descuentoAplicado);
    }

    public BigDecimalFilter descuentoAplicado() {
        if (descuentoAplicado == null) {
            setDescuentoAplicado(new BigDecimalFilter());
        }
        return descuentoAplicado;
    }

    public void setDescuentoAplicado(BigDecimalFilter descuentoAplicado) {
        this.descuentoAplicado = descuentoAplicado;
    }

    public BigDecimalFilter getImporteTotal() {
        return importeTotal;
    }

    public Optional<BigDecimalFilter> optionalImporteTotal() {
        return Optional.ofNullable(importeTotal);
    }

    public BigDecimalFilter importeTotal() {
        if (importeTotal == null) {
            setImporteTotal(new BigDecimalFilter());
        }
        return importeTotal;
    }

    public void setImporteTotal(BigDecimalFilter importeTotal) {
        this.importeTotal = importeTotal;
    }

    public EstadoReservaFilter getEstado() {
        return estado;
    }

    public Optional<EstadoReservaFilter> optionalEstado() {
        return Optional.ofNullable(estado);
    }

    public EstadoReservaFilter estado() {
        if (estado == null) {
            setEstado(new EstadoReservaFilter());
        }
        return estado;
    }

    public void setEstado(EstadoReservaFilter estado) {
        this.estado = estado;
    }

    public InstantFilter getFechaHoraCheckIn() {
        return fechaHoraCheckIn;
    }

    public Optional<InstantFilter> optionalFechaHoraCheckIn() {
        return Optional.ofNullable(fechaHoraCheckIn);
    }

    public InstantFilter fechaHoraCheckIn() {
        if (fechaHoraCheckIn == null) {
            setFechaHoraCheckIn(new InstantFilter());
        }
        return fechaHoraCheckIn;
    }

    public void setFechaHoraCheckIn(InstantFilter fechaHoraCheckIn) {
        this.fechaHoraCheckIn = fechaHoraCheckIn;
    }

    public InstantFilter getFechaHoraCheckOut() {
        return fechaHoraCheckOut;
    }

    public Optional<InstantFilter> optionalFechaHoraCheckOut() {
        return Optional.ofNullable(fechaHoraCheckOut);
    }

    public InstantFilter fechaHoraCheckOut() {
        if (fechaHoraCheckOut == null) {
            setFechaHoraCheckOut(new InstantFilter());
        }
        return fechaHoraCheckOut;
    }

    public void setFechaHoraCheckOut(InstantFilter fechaHoraCheckOut) {
        this.fechaHoraCheckOut = fechaHoraCheckOut;
    }

    public BooleanFilter getRecordatorio2DiasEnviado() {
        return recordatorio2DiasEnviado;
    }

    public Optional<BooleanFilter> optionalRecordatorio2DiasEnviado() {
        return Optional.ofNullable(recordatorio2DiasEnviado);
    }

    public BooleanFilter recordatorio2DiasEnviado() {
        if (recordatorio2DiasEnviado == null) {
            setRecordatorio2DiasEnviado(new BooleanFilter());
        }
        return recordatorio2DiasEnviado;
    }

    public void setRecordatorio2DiasEnviado(BooleanFilter recordatorio2DiasEnviado) {
        this.recordatorio2DiasEnviado = recordatorio2DiasEnviado;
    }

    public BooleanFilter getRecordatorio1DiaEnviado() {
        return recordatorio1DiaEnviado;
    }

    public Optional<BooleanFilter> optionalRecordatorio1DiaEnviado() {
        return Optional.ofNullable(recordatorio1DiaEnviado);
    }

    public BooleanFilter recordatorio1DiaEnviado() {
        if (recordatorio1DiaEnviado == null) {
            setRecordatorio1DiaEnviado(new BooleanFilter());
        }
        return recordatorio1DiaEnviado;
    }

    public void setRecordatorio1DiaEnviado(BooleanFilter recordatorio1DiaEnviado) {
        this.recordatorio1DiaEnviado = recordatorio1DiaEnviado;
    }

    public StringFilter getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public Optional<StringFilter> optionalUsuarioCreacion() {
        return Optional.ofNullable(usuarioCreacion);
    }

    public StringFilter usuarioCreacion() {
        if (usuarioCreacion == null) {
            setUsuarioCreacion(new StringFilter());
        }
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(StringFilter usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public InstantFilter getFechaCreacion() {
        return fechaCreacion;
    }

    public Optional<InstantFilter> optionalFechaCreacion() {
        return Optional.ofNullable(fechaCreacion);
    }

    public InstantFilter fechaCreacion() {
        if (fechaCreacion == null) {
            setFechaCreacion(new InstantFilter());
        }
        return fechaCreacion;
    }

    public void setFechaCreacion(InstantFilter fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public StringFilter getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public Optional<StringFilter> optionalUsuarioModificacion() {
        return Optional.ofNullable(usuarioModificacion);
    }

    public StringFilter usuarioModificacion() {
        if (usuarioModificacion == null) {
            setUsuarioModificacion(new StringFilter());
        }
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(StringFilter usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public InstantFilter getFechaModificacion() {
        return fechaModificacion;
    }

    public Optional<InstantFilter> optionalFechaModificacion() {
        return Optional.ofNullable(fechaModificacion);
    }

    public InstantFilter fechaModificacion() {
        if (fechaModificacion == null) {
            setFechaModificacion(new InstantFilter());
        }
        return fechaModificacion;
    }

    public void setFechaModificacion(InstantFilter fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public LongFilter getPagoId() {
        return pagoId;
    }

    public Optional<LongFilter> optionalPagoId() {
        return Optional.ofNullable(pagoId);
    }

    public LongFilter pagoId() {
        if (pagoId == null) {
            setPagoId(new LongFilter());
        }
        return pagoId;
    }

    public void setPagoId(LongFilter pagoId) {
        this.pagoId = pagoId;
    }

    public LongFilter getUsuarioId() {
        return usuarioId;
    }

    public Optional<LongFilter> optionalUsuarioId() {
        return Optional.ofNullable(usuarioId);
    }

    public LongFilter usuarioId() {
        if (usuarioId == null) {
            setUsuarioId(new LongFilter());
        }
        return usuarioId;
    }

    public void setUsuarioId(LongFilter usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LongFilter getHabitacionId() {
        return habitacionId;
    }

    public Optional<LongFilter> optionalHabitacionId() {
        return Optional.ofNullable(habitacionId);
    }

    public LongFilter habitacionId() {
        if (habitacionId == null) {
            setHabitacionId(new LongFilter());
        }
        return habitacionId;
    }

    public void setHabitacionId(LongFilter habitacionId) {
        this.habitacionId = habitacionId;
    }

    public LongFilter getPromocionId() {
        return promocionId;
    }

    public Optional<LongFilter> optionalPromocionId() {
        return Optional.ofNullable(promocionId);
    }

    public LongFilter promocionId() {
        if (promocionId == null) {
            setPromocionId(new LongFilter());
        }
        return promocionId;
    }

    public void setPromocionId(LongFilter promocionId) {
        this.promocionId = promocionId;
    }

    public LongFilter getComprobanteId() {
        return comprobanteId;
    }

    public Optional<LongFilter> optionalComprobanteId() {
        return Optional.ofNullable(comprobanteId);
    }

    public LongFilter comprobanteId() {
        if (comprobanteId == null) {
            setComprobanteId(new LongFilter());
        }
        return comprobanteId;
    }

    public void setComprobanteId(LongFilter comprobanteId) {
        this.comprobanteId = comprobanteId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ReservaCriteria that = (ReservaCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(codigoReserva, that.codigoReserva) &&
            Objects.equals(fechaEntrada, that.fechaEntrada) &&
            Objects.equals(horaEntrada, that.horaEntrada) &&
            Objects.equals(fechaSalida, that.fechaSalida) &&
            Objects.equals(horaSalida, that.horaSalida) &&
            Objects.equals(cantidadHuespedes, that.cantidadHuespedes) &&
            Objects.equals(cantidadNoches, that.cantidadNoches) &&
            Objects.equals(descuentoAplicado, that.descuentoAplicado) &&
            Objects.equals(importeTotal, that.importeTotal) &&
            Objects.equals(estado, that.estado) &&
            Objects.equals(fechaHoraCheckIn, that.fechaHoraCheckIn) &&
            Objects.equals(fechaHoraCheckOut, that.fechaHoraCheckOut) &&
            Objects.equals(recordatorio2DiasEnviado, that.recordatorio2DiasEnviado) &&
            Objects.equals(recordatorio1DiaEnviado, that.recordatorio1DiaEnviado) &&
            Objects.equals(usuarioCreacion, that.usuarioCreacion) &&
            Objects.equals(fechaCreacion, that.fechaCreacion) &&
            Objects.equals(usuarioModificacion, that.usuarioModificacion) &&
            Objects.equals(fechaModificacion, that.fechaModificacion) &&
            Objects.equals(pagoId, that.pagoId) &&
            Objects.equals(usuarioId, that.usuarioId) &&
            Objects.equals(habitacionId, that.habitacionId) &&
            Objects.equals(promocionId, that.promocionId) &&
            Objects.equals(comprobanteId, that.comprobanteId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            codigoReserva,
            fechaEntrada,
            horaEntrada,
            fechaSalida,
            horaSalida,
            cantidadHuespedes,
            cantidadNoches,
            descuentoAplicado,
            importeTotal,
            estado,
            fechaHoraCheckIn,
            fechaHoraCheckOut,
            recordatorio2DiasEnviado,
            recordatorio1DiaEnviado,
            usuarioCreacion,
            fechaCreacion,
            usuarioModificacion,
            fechaModificacion,
            pagoId,
            usuarioId,
            habitacionId,
            promocionId,
            comprobanteId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReservaCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCodigoReserva().map(f -> "codigoReserva=" + f + ", ").orElse("") +
            optionalFechaEntrada().map(f -> "fechaEntrada=" + f + ", ").orElse("") +
            optionalHoraEntrada().map(f -> "horaEntrada=" + f + ", ").orElse("") +
            optionalFechaSalida().map(f -> "fechaSalida=" + f + ", ").orElse("") +
            optionalHoraSalida().map(f -> "horaSalida=" + f + ", ").orElse("") +
            optionalCantidadHuespedes().map(f -> "cantidadHuespedes=" + f + ", ").orElse("") +
            optionalCantidadNoches().map(f -> "cantidadNoches=" + f + ", ").orElse("") +
            optionalDescuentoAplicado().map(f -> "descuentoAplicado=" + f + ", ").orElse("") +
            optionalImporteTotal().map(f -> "importeTotal=" + f + ", ").orElse("") +
            optionalEstado().map(f -> "estado=" + f + ", ").orElse("") +
            optionalFechaHoraCheckIn().map(f -> "fechaHoraCheckIn=" + f + ", ").orElse("") +
            optionalFechaHoraCheckOut().map(f -> "fechaHoraCheckOut=" + f + ", ").orElse("") +
            optionalRecordatorio2DiasEnviado().map(f -> "recordatorio2DiasEnviado=" + f + ", ").orElse("") +
            optionalRecordatorio1DiaEnviado().map(f -> "recordatorio1DiaEnviado=" + f + ", ").orElse("") +
            optionalUsuarioCreacion().map(f -> "usuarioCreacion=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalUsuarioModificacion().map(f -> "usuarioModificacion=" + f + ", ").orElse("") +
            optionalFechaModificacion().map(f -> "fechaModificacion=" + f + ", ").orElse("") +
            optionalPagoId().map(f -> "pagoId=" + f + ", ").orElse("") +
            optionalUsuarioId().map(f -> "usuarioId=" + f + ", ").orElse("") +
            optionalHabitacionId().map(f -> "habitacionId=" + f + ", ").orElse("") +
            optionalPromocionId().map(f -> "promocionId=" + f + ", ").orElse("") +
            optionalComprobanteId().map(f -> "comprobanteId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
