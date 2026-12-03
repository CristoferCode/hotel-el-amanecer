package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * A Reserva.
 */
@Entity
@Table(name = "reserva")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Reserva implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @IdSecuencial
    @Column(name = "id")
    private Long id;

    /**
     * Formato sugerido: RES-20261120-0001
     */
    @Schema(description = "Formato sugerido: RES-20261120-0001", required = true)
    @NotNull
    @Column(name = "codigo_reserva", nullable = false, unique = true)
    private String codigoReserva;

    @NotNull
    @Column(name = "fecha_entrada", nullable = false)
    private LocalDate fechaEntrada;

    @NotNull
    @Column(name = "hora_entrada", nullable = false)
    private String horaEntrada;

    @NotNull
    @Column(name = "fecha_salida", nullable = false)
    private LocalDate fechaSalida;

    @NotNull
    @Column(name = "hora_salida", nullable = false)
    private String horaSalida;

    @NotNull
    @Min(value = 1)
    @Column(name = "cantidad_huespedes", nullable = false)
    private Integer cantidadHuespedes;

    @NotNull
    @Min(value = 1)
    @Column(name = "cantidad_noches", nullable = false)
    private Integer cantidadNoches;

    @DecimalMin(value = "0")
    @Column(name = "descuento_aplicado", precision = 21, scale = 2)
    private BigDecimal descuentoAplicado;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "importe_total", precision = 21, scale = 2, nullable = false)
    private BigDecimal importeTotal;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoReserva estado;

    @Column(name = "fecha_hora_check_in")
    private Instant fechaHoraCheckIn;

    @Column(name = "fecha_hora_check_out")
    private Instant fechaHoraCheckOut;

    /**
     * Controlan que los recordatorios no se envíen dos veces
     */
    @Schema(description = "Controlan que los recordatorios no se envíen dos veces")
    @Column(name = "recordatorio_2_dias_enviado")
    private Boolean recordatorio2DiasEnviado;

    @Column(name = "recordatorio_1_dia_enviado")
    private Boolean recordatorio1DiaEnviado;

    @Column(name = "usuario_creacion")
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;

    @Column(name = "usuario_modificacion")
    private String usuarioModificacion;

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    /** Historial de cambios hechos por el hotel (cambio de habitación, descuento por incidencia, etc.). */
    @Size(max = 500)
    @Column(name = "observacion", length = 500)
    private String observacion;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "reserva")
    @JsonIgnoreProperties(value = { "reserva" }, allowSetters = true)
    private Set<Pago> pagos = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "user", "documentoPersonas", "telefonoPersonas", "reporteIncidencias", "usuarioTemporal" },
        allowSetters = true
    )
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    private Habitacion habitacion;

    @ManyToOne(fetch = FetchType.LAZY)
    private Promocion promocion;

    @JsonIgnoreProperties(value = { "reserva" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "reserva")
    private Comprobante comprobante;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Reserva id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoReserva() {
        return this.codigoReserva;
    }

    public Reserva codigoReserva(String codigoReserva) {
        this.setCodigoReserva(codigoReserva);
        return this;
    }

    public void setCodigoReserva(String codigoReserva) {
        this.codigoReserva = codigoReserva;
    }

    public LocalDate getFechaEntrada() {
        return this.fechaEntrada;
    }

    public Reserva fechaEntrada(LocalDate fechaEntrada) {
        this.setFechaEntrada(fechaEntrada);
        return this;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public String getHoraEntrada() {
        return this.horaEntrada;
    }

    public Reserva horaEntrada(String horaEntrada) {
        this.setHoraEntrada(horaEntrada);
        return this;
    }

    public void setHoraEntrada(String horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalDate getFechaSalida() {
        return this.fechaSalida;
    }

    public Reserva fechaSalida(LocalDate fechaSalida) {
        this.setFechaSalida(fechaSalida);
        return this;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public String getHoraSalida() {
        return this.horaSalida;
    }

    public Reserva horaSalida(String horaSalida) {
        this.setHoraSalida(horaSalida);
        return this;
    }

    public void setHoraSalida(String horaSalida) {
        this.horaSalida = horaSalida;
    }

    public Integer getCantidadHuespedes() {
        return this.cantidadHuespedes;
    }

    public Reserva cantidadHuespedes(Integer cantidadHuespedes) {
        this.setCantidadHuespedes(cantidadHuespedes);
        return this;
    }

    public void setCantidadHuespedes(Integer cantidadHuespedes) {
        this.cantidadHuespedes = cantidadHuespedes;
    }

    public Integer getCantidadNoches() {
        return this.cantidadNoches;
    }

    public Reserva cantidadNoches(Integer cantidadNoches) {
        this.setCantidadNoches(cantidadNoches);
        return this;
    }

    public void setCantidadNoches(Integer cantidadNoches) {
        this.cantidadNoches = cantidadNoches;
    }

    public BigDecimal getDescuentoAplicado() {
        return this.descuentoAplicado;
    }

    public Reserva descuentoAplicado(BigDecimal descuentoAplicado) {
        this.setDescuentoAplicado(descuentoAplicado);
        return this;
    }

    public void setDescuentoAplicado(BigDecimal descuentoAplicado) {
        this.descuentoAplicado = descuentoAplicado;
    }

    public BigDecimal getImporteTotal() {
        return this.importeTotal;
    }

    public Reserva importeTotal(BigDecimal importeTotal) {
        this.setImporteTotal(importeTotal);
        return this;
    }

    public void setImporteTotal(BigDecimal importeTotal) {
        this.importeTotal = importeTotal;
    }

    public EstadoReserva getEstado() {
        return this.estado;
    }

    public Reserva estado(EstadoReserva estado) {
        this.setEstado(estado);
        return this;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public Instant getFechaHoraCheckIn() {
        return this.fechaHoraCheckIn;
    }

    public Reserva fechaHoraCheckIn(Instant fechaHoraCheckIn) {
        this.setFechaHoraCheckIn(fechaHoraCheckIn);
        return this;
    }

    public void setFechaHoraCheckIn(Instant fechaHoraCheckIn) {
        this.fechaHoraCheckIn = fechaHoraCheckIn;
    }

    public Instant getFechaHoraCheckOut() {
        return this.fechaHoraCheckOut;
    }

    public Reserva fechaHoraCheckOut(Instant fechaHoraCheckOut) {
        this.setFechaHoraCheckOut(fechaHoraCheckOut);
        return this;
    }

    public void setFechaHoraCheckOut(Instant fechaHoraCheckOut) {
        this.fechaHoraCheckOut = fechaHoraCheckOut;
    }

    public Boolean getRecordatorio2DiasEnviado() {
        return this.recordatorio2DiasEnviado;
    }

    public Reserva recordatorio2DiasEnviado(Boolean recordatorio2DiasEnviado) {
        this.setRecordatorio2DiasEnviado(recordatorio2DiasEnviado);
        return this;
    }

    public void setRecordatorio2DiasEnviado(Boolean recordatorio2DiasEnviado) {
        this.recordatorio2DiasEnviado = recordatorio2DiasEnviado;
    }

    public Boolean getRecordatorio1DiaEnviado() {
        return this.recordatorio1DiaEnviado;
    }

    public Reserva recordatorio1DiaEnviado(Boolean recordatorio1DiaEnviado) {
        this.setRecordatorio1DiaEnviado(recordatorio1DiaEnviado);
        return this;
    }

    public void setRecordatorio1DiaEnviado(Boolean recordatorio1DiaEnviado) {
        this.recordatorio1DiaEnviado = recordatorio1DiaEnviado;
    }

    public String getUsuarioCreacion() {
        return this.usuarioCreacion;
    }

    public Reserva usuarioCreacion(String usuarioCreacion) {
        this.setUsuarioCreacion(usuarioCreacion);
        return this;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public Instant getFechaCreacion() {
        return this.fechaCreacion;
    }

    public Reserva fechaCreacion(Instant fechaCreacion) {
        this.setFechaCreacion(fechaCreacion);
        return this;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return this.usuarioModificacion;
    }

    public Reserva usuarioModificacion(String usuarioModificacion) {
        this.setUsuarioModificacion(usuarioModificacion);
        return this;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Instant getFechaModificacion() {
        return this.fechaModificacion;
    }

    public Reserva fechaModificacion(Instant fechaModificacion) {
        this.setFechaModificacion(fechaModificacion);
        return this;
    }

    public void setFechaModificacion(Instant fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Set<Pago> getPagos() {
        return this.pagos;
    }

    public void setPagos(Set<Pago> pagos) {
        if (this.pagos != null) {
            this.pagos.forEach(i -> i.setReserva(null));
        }
        if (pagos != null) {
            pagos.forEach(i -> i.setReserva(this));
        }
        this.pagos = pagos;
    }

    public Reserva pagos(Set<Pago> pagos) {
        this.setPagos(pagos);
        return this;
    }

    public Reserva addPago(Pago pago) {
        this.pagos.add(pago);
        pago.setReserva(this);
        return this;
    }

    public Reserva removePago(Pago pago) {
        this.pagos.remove(pago);
        pago.setReserva(null);
        return this;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Reserva usuario(Usuario usuario) {
        this.setUsuario(usuario);
        return this;
    }

    public Habitacion getHabitacion() {
        return this.habitacion;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public Reserva habitacion(Habitacion habitacion) {
        this.setHabitacion(habitacion);
        return this;
    }

    public Promocion getPromocion() {
        return this.promocion;
    }

    public void setPromocion(Promocion promocion) {
        this.promocion = promocion;
    }

    public Reserva promocion(Promocion promocion) {
        this.setPromocion(promocion);
        return this;
    }

    public Comprobante getComprobante() {
        return this.comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        if (this.comprobante != null) {
            this.comprobante.setReserva(null);
        }
        if (comprobante != null) {
            comprobante.setReserva(this);
        }
        this.comprobante = comprobante;
    }

    public Reserva comprobante(Comprobante comprobante) {
        this.setComprobante(comprobante);
        return this;
    }

    public String getObservacion() {
        return this.observacion;
    }

    public Reserva observacion(String observacion) {
        this.setObservacion(observacion);
        return this;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reserva)) {
            return false;
        }
        return getId() != null && getId().equals(((Reserva) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Reserva{" +
            "id=" + getId() +
            ", codigoReserva='" + getCodigoReserva() + "'" +
            ", fechaEntrada='" + getFechaEntrada() + "'" +
            ", horaEntrada='" + getHoraEntrada() + "'" +
            ", fechaSalida='" + getFechaSalida() + "'" +
            ", horaSalida='" + getHoraSalida() + "'" +
            ", cantidadHuespedes=" + getCantidadHuespedes() +
            ", cantidadNoches=" + getCantidadNoches() +
            ", descuentoAplicado=" + getDescuentoAplicado() +
            ", importeTotal=" + getImporteTotal() +
            ", estado='" + getEstado() + "'" +
            ", fechaHoraCheckIn='" + getFechaHoraCheckIn() + "'" +
            ", fechaHoraCheckOut='" + getFechaHoraCheckOut() + "'" +
            ", recordatorio2DiasEnviado='" + getRecordatorio2DiasEnviado() + "'" +
            ", recordatorio1DiaEnviado='" + getRecordatorio1DiaEnviado() + "'" +
            ", usuarioCreacion='" + getUsuarioCreacion() + "'" +
            ", fechaCreacion='" + getFechaCreacion() + "'" +
            ", usuarioModificacion='" + getUsuarioModificacion() + "'" +
            ", fechaModificacion='" + getFechaModificacion() + "'" +
            ", observacion='" + getObservacion() + "'" +
            "}";
    }
}
