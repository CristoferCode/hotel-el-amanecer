package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.DocumentoPersona;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentoHotelRepository extends JpaRepository<DocumentoPersona, Long> {
    Optional<DocumentoPersona> findFirstByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<DocumentoPersona> findFirstByNumeroDocumento(String numeroDocumento);

    @Query("select d from DocumentoPersona d join fetch d.usuario u where u.id in :ids")
    List<DocumentoPersona> findPorUsuarios(@Param("ids") Collection<Long> ids);
}
