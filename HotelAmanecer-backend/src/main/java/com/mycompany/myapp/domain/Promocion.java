package com.mycompany.myapp.domain;

import com.mycompany.myapp.domain.enumeration.CategoriaPromocion;
import com.mycompany.myapp.domain.enumeration.TipoDescuento;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * A Promocion.
 */
@Entity
@Table(name = "promocion")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Promocion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "codigo_promocion", nullable = false, unique = true)
    private String codigoPromocion;

    @NotNull
    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false)
    private CategoriaPromocion categoria;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_descuento", nullable = false)
    private TipoDescuento tipoDescuento;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "valor_descuento", precision = 21, scale = 2, nullable = false)
    private BigDecimal valorDescuento;

    @Min(value = 1)
    @Column(name = "min_noches")
    private Integer minNoches;

    @Min(value = 1)
    @Column(name = "min_huespedes")
    private Integer minHuespedes;

    @NotNull
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotNull
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @NotNull
    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Promocion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoPromocion() {
        return this.codigoPromocion;
    }

    public Promocion codigoPromocion(String codigoPromocion) {
        this.setCodigoPromocion(codigoPromocion);
        return this;
    }

    public void setCodigoPromocion(String codigoPromocion) {
        this.codigoPromocion = codigoPromocion;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public Promocion descripcion(String descripcion) {
        this.setDescripcion(descripcion);
        return this;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public CategoriaPromocion getCategoria() {
        return this.categoria;
    }

    public Promocion categoria(CategoriaPromocion categoria) {
        this.setCategoria(categoria);
        return this;
    }

    public void setCategoria(CategoriaPromocion categoria) {
        this.categoria = categoria;
    }

    public TipoDescuento getTipoDescuento() {
        return this.tipoDescuento;
    }

    public Promocion tipoDescuento(TipoDescuento tipoDescuento) {
        this.setTipoDescuento(tipoDescuento);
        return this;
    }

    public void setTipoDescuento(TipoDescuento tipoDescuento) {
        this.tipoDescuento = tipoDescuento;
    }

    public BigDecimal getValorDescuento() {
        return this.valorDescuento;
    }

    public Promocion valorDescuento(BigDecimal valorDescuento) {
        this.setValorDescuento(valorDescuento);
        return this;
    }

    public void setValorDescuento(BigDecimal valorDescuento) {
        this.valorDescuento = valorDescuento;
    }

    public Integer getMinNoches() {
        return this.minNoches;
    }

    public Promocion minNoches(Integer minNoches) {
        this.setMinNoches(minNoches);
        return this;
    }

    public void setMinNoches(Integer minNoches) {
        this.minNoches = minNoches;
    }

    public Integer getMinHuespedes() {
        return this.minHuespedes;
    }

    public Promocion minHuespedes(Integer minHuespedes) {
        this.setMinHuespedes(minHuespedes);
        return this;
    }

    public void setMinHuespedes(Integer minHuespedes) {
        this.minHuespedes = minHuespedes;
    }

    public LocalDate getFechaInicio() {
        return this.fechaInicio;
    }

    public Promocion fechaInicio(LocalDate fechaInicio) {
        this.setFechaInicio(fechaInicio);
        return this;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return this.fechaFin;
    }

    public Promocion fechaFin(LocalDate fechaFin) {
        this.setFechaFin(fechaFin);
        return this;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Boolean getActivo() {
        return this.activo;
    }

    public Promocion activo(Boolean activo) {
        this.setActivo(activo);
        return this;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public Promocion usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public Promocion fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public Promocion usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public Promocion fechaModificacion(Instant fechaModificacion) {
        this.setFechaModificacion(fechaModificacion);
        return this;
    }

    public void setFechaModificacion(Instant fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Promocion)) {
            return false;
        }
        return getId() != null && getId().equals(((Promocion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Promocion{" +
            "id=" + getId() +
            ", codigoPromocion='" + getCodigoPromocion() + "'" +
            ", descripcion='" + getDescripcion() + "'" +
            ", categoria='" + getCategoria() + "'" +
            ", tipoDescuento='" + getTipoDescuento() + "'" +
            ", valorDescuento=" + getValorDescuento() +
            ", minNoches=" + getMinNoches() +
            ", minHuespedes=" + getMinHuespedes() +
            ", fechaInicio='" + getFechaInicio() + "'" +
            ", fechaFin='" + getFechaFin() + "'" +
            ", activo='" + getActivo() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
