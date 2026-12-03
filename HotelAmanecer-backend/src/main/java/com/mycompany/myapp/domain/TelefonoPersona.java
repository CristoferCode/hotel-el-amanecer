package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A TelefonoPersona.
 */
@Entity
@Table(name = "telefono_persona")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TelefonoPersona implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "codigo_pais", nullable = false)
    private String codigoPais;

    @NotNull
    @Column(name = "numero_telefono", nullable = false, unique = true)
    private String numeroTelefono;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "usuario", "correoValidacion", "documentoPersonas", "telefonoPersonas", "reporteIncidencias" },
        allowSetters = true
    )
    private UsuarioTemporal usuarioTemporal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "user", "documentoPersonas", "telefonoPersonas", "reporteIncidencias", "usuarioTemporal" },
        allowSetters = true
    )
    private Usuario usuario;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TelefonoPersona id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoPais() {
        return this.codigoPais;
    }

    public TelefonoPersona codigoPais(String codigoPais) {
        this.setCodigoPais(codigoPais);
        return this;
    }

    public void setCodigoPais(String codigoPais) {
        this.codigoPais = codigoPais;
    }

    public String getNumeroTelefono() {
        return this.numeroTelefono;
    }

    public TelefonoPersona numeroTelefono(String numeroTelefono) {
        this.setNumeroTelefono(numeroTelefono);
        return this;
    }

    public void setNumeroTelefono(String numeroTelefono) {
        this.numeroTelefono = numeroTelefono;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public TelefonoPersona usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public TelefonoPersona fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public TelefonoPersona usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public TelefonoPersona fechaModificacion(Instant fechaModificacion) {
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
        this.usuarioTemporal = usuarioTemporal;
    }

    public TelefonoPersona usuarioTemporal(UsuarioTemporal usuarioTemporal) {
        this.setUsuarioTemporal(usuarioTemporal);
        return this;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public TelefonoPersona usuario(Usuario usuario) {
        this.setUsuario(usuario);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TelefonoPersona)) {
            return false;
        }
        return getId() != null && getId().equals(((TelefonoPersona) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TelefonoPersona{" +
            "id=" + getId() +
            ", codigoPais='" + getCodigoPais() + "'" +
            ", numeroTelefono='" + getNumeroTelefono() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
