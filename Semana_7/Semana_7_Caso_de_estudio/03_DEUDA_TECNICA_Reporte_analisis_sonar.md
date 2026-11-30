# Reporte SonarQube — Deuda Técnica

**Proyecto analizado:** `backend` (clave `backend-demo`, Backend Salida de Bienes (proyecto de ejemplo))
**Herramienta:** SonarQube Community Build v26.8.0 (local, Docker)
**Fecha del último análisis:** 2026-11-30 (análisis anterior documentado: 2026-08-14)
**Código analizado:** rama `main`, commit `f7608c0`
**Tamaño del proyecto:** 6.4k líneas de código (Java, XML)

> Este reporte complementa el análisis manual de [`02_DEUDA_TECNICA_Reporte_analisis_manual.md`](02_DEUDA_TECNICA_Reporte_analisis_manual.md), esta vez con una herramienta automatizada. Sirve como material de clase para explicar cómo se lee un dashboard de SonarQube.

---

## Resumen general

| Métrica | 2026-08-14 | 2026-11-30 | Lectura actual |
|---|---|---|---|
| **Quality Gate** | ✅ Passed | ❌ **Failed** | Falla por cobertura e issues en código nuevo (ver siguiente sección) |
| **Security** | D (1 issue) | **A (0 issues)** | El issue de CSRF está suprimido con `// NOSONAR` (ver "Límites") |
| **Reliability** | C (4 issues) | **A (0 issues)** | Sin bugs abiertos |
| **Maintainability** | A (94 issues) | **A (36 issues)** | 58 issues menos con más código |
| **Coverage** | 5.2 % | **31.1 %** | Mejoró mucho, pero sigue siendo el hueco principal |
| **Duplications** | 0.0 % | **0.0 %** | Sin bloques duplicados |
| **Deuda técnica (code smells)** | 1d 3h (≈11 h) | **7h 16min (436 min)** | No incluye el esfuerzo de escribir las pruebas que faltan |
| **Líneas de código** | 4.3k | **6.4k** | |
| **Security Hotspots** | — | 0 | |

**Desglose de issues por severidad:**

| Severidad | 2026-08-14 | 2026-11-30 |
|---|---|---|
| Blocker | 1 | 0 |
| High | 27 | 15 |
| Medium | 38 | 11 |
| Low | 24 | 9 |
| Info | 5 | 1 |
| **Total** | **95** | **36** |

> La Semana 8 conserva una medición intermedia del 2026-08-21 en [`Calidad_del_Backend.md`](../../Semana_8/Calidad_del_Backend.md): Quality Gate en error, Security D (1), cobertura 4.6 % y 114 code smells en 4.8k líneas.

---

## Por qué falla el Quality Gate

Las condiciones se evalúan sobre el **código nuevo** desde la versión anterior (período iniciado el 2026-08-14):

| Condición | Actual | Exigido | Resultado |
|---|---|---|---|
| Cobertura en código nuevo | 43.2 % | ≥ 80 % | ❌ |
| Issues nuevos | 35 | 0 | ❌ |
| Duplicación en código nuevo | 0.0 % | ≤ 3 % | ✅ |

De los 36 issues abiertos, 35 son nuevos. El único anterior al período es el de `JwtUtils.java` (`java.util.Date` en lugar de `java.time`). Corregir los 35 issues no basta: también hay que subir la cobertura del código nuevo a 80 %.

---

## Cómo explicar cada métrica a los estudiantes

- **Quality Gate:** un "semáforo" pasa/no pasa definido por umbrales configurables (ej. cobertura mínima, % de duplicación máximo, cero issues en código nuevo). Este proyecto es un buen ejemplo: el 14 de agosto pasaba con 5.2 % de cobertura y hoy falla con 31.1 %, porque el gate juzga el código nuevo y entonces casi no había código nuevo con el cual comparar.
- **Rating A-E:** escala SQALE. Se usa en tres dimensiones independientes — *Reliability* (bugs), *Security* (vulnerabilidades) y *Maintainability* (code smells) — cada una con su propio criterio de cálculo.
- **Reliability / Security rating:** se basa en la **severidad del peor issue abierto**, no en la cantidad. Un solo issue *High* basta para bajar el rating a D, aunque haya cero issues más.
- **Maintainability rating (Debt Ratio):** `tiempo estimado para arreglar todos los code smells ÷ tiempo estimado de haber escrito el proyecto desde cero`. A ≤5%, B ≤10%, C ≤20%, D ≤50%, E >50%.
- **Coverage:** % de líneas/ramas ejercitadas por los tests automáticos. No mide si los tests son buenos, solo si el código se ejecutó durante algún test. La cifra de Sonar (31.1 %) combina líneas (29.9 %) y ramas (35.7 %).
- **Duplications:** % de líneas detectadas como bloques copy-paste (bloques de ~10 líneas o más, repetidos).

---

## Priorización (de más a menos urgente)

### 1. Llamada transaccional interna — High, pero sin efecto práctico hoy
`NotificacionServiceImpl.java:83` → *"Call transactional methods via an injected dependency instead of directly via 'this'"* (High, 5 min). La llamada interna a `crear` no pasa por el proxy de Spring, así que la anotación de ese método no se evalúa en esa llamada. Como la clase completa tiene `@Transactional` con la configuración por defecto, `crear` se ejecuta igualmente dentro de la transacción abierta por una llamada externa. Importaría si `crear` llegara a necesitar otra propagación o reglas distintas.

### 2. `UsuarioServiceImpl` — concentra casi la mitad de la deuda
11 issues, 216 min:
- Complejidad cognitiva de 24 y 26 en dos métodos (líneas 230 y 343; límite 15).
- Varios `break`/`continue` por bucle (líneas 251, 287 y 372). El de la línea 287 cuesta 1h 20min.
- Textos repetidos (`"Fila "`, `"role_"`, `"role_guard"`, `"' no existe"`).
- Variable `sedes` sin usar (línea 349).

### 3. Literales repetidos y limpieza en `SecurityConfig`
5 issues, 57 min: `"ADMIN"` repetido 10 veces, rutas repetidas (`/usuario/**`, `/guardia/**`, `/sede/**`) y un bloque de código comentado.

### 4. El resto
- `ConflictException.java`: el campo `details` no es serializable ni `transient` (30 min).
- `NotificacionServiceImpl.java:132`: excepción genérica (20 min).
- `SolicitudServiceImpl.java`: `try` anidado y el literal `"Rechazado"` repetido.
- Tests: 7 lambdas con más de una invocación que puede lanzar excepción y 1 import estático pendiente.
- Imports sin usar, un método vacío sin comentario y otros detalles menores.

---

## Cobertura: dónde faltan pruebas

Las pruebas pasaron de una sola (`contextLoads()`) a **113, sin fallos**. Se concentran en seguridad, permisos, usuarios y almacenamiento de archivos. Clases con más líneas sin cubrir (datos de JaCoCo):

| Clase | Líneas cubiertas | Líneas sin cubrir |
|---|---|---|
| `SolicitudServiceImpl` | 5.1 % | 355 |
| `AutorizacionServiceImpl` | 4.7 % | 141 |
| `InventarioServiceImpl` | 4.8 % | 120 |
| `DashboardServiceImpl` | 1.3 % | 74 |
| `UsuarioServiceImpl` | 80.1 % | 71 |
| `NotificacionServiceImpl` | 4.5 % | 63 |
| `SeedDataRunner` | 31.6 % | 54 |

El núcleo del negocio (solicitudes, autorizaciones e inventario) sigue casi sin pruebas.

---

## Dónde ver la deuda técnica *de Sonar* (y por qué no son las 127 h)

**Ruta en la UI:** menú lateral del proyecto → **Measures → Maintainability**, o directo:
```
http://localhost:9000/component_measures?id=backend-demo&metric=sqale_index&view=list
```

Ahí aparece el metric **"Technical Debt" (`sqale_index`) = 436 min**. Por archivo (sumando el esfuerzo de cada issue):

| Archivo | Issues | Deuda |
|---|---|---|
| `UsuarioServiceImpl.java` | 11 | 3h 36min |
| `SecurityConfig.java` | 5 | 57min |
| `ConflictException.java` | 1 | 30min |
| `SolicitudServiceImpl.java` | 2 | 28min |
| `UsuarioServiceImplTest.java` | 5 | 25min |
| `NotificacionServiceImpl.java` | 2 | 25min |
| `PermisosPorDuenoTest.java` | 3 | 15min |
| `JwtUtils.java` | 1 | 15min |
| ...resto | 6 | 25min |

Dato para clase: el 14 de agosto `SolicitudServiceImpl.java` encabezaba la lista (3h 27min) y hoy suma 28min; ahora la encabeza `UsuarioServiceImpl.java`. La deuda se mueve con el código, por eso conviene medirla de forma repetida.

**Por qué esta cifra no coincide con las 127 h del informe manual:**

El `sqale_index` **solo suma el esfuerzo de los *code smells* (Maintainability)**. No incluye:
- El esfuerzo de **escribir los tests faltantes** (las 72 h más grandes del informe manual, sección 1.1) — Sonar solo muestra el síntoma (**Coverage 31.1 %**), pero no traduce "falta de tests" en horas de deuda.
- El esfuerzo de remediar los issues de **Security** o **Reliability** — cada uno tiene su propio "remediation effort", y SonarQube **no los suma** dentro del `sqale_index`.

Ninguna herramienta automatizada mide "toda" la deuda técnica de una sola vez: cada una tiene su propio alcance, y hay que cruzar fuentes para tener el panorama completo. Las 127 h son además una estimación sobre el código de agosto y no se han vuelto a calcular.

---

## Límites de este análisis

- **Security A no significa "sin riesgos".** `SecurityConfig.java:69` desactiva CSRF con el comentario `// NOSONAR S4502`, que oculta el aviso. En una API stateless con JWT en cabecera suele ser correcto, pero la justificación conviene dejarla escrita.
- **Secreto JWT en el repositorio.** `application-dev.properties` tiene `jwt.secret` escrito en el archivo y este análisis no lo reportó. Producción lo toma de la variable `JWT_SECRET`.
- Las pruebas usan el perfil `dev`, así que necesitan MySQL en `localhost:3306`.

---

## Cómo repetir el análisis

Con SonarQube encendido (`docker start sonarqube`), MySQL activo y el token (tipo *User Token*) en la variable de entorno `SONAR_TOKEN`:

```powershell
.\mvnw.cmd clean verify sonar:sonar "-Dsonar.projectKey=backend-demo" "-Dsonar.host.url=http://localhost:9000"
```

Si guardaste la variable con la terminal ya abierta, abre una terminal nueva antes de ejecutar el comando.

---

## Comparación con el análisis manual (`02_DEUDA_TECNICA_Reporte_analisis_manual.md`)

Ambos análisis apuntan en la misma dirección: **la cobertura de pruebas es el hueco más grande** del proyecto. SonarQube señala además archivo y línea exactos, en segundos y de forma repetible.

| | Análisis manual | SonarQube |
|---|---|---|
| Método | Lectura humana del código | Reglas estáticas automatizadas |
| Mayor hallazgo | Falta de tests (~72 h) | Coverage 31.1 % |
| Detecta intención de negocio | Sí (ej. reglas del dominio del proyecto) | No |
| Repetible en cada PR | No, manual | Sí, con `mvn sonar:sonar` o CI |
| Puntualiza línea exacta | A veces | Siempre |
