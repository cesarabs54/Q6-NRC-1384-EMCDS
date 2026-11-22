# Ruta de calidad · Sesión 4 — Validar un flujo móvil con Maestro

**Duración sugerida:** 2 horas  
**Modalidad:** parejas  
**Resultado:** flujo automatizado de reserva en Android y registro de compatibilidad

## Objetivos

- Diseñar una prueba móvil de extremo a extremo desde la perspectiva del usuario.
- Automatizar navegación, entrada de datos y verificaciones visibles.
- Reconocer riesgos de dispositivo, sistema operativo, permisos, accesibilidad y conectividad.
- Comparar una ejecución repetible sin confundirla con cobertura completa de dispositivos.

## Preparación

- Aplicación Android didáctica de ReservaFácil instalada en un emulador o dispositivo de pruebas. El [backend Java/Spring Boot](reservafacil-backend/README.md) no incluye aplicación móvil; el docente debe proporcionarla o el equipo debe implementarla. El backend está configurado solo para acceso local; cualquier conexión desde un emulador requiere configuración de red específica y autorización del docente.
- Maestro instalado según la guía oficial vigente del entorno del curso.
- Identificadores de accesibilidad acordados para los controles; si no existen, soliciten su incorporación al equipo de desarrollo.

Use únicamente una aplicación propia o autorizada, datos ficticios y un emulador o equipo de pruebas. Esta sesión puede omitirse si el grupo no dispone de Android; el docente puede evaluar el diseño del flujo con capturas y casos manuales.

## Actividades

### 1. Identificar riesgos móviles — 20 min

Elijan al menos cuatro condiciones que puedan cambiar el resultado respecto de la web: tamaño de pantalla, teclado, interrupción de red, volver desde segundo plano, permisos o diferencia de versión del sistema. Definan qué se probará en el dispositivo disponible y qué queda pendiente para una granja de dispositivos.

### 2. Preparar un flujo Maestro — 40 min

Creen un archivo `flows/reservar-cita.yaml`. A modo de guía, ajusten los nombres visibles o `testID` al producto real:

```yaml
appId: com.example.reservafacil
---
- launchApp
- tapOn: "Consultar horarios"
- tapOn: "Elegir fecha"
- tapOn: "Continuar"
- tapOn:
    id: "booking-name"
- inputText: "Ana Pérez"
- tapOn:
    id: "booking-email"
- inputText: "ana@example.com"
- tapOn: "Confirmar reserva"
- assertVisible: "Reserva confirmada"
```

Si el selector por texto no es único o cambia con la localización, propongan un `testID` estable. No incluyan credenciales o datos personales reales.

### 3. Cubrir errores y estado de la aplicación — 30 min

Agreguen un flujo para correo inválido y verifiquen el mensaje en pantalla. Prueben una interrupción controlada (por ejemplo, regresar a la aplicación desde segundo plano) y documenten el comportamiento esperado. No simulen fallas en un servicio externo ni cambien la configuración de dispositivos compartidos.

### 4. Ejecutar y registrar compatibilidad — 20 min

Ejecuten cada flujo dos veces en el mismo emulador. Registren modelo/imagen, versión Android, resolución, idioma, resultado y duración. Identifiquen qué sería necesario repetir en una segunda versión o tamaño de pantalla.

## Entrega

- Archivos de flujo y comandos de ejecución utilizados.
- Reporte de ejecución con la configuración del dispositivo.
- Matriz de riesgos móviles, cobertura ejecutada y cobertura pendiente.
- Un defecto o limitación detectada, o una explicación justificada de los riesgos no verificables en el emulador.

## Rúbrica (100 puntos)

| Criterio | Puntos |
|:--|--:|
| Flujo de usuario y aserciones observables | 30 |
| Selectores robustos y accesibles | 20 |
| Riesgos móviles y límites de cobertura | 25 |
| Repetibilidad y evidencia | 15 |
| Manejo de datos ficticios y comunicación | 10 |

## Preguntas de cierre

1. ¿Qué evidencia aporta un emulador y qué no demuestra sobre dispositivos físicos?
2. ¿Qué atributos de accesibilidad ayudan tanto a los usuarios como a la automatización?
3. ¿Qué combinación de dispositivos probarían primero si el tiempo fuera limitado?
