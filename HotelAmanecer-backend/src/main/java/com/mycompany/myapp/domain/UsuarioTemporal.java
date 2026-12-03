package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.EstadoVerificacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Registro pendiente de verificación (antes de activar la cuenta)
 */
@Schema(description = "Registro pendiente de verificación (antes de activar la cuenta)")
@Entity
@Table(name = "usuario_temporal")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UsuarioTemporal implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "nombres", nullable = false)
    private String nombres;

    @NotNull
    @Column(name = "apellidos", nullable = false)
    private String apellidos;

    @NotNull
    @Column(name = "correo", nullable = false, unique = true)
    private String correo;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_verificacion", nullable = false)
    private EstadoVerificacion estadoVerificacion;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    @JsonIgnoreProperties(
        value = { "user", "documentoPersonas", "telefonoPersonas", "reporteIncidencias", "usuarioTemporal" },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private Usuario usuario;

    @JsonIgnoreProperties(value = { "usuarioTemporal" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private CorreoValidacion correoValidacion;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuarioTemporal")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<DocumentoPersona> documentoPersonas = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuarioTemporal")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<TelefonoPersona> telefonoPersonas = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuarioTemporal")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<ReporteIncidencia> reporteIncidencias = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public UsuarioTemporal id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return this.nombres;
    }

    public UsuarioTemporal nombres(String nombres) {
        this.setNombres(nombres);
        return this;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return this.apellidos;
    }

    public UsuarioTemporal apellidos(String apellidos) {
        this.setApellidos(apellidos);
        return this;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return this.correo;
    }

    public UsuarioTemporal correo(String correo) {
        this.setCorreo(correo);
        return this;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public EstadoVerificacion getEstadoVerificacion() {
        return this.estadoVerificacion;
    }

    public UsuarioTemporal estadoVerificacion(EstadoVerificacion estadoVerificacion) {
        this.setEstadoVerificacion(estadoVerificacion);
        return this;
    }

    public void setEstadoVerificacion(EstadoVerificacion estadoVerificacion) {
        this.estadoVerificacion = estadoVerificacion;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public UsuarioTemporal usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public UsuarioTemporal fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public UsuarioTemporal usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public UsuarioTemporal fechaModificacion(Instant fechaModificacion) {
        this.setFechaModificacion(fechaModificacion);
        return this;
    }

    public void setFechaModificacion(Instant fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public UsuarioTemporal usuario(Usuario usuario) {
        this.setUsuario(usuario);
        return this;
    }

    public CorreoValidacion getCorreoValidacion() {
        return this.correoValidacion;
    }

    public void setCorreoValidacion(CorreoValidacion correoValidacion) {
        this.correoValidacion = correoValidacion;
    }

    public UsuarioTemporal correoValidacion(CorreoValidacion correoValidacion) {
        this.setCorreoValidacion(correoValidacion);
        return this;
    }

    public Set<DocumentoPersona> getDocumentoPersonas() {
        return this.documentoPersonas;
    }

    public void setDocumentoPersonas(Set<DocumentoPersona> documentoPersonas) {
        if (this.documentoPersonas != null) {
            this.documentoPersonas.forEach(i -> i.setUsuarioTemporal(null));
        }
        if (documentoPersonas != null) {
            documentoPersonas.forEach(i -> i.setUsuarioTemporal(this));
        }
        this.documentoPersonas = documentoPersonas;
    }

    public UsuarioTemporal documentoPersonas(Set<DocumentoPersona> documentoPersonas) {
        this.setDocumentoPersonas(documentoPersonas);
        return this;
    }

    public UsuarioTemporal addDocumentoPersona(DocumentoPersona documentoPersona) {
        this.documentoPersonas.add(documentoPersona);
        documentoPersona.setUsuarioTemporal(this);
        return this;
    }

    public UsuarioTemporal removeDocumentoPersona(DocumentoPersona documentoPersona) {
        this.documentoPersonas.remove(documentoPersona);
        documentoPersona.setUsuarioTemporal(null);
        return this;
    }

    public Set<TelefonoPersona> getTelefonoPersonas() {
        return this.telefonoPersonas;
    }

    public void setTelefonoPersonas(Set<TelefonoPersona> telefonoPersonas) {
        if (this.telefonoPersonas != null) {
            this.telefonoPersonas.forEach(i -> i.setUsuarioTemporal(null));
        }
        if (telefonoPersonas != null) {
            telefonoPersonas.forEach(i -> i.setUsuarioTemporal(this));
        }
        this.telefonoPersonas = telefonoPersonas;
    }

    public UsuarioTemporal telefonoPersonas(Set<TelefonoPersona> telefonoPersonas) {
        this.setTelefonoPersonas(telefonoPersonas);
        return this;
    }

    public UsuarioTemporal addTelefonoPersona(TelefonoPersona telefonoPersona) {
        this.telefonoPersonas.add(telefonoPersona);
        telefonoPersona.setUsuarioTemporal(this);
        return this;
    }

    public UsuarioTemporal removeTelefonoPersona(TelefonoPersona telefonoPersona) {
        this.telefonoPersonas.remove(telefonoPersona);
        telefonoPersona.setUsuarioTemporal(null);
        return this;
    }

    public Set<ReporteIncidencia> getReporteIncidencias() {
        return this.reporteIncidencias;
    }

    public void setReporteIncidencias(Set<ReporteIncidencia> reporteIncidencias) {
        if (this.reporteIncidencias != null) {
            this.reporteIncidencias.forEach(i -> i.setUsuarioTemporal(null));
        }
        if (reporteIncidencias != null) {
            reporteIncidencias.forEach(i -> i.setUsuarioTemporal(this));
        }
        this.reporteIncidencias = reporteIncidencias;
    }

    public UsuarioTemporal reporteIncidencias(Set<ReporteIncidencia> reporteIncidencias) {
        this.setReporteIncidencias(reporteIncidencias);
        return this;
    }

    public UsuarioTemporal addReporteIncidencia(ReporteIncidencia reporteIncidencia) {
        this.reporteIncidencias.add(reporteIncidencia);
        reporteIncidencia.setUsuarioTemporal(this);
        return this;
    }

    public UsuarioTemporal removeReporteIncidencia(ReporteIncidencia reporteIncidencia) {
        this.reporteIncidencias.remove(reporteIncidencia);
        reporteIncidencia.setUsuarioTemporal(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UsuarioTemporal)) {
            return false;
        }
        return getId() != null && getId().equals(((UsuarioTemporal) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UsuarioTemporal{" +
            "id=" + getId() +
            ", nombres='" + getNombres() + "'" +
            ", apellidos='" + getApellidos() + "'" +
            ", correo='" + getCorreo() + "'" +
            ", estadoVerificacion='" + getEstadoVerificacion() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
