package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.EstadoPago;
import com.mycompany.myapp.domain.enumeration.MetodoPago;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Pago} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.PagoResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /pagos?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PagoCriteria implements Serializable, Criteria {

    /**
     * Class for filtering MetodoPago
     */
    public static class MetodoPagoFilter extends Filter<MetodoPago> {

        public MetodoPagoFilter() {}

        public MetodoPagoFilter(MetodoPagoFilter filter) {
            super(filter);
        }

        @Override
        public MetodoPagoFilter copy() {
            return new MetodoPagoFilter(this);
        }
    }

    /**
     * Class for filtering EstadoPago
     */
    public static class EstadoPagoFilter extends Filter<EstadoPago> {

        public EstadoPagoFilter() {}

        public EstadoPagoFilter(EstadoPagoFilter filter) {
            super(filter);
        }

        @Override
        public EstadoPagoFilter copy() {
            return new EstadoPagoFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter codigoPago;

    private BigDecimalFilter monto;

    private MetodoPagoFilter metodoPago;

    private EstadoPagoFilter estadoPago;

    private StringFilter numeroOperacion;

    private InstantFilter fechaPago;

    private StringFilter usuarioCreacion;

    private InstantFilter fechaCreacion;

    private StringFilter usuarioModificacion;

    private InstantFilter fechaModificacion;

    private LongFilter reservaId;

    private Boolean distinct;

    public PagoCriteria() {}

    public PagoCriteria(PagoCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.codigoPago = other.optionalCodigoPago().map(StringFilter::copy).orElse(null);
        this.monto = other.optionalMonto().map(BigDecimalFilter::copy).orElse(null);
        this.metodoPago = other.optionalMetodoPago().map(MetodoPagoFilter::copy).orElse(null);
        this.estadoPago = other.optionalEstadoPago().map(EstadoPagoFilter::copy).orElse(null);
        this.numeroOperacion = other.optionalNumeroOperacion().map(StringFilter::copy).orElse(null);
        this.fechaPago = other.optionalFechaPago().map(InstantFilter::copy).orElse(null);
        this.usuarioCreacion = other.optionalUsuarioCreacion().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.usuarioModificacion = other.optionalUsuarioModificacion().map(StringFilter::copy).orElse(null);
        this.fechaModificacion = other.optionalFechaModificacion().map(InstantFilter::copy).orElse(null);
        this.reservaId = other.optionalReservaId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PagoCriteria copy() {
        return new PagoCriteria(this);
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

    public StringFilter getCodigoPago() {
        return codigoPago;
    }

    public Optional<StringFilter> optionalCodigoPago() {
        return Optional.ofNullable(codigoPago);
    }

    public StringFilter codigoPago() {
        if (codigoPago == null) {
            setCodigoPago(new StringFilter());
        }
        return codigoPago;
    }

    public void setCodigoPago(StringFilter codigoPago) {
        this.codigoPago = codigoPago;
    }

    public BigDecimalFilter getMonto() {
        return monto;
    }

    public Optional<BigDecimalFilter> optionalMonto() {
        return Optional.ofNullable(monto);
    }

    public BigDecimalFilter monto() {
        if (monto == null) {
            setMonto(new BigDecimalFilter());
        }
        return monto;
    }

    public void setMonto(BigDecimalFilter monto) {
        this.monto = monto;
    }

    public MetodoPagoFilter getMetodoPago() {
        return metodoPago;
    }

    public Optional<MetodoPagoFilter> optionalMetodoPago() {
        return Optional.ofNullable(metodoPago);
    }

    public MetodoPagoFilter metodoPago() {
        if (metodoPago == null) {
            setMetodoPago(new MetodoPagoFilter());
        }
        return metodoPago;
    }

    public void setMetodoPago(MetodoPagoFilter metodoPago) {
        this.metodoPago = metodoPago;
    }

    public EstadoPagoFilter getEstadoPago() {
        return estadoPago;
    }

    public Optional<EstadoPagoFilter> optionalEstadoPago() {
        return Optional.ofNullable(estadoPago);
    }

    public EstadoPagoFilter estadoPago() {
        if (estadoPago == null) {
            setEstadoPago(new EstadoPagoFilter());
        }
        return estadoPago;
    }

    public void setEstadoPago(EstadoPagoFilter estadoPago) {
        this.estadoPago = estadoPago;
    }

    public StringFilter getNumeroOperacion() {
        return numeroOperacion;
    }

    public Optional<StringFilter> optionalNumeroOperacion() {
        return Optional.ofNullable(numeroOperacion);
    }

    public StringFilter numeroOperacion() {
        if (numeroOperacion == null) {
            setNumeroOperacion(new StringFilter());
        }
        return numeroOperacion;
    }

    public void setNumeroOperacion(StringFilter numeroOperacion) {
        this.numeroOperacion = numeroOperacion;
    }

    public InstantFilter getFechaPago() {
        return fechaPago;
    }

    public Optional<InstantFilter> optionalFechaPago() {
        return Optional.ofNullable(fechaPago);
    }

    public InstantFilter fechaPago() {
        if (fechaPago == null) {
            setFechaPago(new InstantFilter());
        }
        return fechaPago;
    }

    public void setFechaPago(InstantFilter fechaPago) {
        this.fechaPago = fechaPago;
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

    public LongFilter getReservaId() {
        return reservaId;
    }

    public Optional<LongFilter> optionalReservaId() {
        return Optional.ofNullable(reservaId);
    }

    public LongFilter reservaId() {
        if (reservaId == null) {
            setReservaId(new LongFilter());
        }
        return reservaId;
    }

    public void setReservaId(LongFilter reservaId) {
        this.reservaId = reservaId;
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
        final PagoCriteria that = (PagoCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(codigoPago, that.codigoPago) &&
            Objects.equals(monto, that.monto) &&
            Objects.equals(metodoPago, that.metodoPago) &&
            Objects.equals(estadoPago, that.estadoPago) &&
            Objects.equals(numeroOperacion, that.numeroOperacion) &&
            Objects.equals(fechaPago, that.fechaPago) &&
            Objects.equals(usuarioCreacion, that.usuarioCreacion) &&
            Objects.equals(fechaCreacion, that.fechaCreacion) &&
            Objects.equals(usuarioModificacion, that.usuarioModificacion) &&
            Objects.equals(fechaModificacion, that.fechaModificacion) &&
            Objects.equals(reservaId, that.reservaId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            codigoPago,
            monto,
            metodoPago,
            estadoPago,
            numeroOperacion,
            fechaPago,
            usuarioCreacion,
            fechaCreacion,
            usuarioModificacion,
            fechaModificacion,
            reservaId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PagoCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCodigoPago().map(f -> "codigoPago=" + f + ", ").orElse("") +
            optionalMonto().map(f -> "monto=" + f + ", ").orElse("") +
            optionalMetodoPago().map(f -> "metodoPago=" + f + ", ").orElse("") +
            optionalEstadoPago().map(f -> "estadoPago=" + f + ", ").orElse("") +
            optionalNumeroOperacion().map(f -> "numeroOperacion=" + f + ", ").orElse("") +
            optionalFechaPago().map(f -> "fechaPago=" + f + ", ").orElse("") +
            optionalUsuarioCreacion().map(f -> "usuarioCreacion=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalUsuarioModificacion().map(f -> "usuarioModificacion=" + f + ", ").orElse("") +
            optionalFechaModificacion().map(f -> "fechaModificacion=" + f + ", ").orElse("") +
            optionalReservaId().map(f -> "reservaId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
