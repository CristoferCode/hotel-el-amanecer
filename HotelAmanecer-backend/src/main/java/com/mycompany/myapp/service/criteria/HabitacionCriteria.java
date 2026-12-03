package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Habitacion} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.HabitacionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /habitacions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HabitacionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EstadoHabitacion
     */
    public static class EstadoHabitacionFilter extends Filter<EstadoHabitacion> {

        public EstadoHabitacionFilter() {}

        public EstadoHabitacionFilter(EstadoHabitacionFilter filter) {
            super(filter);
        }

        @Override
        public EstadoHabitacionFilter copy() {
            return new EstadoHabitacionFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter tipoHabitacion;

    private StringFilter numero;

    private IntegerFilter capacidad;

    private BigDecimalFilter precioPorNoche;

    private EstadoHabitacionFilter estado;

    private InstantFilter fechaFinLimpieza;

    private StringFilter usuarioCreacion;

    private InstantFilter fechaCreacion;

    private StringFilter usuarioModificacion;

    private InstantFilter fechaModificacion;

    private Boolean distinct;

    public HabitacionCriteria() {}

    public HabitacionCriteria(HabitacionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.tipoHabitacion = other.optionalTipoHabitacion().map(StringFilter::copy).orElse(null);
        this.numero = other.optionalNumero().map(StringFilter::copy).orElse(null);
        this.capacidad = other.optionalCapacidad().map(IntegerFilter::copy).orElse(null);
        this.precioPorNoche = other.optionalPrecioPorNoche().map(BigDecimalFilter::copy).orElse(null);
        this.estado = other.optionalEstado().map(EstadoHabitacionFilter::copy).orElse(null);
        this.fechaFinLimpieza = other.optionalFechaFinLimpieza().map(InstantFilter::copy).orElse(null);
        this.usuarioCreacion = other.optionalUsuarioCreacion().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.usuarioModificacion = other.optionalUsuarioModificacion().map(StringFilter::copy).orElse(null);
        this.fechaModificacion = other.optionalFechaModificacion().map(InstantFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public HabitacionCriteria copy() {
        return new HabitacionCriteria(this);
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

    public StringFilter getTipoHabitacion() {
        return tipoHabitacion;
    }

    public Optional<StringFilter> optionalTipoHabitacion() {
        return Optional.ofNullable(tipoHabitacion);
    }

    public StringFilter tipoHabitacion() {
        if (tipoHabitacion == null) {
            setTipoHabitacion(new StringFilter());
        }
        return tipoHabitacion;
    }

    public void setTipoHabitacion(StringFilter tipoHabitacion) {
        this.tipoHabitacion = tipoHabitacion;
    }

    public StringFilter getNumero() {
        return numero;
    }

    public Optional<StringFilter> optionalNumero() {
        return Optional.ofNullable(numero);
    }

    public StringFilter numero() {
        if (numero == null) {
            setNumero(new StringFilter());
        }
        return numero;
    }

    public void setNumero(StringFilter numero) {
        this.numero = numero;
    }

    public IntegerFilter getCapacidad() {
        return capacidad;
    }

    public Optional<IntegerFilter> optionalCapacidad() {
        return Optional.ofNullable(capacidad);
    }

    public IntegerFilter capacidad() {
        if (capacidad == null) {
            setCapacidad(new IntegerFilter());
        }
        return capacidad;
    }

    public void setCapacidad(IntegerFilter capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimalFilter getPrecioPorNoche() {
        return precioPorNoche;
    }

    public Optional<BigDecimalFilter> optionalPrecioPorNoche() {
        return Optional.ofNullable(precioPorNoche);
    }

    public BigDecimalFilter precioPorNoche() {
        if (precioPorNoche == null) {
            setPrecioPorNoche(new BigDecimalFilter());
        }
        return precioPorNoche;
    }

    public void setPrecioPorNoche(BigDecimalFilter precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public EstadoHabitacionFilter getEstado() {
        return estado;
    }

    public Optional<EstadoHabitacionFilter> optionalEstado() {
        return Optional.ofNullable(estado);
    }

    public EstadoHabitacionFilter estado() {
        if (estado == null) {
            setEstado(new EstadoHabitacionFilter());
        }
        return estado;
    }

    public void setEstado(EstadoHabitacionFilter estado) {
        this.estado = estado;
    }

    public InstantFilter getFechaFinLimpieza() {
        return fechaFinLimpieza;
    }

    public Optional<InstantFilter> optionalFechaFinLimpieza() {
        return Optional.ofNullable(fechaFinLimpieza);
    }

    public InstantFilter fechaFinLimpieza() {
        if (fechaFinLimpieza == null) {
            setFechaFinLimpieza(new InstantFilter());
        }
        return fechaFinLimpieza;
    }

    public void setFechaFinLimpieza(InstantFilter fechaFinLimpieza) {
        this.fechaFinLimpieza = fechaFinLimpieza;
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
        final HabitacionCriteria that = (HabitacionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tipoHabitacion, that.tipoHabitacion) &&
            Objects.equals(numero, that.numero) &&
            Objects.equals(capacidad, that.capacidad) &&
            Objects.equals(precioPorNoche, that.precioPorNoche) &&
            Objects.equals(estado, that.estado) &&
            Objects.equals(fechaFinLimpieza, that.fechaFinLimpieza) &&
            Objects.equals(usuarioCreacion, that.usuarioCreacion) &&
            Objects.equals(fechaCreacion, that.fechaCreacion) &&
            Objects.equals(usuarioModificacion, that.usuarioModificacion) &&
            Objects.equals(fechaModificacion, that.fechaModificacion) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            tipoHabitacion,
            numero,
            capacidad,
            precioPorNoche,
            estado,
            fechaFinLimpieza,
            usuarioCreacion,
            fechaCreacion,
            usuarioModificacion,
            fechaModificacion,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "HabitacionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTipoHabitacion().map(f -> "tipoHabitacion=" + f + ", ").orElse("") +
            optionalNumero().map(f -> "numero=" + f + ", ").orElse("") +
            optionalCapacidad().map(f -> "capacidad=" + f + ", ").orElse("") +
            optionalPrecioPorNoche().map(f -> "precioPorNoche=" + f + ", ").orElse("") +
            optionalEstado().map(f -> "estado=" + f + ", ").orElse("") +
            optionalFechaFinLimpieza().map(f -> "fechaFinLimpieza=" + f + ", ").orElse("") +
            optionalUsuarioCreacion().map(f -> "usuarioCreacion=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalUsuarioModificacion().map(f -> "usuarioModificacion=" + f + ", ").orElse("") +
            optionalFechaModificacion().map(f -> "fechaModificacion=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
