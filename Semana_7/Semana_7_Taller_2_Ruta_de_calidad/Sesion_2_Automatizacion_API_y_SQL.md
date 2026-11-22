# Ruta de calidad · Sesión 2 — Probar una API Java con Spring Boot y validar datos

**Duración sugerida:** 2 a 3 horas  
**Modalidad:** parejas  
**Resultado:** colección automatizada de API, consultas SQL de verificación y reporte de defectos

## Objetivos

- Probar un servicio REST con casos positivos, negativos y de límites.
- Identificar las capas de un backend implementado íntegramente en Java con Spring Boot.
- Verificar código HTTP, cuerpo, esquema y efectos en los datos.
- Aplicar aserciones repetibles con Postman y Newman (o una herramienta equivalente).
- Usar SQL de solo lectura para contrastar resultados de la API con la persistencia.

## Requisitos

- JDK 17 o superior y Maven 3.8 o superior.
- El [backend Java/Spring Boot de ReservaFácil](reservafacil-backend/README.md), incluido en esta ruta.
- Postman; Node.js y Newman son opcionales para ejecutar la colección por línea de comandos. Ninguno forma parte del backend.
- La base H2 en memoria y su consola local, incluidas en el backend.

Desde PowerShell, en la carpeta `reservafacil-backend`, ejecuten `mvn test` y luego `mvn spring-boot:run`. En otra ventana, sigan los ejemplos de la [guía del backend](reservafacil-backend/README.md) para consultar los horarios de mañana. El backend escucha solo en el equipo local; la base de datos se reinicia al detenerlo.

Definan `baseUrl` como variable del entorno local, por ejemplo `http://localhost:8080`. No guarden secretos ni credenciales reales en la colección o en el repositorio.

## Actividades

### 1. Preparar datos y una colección — 20 min

Creen una colección `ReservaFacil-API` y un entorno `local`. Organicen las solicitudes por flujo: consulta de horarios, creación, consulta por ID y cancelación. Consulten los horarios disponibles antes de crear la reserva, guarden el ID devuelto y cancelen únicamente esa reserva al terminar. Cada ejecución debe preparar su propio horario y datos; los pasos de un mismo flujo pueden depender explícitamente de la reserva que acaban de crear.

### 2. Automatizar escenarios — 55 min

Implementen y validen estos casos:

| Caso | Acción | Aserciones mínimas |
|:--|:--|:--|
| Horarios disponibles | `GET /api/slots?date=AAAA-MM-DD` | `200`, respuesta tipo lista, cada elemento tiene `id`, `startsAt` y `available: true` |
| Crear reserva válida | `POST /api/bookings` | `201`, identificador presente, datos de respuesta coherentes |
| Crear con correo inválido | `POST /api/bookings` | `400`, mensaje entendible, no se crea registro |
| Crear sin horario | `POST /api/bookings` | `400`, error de validación |
| Reservar horario ocupado | segundo `POST` con el mismo horario | `409`, sin segunda reserva activa |
| Reservar horario inexistente | `POST` con un `slotId` inexistente | `404`, error comprensible |
| Consultar inexistente | `GET /api/bookings/{id}` | `404`, respuesta de error consistente |
| Cancelar reserva | `DELETE /api/bookings/{id}` | `204`; el horario queda disponible nuevamente |

Escriban aserciones para el contrato, no solo para el código de respuesta. Comprueben que los errores no exponen trazas, consultas ni detalles internos.

### 3. Asegurar aislamiento y repetibilidad — 20 min

Ejecuten cada flujo dos veces y luego toda la colección. Los casos que necesitan una reserva deben crearla o depender explícitamente de la preparación del flujo, y cancelarla al finalizar; para repetirlos hay que volver a preparar esos datos. Si una ejecución altera la siguiente, corrijan la preparación/limpieza o documenten la dependencia. No borren datos de otros equipos.

### 4. Contrastar persistencia con SQL — 25 min

La aplicación crea las tablas `slots` y `bookings` en H2. Abran la consola y conéctense según la [guía del backend](reservafacil-backend/README.md). Ejemplos:

```sql
-- Verificar una reserva creada usando su identificador de prueba
SELECT id, slot_id, status
FROM bookings
WHERE id = 1;

-- Confirmar que no existan dos reservas activas para el mismo horario
SELECT slot_id, COUNT(*) AS active_bookings
FROM bookings
WHERE status = 'ACTIVE'
GROUP BY slot_id
HAVING COUNT(*) > 1;
```

Reemplacen `1` por el ID numérico devuelto en su prueba. En código Java o herramientas que acepten parámetros, utilicen consultas parametrizadas; no concatenen datos proporcionados por el usuario. Ejecuten consultas de verificación de solo lectura y comparen su resultado con la respuesta de API. Consulten antes de cancelar para comprobar el estado `ACTIVE` y después para comprobar `CANCELLED`.

### 5. Ejecutar por línea de comandos — 15 min

Si usan Newman, exporten la colección y el entorno de prueba sin secretos y ejecútenlos:

```bash
npx newman run ReservaFacil-API.postman_collection.json \
  -e local.postman_environment.json \
  --reporters cli,junit \
  --reporter-junit-export resultados-api.xml
```

El entorno puede incluir la URL local, pero no credenciales. Si Newman no está instalado, usen la interfaz de Postman y adjunten el resultado exportado disponible.

## Entrega

- Colección exportada y entorno sin secretos.
- Reporte de ejecución con resumen de pasaron/fallaron.
- Consultas SQL adaptadas y evidencia anonimizada de su resultado.
- Un defecto o riesgo encontrado, con pasos de reproducción, resultado esperado/obtenido, severidad justificada y evidencia sin datos personales.
- Nota de limitaciones: rutas/casos no cubiertos y supuestos sobre el esquema.

> **Nota para el docente:** el backend de esta carpeta es correcto, por lo que los estudiantes podrían no encontrar defectos. Para esta actividad se puede entregar la rama `defectos-sembrados` (sin `DEFECTOS_SEMBRADOS.md`, que contiene las respuestas). En ese caso, el defecto del reporte debe ser uno de los sembrados y la rúbrica puede incluir la métrica *defectos detectados / defectos sembrados*. Más detalles en el [README del backend](reservafacil-backend/README.md#ramas-del-material-para-el-docente).

## Rúbrica (100 puntos)

| Criterio | Puntos |
|:--|--:|
| Cobertura de casos positivos, negativos y contrato | 30 |
| Aserciones útiles y verificables | 20 |
| Aislamiento y repetibilidad | 15 |
| Comprobaciones SQL correctas y seguras | 20 |
| Reporte del defecto y reproducibilidad | 15 |

## Preguntas de cierre

1. ¿Por qué una respuesta `201` no demuestra que la reserva quedó persistida correctamente?
2. ¿Qué diferencia hay entre una prueba de API y una prueba de integración con base de datos?
3. ¿Qué harían si la API responde correctamente, pero el registro SQL queda en un estado incoherente?
