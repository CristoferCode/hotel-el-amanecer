package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.CorreoValidacion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CorreoValidacionHotelRepository extends JpaRepository<CorreoValidacion, Long> {
    Optional<CorreoValidacion> findOneByCorreoIgnoreCase(String correo);
}
