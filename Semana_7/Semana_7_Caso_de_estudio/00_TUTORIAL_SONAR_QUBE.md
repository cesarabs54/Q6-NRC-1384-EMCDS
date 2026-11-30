# Tutorial: análisis de calidad de código con SonarQube

**Especialización en Desarrollo de Software**
**Caso práctico:** Backend Salida de Bienes (Java 21, Spring Boot 3.4.1, Maven, MySQL)
**Entorno:** Windows con PowerShell y Docker Desktop
**Duración sugerida:** 3 horas

---

## Objetivos de aprendizaje

Al terminar, cada estudiante podrá:

1. Levantar SonarQube en un contenedor Docker.
2. Configurar un proyecto Maven para medir cobertura con JaCoCo.
3. Ejecutar un análisis estático y publicarlo en SonarQube.
4. Interpretar el Quality Gate, los ratings, la deuda técnica, la cobertura y la duplicación.
5. Priorizar los hallazgos y comprobar la mejora con un segundo análisis.

---

## 1. Conceptos básicos

**Análisis estático:** revisión automática del código sin ejecutar la aplicación. SonarQube aplica reglas sobre el código fuente. La cobertura la aporta otra herramienta (JaCoCo), que sí ejecuta las pruebas.

| Concepto | Qué significa |
|---|---|
| **Issue** | Incumplimiento de una regla, con archivo, línea, severidad y esfuerzo estimado |
| **Reliability** | Problemas que pueden causar fallos en ejecución (bugs) |
| **Security** | Vulnerabilidades |
| **Security Hotspot** | Código sensible que una persona debe revisar para decidir si es un riesgo |
| **Maintainability** | Code smells: código que funciona, pero es difícil de mantener |
| **Deuda técnica** | Tiempo estimado para corregir los code smells |
| **Coverage** | Porcentaje de líneas y ramas que las pruebas ejecutan |
| **Duplications** | Porcentaje de líneas en bloques repetidos |
| **Quality Gate** | Condiciones que deciden si el análisis pasa o falla |
| **New Code** | Código nuevo o modificado desde un punto de referencia |

Las piezas se conectan así:

```
Código fuente ──► Maven (compila y prueba) ──► JaCoCo (jacoco.xml)
                          │
                          ▼
                Scanner de Sonar ──► Servidor SonarQube ──► Dashboard
```

---

## 2. Prerrequisitos

| Herramienta | Para qué se usa |
|---|---|
| JDK 21 | Compilar y ejecutar el análisis |
| Docker Desktop (encendido) | Ejecutar el servidor SonarQube |
| MySQL en `localhost:3306` (XAMPP sirve) | Las pruebas de este proyecto lo necesitan |
| Git | Obtener el código |

No hace falta instalar Maven: el proyecto trae el *wrapper* `mvnw.cmd`.

Comprueba las versiones:

```powershell
java -version
```

```powershell
docker --version
```

---

## 3. Paso 1: levantar SonarQube

La primera vez, crea el contenedor (descarga una imagen de más de 2 GB):

```powershell
docker run -d --name sonarqube -p 9000:9000 -v sonarqube_data:/opt/sonarqube/data -v sonarqube_extensions:/opt/sonarqube/extensions -v sonarqube_logs:/opt/sonarqube/logs sonarqube:community
```

| Parte | Significado |
|---|---|
| `-d` | Ejecuta en segundo plano |
| `-p 9000:9000` | Publica el puerto de la interfaz web |
| `-v ...` | Volúmenes que conservan proyectos, usuarios e historial |

Las siguientes veces basta con:

```powershell
docker start sonarqube
```

Revisa los registros hasta ver `SonarQube is operational` (se sale con Ctrl+C):

```powershell
docker logs -f sonarqube
```

> Si borras el contenedor pero conservas los volúmenes, al crearlo de nuevo siguen tus proyectos y tu contraseña.

---

## 4. Paso 2: primer ingreso

1. Abre `http://localhost:9000`.
2. En una instalación nueva, entra con usuario `admin` y contraseña `admin`.
3. Cambia la contraseña cuando te lo pida.

---

## 5. Paso 3: crear el proyecto

1. **Create Project → Local Project**.
2. **Project display name:** `backend`.
3. **Project key:** `backend-demo`.
4. **Main branch:** `main`.
5. En la definición de *New Code*, deja la opción global.

La **clave** identifica el proyecto. Si cambia entre un análisis y otro, SonarQube crea un proyecto distinto y se pierde la comparación. Con Maven, el nombre visible puede terminar tomado del `pom.xml`.

---

## 6. Paso 4: generar y guardar el token

El token permite analizar sin usar tu contraseña.

1. Abre `http://localhost:9000/account/security`.
2. Escribe un nombre, por ejemplo `analisis-local`.
3. Elige el tipo **User Token** y una fecha de expiración.
4. Haz clic en **Generate** y copia el valor, que solo se muestra una vez.

Guárdalo como variable de entorno. El comando te pide el token; pégalo y presiona Enter:

```powershell
[Environment]::SetEnvironmentVariable('SONAR_TOKEN', (Read-Host 'Pega el token'), 'User')
```

Cierra la terminal, abre una nueva y comprueba que quedó cargado. Debe responder `True`:

```powershell
[bool]$env:SONAR_TOKEN
```

> **Regla de seguridad:** un token es una contraseña. No lo escribas en el `pom.xml`, en el README, en un commit, en un chat ni en una captura de pantalla. Si se expone, revócalo y genera otro.

---

## 7. Paso 5: configurar Maven

En el proyecto del caso práctico esta configuración **ya está hecha**. Para aplicarla en otro proyecto, edita su `pom.xml`.

Dentro de `<properties>`:

```xml
<sonar.coverage.jacoco.xmlReportPaths>${project.basedir}/target/site/jacoco/jacoco.xml</sonar.coverage.jacoco.xmlReportPaths>
```

Dentro de `<build><plugins>`:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>

<plugin>
    <groupId>org.sonarsource.scanner.maven</groupId>
    <artifactId>sonar-maven-plugin</artifactId>
    <version>4.0.0.4121</version>
</plugin>
```

- `prepare-agent` conecta JaCoCo a las pruebas para registrar qué código se ejecuta.
- `report` genera `target/site/jacoco/jacoco.xml`, que SonarQube importa.

---

## 8. Paso 6: ejecutar el análisis

Antes de empezar, verifica que SonarQube esté encendido y MySQL iniciado.

Desde la raíz del proyecto:

```powershell
.\mvnw.cmd clean verify sonar:sonar "-Dsonar.projectKey=backend-demo" "-Dsonar.host.url=http://localhost:9000"
```

El scanner toma el token de `SONAR_TOKEN`.

| Parte | Qué hace |
|---|---|
| `clean` | Borra compilaciones anteriores |
| `verify` | Compila, ejecuta las pruebas, genera el reporte de JaCoCo y empaqueta |
| `sonar:sonar` | Analiza el código y envía los resultados |
| Comillas en `-D` | Evitan que PowerShell parta los argumentos en los puntos |

Una ejecución correcta termina con `ANALYSIS SUCCESSFUL` y `BUILD SUCCESS`. El servidor puede tardar unos segundos en procesar el reporte.

Abre el resultado:

```
http://localhost:9000/dashboard?id=backend-demo
```

---

## 9. Paso 7: interpretar los resultados

Sigue este orden:

1. **Quality Gate:** ¿pasó? Si falló, ¿qué condición?
2. **Security y Reliability:** ¿hay riesgos o fallos probables?
3. **Maintainability:** ¿cuánta deuda hay y en qué archivos?
4. **Coverage:** ¿qué partes importantes no tienen pruebas?
5. **Duplications:** ¿hay código copiado?

### 9.1 Quality Gate

El gate por defecto, **Sonar way**, evalúa principalmente el código nuevo: sin issues nuevos, hotspots revisados, cobertura de al menos 80 % y duplicación máxima de 3 %. Las condiciones pueden variar según la versión, así que confírmalas en la pestaña **Quality Gates**.

### 9.2 Ratings de A a E

- En **Reliability** y **Security**, la nota depende de la severidad del peor issue abierto.
- En **Maintainability**, depende de la proporción entre el costo de corregir y el costo estimado de desarrollar el código: A hasta 5 %, B hasta 10 %, C hasta 20 %, D hasta 50 % y E por encima de 50 %.

Las reglas exactas dependen de la versión y del modo configurado en el servidor.

### 9.3 Issues

En la pestaña **Issues** puedes filtrar por severidad, calidad afectada, archivo y código nuevo. Al abrir un issue verás la línea, la explicación de la regla (**Why is this an issue?**), una forma de corregirlo y el esfuerzo estimado.

Antes de corregir, decide si el hallazgo es real. Si es un falso positivo, márcalo y **escribe la justificación**.

---

## 10. Caso real: dos mediciones del mismo proyecto

| Métrica | 2026-08-14 | 2026-11-30 |
|---|---|---|
| Quality Gate | Passed | **Failed** |
| Security | D (1) | A (0) |
| Reliability | C (4) | A (0) |
| Maintainability | A (94) | A (36) |
| Cobertura | 5.2 % | 31.1 % |
| Duplicación | 0.0 % | 0.0 % |
| Deuda técnica | 1d 3h | 7h 16min |
| Líneas de código | 4.3k | 6.4k |

El 30 de noviembre falló por dos condiciones sobre código nuevo: cobertura de 43.2 % (se exige 80 %) y 35 issues nuevos (se exigen 0).

### Preguntas para discutir

1. ¿Por qué el proyecto pasaba con 5.2 % de cobertura y falla con 31.1 %?
2. ¿Por qué puede tener rating A en Maintainability con 36 issues?
3. El código desactiva CSRF con el comentario `// NOSONAR S4502`. ¿Cuándo es válido en una API con JWT? ¿Qué riesgo tiene silenciar reglas?
4. El secreto JWT del perfil de desarrollo está escrito en un archivo de propiedades y el análisis no lo reportó. ¿Qué enseña esto sobre un rating A en Security?
5. La deuda de SonarQube (unas 7 h) es muy inferior a la estimación manual de agosto (unas 127 h). ¿Qué mide cada una?

---

## 11. Taller práctico: mejorar y volver a medir

Trabaja en una rama nueva:

```powershell
git switch -c taller-sonarqube
```

### Actividades

1. **Registrar la línea base:** anota Quality Gate, ratings, cobertura, duplicación, deuda e issues por severidad.
2. **Corregir tres issues** de reglas distintas. Sugerencias:

| Regla | Problema | Cómo abordarlo |
|---|---|---|
| `java:S1128` | Import sin usar | Eliminarlo |
| `java:S1192` | Texto repetido | Extraer una constante |
| `java:S1481` | Variable local sin usar | Eliminarla y revisar el efecto de su asignación |
| `java:S3776` | Complejidad cognitiva alta | Extraer métodos y usar retornos tempranos |

3. **Escribir pruebas** para un caso exitoso y un caso de error en un servicio con poca cobertura, por ejemplo `AutorizacionServiceImpl`.
4. **Ejecutar de nuevo** el comando del paso 6.
5. **Comparar** antes y después, y explicar qué cambió y por qué.

Ejemplo de la regla `java:S1192`:

```java
// Antes
.requestMatchers(HttpMethod.POST, "/sede/**").hasRole("ADMIN")
.requestMatchers(HttpMethod.PUT, "/sede/**").hasRole("ADMIN")

// Después
private static final String ADMIN = "ADMIN";
private static final String RUTA_SEDE = "/sede/**";

.requestMatchers(HttpMethod.POST, RUTA_SEDE).hasRole(ADMIN)
.requestMatchers(HttpMethod.PUT, RUTA_SEDE).hasRole(ADMIN)
```

> Las pruebas deben seguir pasando después de cada corrección. La Community Build no separa los análisis por rama, así que en el taller usa otra clave en el comando del paso 6 (`backend-demo-taller`) para no mezclarlo con el historial del proyecto. Haz el análisis de línea base con esa clave **antes** de modificar el código y repite siempre la misma.

---

## 12. Entregable y rúbrica

**Entregable:** un informe de máximo tres páginas con capturas del antes y el después (sin tokens), el enlace a la rama y las respuestas de la sección 10.

| Criterio | Peso |
|---|---|
| Análisis ejecutado y reproducible | 20 % |
| Interpretación de las métricas | 25 % |
| Priorización justificada de hallazgos | 20 % |
| Correcciones y pruebas que pasan | 25 % |
| Reflexión sobre los límites de la herramienta | 10 % |

---

## 13. Solución de problemas

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| No abre `localhost:9000` | El contenedor está apagado o iniciando | `docker start sonarqube` y revisar los registros |
| El contenedor se reinicia | `vm.max_map_count` bajo en WSL2 | `wsl -d docker-desktop sysctl -w vm.max_map_count=262144` |
| `mvn` no se reconoce | Maven no está en el PATH | Usar `.\mvnw.cmd` |
| Fallan las pruebas por conexión | MySQL apagado | Iniciar MySQL en el puerto 3306 |
| Error 401 al analizar | Token ausente, mal copiado o expirado | Revisar `SONAR_TOKEN` o generar otro token |
| `[bool]$env:SONAR_TOKEN` responde `False` | Terminal abierta antes de guardar la variable | Abrir una terminal nueva o reiniciar el editor |
| Maven no reconoce un argumento | Faltan comillas en los `-D` | Escribir cada `-D` entre comillas |
| Cobertura en 0 % | No se generó el reporte de JaCoCo | Ejecutar `clean verify sonar:sonar` completo y revisar `jacoco.xml` |
| Apareció un proyecto duplicado | Cambió la clave del proyecto | Usar siempre la misma `sonar.projectKey` |

---

## 14. Al terminar

Apaga el servidor:

```powershell
docker stop sonarqube
```

En un equipo compartido, revoca el token en SonarQube y borra la variable:

```powershell
[Environment]::SetEnvironmentVariable('SONAR_TOKEN', $null, 'User')
```

---

## Material relacionado

- [`03_DEUDA_TECNICA_Reporte_analisis_sonar.md`](03_DEUDA_TECNICA_Reporte_analisis_sonar.md): informe del caso práctico.
- [`02_DEUDA_TECNICA_Reporte_analisis_manual.md`](02_DEUDA_TECNICA_Reporte_analisis_manual.md): análisis manual.
- [`01_DEUDA_TECNICA_Tutorial.md`](01_DEUDA_TECNICA_Tutorial.md): guía de referencia, con SonarCloud y automatización en CI.
- [`METRICAS_DE_CALIDAD.md`](METRICAS_DE_CALIDAD.md): seguimiento de métricas.
- Documentación oficial: <https://docs.sonarsource.com/>
