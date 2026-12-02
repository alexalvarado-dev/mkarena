package com.mkarena.repo;

import com.mkarena.domain.Luchador;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.Query;

public interface LuchadorRepository extends JpaRepository<Luchador, Long> {

    @Override
    @EntityGraph(attributePaths = "movimientos")
    Optional<Luchador> findById(Long id);

    List<Luchador> findAllByOrderByNombre();

    @Query("select l from Luchador l")
    @EntityGraph(attributePaths = "movimientos")
    List<Luchador> findAllConMovimientos();
}
