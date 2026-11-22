# 📘 Proyecto de Ejemplo: *User Quality Demo*
### *Aplicación Java + Pruebas Unitarias, Integración y Aceptación (BDD)*
**Curso:** Estándares y Métricas de Calidad  
**Semana:** 7 – Testing y Aseguramiento de Calidad  
**Profesor:** Cesar Alfonso

---

# Índice
1. [Descripción del proyecto](#descripción-del-proyecto)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Archivo `pom.xml`](#pomxml)
4. [Código fuente de la aplicación](#código-fuente-de-la-aplicación)
5. [Pruebas unitarias](#pruebas-unitarias)
6. [Pruebas de integración](#pruebas-de-integración)
7. [Pruebas de aceptación (BDD)](#pruebas-de-aceptación-bdd)
8. [Tabla comparativa](#tabla-comparativa)
9. [Actividades y entregable](#actividades-y-entregable)

---

# Descripción del proyecto
Este proyecto demuestra cómo implementar **tres niveles de pruebas** en Java:

- **Unitarias:** validan reglas de negocio con mocks.
- **Integración:** validan interacción real entre componentes.
- **Aceptación (BDD):** validan criterios de usuario con escenarios Given–When–Then.

Este taller reúne lo que antes eran dos ejercicios (el proyecto básico de pruebas y *User Quality Demo*): la **Parte A** construye y analiza las tres suites con cobertura JaCoCo, y la **Parte B** practica la detección de defectos.

La aplicación es un pequeño servicio de **gestión de usuarios** con operaciones CRUD y reglas de negocio como:

- El email debe ser único.
- El nombre es obligatorio.

---

# Estructura del proyecto

```
user-quality-demo/
 ├─ pom.xml
 └─ src
    ├─ main/java/com/example/usermanagement
    │   ├─ model/User.java
    │   ├─ repository/UserRepository.java
    │   ├─ repository/InMemoryUserRepository.java
    │   └─ service/UserService.java
    └─ test/java/com/example/usermanagement
        ├─ unit/UserServiceUnitTest.java
        ├─ integration/UserServiceIntegrationTest.java
        └─ acceptance/UserServiceAcceptanceTest.java
```

---

# `pom.xml`

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>user-quality-demo</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <junit.jupiter.version>5.10.0</junit.jupiter.version>
        <mockito.version>5.11.0</mockito.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.jupiter.version}</version>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
                <configuration>
                    <useModulePath>false</useModulePath>
                </configuration>
            </plugin>

            <!-- Cobertura de código: genera target/site/jacoco/index.html con mvn verify -->
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>0.8.12</version>
                <executions>
                    <execution>
                        <goals><goal>prepare-agent</goal></goals>
                    </execution>
                    <execution>
                        <id>report</id>
                        <phase>verify</phase>
                        <goals><goal>report</goal></goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

---

# Código fuente de la aplicación

## `User.java`

```java
package com.example.usermanagement.model;

/**
 * Entidad User con reglas simples:
 * - id: identificador único
 * - name: obligatorio
 * - email: obligatorio y único
 */
public class User {

    private Long id;
    private String name;
    private String email;

    public User(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public User(String name, String email) {
        this(null, name, email);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

---

## `UserRepository.java`

```java
package com.example.usermanagement.repository;

import com.example.usermanagement.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Contrato del repositorio.
 * Se mockea en pruebas unitarias.
 * Se implementa en memoria para pruebas de integración.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    void deleteById(Long id);
}
```

---

## `InMemoryUserRepository.java`

```java
package com.example.usermanagement.repository;

import com.example.usermanagement.model.User;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementación en memoria para pruebas de integración.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> storage = new HashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idSequence.getAndIncrement());
        }
        storage.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return storage.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
```

---

## `UserService.java`

```java
package com.example.usermanagement.service;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import java.util.List;

/**
 * Servicio con reglas de negocio:
 * - nombre obligatorio
 * - email obligatorio y único
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name, String email) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El nombre es obligatorio");

        if (email == null || email.isBlank())
            throw new IllegalArgumentException("El email es obligatorio");

        userRepository.findByEmail(email).ifPresent(u -> {
            throw new IllegalArgumentException("El email ya está registrado");
        });

        return userRepository.save(new User(name, email));
    }

    public User updateUser(Long id, String name, String email) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // 1) Validar TODO antes de modificar el objeto: si algo falla,
        //    el usuario almacenado no debe quedar a medio actualizar.
        if (name != null && name.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");

        if (email != null) {
            if (email.isBlank())
                throw new IllegalArgumentException("El email no puede estar vacío");

            userRepository.findByEmail(email).ifPresent(other -> {
                if (!other.getId().equals(id))
                    throw new IllegalArgumentException("El email ya está registrado por otro usuario");
            });
        }

        // 2) Aplicar los cambios
        if (name != null) existing.setName(name);
        if (email != null) existing.setEmail(email);

        return userRepository.save(existing);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
```

---

# Pruebas unitarias
### Propósito
Validar reglas de negocio del servicio **sin usar repositorio real**, usando **mocks**.

### Herramientas
- JUnit 5
- Mockito

### Ejecución
```bash
mvn test
```

---

## `UserServiceUnitTest.java`

```java
package com.example.usermanagement.unit;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.service.UserService;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias con mocks.
 */
public class UserServiceUnitTest {

    private UserRepository repo;
    private UserService service;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(UserRepository.class);
        service = new UserService(repo);
    }

    @Test
    void createUser_ok_whenEmailIsUnique() {
        when(repo.findByEmail("cesar@example.com"))
                .thenReturn(Optional.empty());

        when(repo.save(any(User.class)))
                .thenReturn(new User(1L, "Cesar", "cesar@example.com"));

        User u = service.createUser("Cesar", "cesar@example.com");

        assertEquals(1L, u.getId());
        verify(repo, times(1)).save(any(User.class));
    }

    @Test
    void createUser_fails_whenEmailExists() {
        when(repo.findByEmail("ana@example.com"))
                .thenReturn(Optional.of(new User(10L, "Ana", "ana@example.com")));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.createUser("Ana", "ana@example.com")
        );

        assertEquals("El email ya está registrado", ex.getMessage());
        verify(repo, never()).save(any(User.class));
    }

    @Test
    void updateUser_fails_whenUserNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.updateUser(99L, "Nuevo", null)
        );

        assertEquals("Usuario no encontrado", ex.getMessage());
    }

    @Test
    void updateUser_doesNotChangeName_whenEmailIsTakenByAnotherUser() {
        User existing = new User(1L, "Original", "original@example.com");
        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.findByEmail("ana@example.com"))
                .thenReturn(Optional.of(new User(2L, "Ana", "ana@example.com")));

        assertThrows(IllegalArgumentException.class,
                () -> service.updateUser(1L, "NombreNuevo", "ana@example.com"));

        // El nombre no debe haber cambiado porque la validación falló
        assertEquals("Original", existing.getName());
        verify(repo, never()).save(any(User.class));
    }
}
```

---

# Pruebas de integración
### Propósito
Validar interacción real entre **UserService + InMemoryUserRepository**.

### Herramientas
- JUnit 5
- Repositorio real en memoria

---

## `UserServiceIntegrationTest.java`

```java
package com.example.usermanagement.integration;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.*;
import com.example.usermanagement.service.UserService;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración.
 */
public class UserServiceIntegrationTest {

    private UserRepository repo;
    private UserService service;

    @BeforeEach
    void setup() {
        repo = new InMemoryUserRepository();
        service = new UserService(repo);
    }

    @Test
    void createAndGetAllUsers_ok() {
        service.createUser("User1", "u1@example.com");
        service.createUser("User2", "u2@example.com");

        List<User> users = service.getAllUsers();

        assertEquals(2, users.size());
    }

    @Test
    void deleteUser_ok() {
        User u = service.createUser("User3", "u3@example.com");
        assertEquals(1, service.getAllUsers().size());

        service.deleteUser(u.getId());
        assertEquals(0, service.getAllUsers().size());
    }
}
```

---

# Pruebas de aceptación (BDD)
### Propósito
Validar criterios de usuario mediante escenarios **Given–When–Then**.

### Herramientas
- JUnit 5
- Estilo BDD con nombres y comentarios

---

## `UserServiceAcceptanceTest.java`

```java
package com.example.usermanagement.acceptance;

import com.example.usermanagement.repository.*;
import com.example.usermanagement.service.UserService;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de aceptación estilo BDD.
 */
public class UserServiceAcceptanceTest {

    private UserRepository repo;
    private UserService service;

    @BeforeEach
    void setup() {
        repo = new InMemoryUserRepository();
        service = new UserService(repo);
    }

    @Test
    void givenExistingEmail_whenCreatingUser_thenRejects() {
        // Given
        service.createUser("Existente", "existing@example.com");

        // When
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.createUser("Nuevo", "existing@example.com")
        );

        // Then
        assertEquals("El email ya está registrado", ex.getMessage());
    }

    @Test
    void givenEmptyName_whenCreatingUser_thenRejects() {
        // Given
        String name = "   ";
        String email = "noname@example.com";

        // When
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.createUser(name, email)
        );

        // Then
        assertEquals("El nombre es obligatorio", ex.getMessage());
    }
}
```

---

# Tabla comparativa

| Tipo de prueba        | Alcance | Dependencias | Nivel | Ejemplo |
|-----------------------|---------|--------------|--------|---------|
| **Unitarias**         | Lógica aislada | Mocks (Mockito) | Bajo | Validar email único |
| **Integración**       | Componentes reales | Servicio + Repo real | Medio | CRUD en memoria |
| **Aceptación (BDD)**  | Criterios de usuario | Sistema funcional | Alto | Escenarios Given–When–Then |

> **Nota:** en este proyecto las pruebas de «aceptación» ejercitan el servicio directamente, igual que las de integración,
> pero se redactan desde el criterio del usuario (Given–When–Then). En el Taller 2 se llevan a una API REST real con Cucumber.

---

# Actividades y entregable

## Parte A — Pruebas y cobertura

1. Ejecutar `mvn test` y verificar que las 4 pruebas unitarias, 2 de integración y 2 de aceptación pasan.
2. Elaborar una tabla que relacione cada una de las 8 pruebas con la regla de negocio que protege y con el nivel de prueba (unitaria, integración o aceptación). Luego, para `updateUser`, escribir un párrafo breve: ¿qué reglas del método **no** están protegidas por ninguna de las 8 pruebas y qué podría salir mal en cada caso?
3. Agregar la regla «el email debe contener `@`» con dos pruebas unitarias, una de integración y un escenario BDD.
4. Agregar una prueba de integración para `updateUser` que cambie solo el email y confirme que el nombre se conserva.
5. Ejecutar `mvn verify` y abrir `target/site/jacoco/index.html`. Registrar la cobertura de líneas y ramas de `UserService` y señalar qué ramas quedan sin cubrir.
6. Escribir un párrafo breve: ¿qué defecto habría detectado cada nivel de prueba (unitaria, integración, aceptación) que los otros no? Recuerde que una cobertura alta no demuestra que las pruebas sean buenas.

## Parte B — Caza de defectos

El docente entrega una segunda versión del proyecto, `taller-1-defectos`, con las mismas 8 pruebas originales del taller (sin las que usted agregó en la Parte A) pero con el código de `UserService` alterado. En esta parte no se sabe cuántos defectos hay ni dónde están.

7. Ejecutar `mvn test` sobre `taller-1-defectos`. Para cada prueba que falle, explicar qué regla de negocio se rompe y localizar la línea responsable (compare con la versión correcta de la Parte A).
8. Aunque la suite original no falle del todo, **no asuma que el código está bien**. Revisar `createUser` y `updateUser` y escribir **pruebas unitarias nuevas** que provoquen fallos adicionales. Piense en valores nulos, en blanco, actualizaciones parciales (solo nombre o solo email) y en conservar el propio email.
9. Para cada defecto encontrado, redactar un reporte breve: prueba que lo detecta, resultado esperado, resultado obtenido y severidad justificada.
10. Calcular cuántos defectos detectó la suite original (8 pruebas) y cuántos la suite ampliada con sus pruebas nuevas, y explicar por qué los demás no los detectó la suite original.

**Entregable:** proyecto con las pruebas nuevas; captura de `mvn test` en verde y del informe JaCoCo de `UserService` (Parte A); captura de `mvn test` en rojo con las pruebas que fallan (Parte B); la tabla y el párrafo de la actividad 2; el párrafo de la actividad 6; y el reporte de defectos de las actividades 7 a 10.

> **Nota para el docente:** `taller-1-defectos` está en `EMCDS-Talleres/Semana_7_Taller_1_Pruebas_defectos/` y su guía de respuestas en `EMCDS-Talleres/Semana_7_Taller_1_Pruebas_solucion/DEFECTOS_TALLER_1.md`. No entregue la guía a los estudiantes. Se puede evaluar con la métrica *defectos detectados / defectos sembrados* (4 en total).

---
