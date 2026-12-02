package com.mkarena.repo;

import com.mkarena.domain.Turno;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Solo consulta: no existen métodos de actualización ni borrado de turnos. */
public interface TurnoRepository extends JpaRepository<Turno, Long> {
    List<Turno> findByCombateIdOrderByIdAsc(Long combateId);
}
