package com.mycompany.myapp.service.hotel;

import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import com.mycompany.myapp.repository.hotel.HabitacionHotelRepository;
import com.mycompany.myapp.repository.hotel.ReservaHotelRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Procesos automáticos del hotel (Spring @Scheduled, ya habilitado en AsyncConfiguration):
 * - Fin del tiempo de limpieza → habitación DISPONIBLE (cada minuto).
 * - Recordatorios por correo 2 días y 1 día antes del ingreso (cada hora).
 * - Reservas PENDIENTE_PAGO no pagadas a tiempo → CANCELADA, para liberar la habitación.
 */
@Component
public class HotelTareasProgramadas {

    private static final Logger LOG = LoggerFactory.getLogger(HotelTareasProgramadas.class);

    private final HabitacionHotelRepository habitacionRepository;
    private final ReservaHotelRepository reservaRepository;
    private final HotelCorreoService correoService;
    private final int horasParaPagar;

    public HotelTareasProgramadas(
        HabitacionHotelRepository habitacionRepository,
        ReservaHotelRepository reservaRepository,
        HotelCorreoService correoService,
        @Value("${hotel.reserva.horas-para-pagar:24}") int horasParaPagar
    ) {
        this.habitacionRepository = habitacionRepository;
        this.reservaRepository = reservaRepository;
        this.correoService = correoService;
        this.horasParaPagar = horasParaPagar;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    @Transactional
    public void finalizarLimpiezas() {
        List<Habitacion> listas = habitacionRepository.findByEstadoAndFechaFinLimpiezaLessThanEqual(EstadoHabitacion.LIMPIEZA, Instant.now());
        for (Habitacion h : listas) {
            h.setEstado(EstadoHabitacion.DISPONIBLE);
            h.setFechaFinLimpieza(null);
            h.setUsuarioModificacion("sistema");
            h.setFechaModificacion(Instant.now());
            LOG.info("Habitación {} terminó su limpieza y quedó DISPONIBLE", h.getNumero());
        }
    }

    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    @Transactional
    public void enviarRecordatorios() {
        for (Reserva r : reservaRepository.findPorEstadoYFechaEntrada(EstadoReserva.CONFIRMADA, HotelSoporte.hoy().plusDays(2))) {
            if (!Boolean.TRUE.equals(r.getRecordatorio2DiasEnviado())) {
                correoService.enviarRecordatorio(r.getUsuario().getCorreo(), HotelSoporte.nombreCompleto(r.getUsuario()), r.getCodigoReserva(), r.getFechaEntrada(), 2);
                r.setRecordatorio2DiasEnviado(true);
            }
        }
        for (Reserva r : reservaRepository.findPorEstadoYFechaEntrada(EstadoReserva.CONFIRMADA, HotelSoporte.hoy().plusDays(1))) {
            if (!Boolean.TRUE.equals(r.getRecordatorio1DiaEnviado())) {
                correoService.enviarRecordatorio(r.getUsuario().getCorreo(), HotelSoporte.nombreCompleto(r.getUsuario()), r.getCodigoReserva(), r.getFechaEntrada(), 1);
                r.setRecordatorio1DiaEnviado(true);
            }
        }
    }

    @Scheduled(fixedDelay = 1_800_000, initialDelay = 90_000)
    @Transactional
    public void cancelarPendientesVencidas() {
        Instant limite = Instant.now().minus(horasParaPagar, ChronoUnit.HOURS);
        for (Reserva r : reservaRepository.findPendientesCreadasAntesDe(EstadoReserva.PENDIENTE_PAGO, limite)) {
            r.setEstado(EstadoReserva.CANCELADA);
            r.setUsuarioModificacion("sistema");
            r.setFechaModificacion(Instant.now());
            LOG.info("Reserva {} cancelada: no se pagó dentro de {} horas", r.getCodigoReserva(), horasParaPagar);
        }
    }
}
