# ADR-006 — Landing pública, accesibilidad y recursos sin CDN

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 1)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** REQ-MKA-026…032, NFR-MKA-010, NFR-MKA-011, NFR-MKA-013, NFR-MKA-014

## Contexto

La portada actual es un resumen técnico vacío. El PO pide una landing pública de 8 secciones que
explique el producto, muestre cifras reales y sirva a visitantes y a los 5 roles. Bootstrap ya se
sirve por WebJar; no hay CDN, ni CSS propio, ni footer.

## Decisión

1. `GET /` renderiza `inicio.html` con 8 secciones en orden: hero, cifras, destacados, próximos
   torneos, cómo funciona, tarjetas de rol, top 5 + últimos combates, CTA final + footer.
2. El resumen anterior se mueve a `GET /arena` (`arena/resumen.html`); `/ranking` queda como alias.
3. La landing es pública (`permitAll`) y siempre visible, también con sesión. El nav muestra
   **Ingresar** sin sesión y **Mi panel** con sesión, con el destino según el rol.
4. **Sin CDN**: Bootstrap 5.3.3 por WebJar, `static/css/mkarena.css` propio, iconos SVG inline y
   logo original. No se usan imágenes, nombres ni arte de franquicias.
5. **Accesibilidad**: HTML semántico (`header`, `nav`, `main`, `section`, `footer`), un solo `h1`,
   `label` en cada campo, `aria-current` en el nav, foco visible, texto alternativo y contraste
   ≥ 4.5:1. El rojo de marca sobre fondo oscuro se aclara para texto normal; el rojo oscuro se
   reserva para textos grandes.
6. **Responsive**: rejilla Bootstrap con puntos de ruptura 360, 768 y 1366 px; objetivos táctiles
   ≥ 44 px; sin scroll horizontal.
7. **Estados vacíos**: cada sección dinámica muestra un mensaje amable y una acción sugerida cuando
   no hay datos (NFR-MKA-013).
8. **Rendimiento**: las cifras y listas se obtienen con consultas agregadas y `LIMIT`; no se cargan
   colecciones completas. Se mide p95 con 1.000 combates (NFR-MKA-012).

## Alternativas consideradas

- **Redirigir `/` al panel con sesión**: oculta la propuesta de valor y rompe enlaces públicos;
  descartado.
- **CDN de Bootstrap o iconos**: prohibido por NFR-MKA-005; descartado.
- **Imágenes de luchadores generadas o de stock**: riesgo de derechos; se usan tarjetas tipográficas
  con SVG/CSS originales.

## Consecuencias

### Positivas
- Un visitante entiende el producto sin cuenta.
- La misma landing sirve a los 5 roles y reduce enlaces muertos.
- Recursos locales = despliegue reproducible y sin dependencia de terceros.

### Negativas / riesgos
- El CSS propio debe mantener el contraste; se valida con Lighthouse/axe.
- La landing añade consultas; se vigila el p95 y se añaden índices si hace falta.

## Verificación

- `LandingControllerTest` valida las 8 secciones, el nav y los estados vacíos.
- Inspección en 360/768/1366 px y Lighthouse Accessibility ≥ 95.
- `grep -R "cdn\|http://\|https://" templates` sin enlaces a CDN.
