package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.EstadoUsuario;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Usuario} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.UsuarioResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /usuarios?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UsuarioCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EstadoUsuario
     */
    public static class EstadoUsuarioFilter extends Filter<EstadoUsuario> {

        public EstadoUsuarioFilter() {}

        public EstadoUsuarioFilter(EstadoUsuarioFilter filter) {
            super(filter);
        }

        @Override
        public EstadoUsuarioFilter copy() {
            return new EstadoUsuarioFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nombres;

    private StringFilter apellidos;

    private StringFilter correo;

    private EstadoUsuarioFilter estado;

    private IntegerFilter intentosFallidos;

    private StringFilter usuarioCreacion;

    private InstantFilter fechaCreacion;

    private StringFilter usuarioModificacion;

    private InstantFilter fechaModificacion;

    private LongFilter userId;

    private LongFilter documentoPersonaId;

    private LongFilter telefonoPersonaId;

    private LongFilter reporteIncidenciaId;

    private LongFilter usuarioTemporalId;

    private Boolean distinct;

    public UsuarioCriteria() {}

    public UsuarioCriteria(UsuarioCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nombres = other.optionalNombres().map(StringFilter::copy).orElse(null);
        this.apellidos = other.optionalApellidos().map(StringFilter::copy).orElse(null);
        this.correo = other.optionalCorreo().map(StringFilter::copy).orElse(null);
        this.estado = other.optionalEstado().map(EstadoUsuarioFilter::copy).orElse(null);
        this.intentosFallidos = other.optionalIntentosFallidos().map(IntegerFilter::copy).orElse(null);
        this.usuarioCreacion = other.optionalUsuarioCreacion().map(StringFilter::copy).orElse(null);
        this.fechaCreacion = other.optionalFechaCreacion().map(InstantFilter::copy).orElse(null);
        this.usuarioModificacion = other.optionalUsuarioModificacion().map(StringFilter::copy).orElse(null);
        this.fechaModificacion = other.optionalFechaModificacion().map(InstantFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.documentoPersonaId = other.optionalDocumentoPersonaId().map(LongFilter::copy).orElse(null);
        this.telefonoPersonaId = other.optionalTelefonoPersonaId().map(LongFilter::copy).orElse(null);
        this.reporteIncidenciaId = other.optionalReporteIncidenciaId().map(LongFilter::copy).orElse(null);
        this.usuarioTemporalId = other.optionalUsuarioTemporalId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public UsuarioCriteria copy() {
        return new UsuarioCriteria(this);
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

    public StringFilter getNombres() {
        return nombres;
    }

    public Optional<StringFilter> optionalNombres() {
        return Optional.ofNullable(nombres);
    }

    public StringFilter nombres() {
        if (nombres == null) {
            setNombres(new StringFilter());
        }
        return nombres;
    }

    public void setNombres(StringFilter nombres) {
        this.nombres = nombres;
    }

    public StringFilter getApellidos() {
        return apellidos;
    }

    public Optional<StringFilter> optionalApellidos() {
        return Optional.ofNullable(apellidos);
    }

    public StringFilter apellidos() {
        if (apellidos == null) {
            setApellidos(new StringFilter());
        }
        return apellidos;
    }

    public void setApellidos(StringFilter apellidos) {
        this.apellidos = apellidos;
    }

    public StringFilter getCorreo() {
        return correo;
    }

    public Optional<StringFilter> optionalCorreo() {
        return Optional.ofNullable(correo);
    }

    public StringFilter correo() {
        if (correo == null) {
            setCorreo(new StringFilter());
        }
        return correo;
    }

    public void setCorreo(StringFilter correo) {
        this.correo = correo;
    }

    public EstadoUsuarioFilter getEstado() {
        return estado;
    }

    public Optional<EstadoUsuarioFilter> optionalEstado() {
        return Optional.ofNullable(estado);
    }

    public EstadoUsuarioFilter estado() {
        if (estado == null) {
            setEstado(new EstadoUsuarioFilter());
        }
        return estado;
    }

    public void setEstado(EstadoUsuarioFilter estado) {
        this.estado = estado;
    }

    public IntegerFilter getIntentosFallidos() {
        return intentosFallidos;
    }

    public Optional<IntegerFilter> optionalIntentosFallidos() {
        return Optional.ofNullable(intentosFallidos);
    }

    public IntegerFilter intentosFallidos() {
        if (intentosFallidos == null) {
            setIntentosFallidos(new IntegerFilter());
        }
        return intentosFallidos;
    }

    public void setIntentosFallidos(IntegerFilter intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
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

    public LongFilter getUserId() {
        return userId;
    }

    public Optional<LongFilter> optionalUserId() {
        return Optional.ofNullable(userId);
    }

    public LongFilter userId() {
        if (userId == null) {
            setUserId(new LongFilter());
        }
        return userId;
    }

    public void setUserId(LongFilter userId) {
        this.userId = userId;
    }

    public LongFilter getDocumentoPersonaId() {
        return documentoPersonaId;
    }

    public Optional<LongFilter> optionalDocumentoPersonaId() {
        return Optional.ofNullable(documentoPersonaId);
    }

    public LongFilter documentoPersonaId() {
        if (documentoPersonaId == null) {
            setDocumentoPersonaId(new LongFilter());
        }
        return documentoPersonaId;
    }

    public void setDocumentoPersonaId(LongFilter documentoPersonaId) {
        this.documentoPersonaId = documentoPersonaId;
    }

    public LongFilter getTelefonoPersonaId() {
        return telefonoPersonaId;
    }

    public Optional<LongFilter> optionalTelefonoPersonaId() {
        return Optional.ofNullable(telefonoPersonaId);
    }

    public LongFilter telefonoPersonaId() {
        if (telefonoPersonaId == null) {
            setTelefonoPersonaId(new LongFilter());
        }
        return telefonoPersonaId;
    }

    public void setTelefonoPersonaId(LongFilter telefonoPersonaId) {
        this.telefonoPersonaId = telefonoPersonaId;
    }

    public LongFilter getReporteIncidenciaId() {
        return reporteIncidenciaId;
    }

    public Optional<LongFilter> optionalReporteIncidenciaId() {
        return Optional.ofNullable(reporteIncidenciaId);
    }

    public LongFilter reporteIncidenciaId() {
        if (reporteIncidenciaId == null) {
            setReporteIncidenciaId(new LongFilter());
        }
        return reporteIncidenciaId;
    }

    public void setReporteIncidenciaId(LongFilter reporteIncidenciaId) {
        this.reporteIncidenciaId = reporteIncidenciaId;
    }

    public LongFilter getUsuarioTemporalId() {
        return usuarioTemporalId;
    }

    public Optional<LongFilter> optionalUsuarioTemporalId() {
        return Optional.ofNullable(usuarioTemporalId);
    }

    public LongFilter usuarioTemporalId() {
        if (usuarioTemporalId == null) {
            setUsuarioTemporalId(new LongFilter());
        }
        return usuarioTemporalId;
    }

    public void setUsuarioTemporalId(LongFilter usuarioTemporalId) {
        this.usuarioTemporalId = usuarioTemporalId;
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
        final UsuarioCriteria that = (UsuarioCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nombres, that.nombres) &&
            Objects.equals(apellidos, that.apellidos) &&
            Objects.equals(correo, that.correo) &&
            Objects.equals(estado, that.estado) &&
            Objects.equals(intentosFallidos, that.intentosFallidos) &&
            Objects.equals(usuarioCreacion, that.usuarioCreacion) &&
            Objects.equals(fechaCreacion, that.fechaCreacion) &&
            Objects.equals(usuarioModificacion, that.usuarioModificacion) &&
            Objects.equals(fechaModificacion, that.fechaModificacion) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(documentoPersonaId, that.documentoPersonaId) &&
            Objects.equals(telefonoPersonaId, that.telefonoPersonaId) &&
            Objects.equals(reporteIncidenciaId, that.reporteIncidenciaId) &&
            Objects.equals(usuarioTemporalId, that.usuarioTemporalId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            nombres,
            apellidos,
            correo,
            estado,
            intentosFallidos,
            usuarioCreacion,
            fechaCreacion,
            usuarioModificacion,
            fechaModificacion,
            userId,
            documentoPersonaId,
            telefonoPersonaId,
            reporteIncidenciaId,
            usuarioTemporalId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UsuarioCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNombres().map(f -> "nombres=" + f + ", ").orElse("") +
            optionalApellidos().map(f -> "apellidos=" + f + ", ").orElse("") +
            optionalCorreo().map(f -> "correo=" + f + ", ").orElse("") +
            optionalEstado().map(f -> "estado=" + f + ", ").orElse("") +
            optionalIntentosFallidos().map(f -> "intentosFallidos=" + f + ", ").orElse("") +
            optionalUsuarioCreacion().map(f -> "usuarioCreacion=" + f + ", ").orElse("") +
            optionalFechaCreacion().map(f -> "fechaCreacion=" + f + ", ").orElse("") +
            optionalUsuarioModificacion().map(f -> "usuarioModificacion=" + f + ", ").orElse("") +
            optionalFechaModificacion().map(f -> "fechaModificacion=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalDocumentoPersonaId().map(f -> "documentoPersonaId=" + f + ", ").orElse("") +
            optionalTelefonoPersonaId().map(f -> "telefonoPersonaId=" + f + ", ").orElse("") +
            optionalReporteIncidenciaId().map(f -> "reporteIncidenciaId=" + f + ", ").orElse("") +
            optionalUsuarioTemporalId().map(f -> "usuarioTemporalId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
