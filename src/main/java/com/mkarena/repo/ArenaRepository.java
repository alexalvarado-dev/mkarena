package com.mkarena.repo;

import com.mkarena.domain.Arena;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface ArenaRepository extends JpaRepository<Arena, Long> {
    List<Arena> findAllByOrderByNombre();

    Optional<Arena> findByNombre(String nombre);

    Page<Arena> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
}
