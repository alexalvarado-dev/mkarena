# Product Goal — MKArena

> **Versión:** v1.0 · **Fecha:** 2026-12-02 · **Product Owner:** usuario (PO)
> **Marco:** Scrum + SDD · **Developers:** equipo de agentes

## Declaración de Product Goal

MKArena será una aplicación web académica, pública y desplegada, en la que cualquier visitante puede
entender y explorar torneos de combate 1v1, y en la que cinco roles autenticados gestionan el ciclo
completo —catálogo, torneos, inscripciones, combates, ranking, moderación y auditoría— sobre
PostgreSQL, con interfaz Thymeleaf + Bootstrap, sin capa Service ni REST.

## Métrica de éxito del producto

1. La landing pública explica el producto en menos de 2 s (p95 local con 1.000 combates).
2. Un visitante puede recorrer landing, catálogo y torneos sin iniciar sesión.
3. Los 5 roles inician sesión y acceden solo a su panel; una ruta ajena responde 403.
4. Un torneo se crea, se inscribe con cupo, se juega/registra y aparece en el ranking con trazabilidad.
5. Cada release deja `main` con `mvn verify` verde y Render en estado Live.

## Alcance del producto

- **Incluido:** landing de 8 secciones, resumen `/arena`, catálogo paginado, CSV, semilla demo,
  autenticación con 5 roles, CRUD con permisos, inscripciones con cupo, combate simulado y oficial,
  ranking, auditoría UTC, exportación CSV y despliegue en Render.
- **Excluido:** pagos, correo, notificaciones, tiempo real, app móvil, API REST/JSON, MongoDB, H2,
  servlets manuales y cualquier dato real de personas o material con derechos de autor.

## Criterio de terminación del producto

El producto se considera terminado cuando el PO aprueba la Review del Sprint 3 y firma la decisión de
release, con la matriz de trazabilidad en `Verde` y la URL pública verificada.
