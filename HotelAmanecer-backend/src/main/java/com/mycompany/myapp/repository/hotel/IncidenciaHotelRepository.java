package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.ReporteIncidencia;
import com.mycompany.myapp.domain.enumeration.EstadoRevision;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IncidenciaHotelRepository extends JpaRepository<ReporteIncidencia, Long> {
    @Query(
        "select i from ReporteIncidencia i left join fetch i.usuario left join fetch i.reserva r " +
        "left join fetch r.usuario left join fetch r.habitacion order by i.fechaCreacion desc, i.id desc"
    )
    List<ReporteIncidencia> findTodasConUsuario();

    long countByEstadoRevisionIn(Collection<EstadoRevision> estados);
}
