package com.mkarena.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Turno inmutable: se crea una vez con el estado al FINAL del turno y nunca se actualiza ni se borra.
 * Hibernate ignora UPDATE y la base de datos lo refuerza con triggers.
 */
@Entity
@Immutable
@Table(name = "turnos")
public class Turno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne(optional = false) private Combate combate;
    private int ronda;
    private int numero;

    @Enumerated(EnumType.STRING) private Accion accionJugador;
    @Enumerated(EnumType.STRING) private Accion accionOponente;

    private int danoAlOponente;
    private int danoAlJugador;
    private int vidaJugador;
    private int vidaOponente;
    private int energiaJugador;
    private int energiaOponente;

    /** Constructor sin argumentos exigido por JPA. */
    public Turno() { }

    public Turno(Combate c, int ronda, int numero, Accion aj, Accion ao, int dOp, int dJug) {
        combate = c;
        this.ronda = ronda;
        this.numero = numero;
        accionJugador = aj;
        accionOponente = ao;
        danoAlOponente = dOp;
        danoAlJugador = dJug;
        // Snapshot posterior al turno (antes de reiniciar la ronda siguiente).
        vidaJugador = c.getVidaJugador();
        vidaOponente = c.getVidaOponente();
        energiaJugador = c.getEnergiaJugador();
        energiaOponente = c.getEnergiaOponente();
    }

    // -- getters explícitos (sin Lombok: funciona en Eclipse/STS y Maven) --
    public Long getId() { return id; }
    public Combate getCombate() { return combate; }
    public int getRonda() { return ronda; }
    public int getNumero() { return numero; }
    public Accion getAccionJugador() { return accionJugador; }
    public Accion getAccionOponente() { return accionOponente; }
    public int getDanoAlOponente() { return danoAlOponente; }
    public int getDanoAlJugador() { return danoAlJugador; }
    public int getVidaJugador() { return vidaJugador; }
    public int getVidaOponente() { return vidaOponente; }
    public int getEnergiaJugador() { return energiaJugador; }
    public int getEnergiaOponente() { return energiaOponente; }
}
