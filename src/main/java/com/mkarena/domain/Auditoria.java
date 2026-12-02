package com.mkarena.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String usuario, accion;
    @Column(length = 500) private String detalle;
    private LocalDateTime fecha = LocalDateTime.now();

    /** Constructor sin argumentos exigido por JPA. */
    public Auditoria() { }

    public Auditoria(String usuario, String accion, String detalle) {
        this.usuario = usuario; this.accion = accion; this.detalle = detalle;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getAccion() { return accion; }
    public String getDetalle() { return detalle; }
    public LocalDateTime getFecha() { return fecha; }
}
