package com.mkarena.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "inscripciones", uniqueConstraints = @UniqueConstraint(columnNames = {"torneo_id", "jugador_id"}))
public class Inscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Torneo torneo;
    @ManyToOne(optional = false) private Usuario jugador;

    /** Constructor sin argumentos exigido por JPA. */
    public Inscripcion() { }

    public Inscripcion(Torneo t, Usuario j) { torneo = t; jugador = j; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Torneo getTorneo() { return torneo; }
    public void setTorneo(Torneo torneo) { this.torneo = torneo; }
    public Usuario getJugador() { return jugador; }
    public void setJugador(Usuario jugador) { this.jugador = jugador; }
}
