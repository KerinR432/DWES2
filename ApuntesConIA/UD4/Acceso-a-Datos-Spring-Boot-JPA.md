# UD4 — Acceso a Datos con Spring Boot (JPA/Hibernate) — Apuntes 2026

> **Asignatura:** Desarrollo Web en Entorno Servidor (DWES) — 2º DAW  
> **Tema:** Acceso a bases de datos con Spring Boot (Spring Data JPA + Hibernate)  
> **Objetivo:** entender el modelo mental, saber implementar un CRUD con relaciones y no caer en los errores típicos (rendimiento, transacciones, mapeos rotos).  
> **Fecha:** 2026-04 — contrastado con docs oficiales de Spring Boot, Spring Data JPA, Hibernate ORM y Jakarta Persistence, más prácticas reales.

---

## Índice

1. [El mapa mental: qué pieza hace qué](#1-el-mapa-mental-qué-pieza-hace-qué)
2. [Stack actual (2026) y qué ha cambiado](#2-stack-actual-2026-y-qué-ha-cambiado)
3. [Crear el proyecto y dependencias](#3-crear-el-proyecto-y-dependencias)
4. [Configuración: application.yml / properties](#4-configuración-applicationyml--properties)
5. [La Entidad: mapear una clase Java a una tabla](#5-la-entidad-mapear-una-clase-java-a-una-tabla)
6. [Relaciones: 1:1, 1:N, N:M](#6-relaciones-11-1n-nm)
7. [Repositorios: la capa de acceso a datos](#7-repositorios-la-capa-de-acceso-a-datos)
8. [Consultas: derived queries, JPQL, SQL nativo, paginación](#8-consultas-derived-queries-jpql-sql-nativo-paginación)
9. [Servicio + transacciones: donde vive la lógica de negocio](#9-servicio--transacciones-donde-vive-la-lógica-de-negocio)
10. [Rendimiento: N+1, fetch, proyecciones, OSIV](#10-rendimiento-n1-fetch-proyecciones-osiv)
11. [Tabla "antes / ahora / por qué"](#11-tabla-antes--ahora--por-qué)
12. [Receta paso a paso para implementar desde cero](#12-receta-paso-a-paso-para-implementar-desde-cero)
13. [Errores típicos de examen y de proyecto real](#13-errores-típicos-de-examen-y-de-proyecto-real)
14. [Chuleta rápida](#14-chuleta-rápida)
15. [Recursos y referencias](#15-recursos-y-referencias)

---

## 1. El mapa mental: qué pieza hace qué

Antes de tocar código, grábate esta cadena. Si entiendes esto, el resto encaja solo:

```
Petición HTTP
   ↓
@Controller / @RestController   → recibe la petición, valida entrada, devuelve vista/JSON
   ↓
@Service                        → lógica de negocio. AQUÍ van las @Transactional
   ↓
@Repository (interface)         → contrato de acceso a datos (Spring Data lo implementa solo)
   ↓
JPA (Jakarta Persistence)       → ESPECIFICACIÓN: define @Entity, @Id, EntityManager...
   ↓
Hibernate                       → IMPLEMENTACIÓN de JPA (el motor que genera SQL)
   ↓
JDBC / DataSource (HikariCP)    → conexión real a la BD
   ↓
Base de datos (MySQL/PostgreSQL/H2...)
```

### La idea clave (el "clic")

- **Tú escribes**: entidades + interfaces de repositorio + servicios + controladores.
- **Spring Data JPA genera**: la implementación del repositorio en el arranque.
- **Hibernate traduce**: objetos ↔ filas/SQL.
- **Tú NO escribes** SQL para CRUD básico. Pero **sí debes entender** qué SQL se está generando.

> Analogía útil: JPA es el "contrato" (la interfaz). Hibernate es el "becario hiperproductivo" que lo cumple. Spring Data es el jefe que contrata al becario por ti y te da una API limpia. Si no miras lo que hace el becario (los logs SQL), un día te monta 10.000 queries y tú sin saber por qué. (Esto en Reddit se resume como: "JPA is the spec, Hibernate is the implementation, and N+1 is the tax you pay for not looking at the logs".)

### ¿Qué es ORM?

**ORM (Object-Relational Mapping)** = mapear clases/objetos Java a tablas/filas relacionales.
- Clase `Profesor` ↔ tabla `profesor`
- Objeto `profesor` ↔ fila
- Atributo `nombre` ↔ columna `nombre`

El problema que resuelve: en Java piensas en objetos; en SQL piensas en tablas. El ORM hace de traductor.

### Capas (la que usan tus apuntes del profe, y sigue siendo válida)

```
Presentación (Controller + Thymeleaf/JSON)
        ↓
Negocio     (Service / @Service)   ← reglas, transacciones
        ↓
Acceso datos (Repository / DAO)    ← consultas
        ↓
Dominio     (Entity / POJO)        ← el modelo
```

> Nota del profe (sigue vigente): *"Los paquetes siempre colgando del principal. Mejor constructor recibiendo el repositorio."*  
> Traducción 2026: usa **inyección por constructor**, no `@Autowired` en campos. `@Autowired` en campo funciona, pero dificulta tests y oculta dependencias. Si hay un solo constructor, Spring lo inyecta sin ni siquiera poner `@Autowired`.

---

## 2. Stack actual (2026) y qué ha cambiado

### Versiones de referencia (lo que te vas a encontrar hoy)

| Componente | Versión típica 2026 | Nota |
|---|---|---|
| Java | 17 / 21 / 25 (LTS recomendada: 21) | Spring Boot 4 requiere Java 17+. Boot 3 también. |
| Spring Boot | 3.5.x (línea madura) / 4.0.x-4.2.x (nueva) | Boot 4 salió con Spring Framework 7. |
| Jakarta Persistence (JPA) | 3.1 (Boot 3) / 3.2 (Boot 4 / Hibernate 7) | **No confundir con `javax.persistence`**. |
| Hibernate ORM | 6.6.x (Boot 3.5) / 7.x (Boot 4) | Hibernate 7 trae cambios importantes (ver abajo). |
| Spring Data JPA | 3.x (Boot 3) / 4.x (Boot 4) | `ListCrudRepository` existe desde Spring Data 3. |

### El gran cambio histórico (por si ves apuntes viejos)

| Antes (antiguo / Boot 2) | Ahora (Boot 3/4, 2026) | Por qué |
|---|---|---|
| `javax.persistence.*` | `jakarta.persistence.*` | Java EE pasó a Jakarta EE. Cambio de paquete obligatorio desde Boot 3. |
| `javax.validation.*` | `jakarta.validation.*` | Ídem. |
| Java 8/11 | Java 17+ | Requisito de Boot 3/4 y Hibernate 7. |
| Spring Boot 2.x | Spring Boot 3.5.x / 4.x | Boot 2 quedó fuera de soporte OSS. |
| Hibernate 5.x | Hibernate 6.x / 7.x | Nuevo motor de queries, mejor SQL, Jakarta. |

> **Regla de oro:** si ves `import javax.persistence.Entity;` en un ejemplo de internet, está viejo. Cámbialo a `jakarta.persistence.Entity`. La lógica es la misma, el paquete no.

### Novedades relevantes de Hibernate 7 / JPA 3.2 (Boot 4)

- `Session.save/update/saveOrUpdate/delete` **eliminados** (estaban deprecados). Usar `persist/merge/remove`.
- `@Where`, `@WhereJoinTable`, `@OrderBy` (Hibernate), `@LazyCollection`, `@Proxy` **eliminados/deprecados** → usar `@SQLRestriction`, `@SQLJoinTableRestriction`, `@SQLOrder`, etc.
- Hibernate 7 ya no permite refrescar/bloquear entidades detached (alineado con JPA).
- `StatelessSession` cambia comportamiento (usa 2nd level cache por defecto, batching distinto).
- JPA 3.2 añade: `getSingleResultOrNull()`, funciones JPQL nuevas (`||`, `left/right/replace/cast/id/version`), `@CheckConstraint`, `Instant/Year` como básicos, records como `@Embeddable`, etc.
- **Buenas noticias:** la mayoría de código Spring Data JPA (`repository.save/findById/...`) **no cambia**.

---

## 3. Crear el proyecto y dependencias

### Opción A: Spring Initializr (la normal)

En https://start.spring.io/ elige:
- Project: Maven (o Gradle)
- Language: Java
- Spring Boot: la última estable (3.5.x si quieres máxima estabilidad/compatibilidad con apuntes; 4.x si quieres lo último)
- Dependencies: **Spring Web**, **Spring Data JPA**, **Thymeleaf** (si hay vistas), **Validation**, driver de BD (**MySQL Driver** / **PostgreSQL** / **H2**), **Lombok** (opcional), **Spring Boot DevTools** (opcional).

### Opción B: dependencias Maven mínimas (lo que hacía tu profe, pero actualizado)

```xml
<dependencies>
    <!-- Web (controladores, MVC/REST) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- JPA: incluye Spring Data JPA + Hibernate + transacciones -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- Thymeleaf (si usas vistas HTML) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>

    <!-- Driver MySQL (Boot gestiona la versión; NO pongas <version> a mano si no hace falta) -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- H2 para pruebas/desarrollo rápido (opcional) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Validación (Bean Validation / Jakarta Validation) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
</dependencies>
```

> **Ojo con los apuntes viejos del profe:** ponían `mysql-connector-java` con versión fija `8.0.21` y `spring.datasource.driver-class-name=com.mysql.jdbc.Driver`.  
> - **Hoy:** el artefacto es `mysql-connector-j` (coordenada nueva).  
> - **Driver:** `com.mysql.cj.jdbc.Driver` (el de `com.mysql.jdbc.Driver` es antiguo). De hecho, **Spring Boot lo autodetecta** por la URL, así que normalmente no hace falta poner `driver-class-name`.  
> - **No fijes versión** del driver si usas el parent de Spring Boot: Boot ya gestiona versiones compatibles.

---

## 4. Configuración: application.yml / properties

### Ejemplo moderno recomendado (MySQL + desarrollo)

```yaml
server:
  port: 9090

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/springboot_hibernate?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
    # driver-class-name: com.mysql.cj.jdbc.Driver  # opcional, Boot lo deduce

  jpa:
    hibernate:
      ddl-auto: validate          # <-- IMPORTANTE (ver abajo)
    open-in-view: false           # <-- IMPORTANTE (ver sección rendimiento)
    properties:
      hibernate:
        format_sql: true
        # default_batch_fetch_size: 50  # útil para mitigar N+1

  sql:
    init:
      mode: never                 # usa Flyway/Liquibase en vez de schema.sql/data.sql en proyectos serios

logging:
  level:
    org.hibernate.SQL: debug                 # muestra SQL
    org.hibernate.orm.jdbc.bind: trace       # muestra parámetros (Hibernate 6+)
    # org.hibernate.type.descriptor.sql: trace  # alternativa antigua (Boot 2/Hib5)
```

### El `ddl-auto`: la decisión más importante de configuración

| Valor | Qué hace | ¿Cuándo usarlo? |
|---|---|---|
| `none` | No toca el esquema | **Producción** (con migraciones). |
| `validate` | Comprueba que entidades encajan con tablas; si no, falla al arrancar | **Recomendado en dev/prod** junto con Flyway/Liquibase. |
| `update` | Intenta alterar tablas para encajar con entidades | Solo experimentos locales rápidos. **Peligroso**: no borra columnas, no renombra bien, puede liar el esquema. |
| `create` | Crea el esquema al arrancar (borra lo previo según contexto) | Demos/clase. **Destruye datos**. |
| `create-drop` | Crea al arrancar y borra al cerrar | Tests. |

> **Lo que decía el profe:** `spring.jpa.hibernate.ddl-auto=create` + `schema.sql`/`import.sql`.  
> **Problema:** `create` te borra y recrea: pierdes datos, y en equipo/prod es un desastre. Además `spring.datasource.initialization-mode=always` es de Boot 2; en Boot 3+ es `spring.sql.init.mode`.  
> **Lo correcto hoy (práctica real):** `ddl-auto: validate` (o `none`) + migraciones con **Flyway** o **Liquibase**. Así el esquema se versiona como código (`V1__init.sql`, `V2__add_email.sql`...).  
> **Para clase/aprender rápido:** `create-drop` con H2 está bien. Pero **sábelo diferenciar**: "lo uso para aprender, no para producción".

### Propiedades de logs (ver el SQL real)

```yaml
# Mostrar SQL (forma simple)
spring.jpa.show-sql=true        # imprime por stdout (feo). MEJOR usar logging.level.org.hibernate.SQL=debug

# Formatear SQL
spring.jpa.properties.hibernate.format_sql=true

# Estadísticas (útil para detectar N+1 contando queries)
spring.jpa.properties.hibernate.generate_statistics=true
```

> Consejo: en desarrollo activa SQL + bind parameters. En producción, no escupas SQL a lo loco (coste + seguridad de logs).

---

## 5. La Entidad: mapear una clase Java a una tabla

### Ejemplo base (actualizado, con buenas prácticas)

```java
package com.ejemplo.app.entity;

import jakarta.persistence.*;          // <-- JAKARTA, no javax
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "profesor")
public class Profesor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL autoincrement
    @Column(name = "id_profesor")
    private Long id;

    @Column(name = "nickname", nullable = false, length = 40, unique = true)
    private String username;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "apellidos", length = 40)
    private String apellidos;

    // Constructor vacío PROTEGIDO: JPA lo necesita, pero no quieres que nadie lo use a lo loco
    protected Profesor() { }

    public Profesor(String username, String nombre, String apellidos) {
        this.username = username;
        this.nombre = nombre;
        this.apellidos = apellidos;
    }

    // Getters (y setters solo los que tengan sentido de negocio)
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
}
```

### Anotaciones básicas (las que caen siempre)

| Anotación | Qué hace | Nota |
|---|---|---|
| `@Entity` | Marca la clase como entidad persistente | Obligatoria. |
| `@Table(name="...")` | Nombre de la tabla + constraints de unicidad | **Opcional**. Si no se pone, usa el nombre de la clase. Útil cuando el nombre difiere. |
| `@Id` | Clave primaria | Obligatoria. |
| `@GeneratedValue` | Cómo se genera el id | Ver estrategias abajo. |
| `@Column(...)` | Mapea columna (nombre, nullable, unique, length...) | **Opcional**. Si no se pone, usa el nombre del atributo. |
| `@Transient` | No se persiste en BD | Para campos calculados/temporales. |
| `@Enumerated(EnumType.STRING)` | Guarda enum como texto | **Usa STRING siempre**. |
| `@Lob` | CLOB/BLOB para textos/binarios grandes | Cuidado con rendimiento. |
| `@Embedded` / `@Embeddable` | Objeto valor incrustado en la misma tabla | No crea tabla nueva. |
| `@EmbeddedId` | Clave primaria compuesta como objeto | La clase PK debe ser `@Embeddable` y definir `equals/hashCode`. |

### Sobre `@Table` y `@Column` (matización del profe — CORRECTA)

> "Son optativos @Table, @Column y @JoinColumn, pueden no ponerse y entonces usa nombres basados en los atributos o nombre de clase."

Cierto. Ponlos cuando: el nombre de BD difiere, necesitas constraints (`nullable=false`, `unique=true`, `length`), o quieres que el esquema generado sea explícito. No pongas anotaciones por deporte.

### `@GeneratedValue`: estrategias

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY) // autoincrement de MySQL
private Long id;
```

| Estrategia | Cómo funciona | Cuándo |
|---|---|---|
| `IDENTITY` | Autoincrement de la BD (`AUTO_INCREMENT`) | MySQL/MariaDB. Sencillo. **PERO**: desactiva el batching de inserts JDBC (necesita el id al instante). |
| `SEQUENCE` | Usa una secuencia de BD | PostgreSQL/Oracle. **Recomendada en general**; permite batching con `allocationSize`. |
| `TABLE` | Tabla auxiliar que simula secuencia | Portátil pero lenta. Evítala si puedes. |
| `AUTO` | Hibernate elige | Antes era cómodo; hoy mejor ser explícito para saber qué pasa. |
| `UUID` (JPA 3.1+) | UUID generado | Útil para ids distribuidos; ojo con índices (UUID aleatorio fragmenta índices). |

> **Consejo 2026:** con PostgreSQL usa `SEQUENCE`. Con MySQL `IDENTITY` es lo habitual en clase; si te importa rendimiento de inserts masivos, hay alternativas (UUID, o secuencias emuladas). No te obsesiones: para una app de clase, `IDENTITY` va perfecto.

### Reglas que la entidad debe cumplir

- Constructor sin argumentos (al menos `protected`). JPA lo usa por reflexión.
- `@Id` obligatorio.
- La clase **no debería ser `final`** (Hibernate crea proxies para lazy loading).
- **No uses `@Data` de Lombok a ciegas** sobre entidades: genera `equals/hashCode/toString` sobre todos los campos, rompe proxies y colecciones lazy. Si usas Lombok, prefiere `@Getter @Setter` y define `equals/hashCode` con cuidado (o solo por id de negocio).
- **No implementes `Serializable` "por si acaso"** (matización del profe: *"Ya no es necesario implementar Serializable..."*). Solo si realmente vas a serializar la entidad fuera de la sesión (caché distribuida, sesión HTTP, etc.). Para JPA normal, sobra.

### `equals()` y `hashCode()` en entidades (detalle que evita bugs raros)

- No los bases en el `id` autogenerado si la entidad aún no se ha guardado (el id es `null` y cambia al persistir).
- Opciones sanas: (a) clave de negocio inmutable (`@NaturalId` como un email único), (b) un id asignado manualmente (UUID), (c) igualdad por identidad/constante controlada. Para clase, lo más práctico es no liarse: si metes entidades en `Set`, usa una clave de negocio estable.

### Enums: STRING, siempre

```java
public enum EstadoPedido { NUEVO, ENVIADO, CANCELADO }

@Enumerated(EnumType.STRING)   // guarda "NUEVO"
@Column(name = "estado")
private EstadoPedido estado;
```

> **Nunca `EnumType.ORDINAL`** (el defecto): guarda la posición (0,1,2...). Si mañana reordenas el enum o metes uno en medio, corrompes los datos en silencio. Esto es un clásico de "funcionaba en mi máquina".

### Fechas modernas (Java 8+ / Jakarta)

```java
private LocalDate fechaNacimiento;   // DATE
private LocalDateTime creadoEn;      // TIMESTAMP (sin zona)
private Instant creadoEnUtc;         // TIMESTAMP en UTC (recomendado para auditoría)
```

> Ya no necesitas `@Temporal` para `java.time.*` (`LocalDate`, `LocalDateTime`, `Instant`...). `@Temporal` era para el viejo `java.util.Date`/`Calendar`. Si ves `@Temporal` en apuntes viejos, es de la era `java.util.Date`.

---

## 6. Relaciones: 1:1, 1:N, N:M

Esta es la parte que más confunde. El truco: **piensa en el dueño de la relación (owning side)** y en quién tiene la foreign key.

### Regla mental

- La FK física está en **una tabla**. El lado que mapea esa FK es el **dueño (owner)**.
- `mappedBy` va en el lado **inverso** (el que NO tiene la FK). `mappedBy` = "el dueño es el campo X del otro lado".
- `@JoinColumn` va en el lado **dueño** (donde está la FK).

### 6.1 OneToMany / ManyToOne (la más común: Profesor 1:N Email)

Modelo: un profesor tiene muchos emails; un email pertenece a un profesor.

```java
@Entity
@Table(name = "profesor")
public class Profesor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profesor")
    private Long id;

    private String nombre;

    // LADO INVERSO (no tiene la FK). "mappedBy" apunta al campo 'profesor' en Email.
    @OneToMany(mappedBy = "profesor", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Email> emails = new HashSet<>();

    protected Profesor() {}
    public Profesor(String nombre) { this.nombre = nombre; }

    // Helpers para mantener ambos lados sincronizados (MUY RECOMENDADO)
    public void addEmail(Email email) {
        emails.add(email);
        email.setProfesor(this);
    }
    public void removeEmail(Email email) {
        emails.remove(email);
        email.setProfesor(null);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Set<Email> getEmails() { return emails; }
}
```

```java
@Entity
@Table(name = "email")
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_email")
    private Long id;

    @Column(name = "direccion_email", nullable = false, unique = true, length = 100)
    private String direccion;

    // LADO DUEÑO (aquí está la FK id_profesor)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_profesor", nullable = false)
    private Profesor profesor;

    protected Email() {}
    public Email(String direccion) { this.direccion = direccion; }

    public Long getId() { return id; }
    public String getDireccion() { return direccion; }
    public Profesor getProfesor() { return profesor; }
    void setProfesor(Profesor profesor) { this.profesor = profesor; } // package-private
}
```

**Puntos que debes recordar sí o sí:**

1. **`@ManyToOne` es el dueño** (tiene la FK). Ponle `fetch = FetchType.LAZY`.
2. **`@OneToMany(mappedBy=...)` es el inverso**. El valor de `mappedBy` es el nombre del **atributo Java** en el otro lado (`profesor`), no el nombre de la columna.
3. **Sin `mappedBy`** en un `@OneToMany` unidireccional, Hibernate crea una **tabla de unión extra** (sorpresa desagradable). Si quieres 1:N bidireccional, usa `mappedBy`.
4. **Mantén ambos lados sincronizados** con helpers (`addEmail/removeEmail`). Si solo seteas un lado, el contexto de persistencia puede quedar inconsistente hasta el flush.
5. **`orphanRemoval = true`**: si quitas un email de la colección del profesor, se borra de la BD. Útil para "composición" (el hijo no tiene sentido sin el padre).
6. **`cascade` NO es solo para borrar** (matización del profe: correcta). `CascadeType.ALL` incluye PERSIST, MERGE, REMOVE, REFRESH, DETACH. Úsalo con cabeza (normalmente en composiciones reales padre-hijo).

> **Sobre List vs Set (matización del profe):** "List en vez de Set si queremos ordenación en nuestro código". Cierto, pero ojo: un `@OneToMany` con `List` y sin `@OrderColumn` puede comportarse raro en ciertas operaciones; y dos colecciones `List` con fetch join simultáneo provocan `MultipleBagFetchException`. Para colecciones "sin orden especial", `Set` suele ser más seguro. Si necesitas orden, usa `@OrderBy("direccion ASC")` o `@OrderColumn`.

### 6.2 ManyToOne solo (el lado que más usarás)

En la práctica, muchas veces modelas solo el `@ManyToOne` (desde el hijo) y ya. Es simple y suficiente:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "id_profesor")
private Profesor profesor;
```

> **Default peligroso:** `@ManyToOne` y `@OneToOne` son **EAGER por defecto** según JPA. Eso significa que al cargar un Email te trae el Profesor (y lo que cuelgue de él) automáticamente. **Cámbialo siempre a LAZY** y trae lo que necesites con fetch join/EntityGraph.

### 6.3 OneToOne (Profesor 1:1 Imagen)

```java
@Entity
public class Profesor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "profesor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Imagen imagen;
}

@Entity
public class Imagen {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_profesor", unique = true)
    private Profesor profesor;

    @Lob
    private byte[] datos;
}
```

> Ojo: `@OneToOne` LAZY en el lado inverso (el que tiene `mappedBy`) puede no ser lazy real con proxies en ciertos casos (proxy sin FK). La forma más fiable: hacer dueño al lado que realmente consultes, o usar `@MapsId` / bytecode enhancement. Para clase, conócelo como advertencia.

### 6.4 ManyToMany (Profesor N:M Modulo)

```java
@Entity
public class Profesor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinTable(
        name = "profesor_modulo",
        joinColumns = @JoinColumn(name = "id_profesor"),
        inverseJoinColumns = @JoinColumn(name = "id_modulo")
    )
    private Set<Modulo> modulos = new HashSet<>();
}

@Entity
public class Modulo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(mappedBy = "modulos")
    private Set<Profesor> profesores = new HashSet<>();
}
```

> **Consejo real 2026:** `@ManyToMany` está bien para casos simples (etiquetas, roles básicos). Pero en cuanto la tabla intermedia necesite columnas extra (fecha de alta, nota, etc.) o quieras control fino, **rompe el ManyToMany en dos `@OneToMany` + una entidad intermedia** (por ejemplo `Matricula`). Es más verboso pero muchísimo más flexible. Muchos devs senior evitan `@ManyToMany` por esto.

### 6.5 Herencia (por si la ves)

| Estrategia | Cómo lo guarda | Cuándo |
|---|---|---|
| `SINGLE_TABLE` (default) | Una tabla con columna discriminadora | Simple y rápida. Columnas de subclases quedan nullable. |
| `JOINED` | Tabla por clase, unidas por JOIN | Modelo normalizado, más JOINs. |
| `TABLE_PER_CLASS` | Tabla completa por clase concreta | Suele dar problemas con polimorfismo/UNION. Poco recomendada. |

```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Persona { @Id @GeneratedValue private Long id; }

@Entity
@DiscriminatorValue("PROF")
public class Profesor extends Persona { private String especialidad; }
```

### 6.6 Cascadas y orphanRemoval (resumen que salva vidas)

| Opción | Efecto |
|---|---|
| `CascadeType.PERSIST` | Al guardar padre, guarda hijos nuevos. |
| `CascadeType.MERGE` | Al mergear padre, mergea hijos. |
| `CascadeType.REMOVE` | Al borrar padre, borra hijos. |
| `CascadeType.REFRESH/DETACH` | Propaga refresh/detach. |
| `CascadeType.ALL` | Todo lo anterior. |
| `orphanRemoval=true` | Si quitas un hijo de la colección, se hace `DELETE` del hijo. |

> Úsalo en relaciones de **composición** (Pedido -> LineasPedido). NO lo uses a lo loco en relaciones compartidas (un `Modulo` lo comparten varios profesores: borrar un profesor no debe borrar el módulo).

---

## 7. Repositorios: la capa de acceso a datos

### La idea

Defines una **interfaz**. Spring Data crea la implementación en runtime. Sin escribir SQL para lo básico.

```java
package com.ejemplo.app.repository;

import com.ejemplo.app.entity.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
    // ya tienes save, findById, findAll, deleteById, count, existsById...
}
```

Eso es todo. Spring detecta la interfaz (porque extiende un repositorio Spring Data y está bajo el paquete principal) y crea el bean.

### ¿Cuál interfaz extender?

| Interfaz | Qué aporta | Cuándo usarla |
|---|---|---|
| `Repository<T,ID>` | Nada, solo marcador | Si quieres exponer SOLO los métodos que declares a mano (API mínima). |
| `CrudRepository<T,ID>` | CRUD básico (`save`, `findById`, `findAll` devuelve `Iterable`...) | CRUD simple. |
| `ListCrudRepository<T,ID>` | Como Crud pero `findAll` devuelve `List` | Más cómodo que CrudRepository. (Spring Data 3+) |
| `PagingAndSortingRepository<T,ID>` | Paginación y ordenación | Cuando necesitas paginar. |
| `ListPagingAndSortingRepository<T,ID>` | Igual pero con `List` | Ídem, más cómodo. |
| `JpaRepository<T,ID>` | Todo lo anterior + extras JPA (`flush`, `saveAndFlush`, `deleteAllInBatch`...) | **La opción por defecto en apps JPA**. |

> **Recomendación práctica 2026:**
> - Usa `JpaRepository` por defecto: es lo que todo el mundo espera y no cuesta nada.
> - Usa `ListCrudRepository`/`CrudRepository` si quieres ser minimalista o no acoplarte a JPA.
> - Usa `Repository` + métodos declarados si quieres un repositorio de solo lectura / API muy cerrada.
>
> El debate "CrudRepository vs JpaRepository" importa menos de lo que parece: `JpaRepository` ya extiende lo que necesitas. Lo importante es **no meter lógica de negocio en el repo** y **no abusar de `deleteAllInBatch` sin entender cascadas**.

### Detalle fino (profes vs realidad)

Tus apuntes de profe dicen: "JpaRepository tiene más funcionalidades y hereda de las otras dos, si no necesitasemos toda esas funciones podría bastarnos con CrudRepository". Correcto. En Spring Data 3+ la jerarquía se reorganizó (`ListCrudRepository`/`ListPagingAndSortingRepository`), pero la idea es la misma. `JpaRepository` sigue siendo el "todo incluido" de JPA.

### ¿`@Repository` en la interfaz?

No hace falta en la interfaz: Spring Data la detecta por tipo. Sí lo verás en DAOs manuales (`@Repository` sobre una clase) para que Spring la detecte y traduzca excepciones de persistencia a `DataAccessException`.

### Ejemplo realista

```java
public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
    Optional<Profesor> findByUsername(String username);
    List<Profesor> findByNombreContainingIgnoreCase(String nombre);
    boolean existsByUsername(String username);
}
```

---

## 8. Consultas: derived queries, JPQL, SQL nativo, paginación

### 8.1 Derived Query Methods (consultas por nombre de método)

Spring lee el nombre del método y genera la consulta. Se validan al arrancar (si te equivocas, falla pronto).

```java
// SELECT p FROM Profesor p WHERE p.apellidos = ?1
List<Profesor> findByApellidos(String apellidos);

// ... WHERE p.nombre = ?1 AND p.apellidos = ?2
List<Profesor> findByNombreAndApellidos(String nombre, String apellidos);

// ... WHERE upper(p.nombre) like upper(%?1%)
List<Profesor> findByNombreContainingIgnoreCase(String trozo);

// ... ORDER BY p.apellidos DESC
List<Profesor> findByNombreOrderByApellidosDesc(String nombre);

// existencia / conteo / borrado
boolean existsByUsername(String username);
long countByApellidos(String apellidos);
long deleteByUsername(String username); // ¡ojo! requiere transacción
```

**Regla práctica:** si el nombre tiene más de 3-4 condiciones, se vuelve ilegible. Pasa a `@Query`.

### 8.2 `@Query` con JPQL (la recomendada cuando el nombre queda feo)

JPQL trabaja con **entidades y atributos Java**, no con tablas/columnas.

```java
public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    @Query("SELECT p FROM Profesor p WHERE p.apellidos = :apellidos")
    List<Profesor> buscarPorApellidos(@Param("apellidos") String apellidos);

    @Query("SELECT p FROM Profesor p JOIN FETCH p.emails WHERE p.id = :id")
    Optional<Profesor> findWithEmails(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Profesor p SET p.nombre = :nombre WHERE p.id = :id")
    int actualizarNombre(@Param("id") Long id, @Param("nombre") String nombre);
}
```

Notas:
- `@Modifying` es obligatorio para `UPDATE/DELETE` con `@Query`.
- Las queries de modificación saltan el contexto de persistencia: usa `clearAutomatically` si vas a seguir usando entidades en la misma transacción.
- JPQL se valida al arrancar (ventaja sobre SQL nativo).

### 8.3 SQL nativo

```java
@Query(value = "SELECT * FROM profesor WHERE apellidos = :apellidos", nativeQuery = true)
List<Profesor> buscarNativo(@Param("apellidos") String apellidos);
```

Úsalo cuando necesitas algo específico del motor (funciones, CTEs, hints). Desventaja: no se valida contra el modelo de entidades al arrancar y acoplas a la BD.

### 8.4 Paginación y ordenación (importante en la vida real)

```java
Page<Profesor> findByApellidos(String apellidos, Pageable pageable);

// uso:
Pageable pageable = PageRequest.of(0, 20, Sort.by("apellidos").ascending());
Page<Profesor> page = repo.findByApellidos("López", pageable);
```

> Nunca hagas `findAll()` y filtres en memoria si la tabla puede crecer. Pagina en BD.

### 8.5 Proyecciones DTO (para no traer la entidad entera)

Cuando solo necesitas algunos campos (listados, APIs), no cargues la entidad completa.

```java
// Java record como DTO (ideal, inmutable)
public record ProfesorResumen(Long id, String nombre, String apellidos) {}

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
    @Query("SELECT new com.ejemplo.app.dto.ProfesorResumen(p.id, p.nombre, p.apellidos) FROM Profesor p")
    List<ProfesorResumen> findAllResumen();

    // Proyección por interfaz (Spring genera proxy)
    interface SoloNombre { String getNombre(); String getApellidos(); }
    List<SoloNombre> findByApellidos(String apellidos);
}
```

Proyecciones = menos datos, menos memoria, menos sorpresas lazy.

---

## 9. Servicio + transacciones: donde vive la lógica de negocio

### ¿Por qué una capa de servicio?

- Centraliza reglas de negocio.
- Define la **frontera transaccional** (lo que se hace "todo o nada").
- El controlador no debería hablar con el repositorio directamente en apps medianas.

### Ejemplo

```java
package com.ejemplo.app.service;

import com.ejemplo.app.entity.Profesor;
import com.ejemplo.app.repository.ProfesorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository; // final = inmutable

    // Inyección por constructor (recomendada). Sin @Autowired si solo hay 1 constructor.
    public ProfesorService(ProfesorRepository profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    @Transactional(readOnly = true)
    public List<Profesor> listarProfesores() {
        return profesorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Profesor obtenerProfesor(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Profesor no encontrado: " + id));
    }

    @Transactional  // read-write por defecto
    public Profesor crear(Profesor profesor) {
        return profesorRepository.save(profesor);
    }

    @Transactional
    public void cambiarNombre(Long id, String nuevoNombre) {
        Profesor p = obtenerProfesor(id); // entidad MANAGED dentro de la tx
        p.setNombre(nuevoNombre);
        // NO hace falta save(): dirty checking lo persiste al hacer commit
    }
}
```

### Reglas de oro de `@Transactional`

1. **Ponla en la capa de servicio**, no en el controlador ni (normalmente) en el repositorio.
2. **`readOnly = true`** en métodos de lectura: Hibernate evita dirty checking, puede optimizar, y algunos drivers/routing la usan.
3. **Funciona por proxy Spring**: solo aplica en métodos `public` llamados **desde fuera** del bean. Llamada interna `this.otroMetodoTx()` se salta la transacción (clásico bug).
4. **Rollback por defecto**: solo con excepciones `RuntimeException`/`Error`. Si quieres rollback con checked exception: `@Transactional(rollbackFor = Exception.class)`.
5. **Mantén la transacción corta**. No hagas llamadas HTTP externas dentro de una tx abierta.
6. **`@Transactional` en métodos privados se ignora** (proxy). No lo hagas.
7. Sin tx explícita, Spring Data abre una mini-tx por operación de repo; funciona, pero para una operación de negocio con varios pasos necesitas la tx en el servicio.

> El profe dijo: "@Autowired necesario cuando están en paquetes distintos..." — matiz: lo importante es que los paquetes cuelguen del paquete principal (para el component scan). Y aun así, mejor constructor que `@Autowired` en campo.

### Dirty checking (magia útil)

Dentro de una transacción, una entidad cargada está **managed**. Si cambias un campo, al hacer commit Hibernate detecta el cambio y hace el `UPDATE` solo. No necesitas llamar a `save()` para actualizar una entidad ya gestionada.

`save()` sí es necesario para **nuevas** entidades (persist) o para re-adjuntar una detached (merge).

---

## 10. Rendimiento: N+1, fetch, proyecciones, OSIV

Esta sección es la que separa "me funciona en clase" de "me funciona en producción".

### 10.1 El problema N+1

Cargas 20 profesores y luego accedes a `profesor.getEmails()` de cada uno:
- 1 query para profesores
- 20 queries para los emails (una por profesor) = **21 queries**. Con 1000, 1001.

Eso es N+1. Con pocos datos no lo notas; con datos reales, tu app llora.

### 10.2 Soluciones (de mejor a más situacional)

**A) `JOIN FETCH` en JPQL** (cuando siempre necesitas la relación)
```java
@Query("SELECT p FROM Profesor p JOIN FETCH p.emails WHERE p.id = :id")
Optional<Profesor> findConEmails(@Param("id") Long id);
```

**B) `@EntityGraph`** (mismo efecto, sin escribir JPQL; genial para derived queries)
```java
@EntityGraph(attributePaths = {"emails"})
List<Profesor> findAllBy(); // o sobreescribes findAll

@EntityGraph(attributePaths = {"emails", "modulos"})
Optional<Profesor> findWithEmailsAndModulosById(Long id);
```

**C) Batch fetching** (red de seguridad global)
```yaml
spring:
  jpa:
    properties:
      hibernate:
        default_batch_fetch_size: 50
```
Convierte N+1 en ~N/50+1 queries. No es tan perfecto como fetch join, pero arregla mucho con una línea.

**D) Proyecciones DTO** (la mejor para listados de solo lectura)
No cargues entidades si solo vas a mostrar 3 columnas.

**E) `@BatchSize` en la colección** (local)
```java
@BatchSize(size = 20)
@OneToMany(mappedBy = "profesor")
private Set<Email> emails;
```

### 10.3 Reglas de fetch

- `@ManyToOne` / `@OneToOne` → pon `fetch = FetchType.LAZY` (el default es EAGER, mala idea).
- `@OneToMany` / `@ManyToMany` → ya son LAZY por defecto (bien), pero entonces **carga lo que necesites explícitamente**.
- No pongas todo EAGER "para que no falle". Eso solo mueve el problema a "carga media base de datos en cada `findById`".

### 10.4 Open Session In View (OSIV): apágalo

```yaml
spring.jpa.open-in-view: false
```

- Por defecto Spring Boot lo trae `true` y te avisa con warning.
- Con `true`, la sesión de Hibernate sigue abierta durante la vista/serialización JSON, lo que **oculta** `LazyInitializationException` y dispara queries a escondidas en la capa web.
- Con `false`, si accedes a una relación lazy fuera de tx, falla rápido (bien: te obliga a hacer el fetch correcto en el servicio).
- **Recomendación:** desactívalo y carga explícitamente lo que necesites.

### 10.5 Cómo detectar N+1

- Activa `logging.level.org.hibernate.SQL=debug` y mira si se repiten queries iguales.
- Activa `hibernate.generate_statistics=true` y comprueba el conteo de statements.
- Tests con `@DataJpaTest` + contador de queries.
- En prod: métricas (Micrometer/HikariCP/Actuator).

---

## 11. Tabla "antes / ahora / por qué"

| Tema | Como aparece en apuntes viejos | Estado 2026 | Qué hacer ahora |
|---|---|---|---|
| Paquete JPA | `javax.persistence.*` | **Deprecated/en desuso en Boot 3+** (cambio de namespace) | Usar `jakarta.persistence.*`. |
| Driver MySQL | `mysql-connector-java` 8.0.21, driver `com.mysql.jdbc.Driver` | Antiguo | `com.mysql:mysql-connector-j` (gestionado por Boot), driver `com.mysql.cj.jdbc.Driver` (o autodetectado). |
| `spring.datasource.initialization-mode` | Boot 2 | Reemplazado | `spring.sql.init.mode`. |
| `ddl-auto=create` / `update` en serio | Común en demos | Peligroso fuera de demo | `validate`/`none` + **Flyway/Liquibase**. `create-drop` solo tests/H2. |
| `spring.jpa.show-sql=true` | Imprime por stdout | Funciona pero tosco | `logging.level.org.hibernate.SQL=debug` + `orm.jdbc.bind=trace`. |
| `Serializable` en entidades | Se ponía siempre | Innecesario en la mayoría de casos | No implementarlo salvo necesidad real. |
| `@Autowired` en campos | Muy común | Funciona, pero mala práctica | Inyección por constructor. |
| `@ManyToOne` EAGER por defecto | Mucha gente no lo toca | Sigue siendo default JPA (peligroso) | Poner `fetch = FetchType.LAZY` explícito. |
| `open-in-view` | Por defecto true | True por comodidad, pero oculta problemas | Poner `spring.jpa.open-in-view=false`. |
| `Session.save/update/saveOrUpdate/delete` (Hibernate API directa) | Común en Hibernate puro | **Eliminados en Hibernate 7** | `persist/merge/remove`. Con Spring Data usa `save/deleteById`. |
| `@Type` (Hibernate 5) | `@Type(type="yes_no")` etc. | Cambió en Hibernate 6 | Usar `@JdbcTypeCode` / `@Convert` / AttributeConverter según caso. |
| `@Where` / `@WhereJoinTable` / `@OrderBy` (Hibernate) | Usados para soft delete/orden | Reemplazados | `@SQLRestriction`, `@SQLJoinTableRestriction`, `@SQLOrder` (o JPA `@OrderBy`). |
| `@Temporal` para `java.util.Date` | Necesario antes | Innecesario con `java.time` | Usar `LocalDate/LocalDateTime/Instant`. |
| Paginación | A veces `findAll()` y filtrar en memoria | Malo | `Pageable` / `Page` / `Slice`. |
| Devolver entidades en API REST | Rápido pero problemático | Problemático (lazy, ciclos, sobreexposición) | DTOs / proyecciones. |
| `CrudRepository.findOne(id)` / `exists(id)` (Spring Data 1.x) | Apuntes muy viejos | Cambió hace años | `findById(id)` (devuelve `Optional`), `existsById(id)`. |

> **Matizaciones del profe que siguen siendo correctas (no las borres):**
> - `@Table`, `@Column`, `@JoinColumn` son opcionales (usa nombres por convención).
> - `mappedBy` apunta al nombre del atributo en la otra entidad.
> - `List` vs `Set`: List si quieres orden en código (pero con cuidado en bags múltiples).
> - `cascade` no es solo para borrados.
> - Mejor constructor que `@Autowired` en campo; paquetes bajo el principal.

---

## 12. Receta paso a paso para implementar desde cero

Cuando te den "haz un CRUD con BD", sigue esta secuencia mental:

1. **Modela el dominio** (en papel): ¿qué entidades hay? ¿qué relaciones? ¿quién es el dueño?
2. **Crea el proyecto** (Initializr) con: web, data-jpa, driver BD, validation, (thymeleaf).
3. **Configura `application.yml`**: URL BD, usuario, pass, `ddl-auto` (en clase: `update/create` si te lo piden; en serio: `validate`+Flyway), logs SQL, `open-in-view: false`.
4. **Crea la entidad** (`@Entity`, `@Id`, campos, relaciones). Constructor vacío `protected`. Sin lógica rara.
5. **Crea el repositorio** (`interface XRepository extends JpaRepository<X, Long>`). Añade métodos derivados solo si los necesitas.
6. **Crea el servicio** (`@Service`, inyección por constructor). Métodos `@Transactional` (readOnly en lecturas).
7. **Crea el controlador** (`@Controller`/`@RestController`). Recibe DTO/form, llama al servicio, devuelve vista/JSON.
8. **Prueba**: arranca, mira el SQL en consola, verifica tablas y datos.
9. **Revisa rendimiento**: ¿N+1? ¿fetch innecesario? ¿paginación?
10. **Itera**: añade validación (`@NotBlank`, `@Email`), manejo de errores, tests.

> Truco de memoria: **E-R-S-C** = Entidad → Repositorio → Servicio → Controlador. De dentro (datos) hacia fuera (web).

### Mini ejemplo CRUD completo (Profesor)

**Entidad** (resumida): ver sección 5/6.  
**Repositorio:**
```java
public interface ProfesorRepository extends JpaRepository<Profesor, Long> { }
```

**Servicio:**
```java
@Service
public class ProfesorService {
    private final ProfesorRepository repo;
    public ProfesorService(ProfesorRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<Profesor> listar() { return repo.findAll(); }

    @Transactional(readOnly = true)
    public Profesor porId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("No existe"));
    }

    @Transactional
    public Profesor guardar(Profesor p) { return repo.save(p); }

    @Transactional
    public void borrar(Long id) { repo.deleteById(id); }
}
```

**Controlador (Thymeleaf):**
```java
@Controller
@RequestMapping("/profesor")
public class ProfesorControlador {
    private final ProfesorService service;
    public ProfesorControlador(ProfesorService service) { this.service = service; }

    @GetMapping("/lista")
    public String listar(Model model) {
        model.addAttribute("profesores", service.listar());
        return "profesor/lista";
    }
}
```

---

## 13. Errores típicos de examen y de proyecto real

1. **`LazyInitializationException`**: accedes a una relación LAZY fuera de la transacción/sesión. Solución: fetch join / EntityGraph / DTO, o tx bien puesta. No lo "arregles" con EAGER en todo.
2. **N+1**: funciona pero hace 500 queries. Mira el SQL.
3. **`StackOverflowError` en `toString()`/JSON**: relación bidireccional A->B->A. Solución: no incluir la relación en `toString`; en REST usa DTOs o `@JsonIgnore`/`@JsonManagedReference` (pero mejor DTO).
4. **Usar `@Data` de Lombok en entidades**: rompe `equals/hashCode` y toString con lazy.
5. **`mappedBy` mal puesto**: lo pones en el lado dueño o con el nombre de columna en vez del atributo.
6. **No sincronizar ambos lados** de la relación bidireccional.
7. **`CascadeType.REMOVE` donde no toca**: borras un profesor y se cargan los módulos compartidos.
8. **`ddl-auto=update` en prod**: "funcionaba en local" hasta que no.
9. **Olvidar `@Modifying`** en queries `UPDATE/DELETE` con `@Query`.
10. **Esperar que `@Transactional` funcione en llamada interna o método privado**.
11. **Usar `findAll()` para todo** y filtrar en Java.
12. **Enums con ORDINAL**.
13. **Mezclar API de Hibernate antigua** (`saveOrUpdate`) en proyectos nuevos.
14. **Confundir `save()`**: en Spring Data `save()` sirve para persistir y también para merge; pero dentro de una tx la entidad managed ya se guarda por dirty checking.

---

## 14. Chuleta rápida

```java
// --- ENTIDAD ---
@Entity
@Table(name = "tabla")
public class Cosa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=80)
    private String nombre;
    protected Cosa() {}
}

// --- REPO ---
public interface CosaRepository extends JpaRepository<Cosa, Long> {
    Optional<Cosa> findByNombre(String nombre);
}

// --- SERVICE ---
@Service
public class CosaService {
    private final CosaRepository repo;
    public CosaService(CosaRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public Cosa porId(Long id){ return repo.findById(id).orElseThrow(); }

    @Transactional
    public Cosa crear(Cosa c){ return repo.save(c); }
}
```

```yaml
# --- application.yml mínimo sano ---
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bd?serverTimezone=UTC
    username: root
    password: root
  jpa:
    hibernate.ddl-auto: validate
    open-in-view: false
    properties.hibernate.format_sql: true
logging.level.org.hibernate.SQL: debug
```

**Reglas de bolsillo:**
- `jakarta.persistence`, no `javax`.
- Dueño de la relación = donde está la FK. `mappedBy` en el inverso.
- `@ManyToOne` siempre LAZY.
- Transacciones en el servicio. Lecturas `readOnly=true`.
- ¿Listados? pagina y/o proyecta a DTO.
- ¿N+1? fetch join / EntityGraph / batch size.
- Esquema real = Flyway/Liquibase, no `ddl-auto=create`.

---

## 15. Recursos y referencias

### Documentación oficial (la fuente de verdad)
- Spring Boot (proyecto): https://spring.io/projects/spring-boot
- Spring Boot 4 migration guide: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Spring Data JPA (ref): https://docs.spring.io/spring-data/jpa/reference/
- Definir repositorios: https://docs.spring.io/spring-data/jpa/reference/repositories/definition.html
- Query methods: https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
- Proyecciones: https://docs.spring.io/spring-data/jpa/reference/repositories/projections.html
- Jakarta Persistence 3.2 spec (resumen): https://jakarta.ee/specifications/persistence/3.2/
- Hibernate ORM User Guide: https://docs.hibernate.org/orm/current/userguide/html_single/Hibernate_User_Guide.html
- Hibernate 7 migration guide: https://docs.hibernate.org/orm/7.0/migration-guide/

### Buenas lecturas (prácticas reales)
- Baeldung — Spring Data repositories / derived queries / transactions: https://www.baeldung.com/spring-data-repositories
- Vlad Mihalcea (rendimiento JPA/Hibernate): https://vladmihalcea.com/
- Thorben Janssen (mapeos, best practices): https://thorben-janssen.com/

### Nota sobre los apuntes del profesor (PDFPROFESOR/UD4)
Los PDFs del profesor cubren bien la base (entidades, relaciones 1:1-1:N-N:M, repositorios, consultas, cascadas). Son útiles para entender el modelo. Pero ten en cuenta las actualizaciones de la sección 11: paquetes `jakarta.*`, versiones de driver, `ddl-auto`, OSIV, inyección por constructor, y las APIs de Hibernate eliminadas en v7. **No borres lo que enseñó el profe; entiende qué ha evolucionado y por qué.**

---

> *"El mejor ORM es el que usas sabiendo el SQL que genera."* — sabiduría de trinchera (y de todo hilo de Reddit sobre Hibernate a las 2 AM).

> *Si tu app va lenta, antes de culpar a la BD, activa el log SQL y cuenta queries. El 80% de las veces es un N+1 mirándote a los ojos.*
