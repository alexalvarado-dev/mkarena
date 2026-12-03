package com.mkarena.domain;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "arenas")
public class Arena {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String nombre;
    private String descripcion;

    /** Constructor sin argumentos exigido por JPA. */
    public Arena() { }

    public Arena(String n, String d) {
        if (n == null || n.isBlank()) throw new AccionInvalidaException("El nombre de la arena es obligatorio.");
        nombre = n.trim();
        descripcion = d == null ? null : d.trim();
    }

    /** Construye una arena desde una fila CSV: {@code nombre,descripcion}. */
    public static Arena desdeCsv(List<String> c) {
        if (c == null || c.isEmpty() || c.get(0) == null || c.get(0).isBlank()) {
            throw new AccionInvalidaException("El nombre de la arena es obligatorio.");
        }
        String nombre = c.get(0).trim();
        if (nombre.length() > 255) throw new AccionInvalidaException("El nombre de la arena no puede superar 255 caracteres.");
        String descripcion = c.size() > 1 && c.get(1) != null ? c.get(1).trim() : "";
        return new Arena(nombre, descripcion);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
