package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import com.mycompany.myapp.repository.hotel.HabitacionHotelRepository;
import com.mycompany.myapp.repository.hotel.IncidenciaHotelRepository;
import com.mycompany.myapp.repository.hotel.ReservaHotelRepository;
import com.mycompany.myapp.repository.hotel.UsuarioHotelRepository;
import com.mycompany.myapp.service.hotel.dto.HotelDto.IncidenciaRequest;
import com.mycompany.myapp.service.hotel.dto.HotelDto.IncidenciaResumen;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Incidencias del hotel (tabla reporte_incidencia):
 * el recepcionista y el administrador las reportan; solo el administrador las atiende y cierra.
 */
@Service
@Transactional
public class IncidenciaService {

    private final IncidenciaHotelRepository incidenciaRepository;
    private final UsuarioHotelRepository usuarioRepository;
    private final HabitacionHotelRepository habitacionRepository;
    private final ReservaHotelRepository reservaRepository;

    public IncidenciaService(
        IncidenciaHotelRepository incidenciaRepository,
        UsuarioHotelRepository usuarioRepository,
        HabitacionHotelRepository habitacionRepository,
        ReservaHotelRepository reservaRepository
    ) {
        this.incidenciaRepository = incidenciaRepository;
        this.usuarioRepository = usuarioRepository;
        this.habitacionRepository = habitacionRepository;
        this.reservaRepository = reservaRepository;
    }

    public IncidenciaResumen reportar(String login, IncidenciaRequest req) {
        Instant ahora = Instant.now();
        ReporteIncidencia i = new ReporteIncidencia();
        i.setTipoIncidencia(req.tipoIncidencia());
        String mensaje = req.mensaje().trim();
        if (req.habitacionId() != null) {
            Habitacion h = habitacionRepository
                .findById(req.habitacionId())
                .orElseThrow(() -> HotelSoporte.noEncontrado("La habitación no existe."));
            String prefijo = "Habitación " + h.getNumero() + ": ";
            if (!mensaje.startsWith(prefijo)) {
                mensaje = prefijo + mensaje;
            }
            // Se enlaza la reserva del huésped que está alojado en esa habitación (si lo hay),
            // para que la incidencia muestre el nombre del cliente y el código de reserva.
            i.setReserva(
                reservaRepository.findPorHabitacionYEstado(h.getId(), EstadoReserva.ACTIVA).stream().findFirst().orElse(null)
            );
        }
        i.setMensaje(mensaje.length() > 255 ? mensaje.substring(0, 255) : mensaje);
        i.setEstadoRevision(EstadoRevision.PENDIENTE);
        i.setUsuario(usuarioRepository.findPorLogin(login).orElse(null));
        i.setUsuarioCreacion(login);
        i.setFechaCreacion(ahora);
        return resumen(incidenciaRepository.save(i));
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResumen> listar() {
        return incidenciaRepository.findTodasConUsuario().stream().map(this::resumen).toList();
    }

    /** Solo administrador: PENDIENTE → EN_PROCESO → RESUELTO (o RECHAZADO). */
    public IncidenciaResumen cambiarEstado(String adminLogin, Long id, EstadoRevision estado) {
        ReporteIncidencia i = incidenciaRepository.findById(id).orElseThrow(() -> HotelSoporte.noEncontrado("La incidencia no existe."));
        if (i.getEstadoRevision() == EstadoRevision.RESUELTO || i.getEstadoRevision() == EstadoRevision.RECHAZADO) {
            throw HotelSoporte.error("La incidencia ya está cerrada (" + i.getEstadoRevision() + ").");
        }
        i.setEstadoRevision(estado);
        i.setUsuarioModificacion(adminLogin);
        i.setFechaModificacion(Instant.now());
        return resumen(i);
    }

    /**
     * Cierra la incidencia porque se resolvió cambiando al huésped de habitación
     * (lo llama ReservaClienteService.cambiarHabitacion; vale para administrador y recepcionista).
     */
    public ReporteIncidencia resolverPorCambioDeHabitacion(String staffLogin, Long incidenciaId, Reserva reserva) {
        ReporteIncidencia i = incidenciaRepository
            .findById(incidenciaId)
            .orElseThrow(() -> HotelSoporte.noEncontrado("La incidencia no existe."));
        if (i.getEstadoRevision() == EstadoRevision.RESUELTO || i.getEstadoRevision() == EstadoRevision.RECHAZADO) {
            throw HotelSoporte.error("La incidencia #" + i.getId() + " ya está cerrada (" + i.getEstadoRevision() + ").");
        }
        if (i.getReserva() != null && !i.getReserva().getId().equals(reserva.getId())) {
            throw HotelSoporte.error("La incidencia #" + i.getId() + " pertenece a otra reserva (" + i.getReserva().getCodigoReserva() + ").");
        }
        i.setReserva(reserva);
        i.setEstadoRevision(EstadoRevision.RESUELTO);
        i.setUsuarioModificacion(staffLogin);
        i.setFechaModificacion(Instant.now());
        return i;
    }

    private IncidenciaResumen resumen(ReporteIncidencia i) {
        String reportadoPor = i.getUsuario() != null ? HotelSoporte.nombreCompleto(i.getUsuario()) : HotelSoporte.nvl(i.getUsuarioCreacion());
        Reserva r = i.getReserva();
        return new IncidenciaResumen(
            i.getId(),
            i.getTipoIncidencia(),
            i.getMensaje(),
            i.getEstadoRevision(),
            reportadoPor,
            i.getFechaCreacion(),
            i.getUsuarioModificacion(),
            i.getFechaModificacion(),
            r == null ? null : r.getId(),
            r == null ? null : r.getCodigoReserva(),
            r == null || r.getUsuario() == null ? null : HotelSoporte.nombreCompleto(r.getUsuario()),
            r == null || r.getHabitacion() == null ? null : r.getHabitacion().getNumero()
        );
    }
}
