package com.mkarena.repo;
import com.mkarena.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface ArenaRepository extends JpaRepository<Arena, Long> {
    List<Arena> findAllByOrderByNombre();
}
