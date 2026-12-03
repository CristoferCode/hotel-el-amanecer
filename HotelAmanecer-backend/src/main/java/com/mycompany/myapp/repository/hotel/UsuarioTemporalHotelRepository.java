package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.UsuarioTemporal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioTemporalHotelRepository extends JpaRepository<UsuarioTemporal, Long> {
    Optional<UsuarioTemporal> findOneByCorreoIgnoreCase(String correo);
}
