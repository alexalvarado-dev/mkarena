package com.mkarena.repo;

import com.mkarena.domain.Luchador;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LuchadorRepository extends JpaRepository<Luchador, Long> {

    @Override
    @EntityGraph(attributePaths = "movimientos")
    Optional<Luchador> findById(Long id);

    Optional<Luchador> findByNombre(String nombre);

    List<Luchador> findAllByOrderByNombre();

    Page<Luchador> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    Page<Luchador> findByEstiloIgnoreCaseAndNombreContainingIgnoreCase(String estilo, String nombre, Pageable pageable);

    @Query("select distinct l.estilo from Luchador l order by l.estilo")
    List<String> findEstilos();

    @Query("select l from Luchador l")
    @EntityGraph(attributePaths = "movimientos")
    List<Luchador> findAllConMovimientos();

    /**
     * Victorias por luchador en combates finalizados. El OR entre las dos FKs justifica la consulta
     * nativa; se ordena por victorias y nombre y se limita a 4 para la landing.
     */
    @Query(value = """
            select l.nombre as nombre, l.estilo as estilo, count(c.id) as victorias
            from luchadores l
            left join combates c on c.estado = 'FINALIZADO'
              and ((c.luchador_id = l.id and c.ganador_jugador = true)
                or (c.oponente_id = l.id and c.ganador_jugador = false))
            group by l.id, l.nombre, l.estilo
            order by victorias desc, l.nombre asc
            limit 4
            """, nativeQuery = true)
    List<LuchadorVictorias> destacados();
}
