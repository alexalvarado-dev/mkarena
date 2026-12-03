package com.mkarena.repo;

import com.mkarena.domain.*;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface CombateRepository extends JpaRepository<Combate, Long> {

    @Override
    @EntityGraph(attributePaths = {"jugador", "luchador", "oponente", "arena", "torneo"})
    Optional<Combate> findById(Long id);

    @EntityGraph(attributePaths = {"jugador", "luchador", "oponente", "arena"})
    List<Combate> findByJugadorEmailOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"jugador"})
    List<Combate> findByEstadoNotOrderByIdDesc(EstadoCombate e);

    @EntityGraph(attributePaths = {"jugador", "luchador", "oponente", "arena"})
    List<Combate> findTop10ByEstadoOrderByIdDesc(EstadoCombate e);

    @EntityGraph(attributePaths = {"jugador", "luchador", "oponente", "arena"})
    List<Combate> findTop5ByEstadoOrderByIdDesc(EstadoCombate e);

    long countByEstado(EstadoCombate estado);

    @EntityGraph(attributePaths = {"jugador", "luchador", "oponente", "arena"})
    List<Combate> findTop10ByArenaIdAndEstadoOrderByIdDesc(Long arenaId, EstadoCombate estado);

    @Query("select c.jugador.nombre, count(c) from Combate c where c.estado = :e and c.ganadorJugador = true group by c.jugador.id, c.jugador.nombre order by count(c) desc")
    List<Object[]> rankingGeneral(@Param("e") EstadoCombate e);

    @Query("select c.jugador.nombre, count(c) from Combate c where c.estado = :e and c.ganadorJugador = true group by c.jugador.id, c.jugador.nombre order by count(c) desc, c.jugador.nombre asc")
    List<Object[]> rankingGeneral(@Param("e") EstadoCombate e, Pageable pageable);

    @Query("select c.jugador.nombre, count(c) from Combate c where c.estado = :e and c.ganadorJugador = true and c.torneo.id = :t group by c.jugador.id, c.jugador.nombre order by count(c) desc")
    List<Object[]> rankingTorneo(@Param("e") EstadoCombate e, @Param("t") Long torneoId);
}
