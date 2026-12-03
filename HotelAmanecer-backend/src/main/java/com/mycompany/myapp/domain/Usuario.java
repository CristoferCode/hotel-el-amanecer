package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Perfil del usuario (cliente, recepcionista o administrador)
 */
@Schema(description = "Perfil del usuario (cliente, recepcionista o administrador)")
@Entity
@Table(name = "usuario")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Usuario implements Serializable {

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
    @Column(name = "estado", nullable = false)
    private EstadoUsuario estado;

    @NotNull
    @Min(value = 0)
    @Column(name = "intentos_fallidos", nullable = false)
    private Integer intentosFallidos;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private User user;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuario")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<DocumentoPersona> documentoPersonas = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuario")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<TelefonoPersona> telefonoPersonas = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "usuario")
    @JsonIgnoreProperties(value = { "usuarioTemporal", "usuario" }, allowSetters = true)
    private Set<ReporteIncidencia> reporteIncidencias = new HashSet<>();

    @JsonIgnoreProperties(
        value = { "usuario", "correoValidacion", "documentoPersonas", "telefonoPersonas", "reporteIncidencias" },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "usuario")
    private UsuarioTemporal usuarioTemporal;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Usuario id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return this.nombres;
    }

    public Usuario nombres(String nombres) {
        this.setNombres(nombres);
        return this;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return this.apellidos;
    }

    public Usuario apellidos(String apellidos) {
        this.setApellidos(apellidos);
        return this;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return this.correo;
    }

    public Usuario correo(String correo) {
        this.setCorreo(correo);
        return this;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public EstadoUsuario getEstado() {
        return this.estado;
    }

    public Usuario estado(EstadoUsuario estado) {
        this.setEstado(estado);
        return this;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }

    public Integer getIntentosFallidos() {
        return this.intentosFallidos;
    }

    public Usuario intentosFallidos(Integer intentosFallidos) {
        this.setIntentosFallidos(intentosFallidos);
        return this;
    }

    public void setIntentosFallidos(Integer intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public Usuario usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public Usuario fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public Usuario usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public Usuario fechaModificacion(Instant fechaModificacion) {
        this.setFechaModificacion(fechaModificacion);
        return this;
    }

    public void setFechaModificacion(Instant fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Usuario user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<DocumentoPersona> getDocumentoPersonas() {
        return this.documentoPersonas;
    }

    public void setDocumentoPersonas(Set<DocumentoPersona> documentoPersonas) {
        if (this.documentoPersonas != null) {
            this.documentoPersonas.forEach(i -> i.setUsuario(null));
        }
        if (documentoPersonas != null) {
            documentoPersonas.forEach(i -> i.setUsuario(this));
        }
        this.documentoPersonas = documentoPersonas;
    }

    public Usuario documentoPersonas(Set<DocumentoPersona> documentoPersonas) {
        this.setDocumentoPersonas(documentoPersonas);
        return this;
    }

    public Usuario addDocumentoPersona(DocumentoPersona documentoPersona) {
        this.documentoPersonas.add(documentoPersona);
        documentoPersona.setUsuario(this);
        return this;
    }

    public Usuario removeDocumentoPersona(DocumentoPersona documentoPersona) {
        this.documentoPersonas.remove(documentoPersona);
        documentoPersona.setUsuario(null);
        return this;
    }

    public Set<TelefonoPersona> getTelefonoPersonas() {
        return this.telefonoPersonas;
    }

    public void setTelefonoPersonas(Set<TelefonoPersona> telefonoPersonas) {
        if (this.telefonoPersonas != null) {
            this.telefonoPersonas.forEach(i -> i.setUsuario(null));
        }
        if (telefonoPersonas != null) {
            telefonoPersonas.forEach(i -> i.setUsuario(this));
        }
        this.telefonoPersonas = telefonoPersonas;
    }

    public Usuario telefonoPersonas(Set<TelefonoPersona> telefonoPersonas) {
        this.setTelefonoPersonas(telefonoPersonas);
        return this;
    }

    public Usuario addTelefonoPersona(TelefonoPersona telefonoPersona) {
        this.telefonoPersonas.add(telefonoPersona);
        telefonoPersona.setUsuario(this);
        return this;
    }

    public Usuario removeTelefonoPersona(TelefonoPersona telefonoPersona) {
        this.telefonoPersonas.remove(telefonoPersona);
        telefonoPersona.setUsuario(null);
        return this;
    }

    public Set<ReporteIncidencia> getReporteIncidencias() {
        return this.reporteIncidencias;
    }

    public void setReporteIncidencias(Set<ReporteIncidencia> reporteIncidencias) {
        if (this.reporteIncidencias != null) {
            this.reporteIncidencias.forEach(i -> i.setUsuario(null));
        }
        if (reporteIncidencias != null) {
            reporteIncidencias.forEach(i -> i.setUsuario(this));
        }
        this.reporteIncidencias = reporteIncidencias;
    }

    public Usuario reporteIncidencias(Set<ReporteIncidencia> reporteIncidencias) {
        this.setReporteIncidencias(reporteIncidencias);
        return this;
    }

    public Usuario addReporteIncidencia(ReporteIncidencia reporteIncidencia) {
        this.reporteIncidencias.add(reporteIncidencia);
        reporteIncidencia.setUsuario(this);
        return this;
    }

    public Usuario removeReporteIncidencia(ReporteIncidencia reporteIncidencia) {
        this.reporteIncidencias.remove(reporteIncidencia);
        reporteIncidencia.setUsuario(null);
        return this;
    }

    public UsuarioTemporal getUsuarioTemporal() {
        return this.usuarioTemporal;
    }

    public void setUsuarioTemporal(UsuarioTemporal usuarioTemporal) {
        if (this.usuarioTemporal != null) {
            this.usuarioTemporal.setUsuario(null);
        }
        if (usuarioTemporal != null) {
            usuarioTemporal.setUsuario(this);
        }
        this.usuarioTemporal = usuarioTemporal;
    }

    public Usuario usuarioTemporal(UsuarioTemporal usuarioTemporal) {
        this.setUsuarioTemporal(usuarioTemporal);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario)) {
            return false;
        }
        return getId() != null && getId().equals(((Usuario) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Usuario{" +
            "id=" + getId() +
            ", nombres='" + getNombres() + "'" +
            ", apellidos='" + getApellidos() + "'" +
            ", correo='" + getCorreo() + "'" +
            ", estado='" + getEstado() + "'" +
            ", intentosFallidos=" + getIntentosFallidos() +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
