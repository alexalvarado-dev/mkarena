package com.mkarena.domain;

/** Los 5 roles del sistema. El Árbitro es una capacidad del Organizador/Moderador, no un rol persistido. */
public enum Rol {
    ADMINISTRADOR("Administrador", "Gestiona usuarios, permisos y la auditoría del sistema."),
    JUGADOR("Jugador", "Compite en combates y torneos, y consulta su historial y ranking."),
    DISENADOR("Diseñador", "Crea luchadores, movimientos y arenas, y revisa el balance."),
    ORGANIZADOR("Organizador", "Crea torneos, inscribe jugadores y registra resultados oficiales."),
    MODERADOR("Moderador", "Anula combates con motivo y suspende cuentas de jugadores.");

    private final String etiqueta;
    private final String descripcion;

    Rol(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getDescripcion() { return descripcion; }
}
