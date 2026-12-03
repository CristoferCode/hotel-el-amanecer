package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.CategoriaPromocion;
import com.mycompany.myapp.domain.enumeration.TipoDescuento;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Promocion} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.PromocionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /promocions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PromocionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering CategoriaPromocion
     */
    public static class CategoriaPromocionFilter extends Filter<CategoriaPromocion> {

        public CategoriaPromocionFilter() {}

        public CategoriaPromocionFilter(CategoriaPromocionFilter filter) {
            super(filter);
        }

        @Override
        public CategoriaPromocionFilter copy() {
            return new CategoriaPromocionFilter(this);
        }
    }

    /**
     * Class for filtering TipoDescuento
     */
    public static class TipoDescuentoFilter extends Filter<TipoDescuento> {

        public TipoDescuentoFilter() {}

        public TipoDescuentoFilter(TipoDescuentoFilter filter) {
            super(filter);
        }

        @Override
        public TipoDescuentoFilter copy() {
            return new TipoDescuentoFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter codigoPromocion;

    private StringFilter descripcion;

    private CategoriaPromocionFilter categoria;

    private TipoDescuentoFilter tipoDescuento;

    private BigDecimalFilter valorDescuento;

    private IntegerFilter minNoches;

    private IntegerFilter minHuespedes;

    private LocalDateFilter fechaInicio;

    private LocalDateFilter fechaFin;

    private BooleanFilter activo;

    private StringFilter usuarioCreacion;

    private InstantFilter fechaCreacion;

    private StringFilter usuarioModificacion;

    private InstantFilter fechaModificacion;

    private Boolean distinct;

    public PromocionCriteria() {}

    public PromocionCriteria(PromocionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.codigoPromocion = other.optionalCodigoPromocion().map(StringFilter::copy).orElse(null);
        this.descripcion = other.optionalDescripcion().map(StringFilter::copy).orElse(null);
        this.categoria = other.optionalCategoria().map(CategoriaPromocionFilter::copy).orElse(null);
        this.tipoDescuento = other.optionalTipoDescuento().map(TipoDescuentoFilter::copy).orElse(null);
        this.valorDescuento = other.optionalValorDescuento().map(BigDecimalFilter::copy).orElse(null);
        this.minNoches = other.optionalMinNoches().map(IntegerFilter::copy).orElse(null);
        this.minHuespedes = other.optionalMinHuespedes().map(IntegerFilter::copy).orElse(null);
        this.fechaInicio = other.optionalFechaInicio().map(LocalDateFilter::copy).orElse(null);
        this.fechaFin = other.optionalFechaFin().map(LocalDateFilter::copy).orElse(null);
        this.activo = other.optionalActivo().map(BooleanFilter::copy).orElse(null);
        this.usuarioCreacion = other.optionalUsuarioCreacion().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.usuarioModificacion = other.optionalUsuarioModificacion().map(StringFilter::copy).orElse(null);
        this.fechaModificacion = other.optionalFechaModificacion().map(InstantFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PromocionCriteria copy() {
        return new PromocionCriteria(this);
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

    public StringFilter getCodigoPromocion() {
        return codigoPromocion;
    }

    public Optional<StringFilter> optionalCodigoPromocion() {
        return Optional.ofNullable(codigoPromocion);
    }

    public StringFilter codigoPromocion() {
        if (codigoPromocion == null) {
            setCodigoPromocion(new StringFilter());
        }
        return codigoPromocion;
    }

    public void setCodigoPromocion(StringFilter codigoPromocion) {
        this.codigoPromocion = codigoPromocion;
    }

    public StringFilter getDescripcion() {
        return descripcion;
    }

    public Optional<StringFilter> optionalDescripcion() {
        return Optional.ofNullable(descripcion);
    }

    public StringFilter descripcion() {
        if (descripcion == null) {
            setDescripcion(new StringFilter());
        }
        return descripcion;
    }

    public void setDescripcion(StringFilter descripcion) {
        this.descripcion = descripcion;
    }

    public CategoriaPromocionFilter getCategoria() {
        return categoria;
    }

    public Optional<CategoriaPromocionFilter> optionalCategoria() {
        return Optional.ofNullable(categoria);
    }

    public CategoriaPromocionFilter categoria() {
        if (categoria == null) {
            setCategoria(new CategoriaPromocionFilter());
        }
        return categoria;
    }

    public void setCategoria(CategoriaPromocionFilter categoria) {
        this.categoria = categoria;
    }

    public TipoDescuentoFilter getTipoDescuento() {
        return tipoDescuento;
    }

    public Optional<TipoDescuentoFilter> optionalTipoDescuento() {
        return Optional.ofNullable(tipoDescuento);
    }

    public TipoDescuentoFilter tipoDescuento() {
        if (tipoDescuento == null) {
            setTipoDescuento(new TipoDescuentoFilter());
        }
        return tipoDescuento;
    }

    public void setTipoDescuento(TipoDescuentoFilter tipoDescuento) {
        this.tipoDescuento = tipoDescuento;
    }

    public BigDecimalFilter getValorDescuento() {
        return valorDescuento;
    }

    public Optional<BigDecimalFilter> optionalValorDescuento() {
        return Optional.ofNullable(valorDescuento);
    }

    public BigDecimalFilter valorDescuento() {
        if (valorDescuento == null) {
            setValorDescuento(new BigDecimalFilter());
        }
        return valorDescuento;
    }

    public void setValorDescuento(BigDecimalFilter valorDescuento) {
        this.valorDescuento = valorDescuento;
    }

    public IntegerFilter getMinNoches() {
        return minNoches;
    }

    public Optional<IntegerFilter> optionalMinNoches() {
        return Optional.ofNullable(minNoches);
    }

    public IntegerFilter minNoches() {
        if (minNoches == null) {
            setMinNoches(new IntegerFilter());
        }
        return minNoches;
    }

    public void setMinNoches(IntegerFilter minNoches) {
        this.minNoches = minNoches;
    }

    public IntegerFilter getMinHuespedes() {
        return minHuespedes;
    }

    public Optional<IntegerFilter> optionalMinHuespedes() {
        return Optional.ofNullable(minHuespedes);
    }

    public IntegerFilter minHuespedes() {
        if (minHuespedes == null) {
            setMinHuespedes(new IntegerFilter());
        }
        return minHuespedes;
    }

    public void setMinHuespedes(IntegerFilter minHuespedes) {
        this.minHuespedes = minHuespedes;
    }

    public LocalDateFilter getFechaInicio() {
        return fechaInicio;
    }

    public Optional<LocalDateFilter> optionalFechaInicio() {
        return Optional.ofNullable(fechaInicio);
    }

    public LocalDateFilter fechaInicio() {
        if (fechaInicio == null) {
            setFechaInicio(new LocalDateFilter());
        }
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateFilter fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateFilter getFechaFin() {
        return fechaFin;
    }

    public Optional<LocalDateFilter> optionalFechaFin() {
        return Optional.ofNullable(fechaFin);
    }

    public LocalDateFilter fechaFin() {
        if (fechaFin == null) {
            setFechaFin(new LocalDateFilter());
        }
        return fechaFin;
    }

    public void setFechaFin(LocalDateFilter fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BooleanFilter getActivo() {
        return activo;
    }

    public Optional<BooleanFilter> optionalActivo() {
        return Optional.ofNullable(activo);
    }

    public BooleanFilter activo() {
        if (activo == null) {
            setActivo(new BooleanFilter());
        }
        return activo;
    }

    public void setActivo(BooleanFilter activo) {
        this.activo = activo;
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
        final PromocionCriteria that = (PromocionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(codigoPromocion, that.codigoPromocion) &&
            Objects.equals(descripcion, that.descripcion) &&
            Objects.equals(categoria, that.categoria) &&
            Objects.equals(tipoDescuento, that.tipoDescuento) &&
            Objects.equals(valorDescuento, that.valorDescuento) &&
            Objects.equals(minNoches, that.minNoches) &&
            Objects.equals(minHuespedes, that.minHuespedes) &&
            Objects.equals(fechaInicio, that.fechaInicio) &&
            Objects.equals(fechaFin, that.fechaFin) &&
            Objects.equals(activo, that.activo) &&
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
            codigoPromocion,
            descripcion,
            categoria,
            tipoDescuento,
            valorDescuento,
            minNoches,
            minHuespedes,
            fechaInicio,
            fechaFin,
            activo,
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
        return "PromocionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCodigoPromocion().map(f -> "codigoPromocion=" + f + ", ").orElse("") +
            optionalDescripcion().map(f -> "descripcion=" + f + ", ").orElse("") +
            optionalCategoria().map(f -> "categoria=" + f + ", ").orElse("") +
            optionalTipoDescuento().map(f -> "tipoDescuento=" + f + ", ").orElse("") +
            optionalValorDescuento().map(f -> "valorDescuento=" + f + ", ").orElse("") +
            optionalMinNoches().map(f -> "minNoches=" + f + ", ").orElse("") +
            optionalMinHuespedes().map(f -> "minHuespedes=" + f + ", ").orElse("") +
            optionalFechaInicio().map(f -> "fechaInicio=" + f + ", ").orElse("") +
            optionalFechaFin().map(f -> "fechaFin=" + f + ", ").orElse("") +
            optionalActivo().map(f -> "activo=" + f + ", ").orElse("") +
            optionalUsuarioCreacion().map(f -> "usuarioCreacion=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalUsuarioModificacion().map(f -> "usuarioModificacion=" + f + ", ").orElse("") +
            optionalFechaModificacion().map(f -> "fechaModificacion=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
