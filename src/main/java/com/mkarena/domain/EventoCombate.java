package com.mkarena.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.Immutable;

/**
 * History event of a combat (round closed, Fatality, annulment, ...).
 * It is immutable: there is no update/delete route and Hibernate ignores changes.
 */
@Entity
@Immutable
@Table(name = "eventos_combate")
public class EventoCombate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Combate combate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEvento tipo;

    private int ronda;

    @Column(length = 300)
    private String detalle;

    private LocalDateTime fecha = LocalDateTime.now();

    /** Constructor sin argumentos exigido por JPA. */
    public EventoCombate() { }

    public EventoCombate(Combate combate, TipoEvento tipo, int ronda, String detalle) {
        this.combate = combate;
        this.tipo = tipo;
        this.ronda = ronda;
        this.detalle = detalle;
    }

    public Long getId() { return id; }
    public Combate getCombate() { return combate; }
    public TipoEvento getTipo() { return tipo; }
    public int getRonda() { return ronda; }
    public String getDetalle() { return detalle; }
    public LocalDateTime getFecha() { return fecha; }
}
