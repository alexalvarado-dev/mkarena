package com.mkarena.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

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
    private LocalDate fechaInicio;
    @ManyToOne private Arena arena;
    @Column(nullable = false) private int cupoMax = 16;
    private LocalDateTime creadoEn = LocalDateTime.now();

    /** Constructor sin argumentos exigido por JPA. */
    public Torneo() { }

    public Torneo(String nombre, Usuario org) {
        this(nombre, null, FormatoTorneo.ELIMINACION_SIMPLE, org);
    }

    public Torneo(String nombre, String descripcion, FormatoTorneo formato, Usuario org) {
        this(nombre, descripcion, formato, org, null, null, 16);
    }

    public Torneo(String nombre, String descripcion, FormatoTorneo formato, Usuario org,
                  LocalDate fechaInicio, Arena arena, int cupoMax) {
        if (nombre == null || nombre.isBlank()) throw new AccionInvalidaException("El nombre del torneo es obligatorio.");
        this.nombre = nombre.trim();
        this.descripcion = descripcion;
        this.formato = formato == null ? FormatoTorneo.ELIMINACION_SIMPLE : formato;
        this.organizador = org;
        this.fechaInicio = fechaInicio;
        this.arena = arena;
        setCupoMax(cupoMax);
    }

    /**
     * Construye un torneo desde una fila CSV:
     * {@code nombre,descripcion,formato,fecha_inicio,arena,cupo_max}.
     * La arena se resuelve por nombre en el controlador.
     */
    public static Torneo desdeCsv(List<String> c, Arena arena, Usuario organizador) {
        if (c == null || c.size() < 6) {
            throw new AccionInvalidaException(
                    "Se esperaban 6 columnas: nombre,descripcion,formato,fecha_inicio,arena,cupo_max.");
        }
        String nombre = c.get(0) == null ? "" : c.get(0).trim();
        if (nombre.isBlank()) throw new AccionInvalidaException("El nombre del torneo es obligatorio.");
        String descripcion = c.get(1) == null ? "" : c.get(1).trim();
        if (descripcion.length() > 255) descripcion = descripcion.substring(0, 255);
        FormatoTorneo formato = formato(c.get(2));
        LocalDate fecha = fecha(c.get(3));
        if (arena == null) throw new AccionInvalidaException("La arena indicada no existe.");
        int cupo;
        try {
            cupo = Integer.parseInt(c.get(5) == null ? "" : c.get(5).trim());
        } catch (NumberFormatException e) {
            throw new AccionInvalidaException("El cupo máximo debe ser un número entero.");
        }
        return new Torneo(nombre, descripcion, formato, organizador, fecha, arena, cupo);
    }

    private static FormatoTorneo formato(String valor) {
        if (valor == null || valor.isBlank()) throw new AccionInvalidaException("El formato es obligatorio.");
        try {
            return FormatoTorneo.valueOf(valor.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            throw new AccionInvalidaException("Formato inválido. Usa ELIMINACION_SIMPLE, DOBLE_ELIMINACION o ROUND_ROBIN.");
        }
    }

    private static LocalDate fecha(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalDate.parse(valor.trim());
        } catch (RuntimeException e) {
            throw new AccionInvalidaException("La fecha de inicio debe tener formato AAAA-MM-DD.");
        }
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
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public Arena getArena() { return arena; }
    public void setArena(Arena arena) { this.arena = arena; }
    public int getCupoMax() { return cupoMax; }
    public void setCupoMax(int cupoMax) {
        if (cupoMax < 2 || cupoMax > 128) throw new AccionInvalidaException("El cupo debe estar entre 2 y 128.");
        this.cupoMax = cupoMax;
    }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
