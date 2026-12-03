package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.Reserva;
import com.mycompany.myapp.domain.enumeration.EstadoReserva;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Consultas de negocio sobre Reserva (disponibilidad, reservas del cliente, recepción y reportes).
 * Complementa al ReservaRepository generado por JHipster sin modificarlo.
 */
@Repository
public interface ReservaHotelRepository extends JpaRepository<Reserva, Long> {
    String CON_DETALLE =
        "select r from Reserva r left join fetch r.usuario u left join fetch u.user left join fetch r.habitacion left join fetch r.promocion ";

    @Query(CON_DETALLE + "where r.id = :id")
    Optional<Reserva> findConDetalle(@Param("id") Long id);

    @Query(CON_DETALLE + "where upper(r.codigoReserva) = upper(:codigo)")
    Optional<Reserva> findPorCodigo(@Param("codigo") String codigo);

    @Query(CON_DETALLE + "where u.user.login = :login order by r.fechaEntrada desc, r.id desc")
    List<Reserva> findDelCliente(@Param("login") String login);

    @Query(CON_DETALLE + "order by r.fechaEntrada desc, r.id desc")
    List<Reserva> findTodasConDetalle();

    @Query(CON_DETALLE + "where r.estado in :estados order by r.fechaEntrada asc, r.id asc")
    List<Reserva> findPorEstados(@Param("estados") Collection<EstadoReserva> estados);

    /** Reservas vigentes que se cruzan con el rango [desde, hasta) (para el calendario de disponibilidad). */
    @Query(
        "select r from Reserva r join fetch r.habitacion " +
        "where r.estado in :estados and r.fechaEntrada < :hasta and r.fechaSalida > :desde"
    )
    List<Reserva> findQueSeCruzan(
        @Param("desde") LocalDate desde,
        @Param("hasta") LocalDate hasta,
        @Param("estados") Collection<EstadoReserva> estados
    );

    /** Ids de habitaciones que tienen una reserva vigente que se cruza con el rango [entrada, salida). */
    @Query(
        "select distinct r.habitacion.id from Reserva r " +
        "where r.estado in :estados and r.fechaEntrada < :salida and r.fechaSalida > :entrada"
    )
    List<Long> findHabitacionesOcupadas(
        @Param("entrada") LocalDate entrada,
        @Param("salida") LocalDate salida,
        @Param("estados") Collection<EstadoReserva> estados
    );

    @Query(
        "select count(r) from Reserva r " +
        "where r.habitacion.id = :habitacionId and r.estado in :estados " +
        "and r.fechaEntrada < :salida and r.fechaSalida > :entrada"
    )
    long contarCruces(
        @Param("habitacionId") Long habitacionId,
        @Param("entrada") LocalDate entrada,
        @Param("salida") LocalDate salida,
        @Param("estados") Collection<EstadoReserva> estados
    );

    /** Igual que contarCruces pero sin contar la propia reserva (para cambiar de habitación). */
    @Query(
        "select count(r) from Reserva r " +
        "where r.habitacion.id = :habitacionId and r.id <> :reservaId and r.estado in :estados " +
        "and r.fechaEntrada < :salida and r.fechaSalida > :entrada"
    )
    long contarCrucesExcepto(
        @Param("habitacionId") Long habitacionId,
        @Param("reservaId") Long reservaId,
        @Param("entrada") LocalDate entrada,
        @Param("salida") LocalDate salida,
        @Param("estados") Collection<EstadoReserva> estados
    );

    /** Reserva ACTIVA de una habitación (para mostrar quién la ocupa). */
    @Query(CON_DETALLE + "where r.habitacion.id = :habitacionId and r.estado = :estado")
    List<Reserva> findPorHabitacionYEstado(@Param("habitacionId") Long habitacionId, @Param("estado") EstadoReserva estado);

    @Query(CON_DETALLE + "where r.estado = :estado and r.fechaEntrada = :fecha")
    List<Reserva> findPorEstadoYFechaEntrada(@Param("estado") EstadoReserva estado, @Param("fecha") LocalDate fecha);

    @Query("select r from Reserva r where r.estado = :estado and r.fechaCreacion < :limite")
    List<Reserva> findPendientesCreadasAntesDe(@Param("estado") EstadoReserva estado, @Param("limite") Instant limite);

    long countByEstado(EstadoReserva estado);

    long countByCodigoReservaStartingWith(String prefijo);

    @Query("select r.usuario.id, count(r) from Reserva r where r.usuario is not null group by r.usuario.id")
    List<Object[]> contarPorUsuario();
}
