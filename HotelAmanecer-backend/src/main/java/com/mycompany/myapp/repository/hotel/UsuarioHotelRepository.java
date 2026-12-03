package com.mycompany.myapp.repository.hotel;

import com.mycompany.myapp.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Consultas de negocio sobre el perfil Usuario (enlazado a jhi_user). */
@Repository
public interface UsuarioHotelRepository extends JpaRepository<Usuario, Long> {
    @Query("select u from Usuario u left join fetch u.user where u.user.login = :login")
    Optional<Usuario> findPorLogin(@Param("login") String login);

    @Query("select u from Usuario u left join fetch u.user where lower(u.correo) = lower(:correo)")
    Optional<Usuario> findPorCorreo(@Param("correo") String correo);

    @Query("select distinct u from Usuario u left join fetch u.user us left join fetch us.authorities order by u.apellidos, u.nombres")
    List<Usuario> findTodosConUser();
}
