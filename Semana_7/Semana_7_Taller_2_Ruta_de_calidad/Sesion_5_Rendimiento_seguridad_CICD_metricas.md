# Ruta de calidad · Sesión 5 — Integrar rendimiento, seguridad y métricas en CI/CD

**Duración sugerida:** 2 a 3 horas  
**Modalidad:** equipos de 3 o 4 estudiantes  
**Resultado:** prueba de rendimiento local, controles preventivos, pipeline y resumen de calidad

## Objetivos

- Medir una línea base de rendimiento con una carga pequeña y controlada.
- Interpretar resultados con umbrales explícitos y límites conocidos.
- Integrar pruebas y controles preventivos en un flujo CI/CD.
- Comunicar métricas funcionales, de automatización y del sistema sin presentar cobertura como garantía de calidad.

## Reglas de seguridad y alcance

Las actividades se ejecutan solamente contra ReservaFácil en `localhost` o en un entorno de laboratorio autorizado. No se escanea ni se carga tráfico sobre sitios públicos, incluida la página de la vacante. No se realizan pruebas destructivas, explotación, ni intentos de evasión. Los análisis de seguridad son preventivos: revisión de dependencias, análisis estático y configuración segura del pipeline.

Inicien primero el [backend Java/Spring Boot](reservafacil-backend/README.md) con `mvn spring-boot:run`. El proyecto incluido no contiene la interfaz de usuario ni las pruebas API/UI de los otros talleres.

## Actividades

### 1. Definir hipótesis y línea base — 20 min

Elijan `GET /api/slots` como ruta de lectura. Antes de ejecutar, escriban:

- Hipótesis (por ejemplo, “con carga de laboratorio, el p95 será menor a 800 ms”).
- Ambiente, datos de prueba, duración, concurrencia y límites de la prueba.
- Umbral de aprobación y criterio para detenerla si el servicio se degrada.

No comparen resultados obtenidos en equipos o redes distintos como si fueran equivalentes.

### 2. Ejecutar una prueba k6 conservadora — 30 min

Instalen k6 siguiendo la documentación oficial o usen un contenedor local aprobado. Guarden `rendimiento.js`:

```javascript
import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 2,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<800'],
  },
};

export default function () {
  const response = http.get(
    'http://localhost:8080/api/slots?date=2030-05-15'
  );
  check(response, {
    'status es 200': (r) => r.status === 200,
    'respuesta menor a 800 ms': (r) => r.timings.duration < 800,
  });
}
```

Adapten la fecha a datos de laboratorio y ejecuten `k6 run rendimiento.js`. Los valores son didácticos, no estándares universales. Si el entorno no soporta carga, analicen un reporte de muestra proporcionado por el docente y documenten esa limitación.

### 3. Aplicar controles de seguridad preventivos — 25 min

Revisen el repositorio de ReservaFácil y propongan evidencias para estos controles:

- Dependencias con versiones fijadas y revisión de alertas conocidas.
- Secretos almacenados en el gestor de secretos del CI, nunca en el código.
- Validación de datos de entrada y manejo de errores sin revelar detalles internos.
- Revisión de permisos mínimos del pipeline y protección de ramas.
- Análisis estático y dependencias con herramientas configuradas por el docente.

Registren hallazgo, evidencia, severidad razonada, recomendación y responsable sugerido. No incluyan instrucciones de explotación ni datos sensibles.

### 4. Diseñar el pipeline — 30 min

Esbocen etapas para que cada cambio tenga retroalimentación rápida y que las pruebas más lentas ocurran después. Como mínimo: compilación, pruebas unitarias, API/UI automatizadas y controles de dependencias/análisis estático. El rendimiento puede quedar en una etapa programada o de ambiente controlado si no es seguro ejecutarlo en cada cambio.

Ejemplo inicial para GitHub Actions. Este ejecuta únicamente las pruebas Java del backend; deben agregar explícitamente las demás etapas diseñadas:

```yaml
name: quality-checks
on:
  pull_request:
  push:
    branches: [main]

jobs:
  tests:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: Semana_7/Semana_7_Taller_2_Ruta_de_calidad/reservafacil-backend
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: maven
      - run: mvn --batch-mode test
```

Para agregar pruebas API/UI externas, el trabajo debe iniciar el servicio bajo prueba y publicar artefactos de reporte; eso no está implementado en el ejemplo. Antes de usar acciones de terceros, el equipo debe validar su procedencia y fijar versiones de acuerdo con la política institucional. No incorporen tokens al YAML.

### 5. Reportar métricas útiles — 25 min

Completen una tabla con definición, unidad, fuente, frecuencia y limitación. Incluyan:

| Dimensión | Métrica sugerida |
|:--|:--|
| Calidad funcional | Defectos escapados o densidad de defectos, con denominador y periodo definidos |
| Automatización | Porcentaje de escenarios automatizados del alcance priorizado y tasa de pruebas inestables |
| Rendimiento | p95, tasa de errores y carga/configuración aplicada |
| Flujo de entrega | Tiempo desde cambio hasta retroalimentación o despliegue |

No inventen datos: usen los resultados medidos o marquen claramente los valores hipotéticos. Eviten usar “porcentaje de cobertura” sin especificar si se refiere a código, requisitos o escenarios.

## Entrega

- Script k6 y resultado, o análisis documentado del reporte asignado.
- Revisión preventiva de seguridad con evidencias y recomendaciones.
- Diagrama o archivo del pipeline con etapas y controles.
- Tablero/tabla de al menos cuatro métricas, fórmulas, fuentes y límites.
- Conclusión de una página: riesgo principal, decisión de calidad y siguiente acción.

## Rúbrica (100 puntos)

| Criterio | Puntos |
|:--|--:|
| Prueba de rendimiento segura, reproducible e interpretable | 25 |
| Controles preventivos y recomendaciones accionables | 20 |
| Pipeline con orden y gates justificados | 25 |
| Métricas definidas con fuente y limitaciones | 20 |
| Comunicación clara y responsable | 10 |

## Preguntas de cierre

1. ¿Por qué el p95 puede ser más útil que el promedio para explicar la experiencia de una persona usuaria?
2. ¿Qué control debe bloquear una integración y cuál debería generar solo una advertencia? Justifiquen el riesgo.
3. ¿Qué datos hacen falta antes de afirmar que la automatización redujo los defectos en producción?
