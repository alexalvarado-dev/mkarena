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
}
