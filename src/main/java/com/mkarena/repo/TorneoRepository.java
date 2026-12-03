package com.mkarena.repo;

import com.mkarena.domain.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    @Override
    @EntityGraph(attributePaths = "arena")
    Optional<Torneo> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "arena")
    Page<Torneo> findAll(Pageable pageable);

    List<Torneo> findAllByOrderByIdDesc();

    Optional<Torneo> findByNombre(String nombre);

    @EntityGraph(attributePaths = "arena")
    Page<Torneo> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    @EntityGraph(attributePaths = "arena")
    Page<Torneo> findByEstadoAndNombreContainingIgnoreCase(EstadoTorneo estado, String nombre, Pageable pageable);

    long countByEstado(EstadoTorneo estado);

    @EntityGraph(attributePaths = "arena")
    List<Torneo> findByArenaIdOrderByFechaInicioAsc(Long arenaId);

    @EntityGraph(attributePaths = "arena")
    @Query("select t from Torneo t where t.estado = :estado and t.fechaInicio >= :hoy order by t.fechaInicio asc")
    List<Torneo> findProximos(@Param("estado") EstadoTorneo estado, @Param("hoy") LocalDate hoy, Pageable pageable);
}
