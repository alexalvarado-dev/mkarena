package com.mkarena.repo;

import com.mkarena.domain.EventoCombate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Solo consulta: los eventos del historial tampoco se editan ni se borran. */
public interface EventoCombateRepository extends JpaRepository<EventoCombate, Long> {
    List<EventoCombate> findByCombateIdOrderByIdAsc(Long combateId);
}
