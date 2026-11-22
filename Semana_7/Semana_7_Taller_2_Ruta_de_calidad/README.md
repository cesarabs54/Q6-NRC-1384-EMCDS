# Ruta de calidad: preparación para Analista de Calidad de Software

**Curso:** Estándares y Métricas de Calidad en el Desarrollo de Software  
**Programa:** Especialización en Desarrollo de Software — UNIMINUTO  
**Propósito:** practicar competencias técnicas y de comunicación asociadas al perfil de Analista de Calidad de Software con énfasis en automatización.

## Contexto de trabajo

En todas las sesiones se utiliza **ReservaFácil**, una aplicación didáctica para consultar, reservar y cancelar citas. El [backend de ReservaFácil](reservafacil-backend/README.md) está incluido y es completamente **Java con Spring Boot**, Maven y H2 en memoria. Se ejecuta localmente y proporciona la API para las sesiones 2 y 5.

El backend **no incluye interfaz web ni aplicación móvil**. Para ejecutar las sesiones 3 y 4, el docente debe entregar esas interfaces o los equipos deben desarrollarlas; de lo contrario, se pueden trabajar sus diseños sin afirmar que se ejecutaron. El docente también puede usar una aplicación propia y documentar las diferencias con el contrato.

La ruta es práctica y acumulativa; no representa una certificación ni garantiza el cumplimiento del requisito de experiencia profesional publicado en la vacante. Las tecnologías se eligieron como opciones didácticas entre las mencionadas por Pragma: Playwright, Postman/Newman, Maestro, k6 y GitHub Actions. Se pueden sustituir por Selenium, Karate, Appium, JMeter o Azure DevOps conservando los objetivos y evidencias.

## Competencias de la vacante que se practican

| Competencia | Sesión |
|:--|:--|
| Estrategia de calidad, SDLC, caja negra y blanca, TDD/BDD, cobertura | [1. Diseñar la estrategia de pruebas](Sesion_1_Estrategia_y_diseno_de_pruebas.md) |
| Automatización de servicios, validaciones y consultas SQL | [2. Probar API y datos](Sesion_2_Automatizacion_API_y_SQL.md) |
| Automatización frontend, POM, selectores y mantenibilidad | [3. Automatizar la interfaz web](Sesion_3_Automatizacion_web_Playwright.md) |
| Automatización móvil en Android, criterios de accesibilidad y plan de cobertura para iOS | [4. Validar un flujo móvil](Sesion_4_Pruebas_moviles_Maestro.md) |
| Rendimiento, OWASP, CI/CD y métricas de calidad | [5. Integrar calidad y comunicar resultados](Sesion_5_Rendimiento_seguridad_CICD_metricas.md) |

## Secuencia sugerida

Cada sesión está diseñada para 2 a 3 horas. Las sesiones 1 a 3 son la ruta base; el 4 se puede realizar si el grupo dispone de emulador Android; el 5 integra los resultados. Para un curso corto, se puede trabajar en equipos de 3 o 4 personas y pedir una evidencia por taller.

| Sesión | Enfoque | Evidencia principal |
|:--:|:--|:--|
| 1 | Riesgos, requisitos, técnicas y cobertura | Estrategia, matriz de trazabilidad y casos de prueba |
| 2 | API Java/Spring Boot, contrato REST y persistencia | Colección automatizada, resultados y consultas SQL |
| 3 | Flujo de usuario web con patrón POM | Suite Playwright con selectores mantenibles |
| 4 | Flujo equivalente en móvil | Pruebas Maestro y reporte de dispositivo |
| 5 | Calidad no funcional y entrega continua | Script k6, controles preventivos, pipeline y tablero de métricas |

## Material adicional para el docente: defectos sembrados y unit tests

El [backend](reservafacil-backend/README.md#ramas-del-material-para-el-docente) tiene dos ramas de Git que complementan las sesiones 1 y 2:

- `defectos-sembrados`: el mismo backend con 5 defectos. Sirve para que los estudiantes midan qué tan buena es su suite y reporten defectos reales en la sesión 2. Entregarla sin `DEFECTOS_SEMBRADOS.md`.
- `solucion-unit-tests`: solución de referencia con pruebas unitarias en JUnit 5 y Mockito, y cobertura con JaCoCo. Respaldo para la actividad de caja blanca de la sesión 1. No entregarla.

Con estas ramas se puede calificar con la métrica *defectos detectados / defectos sembrados*, en lugar de pedir que los estudiantes inventen un defecto.

## Contrato didáctico de ReservaFácil

El backend incluido ofrece estas capacidades mediante la API:

- Consultar las citas disponibles y filtrar por fecha.
- Crear una reserva con nombre, correo y horario.
- Consultar una reserva por su identificador.
- Cancelar una reserva existente.

Las interfaces web y móvil, si se agregan para las sesiones 3 y 4, deben mostrar confirmaciones y errores comprensibles.

Contrato del backend incluido:

| Método y ruta | Resultado esperado |
|:--|:--|
| `GET /api/slots?date=AAAA-MM-DD` | `200`; lista de horarios futuros disponibles |
| `POST /api/bookings` | `201`; reserva creada; `400` por datos inválidos; `404` por horario inexistente; `409` por horario ocupado |
| `GET /api/bookings/{id}` | `200` si existe, incluso cancelada; `404` si no existe |
| `DELETE /api/bookings/{id}` | `204` al cancelar; `404` si no existe; `409` si ya estaba cancelada |

El endpoint de creación recibe `{"name":"Ana Pérez","email":"ana@example.com","slotId":"slot-101"}`. La aplicación debe rechazar datos obligatorios ausentes o inválidos con `400`, y evitar que el mismo horario se reserve dos veces. Use datos ficticios; no incluya información personal real.

## Reglas para los laboratorios

- Ejecutar automatización y pruebas de seguridad únicamente contra la aplicación local o un entorno cuya autorización haya confirmado el docente.
- Usar datos ficticios, límites de carga conservadores y ambientes no productivos. No probar la vacante ni el sitio de Pragma.
- Registrar versiones, configuración y comandos para que otra persona pueda repetir los resultados.
- Una prueba que pasa no demuestra por sí sola la calidad: explicar alcance, supuestos, límites y riesgos residuales.

## Evaluación común sugerida

Cada sesión puede calificarse sobre 100 puntos: diseño y trazabilidad (25), corrección técnica (30), cobertura de riesgos y manejo de resultados (20), reproducibilidad (15) y comunicación profesional (10). La rúbrica particular de cada guía ayuda a observar esos criterios.

## Fuente y alcance

La ruta se diseñó a partir de las responsabilidades y competencias publicadas en [Analista de calidad de Software - Automatizador de Pruebas (Pragma)](https://www.pragma.co/carrera/vacantes/analista-de-calidad-de-software). El anuncio puede cambiar; verificar su contenido antes de reutilizar esta alineación. Esta guía es material académico independiente y no está afiliada ni avalada por Pragma.
