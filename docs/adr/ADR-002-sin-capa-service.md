# ADR-002 — Sin capa Service: dominio rico y transacciones en controladores MVC

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 2)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** PRO-MKA-001, NFR-MKA-002, REQ-MKA-026…041

## Contexto

La restricción del curso prohíbe cualquier clase `*Service` o anotación `@Service`. El proyecto ya
orquesta casos de uso desde controladores `@Controller` con `@Transactional` y concentra las reglas en
entidades ricas (`Combate`, `Torneo`, `Luchador`). La ampliación de la landing, el catálogo paginado,
la importación CSV y el combate oficial añaden coordinación nueva; había que decidir dónde vive.

## Decisión

1. **No se crea capa Service.** La orquestación de cada caso de uso vive en el método del controlador
   MVC que atiende la petición.
2. Los métodos `POST` que escriben se anotan `@Transactional` en el controlador; los `GET` no abren
   transacción explícita.
3. Las reglas de negocio se implementan como métodos de entidad (`Torneo.inscribir`,
   `Torneo.hayCupo`, `Combate.programarOficial`, `Combate.registrarResultado`, `Luchador.actualizar`)
   que validan y mutan su propio estado, lanzando `AccionInvalidaException`.
4. Los **validadores** de CSV (`desdeCsv`) son métodos estáticos de las entidades; el parser
   `CsvFile` solo transforma bytes en filas, sin repositorios ni estado.
5. Las consultas viven en repositorios Spring Data o en `EntityManager` puntual, como ya ocurre en
   `SupervisionController`.
6. La auditoría se escribe desde el controlador dentro de la misma transacción del cambio.

## Alternativas consideradas

- **Capa `@Service`**: prohibida explícitamente; descartada.
- **Fachada `@Component` con la lógica**: sería una Service con otro nombre; descartada por riesgo de
  incumplir la restricción.
- **Lógica en el controlador**: se limita a coordinar; las reglas se quedan en las entidades para
  mantener el dominio rico y las pruebas unitarias.

## Consecuencias

### Positivas
- Cumple la restricción innegociable y mantiene el estilo del código existente.
- Las reglas son testeables sin Spring ni base de datos.
- La transacción coincide con la petición HTTP y el PRG evita reenvíos.

### Negativas / riesgos
- Controladores más largos; se mitiga con métodos privados pequeños y nombres explícitos.
- Un controlador con demasiadas responsabilidades puede volverse difícil de leer; se revisa en code
  review y se divide por recurso (`LandingController`, `CatalogoController`, `ImportController`).

## Verificación

- `grep -R "@Service\|class .*Service" src/main/java` sin resultados.
- `mvn verify` verde.
- Pruebas de reglas en `TorneoRulesTest` y `CombateTest`.
