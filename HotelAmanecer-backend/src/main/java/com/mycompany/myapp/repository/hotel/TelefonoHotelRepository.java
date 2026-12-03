package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.TelefonoPersona;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TelefonoHotelRepository extends JpaRepository<TelefonoPersona, Long> {
    Optional<TelefonoPersona> findFirstByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<TelefonoPersona> findFirstByNumeroTelefono(String numeroTelefono);

    @Query("select t from TelefonoPersona t join fetch t.usuario u where u.id in :ids")
    List<TelefonoPersona> findPorUsuarios(@Param("ids") Collection<Long> ids);
}
