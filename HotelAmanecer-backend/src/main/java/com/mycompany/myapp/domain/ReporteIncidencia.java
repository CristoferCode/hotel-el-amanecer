package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import com.mycompany.myapp.domain.enumeration.TipoIncidencia;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A ReporteIncidencia.
 */
@Entity
@Table(name = "reporte_incidencia")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReporteIncidencia implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_incidencia", nullable = false)
    private TipoIncidencia tipoIncidencia;

    @NotNull
    @Column(name = "mensaje", nullable = false)
    private String mensaje;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_revision", nullable = false)
    private EstadoRevision estadoRevision;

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

    /** Reserva afectada (huésped alojado en la habitación cuando se reportó la incidencia). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "pagos", "usuario", "habitacion", "promocion", "comprobante" }, allowSetters = true)
    private Reserva reserva;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ReporteIncidencia id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoIncidencia getTipoIncidencia() {
        return this.tipoIncidencia;
    }

    public ReporteIncidencia tipoIncidencia(TipoIncidencia tipoIncidencia) {
        this.setTipoIncidencia(tipoIncidencia);
        return this;
    }

    public void setTipoIncidencia(TipoIncidencia tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public String getMensaje() {
        return this.mensaje;
    }

    public ReporteIncidencia mensaje(String mensaje) {
        this.setMensaje(mensaje);
        return this;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public EstadoRevision getEstadoRevision() {
        return this.estadoRevision;
    }

    public ReporteIncidencia estadoRevision(EstadoRevision estadoRevision) {
        this.setEstadoRevision(estadoRevision);
        return this;
    }

    public void setEstadoRevision(EstadoRevision estadoRevision) {
        this.estadoRevision = estadoRevision;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public ReporteIncidencia usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public ReporteIncidencia fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public ReporteIncidencia usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public ReporteIncidencia fechaModificacion(Instant fechaModificacion) {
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

    public ReporteIncidencia usuarioTemporal(UsuarioTemporal usuarioTemporal) {
        this.setUsuarioTemporal(usuarioTemporal);
        return this;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public ReporteIncidencia usuario(Usuario usuario) {
        this.setUsuario(usuario);
        return this;
    }

    public Reserva getReserva() {
        return this.reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public ReporteIncidencia reserva(Reserva reserva) {
        this.setReserva(reserva);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReporteIncidencia)) {
            return false;
        }
        return getId() != null && getId().equals(((ReporteIncidencia) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReporteIncidencia{" +
            "id=" + getId() +
            ", tipoIncidencia='" + getTipoIncidencia() + "'" +
            ", mensaje='" + getMensaje() + "'" +
            ", estadoRevision='" + getEstadoRevision() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            "}";
    }
}
