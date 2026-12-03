package com.mycompany.myapp.domain;

import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A Habitacion.
 */
@Entity
@Table(name = "habitacion")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Habitacion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "tipo_habitacion", nullable = false)
    private String tipoHabitacion;

    @NotNull
    @Column(name = "numero", nullable = false, unique = true)
    private String numero;

    @NotNull
    @Min(value = 1)
    @Max(value = 10)
    @Column(name = "capacidad", nullable = false)
    private Integer capacidad;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "precio_por_noche", precision = 21, scale = 2, nullable = false)
    private BigDecimal precioPorNoche;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoHabitacion estado;

    /**
     * Hora en que termina la limpieza; luego pasa a DISPONIBLE
     */
    @Schema(description = "Hora en que termina la limpieza; luego pasa a DISPONIBLE")
    @Column(name = "fecha_fin_limpieza")
    private Instant fechaFinLimpieza;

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

    public Habitacion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipoHabitacion() {
        return this.tipoHabitacion;
    }

    public Habitacion tipoHabitacion(String tipoHabitacion) {
        this.setTipoHabitacion(tipoHabitacion);
        return this;
    }

    public void setTipoHabitacion(String tipoHabitacion) {
        this.tipoHabitacion = tipoHabitacion;
    }

    public String getNumero() {
        return this.numero;
    }

    public Habitacion numero(String numero) {
        this.setNumero(numero);
        return this;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Integer getCapacidad() {
        return this.capacidad;
    }

    public Habitacion capacidad(Integer capacidad) {
        this.setCapacidad(capacidad);
        return this;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimal getPrecioPorNoche() {
        return this.precioPorNoche;
    }

    public Habitacion precioPorNoche(BigDecimal precioPorNoche) {
        this.setPrecioPorNoche(precioPorNoche);
        return this;
    }

    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public EstadoHabitacion getEstado() {
        return this.estado;
    }

    public Habitacion estado(EstadoHabitacion estado) {
        this.setEstado(estado);
        return this;
    }

    public void setEstado(EstadoHabitacion estado) {
        this.estado = estado;
    }

    public Instant getFechaFinLimpieza() {
        return this.fechaFinLimpieza;
    }

    public Habitacion fechaFinLimpieza(Instant fechaFinLimpieza) {
        this.setFechaFinLimpieza(fechaFinLimpieza);
        return this;
    }

    public void setFechaFinLimpieza(Instant fechaFinLimpieza) {
        this.fechaFinLimpieza = fechaFinLimpieza;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public Habitacion usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public Habitacion fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public Habitacion usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public Habitacion fechaModificacion(Instant fechaModificacion) {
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
        if (!(o instanceof Habitacion)) {
            return false;
        }
        return getId() != null && getId().equals(((Habitacion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Habitacion{" +
            "id=" + getId() +
            ", tipoHabitacion='" + getTipoHabitacion() + "'" +
            ", numero='" + getNumero() + "'" +
            ", capacidad=" + getCapacidad() +
            ", precioPorNoche=" + getPrecioPorNoche() +
            ", estado='" + getEstado() + "'" +
            ", fechaFinLimpieza='" + getFechaFinLimpieza() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
