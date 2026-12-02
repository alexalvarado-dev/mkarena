package com.mkarena.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "torneos")
public class Torneo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String nombre;
    @Column(length = 255) private String descripcion;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private FormatoTorneo formato = FormatoTorneo.ELIMINACION_SIMPLE;
    @Enumerated(EnumType.STRING) private EstadoTorneo estado = EstadoTorneo.ABIERTO;
    @ManyToOne private Usuario organizador;
    private LocalDateTime creadoEn = LocalDateTime.now();

    /** Constructor sin argumentos exigido por JPA. */
    public Torneo() { }

    public Torneo(String nombre, Usuario org) {
        this(nombre, null, FormatoTorneo.ELIMINACION_SIMPLE, org);
    }

    public Torneo(String nombre, String descripcion, FormatoTorneo formato, Usuario org) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.formato = formato == null ? FormatoTorneo.ELIMINACION_SIMPLE : formato;
        this.organizador = org;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public FormatoTorneo getFormato() { return formato; }
    public void setFormato(FormatoTorneo formato) {
        this.formato = formato == null ? FormatoTorneo.ELIMINACION_SIMPLE : formato;
    }
    public EstadoTorneo getEstado() { return estado; }
    public void setEstado(EstadoTorneo estado) { this.estado = estado; }
    public Usuario getOrganizador() { return organizador; }
    public void setOrganizador(Usuario organizador) { this.organizador = organizador; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
