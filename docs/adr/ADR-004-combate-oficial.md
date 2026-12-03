# ADR-004 — Combate simulado y combate oficial de torneo

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 2)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** REQ-MKA-018, REQ-MKA-037, BR-MKA-003, BR-MKA-005

## Contexto

El motor actual crea combates **simulados**: el JUGADOR elige acciones y el servidor resuelve los
turnos. Un torneo, en cambio, necesita que el ORGANIZADOR (árbitro de torneo) programe un combate y
registre un resultado con ganador y marcador, sin que el jugador pueda alterar el resultado.

## Decisión

1. Añadir el enum `ModoCombate { SIMULADO, OFICIAL }` y la columna `modo` con `DEFAULT 'SIMULADO'`
   (migración V3), de modo que los combates existentes no cambian.
2. `Combate.programarOficial(jugador, luchador, oponente, arena, torneo, organizador)` valida:
   torneo no nulo y `ABIERTO`, jugador con rol JUGADOR inscrito en el torneo, luchadores distintos y
   completos, y que el organizador sea el dueño del torneo o ADMINISTRADOR.
3. `Combate.registrarResultado(victoriasJugador, victoriasOponente, organizador)` acepta solo
   marcadores 2–0 o 2–1, exige `modo = OFICIAL`, deja el combate `FINALIZADO`, escribe
   `ganadorJugador`, `resultadoRegistradoPor`, `resultadoRegistradoEn`, un evento `FIN_COMBATE` y una
   fila de auditoría. Un combate ya finalizado no se vuelve a registrar (BR-MKA-005).
4. El combate simulado conserva su flujo actual: el JUGADOR elige acciones y el servidor calcula.
5. El ranking del torneo sigue usando `ganadorJugador` y `torneo_id`, sin consultas nuevas.

## Alternativas consideradas

- **Solo combates simulados**: no permite que un organizador registre un resultado oficial; descartado.
- **Entidad `Resultado` separada**: duplicaría estado ya presente en `Combate`; descartado.
- **Permitir que el JUGADOR registre el resultado**: rompe la separación de funciones; descartado.

## Consecuencias

### Positivas
- Reutiliza el motor y el modelo existentes.
- El resultado oficial es auditable y no editable por el jugador.
- Los torneos pueden cerrarse con resultados reales.

### Negativas / riesgos
- Conviven dos flujos; la UI debe distinguir “Mis combates” (simulados) de “Combates del torneo”
  (oficiales) con etiquetas claras.
- La validación de dueño requiere comparar `organizador.id`; se prueba con MockMvc.

## Verificación

- `TorneoRulesTest` y `CombateOficialWebTest` cubren 2–0, 2–1, marcador inválido, torneo cerrado,
  jugador no inscrito y organización ajena.
- El ranking del torneo incluye el resultado oficial y excluye anulados.
