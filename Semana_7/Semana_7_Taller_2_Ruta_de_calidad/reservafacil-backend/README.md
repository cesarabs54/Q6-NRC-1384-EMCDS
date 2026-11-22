# ReservaFácil — backend Java y Spring Boot

Aplicación didáctica para la ruta de Analista de Calidad de Software. El backend está escrito en **Java 17** con **Spring Boot**, Spring Web, Spring Data JPA, Bean Validation y H2 en memoria. Maven gestiona la compilación; no se necesita Node.js para ejecutar este backend.

Esta aplicación es solo una API: **no incluye interfaz web ni aplicación móvil**. Las sesiones 3 y 4 de la Ruta de calidad necesitan interfaces adicionales entregadas por el docente o implementadas por los estudiantes. Es un laboratorio local, sin autenticación ni configuración para producción; no usar información real ni exponerlo a Internet.

## Requisitos y ejecución en Windows

Instalar JDK 17 o superior y Maven 3.8 o superior. En PowerShell, desde esta carpeta:

```powershell
java -version
mvn -version
mvn test
mvn spring-boot:run
```

La API escucha en `http://localhost:8080`. Mantener esa ventana abierta y usar otra consola para los ejemplos. Detenerla con `Ctrl+C`. Si el puerto está ocupado, iniciarla con `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` y ajustar la URL de los clientes.

En cada inicio se crean 28 horarios, dos por día durante los próximos 14 días, comenzando mañana a las 09:00 y 10:00 según la hora local del servidor. `slot-101` y `slot-102` corresponden a mañana. H2 está en memoria: **los horarios y las reservas se reinician al detener la aplicación**.

## Probar la API con PowerShell

```powershell
$base = 'http://localhost:8080'
$fecha = (Get-Date).AddDays(1).ToString('yyyy-MM-dd')
Invoke-RestMethod "$base/api/slots?date=$fecha"

$datos = @{
    name = 'Ana Pérez'
    email = 'ana@example.com'
    slotId = 'slot-101'
} | ConvertTo-Json
$reserva = Invoke-RestMethod "$base/api/bookings" -Method Post `
    -ContentType 'application/json; charset=utf-8' -Body $datos
$reserva
Invoke-RestMethod "$base/api/bookings/$($reserva.id)"
Invoke-WebRequest "$base/api/bookings/$($reserva.id)" -Method Delete -UseBasicParsing
Invoke-RestMethod "$base/api/slots?date=$fecha"
```

En la última consulta, `slot-101` vuelve a aparecer disponible. Al probar nuevamente, crear una reserva nueva; no reutilizar el identificador de una reserva cancelada.

## Contrato de la API

| Operación | Resultado |
|:--|:--|
| `GET /api/slots?date=AAAA-MM-DD` | `200` y lista de horarios futuros disponibles: `id`, `startsAt`, `available`. Si no hay horarios, devuelve `[]`. |
| `POST /api/bookings` | `201`, encabezado `Location` y reserva con `id`, `name`, `email`, `slotId` y estado `ACTIVE`. |
| `GET /api/bookings/{id}` | `200` para una reserva existente, incluso si está `CANCELLED`; `404` si no existe. |
| `DELETE /api/bookings/{id}` | `204` y libera el horario; `404` si no existe; `409` si ya estaba cancelada. |

El cuerpo de creación es `{"name":"Ana Pérez","email":"ana@example.com","slotId":"slot-101"}`. El nombre sin espacios extremos debe tener entre 2 y 80 caracteres; el correo y el horario son obligatorios. Datos inválidos o un horario pasado producen `400`; un horario inexistente, `404`; un horario ya reservado, `409`. Los errores esperados devuelven un objeto como `{"error":"El horario ya está reservado"}`. La aplicación bloquea el horario dentro de la transacción para evitar reservas activas simultáneas del mismo horario.

## Consultar H2

Con el servidor ejecutándose, abrir `http://localhost:8080/h2-console` y conectarse con:

| Campo | Valor |
|:--|:--|
| JDBC URL | `jdbc:h2:mem:reservafacil` |
| User Name | `sa` |
| Password | dejar vacío |

Seleccionar la reserva creada con su ID numérico y ejecutar:

```sql
SELECT id, slot_id, status FROM bookings WHERE id = 1;
SELECT slot_id, COUNT(*) AS active_bookings
FROM bookings
WHERE status = 'ACTIVE'
GROUP BY slot_id
HAVING COUNT(*) > 1;
```

Reemplazar `1` por el ID real de prueba. La segunda consulta debe retornar cero filas. La consola H2 y la cuenta sin contraseña existen únicamente para el laboratorio local; no son una configuración segura de producción. Los estudiantes deben usar consultas de solo lectura y no modificar datos de otros equipos.

## Organización y pruebas

- `BookingController`: contrato HTTP y validación de entrada.
- `BookingService`: reglas de negocio y transacciones.
- `Slot` / `Booking` y repositorios: datos y persistencia JPA.
- `ApiExceptionHandler`: errores de validación y reglas esperadas.
- `BookingIntegrationTest`: ciclo completo, validaciones, persistencia y concurrencia.

Ejecutar `mvn test` para verificar el backend. Las pruebas utilizan su propia instancia H2 en el proceso de pruebas, no la base de un servidor que ya esté ejecutándose.

## Ramas del material (para el docente)

Esta versión es el backend **correcto** y solo incluye `BookingIntegrationTest`. Para las actividades de unit testing y de detección de defectos existen dos ramas de Git que parten de este mismo código:

| Rama | Contenido | Uso |
|:--|:--|:--|
| `defectos-sembrados` | Backend con 5 defectos sembrados (límite del nombre, horario pasado, bloqueo, cancelación y límite del correo) y la guía `DEFECTOS_SEMBRADOS.md`. | Entregar a los estudiantes **sin** `DEFECTOS_SEMBRADOS.md`, que contiene las respuestas. Con esta rama, `mvn test` falla en los 4 tests de integración, que atrapan 4 de los 5 defectos; el quinto no lo detecta ninguna prueba existente. |
| `solucion-unit-tests` | Solución de referencia: `BookingServiceTest` (Mockito), `CreateBookingRequestValidationTest` y JaCoCo configurado. | **No entregar.** `mvn verify` ejecuta 44 pruebas, genera el informe en `target/site/jacoco/index.html` y exige 95 % de líneas y 90 % de ramas en `BookingService`. Estas pruebas fallan frente a los 5 defectos de la otra rama. |

Las ramas no se han publicado en ningún remoto. Ambas ramas parten del código de esta versión, pero conservan el README anterior (sin esta sección); si se fusionan, resolver ese archivo a favor de esta versión. En Windows, con rutas largas, usar `git -c core.longpaths=true add ...` si `git add` falla con "Filename too long".
