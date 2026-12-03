package com.mkarena.repo;
import com.mkarena.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    boolean existsByTorneoIdAndJugadorId(Long torneoId, Long jugadorId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "jugador")
    List<Inscripcion> findByTorneoId(Long torneoId);
    @Query("select i.torneo from Inscripcion i where i.jugador.email = :email and i.torneo.estado = :e")
    List<Torneo> torneosDe(@Param("email") String email, @Param("e") EstadoTorneo e);

    /** Cupos ocupados por torneo para los ids indicados: filas [torneoId, inscritos]. */
    @Query("select i.torneo.id, count(i) from Inscripcion i where i.torneo.id in :ids group by i.torneo.id")
    List<Object[]> contarPorTorneos(@Param("ids") List<Long> ids);
}
