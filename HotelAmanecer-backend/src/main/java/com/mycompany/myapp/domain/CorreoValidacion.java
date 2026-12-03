package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Código de verificación enviado al correo durante el registro
 */
@Schema(description = "Código de verificación enviado al correo durante el registro")
@Entity
@Table(name = "correo_validacion")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CorreoValidacion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "correo", nullable = false, unique = true)
    private String correo;

    @NotNull
    @Size(min = 6, max = 6)
    @Column(name = "codigo_verificacion", length = 6, nullable = false)
    private String codigoVerificacion;

    @NotNull
    @Column(name = "fecha_expiracion", nullable = false)
    private Instant fechaExpiracion;

    @Min(value = 0)
    @Column(name = "intentos")
    private Integer intentos;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    @JsonIgnoreProperties(
        value = { "usuario", "correoValidacion", "documentoPersonas", "telefonoPersonas", "reporteIncidencias" },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "correoValidacion")
    private UsuarioTemporal usuarioTemporal;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public CorreoValidacion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCorreo() {
        return this.correo;
    }

    public CorreoValidacion correo(String correo) {
        this.setCorreo(correo);
        return this;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCodigoVerificacion() {
        return this.codigoVerificacion;
    }

    public CorreoValidacion codigoVerificacion(String codigoVerificacion) {
        this.setCodigoVerificacion(codigoVerificacion);
        return this;
    }

    public void setCodigoVerificacion(String codigoVerificacion) {
        this.codigoVerificacion = codigoVerificacion;
    }

    public Instant getFechaExpiracion() {
        return this.fechaExpiracion;
    }

    public CorreoValidacion fechaExpiracion(Instant fechaExpiracion) {
        this.setFechaExpiracion(fechaExpiracion);
        return this;
    }

    public void setFechaExpiracion(Instant fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public Integer getIntentos() {
        return this.intentos;
    }

    public CorreoValidacion intentos(Integer intentos) {
        this.setIntentos(intentos);
        return this;
    }

    public void setIntentos(Integer intentos) {
        this.intentos = intentos;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public CorreoValidacion usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public CorreoValidacion fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public CorreoValidacion usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public CorreoValidacion fechaModificacion(Instant fechaModificacion) {
        this.setFechaModificacion(fechaModificacion);
        return this;
    }

    public void setFechaModificacion(Instant fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public UsuarioTemporal getUsuarioTemporal() {
        return this.usuarioTemporal;
    }

    public void setUsuarioTemporal(UsuarioTemporal usuarioTemporal) {
        if (this.usuarioTemporal != null) {
            this.usuarioTemporal.setCorreoValidacion(null);
        }
        if (usuarioTemporal != null) {
            usuarioTemporal.setCorreoValidacion(this);
        }
        this.usuarioTemporal = usuarioTemporal;
    }

    public CorreoValidacion usuarioTemporal(UsuarioTemporal usuarioTemporal) {
        this.setUsuarioTemporal(usuarioTemporal);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CorreoValidacion)) {
            return false;
        }
        return getId() != null && getId().equals(((CorreoValidacion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CorreoValidacion{" +
            "id=" + getId() +
            ", correo='" + getCorreo() + "'" +
            ", codigoVerificacion='" + getCodigoVerificacion() + "'" +
            ", fechaExpiracion='" + getFechaExpiracion() + "'" +
            ", intentos=" + getIntentos() +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
