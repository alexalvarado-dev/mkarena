package com.mkarena.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Dominio rico: las reglas del juego viven aquí (no hay capa Service).
 * El navegador solo envía la acción elegida; todo cálculo ocurre en el servidor.
 */
@Entity
@Table(name = "combates")
public class Combate {
    public static final int COSTO_ESPECIAL = 30;
    public static final int ENERGIA_MAX = 100;
    public static final int GANANCIA_ENERGIA = 15;
    public static final int MAX_TURNOS = 12;
    public static final int RONDAS_PARA_GANAR = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) private Usuario jugador;
    @ManyToOne(optional = false) private Luchador luchador;
    @ManyToOne(optional = false) private Luchador oponente;
    @ManyToOne(optional = false) private Arena arena;
    @ManyToOne private Torneo torneo;

    @Enumerated(EnumType.STRING) private EstadoCombate estado = EstadoCombate.EN_CURSO;
    private int ronda = 1;
    private int turnoRonda;
    private int victoriasJugador;
    private int victoriasOponente;

    /** Vida y energía vigentes al cierre del turno / de la ronda actual. */
    private int vidaJugador;
    private int vidaOponente;
    private int energiaJugador;
    private int energiaOponente;

    /** Energía del jugador al cerrar la ronda decisiva: base del Fatality. */
    private int energiaFinal;

    private Boolean ganadorJugador;
    private boolean fatality;
    private String motivoAnulacion;
    private LocalDateTime creadoEn = LocalDateTime.now();

    @OneToMany(mappedBy = "combate", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<Turno> turnos = new ArrayList<>();

    @OneToMany(mappedBy = "combate", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<EventoCombate> eventos = new ArrayList<>();

    /** Constructor sin argumentos exigido por JPA. */
    public Combate() { }

    /** Crea un combate al mejor de 3 rondas. Valida la configuración antes de persistir. */
    public static Combate iniciar(Usuario j, Luchador l, Luchador o, Arena a, Torneo t) {
        validarInicio(j, l, o, a);
        Combate c = new Combate();
        c.jugador = j;
        c.luchador = l;
        c.oponente = o;
        c.arena = a;
        c.torneo = t;
        c.vidaJugador = l.getVida();
        c.vidaOponente = o.getVida();
        c.energiaJugador = 0;
        c.energiaOponente = 0;
        c.registrarEvento(TipoEvento.INICIO,
                "Mejor de 3 rondas · " + l.getNombre() + " vs " + o.getNombre() + " en " + a.getNombre());
        return c;
    }

    private static void validarInicio(Usuario j, Luchador l, Luchador o, Arena a) {
        if (j == null) throw new AccionInvalidaException("Debes iniciar sesión para combatir.");
        if (l == null || o == null || a == null)
            throw new AccionInvalidaException("Selecciona un luchador y una arena válidos.");
        if (mismoLuchador(l, o))
            throw new AccionInvalidaException("El rival del sistema debe ser otro luchador.");
        if (!l.tieneMovimientosCompletos() || !o.tieneMovimientosCompletos())
            throw new AccionInvalidaException("Ambos luchadores necesitan movimiento ligero, fuerte y especial.");
        if (l.getVida() <= 0 || o.getVida() <= 0 || l.getAtaque() <= 0 || o.getAtaque() <= 0
                || l.getDefensa() <= 0 || o.getDefensa() <= 0 || l.getVelocidad() <= 0 || o.getVelocidad() <= 0)
            throw new AccionInvalidaException("Los atributos de los luchadores deben ser mayores que 0.");
    }

    private static boolean mismoLuchador(Luchador l, Luchador o) {
        if (l == o) return true;
        if (l.getId() != null && o.getId() != null) return l.getId().equals(o.getId());
        return l.getNombre() != null && l.getNombre().equals(o.getNombre());
    }

    /**
     * Ejecuta un turno. El parámetro {@code rnd} hace determinista al oponente del sistema en las pruebas.
     * @return el turno inmutable recién creado (incluye el estado al final del turno).
     */
    public Turno jugarTurno(Accion aj, Random rnd) {
        if (estado != EstadoCombate.EN_CURSO)
            throw new AccionInvalidaException("El combate ya terminó; no se aceptan más turnos.");
        if (aj == null) throw new AccionInvalidaException("Acción no válida.");
        if (turnoRonda >= MAX_TURNOS)
            throw new AccionInvalidaException("La ronda ya agotó sus " + MAX_TURNOS + " turnos.");

        Movimiento mj = null;
        if (aj != Accion.BLOQUEO) {
            mj = luchador.movimiento(aj)
                    .orElseThrow(() -> new AccionInvalidaException("Tu luchador no tiene ese movimiento."));
            if (aj == Accion.ESPECIAL && energiaJugador < COSTO_ESPECIAL)
                throw new AccionInvalidaException("Energía insuficiente: el especial cuesta " + COSTO_ESPECIAL + ".");
        }

        Accion ao = elegirOponente(Objects.requireNonNull(rnd, "rnd"));
        Movimiento mo = ao == Accion.BLOQUEO ? null : oponente.movimiento(ao).orElseThrow();
        if (aj == Accion.ESPECIAL) energiaJugador -= COSTO_ESPECIAL;
        if (ao == Accion.ESPECIAL) energiaOponente -= COSTO_ESPECIAL;

        int dOp = 0, dJug = 0;
        if (luchador.getVelocidad() >= oponente.getVelocidad()) {
            dOp = golpe(luchador, mj, oponente, ao == Accion.BLOQUEO);
            vidaOponente = Math.max(0, vidaOponente - dOp);
            // Si el primer golpe deja al rival en 0, no hay contraataque en ese turno.
            if (vidaOponente > 0) {
                dJug = golpe(oponente, mo, luchador, aj == Accion.BLOQUEO);
                vidaJugador = Math.max(0, vidaJugador - dJug);
            }
        } else {
            dJug = golpe(oponente, mo, luchador, aj == Accion.BLOQUEO);
            vidaJugador = Math.max(0, vidaJugador - dJug);
            if (vidaJugador > 0) {
                dOp = golpe(luchador, mj, oponente, ao == Accion.BLOQUEO);
                vidaOponente = Math.max(0, vidaOponente - dOp);
            }
        }

        energiaJugador = Math.min(ENERGIA_MAX, energiaJugador + GANANCIA_ENERGIA);
        energiaOponente = Math.min(ENERGIA_MAX, energiaOponente + GANANCIA_ENERGIA);
        turnoRonda++;

        Turno t = new Turno(this, ronda, turnoRonda, aj, ao, dOp, dJug);
        turnos.add(t);

        if (vidaJugador == 0 || vidaOponente == 0 || turnoRonda >= MAX_TURNOS) cerrarRonda();
        return t;
    }

    /** daño = max(1, movimiento + (ataque - defensa) / 2); bloqueo divide el resultado entre 2. */
    private static int golpe(Luchador atq, Movimiento m, Luchador def, boolean bloquea) {
        if (m == null) return 0;
        int d = Math.max(1, m.getDano() + (atq.getAtaque() - def.getDefensa()) / 2);
        return bloquea ? d / 2 : d;
    }

    /** El sistema bloquea, usa ligero/fuerte o su especial solo si tiene energía suficiente. */
    private Accion elegirOponente(Random rnd) {
        List<Accion> opciones = new ArrayList<>(List.of(Accion.BLOQUEO));
        for (Accion a : List.of(Accion.LIGERO, Accion.FUERTE)) {
            if (oponente.movimiento(a).isPresent()) opciones.add(a);
        }
        if (energiaOponente >= COSTO_ESPECIAL && oponente.movimiento(Accion.ESPECIAL).isPresent())
            opciones.add(Accion.ESPECIAL);
        return opciones.get(rnd.nextInt(opciones.size()));
    }

    /** Cierre de ronda: gana más vida; si empatan, más energía; si empatan, mayor velocidad. */
    private void cerrarRonda() {
        boolean ganaJugador;
        if (vidaJugador != vidaOponente) ganaJugador = vidaJugador > vidaOponente;
        else if (energiaJugador != energiaOponente) ganaJugador = energiaJugador > energiaOponente;
        else ganaJugador = luchador.getVelocidad() >= oponente.getVelocidad();

        if (ganaJugador) victoriasJugador++; else victoriasOponente++;
        registrarEvento(TipoEvento.FIN_RONDA,
                "Ronda " + ronda + ": vida " + vidaJugador + "-" + vidaOponente
                        + ", energía " + energiaJugador + "-" + energiaOponente
                        + ". Gana " + (ganaJugador ? luchador.getNombre() : oponente.getNombre()) + ".");

        if (victoriasJugador >= RONDAS_PARA_GANAR || victoriasOponente >= RONDAS_PARA_GANAR) {
            estado = EstadoCombate.FINALIZADO;
            ganadorJugador = victoriasJugador >= RONDAS_PARA_GANAR;
            energiaFinal = energiaJugador; // snapshot de la ronda decisiva
            registrarEvento(TipoEvento.FIN_COMBATE,
                    "Combate finalizado " + victoriasJugador + "-" + victoriasOponente
                            + (ganadorJugador ? " · gana el jugador" : " · gana el sistema")
                            + " · energía final del jugador " + energiaFinal + ".");
        } else {
            ronda++;
            turnoRonda = 0;
            vidaJugador = luchador.getVida();
            vidaOponente = oponente.getVida();
            energiaJugador = 0;
            energiaOponente = 0;
        }
    }

    /** Solo si se ganó la última ronda con la barra llena y aún no se ejecutó. */
    public boolean fatalityDisponible() {
        return estado == EstadoCombate.FINALIZADO
                && Boolean.TRUE.equals(ganadorJugador)
                && energiaFinal >= ENERGIA_MAX
                && !fatality;
    }

    public void ejecutarFatality() {
        if (!fatalityDisponible())
            throw new AccionInvalidaException("El Fatality requiere ganar la última ronda con energía " + ENERGIA_MAX + ".");
        fatality = true;
        registrarEvento(TipoEvento.FATALITY,
                "Fatality ejecutado en la ronda " + ronda + " con energía " + energiaFinal + ".");
    }

    /** Excepción permitida al estado terminal: anulación de moderación con motivo obligatorio. */
    public void anular(String motivo) {
        if (motivo == null || motivo.isBlank())
            throw new AccionInvalidaException("El motivo de la anulación es obligatorio.");
        if (estado == EstadoCombate.ANULADO)
            throw new AccionInvalidaException("El combate ya está anulado.");
        estado = EstadoCombate.ANULADO;
        motivoAnulacion = motivo.trim();
        registrarEvento(TipoEvento.ANULACION, "Combate anulado: " + motivoAnulacion);
    }

    private void registrarEvento(TipoEvento tipo, String detalle) {
        eventos.add(new EventoCombate(this, tipo, ronda, detalle));
    }

    // -- getters explícitos (sin Lombok: funciona en Eclipse/STS y Maven) --
    public Long getId() { return id; }
    public Usuario getJugador() { return jugador; }
    public Luchador getLuchador() { return luchador; }
    public Luchador getOponente() { return oponente; }
    public Arena getArena() { return arena; }
    public Torneo getTorneo() { return torneo; }
    public EstadoCombate getEstado() { return estado; }
    public int getRonda() { return ronda; }
    public int getTurnoRonda() { return turnoRonda; }
    public int getVictoriasJugador() { return victoriasJugador; }
    public int getVictoriasOponente() { return victoriasOponente; }
    public int getVidaJugador() { return vidaJugador; }
    public int getVidaOponente() { return vidaOponente; }
    public int getEnergiaJugador() { return energiaJugador; }
    public int getEnergiaOponente() { return energiaOponente; }
    public int getEnergiaFinal() { return energiaFinal; }
    public Boolean getGanadorJugador() { return ganadorJugador; }
    public boolean isFatality() { return fatality; }
    public String getMotivoAnulacion() { return motivoAnulacion; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public List<Turno> getTurnos() { return turnos; }
    public List<EventoCombate> getEventos() { return eventos; }
}
