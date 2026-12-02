package com.mkarena.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "movimientos")
public class Movimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Luchador luchador;
    @Column(nullable = false) private String nombre;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Accion tipo;
    private int dano;
    private int costoEnergia;

    /** Constructor sin argumentos exigido por JPA. */
    public Movimiento() { }

    public Movimiento(Luchador l, String nombre, Accion tipo, int dano) {
        if (l == null || nombre == null || nombre.isBlank() || dano <= 0 || tipo == null || tipo == Accion.BLOQUEO)
            throw new AccionInvalidaException("Movimiento inválido: nombre, daño > 0 y tipo de golpe son obligatorios.");
        this.luchador = l;
        this.nombre = nombre.trim();
        this.tipo = tipo;
        this.dano = dano;
        this.costoEnergia = tipo == Accion.ESPECIAL ? Combate.COSTO_ESPECIAL : 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Luchador getLuchador() { return luchador; }
    public void setLuchador(Luchador luchador) { this.luchador = luchador; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Accion getTipo() { return tipo; }
    public void setTipo(Accion tipo) { this.tipo = tipo; }
    public int getDano() { return dano; }
    public void setDano(int dano) { this.dano = dano; }
    public int getCostoEnergia() { return costoEnergia; }
    public void setCostoEnergia(int costoEnergia) { this.costoEnergia = costoEnergia; }
}
