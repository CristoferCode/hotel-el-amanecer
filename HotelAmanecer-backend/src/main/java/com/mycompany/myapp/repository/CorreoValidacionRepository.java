package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.CorreoValidacion;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CorreoValidacion entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CorreoValidacionRepository extends JpaRepository<CorreoValidacion, Long> {}
