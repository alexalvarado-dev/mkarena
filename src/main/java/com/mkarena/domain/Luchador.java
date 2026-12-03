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
    @Column(nullable = false, length = 40) private String estilo = "Equilibrado";
    private String descripcion;

    @OneToMany(mappedBy = "luchador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Movimiento> movimientos = new ArrayList<>();

    /** Constructor sin argumentos exigido por JPA. */
    public Luchador() { }

    public Luchador(String n, int vida, int atk, int def, int vel, String d) {
        this(n, "Equilibrado", vida, atk, def, vel, d);
    }

    public Luchador(String n, String estilo, int vida, int atk, int def, int vel, String d) {
        if (n == null || n.isBlank() || vida <= 0 || atk <= 0 || def <= 0 || vel <= 0)
            throw new AccionInvalidaException("Nombre y atributos del luchador deben ser válidos y mayores que 0.");
        nombre = n.trim();
        setEstilo(estilo);
        this.vida = vida;
        this.ataque = atk;
        this.defensa = def;
        this.velocidad = vel;
        descripcion = d;
    }

    /**
     * Construye un luchador desde una fila CSV:
     * {@code nombre,estilo,vida,ataque,defensa,velocidad,ligero,fuerte,especial,descripcion}.
     */
    public static Luchador desdeCsv(List<String> c) {
        if (c == null || c.size() < 9) {
            throw new AccionInvalidaException(
                    "Se esperaban 10 columnas: nombre,estilo,vida,ataque,defensa,velocidad,ligero,fuerte,especial,descripcion.");
        }
        String nombre = texto(c.get(0), "nombre");
        String estilo = c.get(1) == null || c.get(1).isBlank() ? "Equilibrado" : c.get(1).trim();
        int vida = entero(c.get(2), "vida");
        int ataque = entero(c.get(3), "ataque");
        int defensa = entero(c.get(4), "defensa");
        int velocidad = entero(c.get(5), "velocidad");
        int ligero = entero(c.get(6), "ligero");
        int fuerte = entero(c.get(7), "fuerte");
        int especial = entero(c.get(8), "especial");
        if (ligero <= 0 || fuerte <= 0 || especial <= 0) {
            throw new AccionInvalidaException("Los daños ligero, fuerte y especial deben ser mayores que 0.");
        }
        String descripcion = c.size() > 9 && c.get(9) != null ? c.get(9).trim() : "";
        Luchador l = new Luchador(nombre, estilo, vida, ataque, defensa, velocidad, descripcion);
        l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, ligero));
        l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, fuerte));
        l.getMovimientos().add(new Movimiento(l, "Especial", Accion.ESPECIAL, especial));
        return l;
    }

    private static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new AccionInvalidaException("El campo " + campo + " es obligatorio.");
        return valor.trim();
    }

    private static int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor == null ? "" : valor.trim());
        } catch (NumberFormatException e) {
            throw new AccionInvalidaException("El campo " + campo + " debe ser un número entero.");
        }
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
    public String getEstilo() { return estilo; }
    public void setEstilo(String estilo) {
        String valor = estilo == null || estilo.isBlank() ? "Equilibrado" : estilo.trim();
        if (valor.length() > 40) throw new AccionInvalidaException("El estilo no puede superar 40 caracteres.");
        this.estilo = valor;
    }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public List<Movimiento> getMovimientos() { return movimientos; }
    public void setMovimientos(List<Movimiento> movimientos) { this.movimientos = movimientos; }
}
