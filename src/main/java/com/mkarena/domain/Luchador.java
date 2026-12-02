package com.mkarena.domain;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "luchadores")
public class Luchador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(nullable = false, unique = true) private String nombre;
    @Column(nullable = false) private int vida;
    @Column(nullable = false) private int ataque;
    @Column(nullable = false) private int defensa;
    @Column(nullable = false) private int velocidad;
    private String descripcion;

    @OneToMany(mappedBy = "luchador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Movimiento> movimientos = new ArrayList<>();

    /** Constructor sin argumentos exigido por JPA. */
    public Luchador() { }

    public Luchador(String n, int vida, int atk, int def, int vel, String d) {
        if (n == null || n.isBlank() || vida <= 0 || atk <= 0 || def <= 0 || vel <= 0)
            throw new AccionInvalidaException("Nombre y atributos del luchador deben ser válidos y mayores que 0.");
        nombre = n.trim();
        this.vida = vida;
        this.ataque = atk;
        this.defensa = def;
        this.velocidad = vel;
        descripcion = d;
    }

    public Optional<Movimiento> movimiento(Accion tipo) {
        return movimientos.stream().filter(m -> m.getTipo() == tipo).findFirst();
    }

    /** Un combate solo se inicia si ambos luchadores pueden ejecutar las tres acciones de golpe. */
    public boolean tieneMovimientosCompletos() {
        return movimiento(Accion.LIGERO).isPresent()
                && movimiento(Accion.FUERTE).isPresent()
                && movimiento(Accion.ESPECIAL).isPresent();
    }

    // -- getters y setters explícitos (sin Lombok: funciona en Eclipse/STS y Maven) --
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = vida; }
    public int getAtaque() { return ataque; }
    public void setAtaque(int ataque) { this.ataque = ataque; }
    public int getDefensa() { return defensa; }
    public void setDefensa(int defensa) { this.defensa = defensa; }
    public int getVelocidad() { return velocidad; }
    public void setVelocidad(int velocidad) { this.velocidad = velocidad; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public List<Movimiento> getMovimientos() { return movimientos; }
    public void setMovimientos(List<Movimiento> movimientos) { this.movimientos = movimientos; }
}
