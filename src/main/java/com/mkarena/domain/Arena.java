package com.mkarena.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "arenas")
public class Arena {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String nombre;
    private String descripcion;

    /** Constructor sin argumentos exigido por JPA. */
    public Arena() { }

    public Arena(String n, String d) { nombre = n; descripcion = d; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
