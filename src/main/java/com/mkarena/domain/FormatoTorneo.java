package com.mkarena.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Formatos de torneo usados en fighting games y esports:
 * eliminación simple (seeding 1 contra N, 2 contra N-1, series al mejor de 3),
 * doble eliminación (llaves de ganadores y perdedores, gran final con posible repetición)
 * y todos contra todos (round-robin, método del círculo).
 *
 * Fuentes consultadas: Wikipedia · Single-elimination tournament,
 * Double-elimination tournament y Round-robin tournament.
 *
 * El cuadro que genera esta clase es una PROYECCIÓN por orden de siembra: sirve para
 * mostrar la estructura y los emparejamientos, pero el resultado real se calcula en
 * servidor con los combates del torneo (RF-19: 3 puntos por victoria, sin anulados).
 * No hay capa Service: esta lógica vive en el dominio.
 */
public enum FormatoTorneo {
    ELIMINACION_SIMPLE(
            "Eliminación simple",
            "Emparejamientos por cabecera de serie (1 contra N, 2 contra N-1...). "
                    + "Quien pierde queda eliminado; se juegan N-1 combates."),
    DOBLE_ELIMINACION(
            "Doble eliminación",
            "Llave de ganadores y llave de perdedores. El perdedor de la llave de ganadores "
                    + "baja a la de perdedores; la gran final enfrenta a ambos campeones. "
                    + "Si gana el campeón de la llave de perdedores se repite la final (bracket reset). "
                    + "Se juegan 2N-2 combates, o 2N-1 con repetición."),
    ROUND_ROBIN(
            "Todos contra todos",
            "Todos los participantes se enfrentan una vez (método del círculo): "
                    + "N*(N-1)/2 combates y clasificación por puntos, no por eliminación.");

    private static final String BYE = "BYE";

    private final String etiqueta;
    private final String reglas;

    FormatoTorneo(String etiqueta, String reglas) {
        this.etiqueta = etiqueta;
        this.reglas = reglas;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getReglas() { return reglas; }

    /** Emparejamiento ya calculado; {@code bye} indica que ese participante descansa. */
    public record Enfrentamiento(String a, String b) {
        public boolean isBye() { return BYE.equals(b); }
    }

    /** Ronda del cuadro con su nombre y sus emparejamientos. */
    public record Ronda(String nombre, List<Enfrentamiento> partidos) { }

    private record Partido(String a, String b) { }

    private record Pareja(List<Partido> partidos, List<String> ganadores) { }

    /** Número orientativo de combates de la fase final con {@code n} participantes. */
    public int totalPartidos(int participantes) {
        if (participantes < 2) return 0;
        return switch (this) {
            case ELIMINACION_SIMPLE -> participantes - 1;
            case DOBLE_ELIMINACION -> 2 * participantes - 2;
            case ROUND_ROBIN -> participantes * (participantes - 1) / 2;
        };
    }

    /** Genera el cuadro a partir de los nombres de los inscritos, en orden de inscripción. */
    public List<Ronda> cuadro(List<String> inscritos) {
        List<String> jugadores = inscritos == null ? List.of()
                : inscritos.stream().filter(n -> n != null && !n.isBlank())
                        .map(String::trim).toList();
        if (jugadores.size() < 2) return List.of();
        return switch (this) {
            case ELIMINACION_SIMPLE -> eliminacionSimple(jugadores);
            case DOBLE_ELIMINACION -> dobleEliminacion(jugadores);
            case ROUND_ROBIN -> todosContraTodos(jugadores);
        };
    }

    private static List<Ronda> eliminacionSimple(List<String> jugadores) {
        List<Ronda> rondas = new ArrayList<>();
        List<Partido> actual = sembrar(jugadores);
        int numero = 1;
        while (!actual.isEmpty()) {
            rondas.add(nombreRonda("Ronda " + numero, numero, actual));
            if (actual.size() == 1) break;
            actual = siguiente(actual);
            numero++;
        }
        return List.copyOf(rondas);
    }

    private static List<Ronda> dobleEliminacion(List<String> jugadores) {
        List<Ronda> rondas = new ArrayList<>();
        List<List<String>> perdedoresPorRonda = new ArrayList<>();
        List<Partido> ganadores = sembrar(jugadores);
        int rondasGanadores = ceilLog2(jugadores.size());

        for (int r = 1; r <= rondasGanadores; r++) {
            rondas.add(nombreRonda("Ganadores", r, ganadores));
            perdedoresPorRonda.add(ganadores.stream()
                    .filter(p -> !BYE.equals(p.b())).map(Partido::b).toList());
            ganadores = siguiente(ganadores);
        }
        String campeonGanadores = ganadores.get(0).a();

        List<String> cola = List.of();
        int rondasPerdedores = Math.max(0, 2 * rondasGanadores - 2);
        for (int r = 1; r <= rondasPerdedores; r++) {
            List<String> participantes = new ArrayList<>(cola);
            if (r <= perdedoresPorRonda.size()) participantes.addAll(perdedoresPorRonda.get(r - 1));
            Pareja pareja = emparejar(participantes);
            cola = pareja.ganadores();
            if (!pareja.partidos().isEmpty()) rondas.add(nombreRonda("Perdedores", r, pareja.partidos()));
        }

        String campeonPerdedores = cola.size() == 1 ? cola.get(0)
                : perdedoresPorRonda.get(perdedoresPorRonda.size() - 1).get(0);
        rondas.add(new Ronda("Gran final",
                List.of(new Enfrentamiento(campeonGanadores, campeonPerdedores))));
        return List.copyOf(rondas);
    }

    private static List<Ronda> todosContraTodos(List<String> jugadores) {
        List<String> vuelta = new ArrayList<>(jugadores);
        if (vuelta.size() % 2 == 1) vuelta.add(BYE);
        int n = vuelta.size();
        String fija = vuelta.get(0);
        List<Ronda> rondas = new ArrayList<>();
        for (int jornada = 1; jornada <= n - 1; jornada++) {
            List<Enfrentamiento> partidos = new ArrayList<>();
            for (int i = 0; i < n / 2; i++) {
                String a = vuelta.get(i);
                String b = vuelta.get(n - 1 - i);
                if (!BYE.equals(a) && !BYE.equals(b)) partidos.add(new Enfrentamiento(a, b));
            }
            if (!partidos.isEmpty()) rondas.add(new Ronda("Jornada " + jornada, List.copyOf(partidos)));
            vuelta = rotar(fija, vuelta);
        }
        return List.copyOf(rondas);
    }

    /** Método del círculo: la primera cabecera queda fija y el resto gira. */
    private static List<String> rotar(String fija, List<String> vuelta) {
        List<String> resto = new ArrayList<>(vuelta.subList(1, vuelta.size()));
        resto.add(0, resto.remove(resto.size() - 1));
        List<String> nueva = new ArrayList<>();
        nueva.add(fija);
        nueva.addAll(resto);
        return nueva;
    }

    /** seeding estándar: 1 contra N, 2 contra N-1... y BYE si el número es impar. */
    private static List<Partido> sembrar(List<String> jugadores) {
        List<Partido> partidos = new ArrayList<>();
        int n = jugadores.size();
        for (int i = 0; i < n / 2; i++) {
            partidos.add(new Partido(jugadores.get(i), jugadores.get(n - 1 - i)));
        }
        if (n % 2 == 1) partidos.add(new Partido(jugadores.get(n / 2), BYE));
        return partidos;
    }

    /** Avanza de ronda suponiendo que gana la mejor cabecera de serie (proyección). */
    private static List<Partido> siguiente(List<Partido> actual) {
        List<Partido> siguiente = new ArrayList<>();
        for (int i = 0; i < actual.size(); i += 2) {
            String a = actual.get(i).a();
            String b = i + 1 < actual.size() ? actual.get(i + 1).a() : BYE;
            siguiente.add(new Partido(a, b));
        }
        return siguiente;
    }

    /** Empareja a los supervivientes de la llave perdedora; si sobra uno, descansa y avanza. */
    private static Pareja emparejar(List<String> participantes) {
        List<Partido> partidos = new ArrayList<>();
        List<String> ganadores = new ArrayList<>();
        for (int i = 0; i + 1 < participantes.size(); i += 2) {
            partidos.add(new Partido(participantes.get(i), participantes.get(i + 1)));
            ganadores.add(participantes.get(i));
        }
        if (participantes.size() % 2 == 1) ganadores.add(participantes.get(participantes.size() - 1));
        return new Pareja(List.copyOf(partidos), List.copyOf(ganadores));
    }

    private static Ronda nombreRonda(String prefijo, int numero, List<Partido> partidos) {
        String nombre = switch (partidos.size()) {
            case 1 -> "Final";
            case 2 -> "Semifinal";
            case 4 -> "Cuartos de final";
            case 8 -> "Octavos de final";
            default -> "Ronda " + numero;
        };
        List<Enfrentamiento> visibles = partidos.stream()
                .map(p -> new Enfrentamiento(p.a(), p.b())).toList();
        return new Ronda(prefijo + " · " + nombre, visibles);
    }

    private static int ceilLog2(int n) {
        return 32 - Integer.numberOfLeadingZeros(n - 1);
    }
}
