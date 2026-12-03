package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.Habitacion;
import com.mycompany.myapp.domain.enumeration.EstadoHabitacion;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HabitacionHotelRepository extends JpaRepository<Habitacion, Long> {
    long countByEstado(EstadoHabitacion estado);

    List<Habitacion> findAllByOrderByNumeroAsc();

    List<Habitacion> findByEstadoAndFechaFinLimpiezaLessThanEqual(EstadoHabitacion estado, Instant limite);
}
