package com.mkarena.web;

/** Cifras de la landing leídas de la base de datos en una sola pasada por el controlador. */
public class LandingStats {
    private final long luchadores;
    private final long arenas;
    private final long torneosActivos;
    private final long combatesJugados;

    public LandingStats(long luchadores, long arenas, long torneosActivos, long combatesJugados) {
        this.luchadores = luchadores;
        this.arenas = arenas;
        this.torneosActivos = torneosActivos;
        this.combatesJugados = combatesJugados;
    }

    public long getLuchadores() { return luchadores; }
    public long getArenas() { return arenas; }
    public long getTorneosActivos() { return torneosActivos; }
    public long getCombatesJugados() { return combatesJugados; }
}
