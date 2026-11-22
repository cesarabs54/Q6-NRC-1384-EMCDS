# Ruta de calidad · Sesión 3 — Automatizar un flujo web con Playwright y POM

**Duración sugerida:** 2 a 3 horas  
**Modalidad:** parejas  
**Resultado:** pruebas automatizadas del flujo de reserva con una página de objetos reutilizable

## Objetivos

- Automatizar un flujo de usuario frontend con Playwright y TypeScript.
- Seleccionar elementos por roles, etiquetas e identificadores estables antes que por XPath frágil.
- Separar responsabilidades con el patrón Page Object Model (POM).
- Diagnosticar fallas por sincronización, datos y cambios de interfaz.

## Preparación

- El [backend Java/Spring Boot](reservafacil-backend/README.md) ejecutándose en un entorno local autorizado y una interfaz web adicional que lo consuma. El backend incluido no trae interfaz web; el docente debe suministrarla o los estudiantes deben desarrollarla antes de ejecutar este taller.
- Node.js LTS instalado.
- Controles de interfaz con etiquetas accesibles. Se recomienda que cada elemento interactivo tenga un nombre accesible y que los mensajes de error sean identificables.

Desde una carpeta de pruebas:

```bash
npm init playwright@latest
npx playwright install
```

Seleccionen TypeScript y el directorio de pruebas propuesto por el asistente. Configuren el `baseURL` local en `playwright.config.ts`; no ejecuten la suite contra sitios de terceros.

## Flujo a automatizar

1. Abrir la página de horarios y elegir una fecha futura con disponibilidad.
2. Abrir un horario.
3. Completar nombre y correo válidos.
4. Confirmar la reserva.
5. Verificar el mensaje de éxito y el identificador de la reserva.
6. Probar por separado la validación del correo inválido y del horario ocupado.

El docente debe proporcionar una aplicación local o datos deterministas para que el flujo sea reproducible. Eviten depender de una fecha fija ya vencida.

## Actividades

### 1. Inspeccionar y elegir selectores — 20 min

Usen el inspector de Playwright o las herramientas de accesibilidad para identificar controles. Prioricen:

1. `getByRole()` con nombre accesible.
2. `getByLabel()` para campos.
3. `getByTestId()` cuando se acuerde un `data-testid` estable con desarrollo.
4. CSS/XPath solo cuando no exista una alternativa semántica y se justifique.

Documenten dos selectores frágiles y propongan una forma de hacerlos más robustos.

### 2. Crear el Page Object — 35 min

Creen `pages/BookingPage.ts` para agrupar selectores y acciones de la pantalla. Ejemplo de estructura (ajustar a la interfaz real):

```ts
import { expect, Locator, Page } from '@playwright/test';

export class BookingPage {
  readonly page: Page;
  readonly name: Locator;
  readonly email: Locator;

  constructor(page: Page) {
    this.page = page;
    this.name = page.getByLabel('Nombre');
    this.email = page.getByLabel('Correo electrónico');
  }

  async open() {
    await this.page.goto('/bookings/new');
  }

  async submit(name: string, email: string) {
    await this.name.fill(name);
    await this.email.fill(email);
    await this.page.getByRole('button', { name: 'Confirmar reserva' }).click();
  }

  async expectConfirmation() {
    await expect(this.page.getByRole('status')).toContainText('Reserva confirmada');
  }
}
```

Mantengan las aserciones de negocio en la prueba cuando ello mejore la legibilidad; el POM no debe ocultar todo el comportamiento.

### 3. Escribir y ejecutar pruebas — 40 min

Escriban como mínimo:

- Una prueba de reserva exitosa.
- Una prueba con correo inválido que verifique el mensaje y que no se confirme la reserva.
- Una prueba de horario ya no disponible.

Usen los mecanismos de espera automáticos de Playwright y aserciones `expect`; eviten pausas fijas como `waitForTimeout()` salvo diagnóstico temporal. Ejecuten:

```bash
npx playwright test
npx playwright show-report
```

### 4. Mantenimiento y diagnóstico — 20 min

Rompan intencionalmente un selector solo en una rama de trabajo y observen el reporte. Corrijan el selector con una estrategia estable. No cambien la aplicación compartida sin coordinarlo.

Revisen si las pruebas dependen del orden, del estado compartido o de información personal. Expliquen una decisión de diseño que reduzca el mantenimiento.

## Entrega

- Proyecto de pruebas con configuración local y Page Object.
- Tres pruebas automatizadas y reporte HTML.
- Tabla breve de selectores: elemento, estrategia, riesgo y alternativa.
- Evidencia de una falla encontrada y cómo se diagnosticó.
- Instrucciones para ejecutar desde cero.

## Rúbrica (100 puntos)

| Criterio | Puntos |
|:--|--:|
| Flujo y aserciones de negocio | 30 |
| Selectores estables y accesibles | 20 |
| Uso claro del patrón POM | 20 |
| Repetibilidad, datos y diagnóstico | 20 |
| Instrucciones y comunicación | 10 |

## Preguntas de cierre

1. ¿Cuándo un `data-testid` es preferible a un selector por texto visible?
2. ¿Qué costo tiene automatizar demasiados detalles visuales de bajo riesgo?
3. ¿Cómo distinguirían una falla real del producto de una prueba inestable (*flaky test*)?
