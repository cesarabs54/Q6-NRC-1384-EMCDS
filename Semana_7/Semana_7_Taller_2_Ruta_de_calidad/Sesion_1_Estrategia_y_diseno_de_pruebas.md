# Ruta de calidad · Sesión 1 — Diseñar una estrategia de pruebas basada en riesgos

**Duración sugerida:** 2 horas  
**Modalidad:** equipos de 3 o 4 estudiantes  
**Caso:** ReservaFácil, aplicación didáctica para reservar citas  
**Resultado:** estrategia breve, matriz de trazabilidad y casos de prueba priorizados

## Objetivos

Al finalizar, el equipo podrá:

- Integrar actividades de calidad en varias etapas del SDLC, no solo al final.
- Diseñar escenarios con técnicas de caja negra y relacionarlos con riesgos.
- Proponer verificaciones de caja blanca y una secuencia TDD/BDD.
- Explicar qué significa la cobertura seleccionada y qué deja fuera.

## Preparación

Leer el contrato de ReservaFácil en el [README de la ruta](README.md). No se requiere instalar herramientas para esta sesión. El docente puede entregar historias de usuario o usar las siguientes.

### Historias de usuario

1. Como visitante, quiero consultar horarios disponibles por fecha para elegir una cita.
2. Como visitante, quiero reservar un horario con mis datos para recibir una confirmación.
3. Como usuario con reserva, quiero cancelar la cita para liberar el horario.

### Reglas de negocio

- Nombre obligatorio; entre 2 y 80 caracteres.
- Correo obligatorio y con formato válido.
- El horario debe existir, estar disponible y ser futuro.
- Un horario no puede quedar asociado a dos reservas activas.
- Cancelar una reserva existente libera su horario; cancelar una inexistente informa que no se encontró.

## Actividades

### 1. Identificar riesgos y puntos de control — 20 min

Completen una tabla con al menos cinco riesgos. Asignen probabilidad e impacto (bajo, medio o alto), una medida de prevención/detección y la fase del SDLC donde conviene aplicarla.

Incluyan al menos un riesgo de regla de negocio, uno de datos, uno de usabilidad/accesibilidad y uno de desempeño o seguridad. Prioricen con `probabilidad × impacto`, explicando la escala.

### 2. Diseñar casos de caja negra — 30 min

Para la reserva, creen casos que cubran:

- Particiones válidas e inválidas para nombre y correo.
- Valores límite de 2 y 80 caracteres, y un valor fuera de cada límite.
- Horario disponible, inexistente, pasado y ya reservado.
- Intento de reserva duplicada.

Usen una tabla como esta:

| ID | Requisito | Datos/condición | Acción | Resultado esperado | Prioridad |
|:--|:--|:--|:--|:--|:--|
| RF-01 | RF-2 | Correo inválido | Enviar reserva | Error de validación; no se crea reserva | Alta |

No escriban solo “probar campos”: describan valores, precondiciones y resultado observable.

### 3. Proponer pruebas de caja blanca — 20 min

Para la lógica que decide si un horario está disponible, dibujen un flujo sencillo o escriban pseudocódigo. Identifiquen decisiones y caminos relevantes, incluidos horario inexistente, horario ocupado y horario disponible. Propongan pruebas unitarias para cada camino.

Distingan cobertura de líneas, ramas y requisitos. La cobertura de código no reemplaza la cobertura de reglas o riesgos.

> **Nota para el docente:** la rama `solucion-unit-tests` del [backend](reservafacil-backend/README.md#ramas-del-material-para-el-docente) contiene pruebas unitarias de referencia (JUnit 5 y Mockito, una por camino de `BookingService`) y un informe JaCoCo. Úsela para comparar con las pruebas propuestas por los equipos o para una demostración de cobertura de líneas y ramas. No se entrega a los estudiantes.

### 4. Escribir un escenario BDD y el ciclo TDD — 25 min

Redacten un escenario Gherkin para una reserva exitosa y otro para un horario ya ocupado. Ejemplo:

```gherkin
Característica: Reservar un horario
  Escenario: Reserva exitosa de un horario disponible
    Dado que existe el horario "slot-101" y está disponible
    Cuando se solicita reservarlo con el correo "ana@example.com"
    Entonces la respuesta indica que la reserva fue creada
    Y el horario deja de estar disponible
```

Para uno de los escenarios, describan cómo aplicarían TDD: prueba fallida, implementación mínima y refactorización. Indiquen qué se simula y qué dependencia debe verificarse con integración.

### 5. Trazabilidad y revisión por pares — 25 min

Relacionen cada regla de negocio con al menos un caso de prueba. Intercambien la matriz con otro equipo y revisen si hay casos sin requisito, requisitos sin cobertura, resultados ambiguos o duplicados.

## Entrega

Un archivo PDF o Markdown con:

1. Tabla de riesgos y controles.
2. Mínimo ocho casos de prueba de caja negra, con prioridades.
3. Diagrama o pseudocódigo y mínimo tres pruebas unitarias propuestas.
4. Dos escenarios BDD y descripción del ciclo TDD.
5. Matriz de trazabilidad requisito → riesgo → prueba.

## Rúbrica (100 puntos)

| Criterio | Puntos |
|:--|--:|
| Riesgos priorizados y controles ubicados en el SDLC | 20 |
| Casos concretos con particiones y límites adecuados | 25 |
| Razonamiento de caja blanca y cobertura | 20 |
| BDD, TDD y trazabilidad coherentes | 25 |
| Claridad y revisión entre pares | 10 |

## Preguntas de cierre

1. ¿Qué defecto de ReservaFácil sería más costoso si se detecta en producción y por qué?
2. ¿Qué prueba no automatizarían todavía? Justifiquen según riesgo y costo de mantenimiento.
3. ¿Qué evidencia necesitaría el equipo para declarar que el riesgo de doble reserva es aceptable?
