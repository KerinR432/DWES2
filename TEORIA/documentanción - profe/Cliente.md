<link rel="stylesheet" href="../css/guia-galactica.css">

<div class="cover">
<p class="serial">CUADERNO DE PRÁCTICAS // DESARROLLO WEB EN ENTORNO SERVIDOR</p>

# Bases de datos<br>CLIENTE CON SPRING DATA JPA

<p class="subtitle">De H2 en memoria a MySQL: entidad, repositorio y persistencia real</p>
<p>Kerin Aguilera</p>
<p class="serial">JAVA 21 · SPRING BOOT 4 · JPA · MYSQL · DICIEMBRE 2026</p>
</div>

<div class="toc">
<p class="toc-title">ÍNDICE DE RUTA</p>
<ol>
<li><a href="#objetivo">Objetivo de la práctica</a></li>
<li><a href="#estructura">Estructura del proyecto</a></li>
<li><a href="#dependencias">Dependencias y configuración</a></li>
<li><a href="#entidad">La entidad: Cliente</a></li>
<li><a href="#repositorio">El repositorio: acceso a datos</a></li>
<li><a href="#controlador">El controlador REST</a></li>
<li><a href="#arranque">Carga de datos al arrancar</a></li>
<li><a href="#ejecucion">Cómo probarlo</a></li>
<li><a href="#resumen">Resumen de conceptos</a></li>
<li><a href="#repaso">Preguntas de repaso</a></li>
<li><a href="#conclusion">Conclusión</a></li>
</ol>
</div>

<a id="objetivo"></a>

## Objetivo de la práctica

En esta práctica doy el primer paso con bases de datos en Spring Boot. La idea es sencilla: crear una entidad `Cliente`, guardarla en una base de datos y recuperarla después usando un repositorio de Spring Data.

La primera versión usaba **H2** (una base de datos en memoria, muy cómoda para practicar). En esta versión el proyecto se adapta a **MySQL**, que es una base de datos real: los datos se guardan en un servidor y no desaparecen al cerrar la aplicación (siempre que la tabla y la BD existan).

<div class="spec">

| Pieza | Detalle |
|---|---|
| Proyecto | `bases-de-datos` (`PROYECTOS/bases-de-datos`) |
| Paquete base | `ejemplo.bases.de.datos` |
| Entidad | `Cliente` (`@Entity`) |
| Repositorio | `ClienteRepository` extends `CrudRepository` |
| Controlador | `ClienteController` (`/clientes`) |
| Base de datos | MySQL (`dwes` en `127.0.0.1:3306`) |
| Novedades | JPA, `@Entity`, `@Id`, `@GeneratedValue`, `CrudRepository`, `Optional`, conexión MySQL |

</div>

> **Explícamelo como si tuviera 8 años:** H2 era como escribir en una pizarra que se borra al apagar la luz. MySQL es como escribir en un cuaderno de verdad: cierras el cuaderno, te vas a casa, y mañana lo abres y lo que escribiste sigue ahí.

<a id="estructura"></a>

## 1. Estructura del proyecto

El proyecto sigue la estructura típica de Spring Boot con Gradle. Lo importante está en `src/main/java`, separado por capas: modelo, repositorio y controlador.

```text
bases-de-datos/
├── build.gradle
├── src/main/java/ejemplo/bases/de/datos/
│   ├── BasesDeDatosApplication.java      ← arranque + datos de prueba
│   ├── Controller/ClienteController.java ← API REST
│   ├── Model/Cliente.java                ← entidad JPA
│   └── Repository/ClienteRepository.java ← acceso a BD
├── src/main/resources/
│   └── application.properties            ← configuración de MySQL/JPA
└── src/test/java/.../BasesDeDatosApplicationTests.java
```

> **Idea clave:** separar por capas ayuda a que cada clase tenga una responsabilidad clara. La entidad define los datos, el repositorio los consulta/guarda y el controlador atiende las peticiones HTTP.

<div class="note">

**Nota sobre nombres de paquete:** en este proyecto las carpetas se llaman `Model`, `Repository` y `Controller` con mayúscula. Funciona, pero la convención habitual en Java es usar minúsculas (`model`, `repository`, `controller`) para evitar confusiones con nombres de clases.

</div>

<a id="dependencias"></a>

## 2. Dependencias y configuración

### Dependencias (`build.gradle`)

Al pasar a MySQL cambia una pieza importante: se quita H2 y se añade el **conector de MySQL**. También se usa `spring-boot-devtools` para recarga en desarrollo.

```gradle
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
	developmentOnly 'org.springframework.boot:spring-boot-devtools'
	runtimeOnly 'com.mysql:mysql-connector-j'

	testImplementation 'org.springframework.boot:spring-boot-starter-test'
	testImplementation 'org.springframework.boot:spring-boot-starter-data-jpa-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

- `spring-boot-starter-data-jpa`: trae JPA/Hibernate y los repositorios de Spring Data.
- `mysql-connector-j`: el driver JDBC que permite a Java hablar con MySQL.
- `spring-boot-devtools`: reinicia la app automáticamente al cambiar código (solo desarrollo).

<div class="note">

**Cambio respecto a la versión con H2:** antes aparecían `spring-boot-starter-web`, `spring-boot-h2console` y `com.h2database:h2`. Ahora el proyecto se centra en la capa de datos con MySQL; el driver de H2 se sustituye por el conector de MySQL.

</div>

### Configuración (`application.properties`)

```properties
spring.application.name=bases-de-datos

# MySQL

spring.datasource.url=jdbc:mysql://127.0.0.1:3306/dwes
spring.datasource.username=daw2
spring.datasource.password=LaElipa
spring.jpa.hibernate.ddl-auto=update

# JPA / Hibernate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.generate_statistics=true
spring.jpa.open-in-view=false
logging.level.org.hibernate.SQL=debug
```

Qué significa cada cosa importante:

| Propiedad | Qué hace |
|---|---|
| `spring.datasource.url` | Dirección JDBC de la BD: servidor, puerto (`3306`) y nombre de la base (`dwes`). |
| `spring.datasource.username/password` | Credenciales del usuario de MySQL. |
| `spring.jpa.hibernate.ddl-auto=update` | Hibernate crea/actualiza las tablas según las entidades Java. |
| `spring.jpa.show-sql=true` | Muestra el SQL que se ejecuta (muy útil para aprender). |
| `spring.jpa.open-in-view=false` | Buena práctica: evita mantener la sesión de BD abierta durante toda la vista/petición. |

<div class="warning">

**Ojo con la URL:** en la configuración debe ponerse la IP correcta del servidor MySQL (por ejemplo `127.0.0.1`). Si la IP está mal escrita, la aplicación no podrá conectar y fallará al arrancar.

</div>

![Conexión/configuración de MySQL en el entorno de trabajo](img%20-%20documents/msql.1.png)

> **Nota de buenas prácticas:** `ddl-auto=update` viene bien en clase y desarrollo, pero en proyectos reales se suelen usar migraciones (Flyway/Liquibase) para controlar los cambios de esquema con más seguridad.

<a id="entidad"></a>

## 3. La entidad: `Cliente`

Una entidad es una clase Java que representa una tabla de la base de datos. Cada objeto será una fila, y cada atributo, una columna.

```java
package ejemplo.bases.de.datos.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String primerNombre;
    private String apellidos;

    protected Cliente() {}

    public Cliente(String primerNombre, String apellido) {
        this.primerNombre = primerNombre;
        this.apellidos = apellido;
    }

    @Override
    public String toString() {
        return String.format(
                "Cliente[id=%d, primeroNombre='%s', apellidos='%s']",
                id, primerNombre, apellidos);
    }

    // getters y setters...
}
```

### Qué hace cada anotación

| Anotación | Para qué sirve |
|---|---|
| `@Entity` | Marca la clase como entidad JPA. Spring/Hibernate la asocia a una tabla. |
| `@Id` | Indica el campo que actúa como clave primaria (el identificador único). |
| `@GeneratedValue(strategy = GenerationType.AUTO)` | El id se genera automáticamente; no tengo que inventarlo yo. |

También hay dos constructores:

- `protected Cliente() {}`: constructor vacío que JPA necesita para crear objetos internamente.
- `Cliente(String primerNombre, String apellido)`: el que uso yo para crear clientes cómodamente.

<div class="note">

**Detalle importante:** JPA exige un constructor sin argumentos. Por eso existe el constructor vacío. Se pone `protected` para no usarlo por accidente en el resto del código.

</div>

> **Explícamelo como si tuviera 8 años:** una `@Entity` es como una ficha de carnet. El `@Id` es el número de carnet: no puede haber dos iguales. `@GeneratedValue` es como decir "el número lo pone la máquina automáticamente".

<a id="repositorio"></a>

## 4. El repositorio: acceso a datos

El repositorio es la pieza que habla con la base de datos. Lo bueno de Spring Data es que basta con definir una interfaz: Spring crea la implementación al arrancar.

```java
package ejemplo.bases.de.datos.Repository;

import ejemplo.bases.de.datos.Model.Cliente;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ClienteRepository extends CrudRepository<Cliente, Long> {
    List<Cliente> findByApellidos(String apellidos);
    //Cliente findById(long id);
}
```

### ¿Qué me da `CrudRepository` gratis?

Al extender `CrudRepository<Cliente, Long>` (entidad, tipo del id) ya tengo métodos listos:

- `save(...)`: guarda o actualiza un cliente.
- `findAll()`: devuelve todos los clientes.
- `findById(...)`: busca uno por su id.
- `deleteById(...)`, `count()`, etc.

### Consulta derivada: `findByApellidos`

El método `findByApellidos` no lo implemento yo. Spring lee el nombre del método y entiende que tiene que buscar clientes cuyo campo `apellidos` coincida con el valor recibido.

```java
List<Cliente> findByApellidos(String apellidos);
```

### El caso de `findById` y `Optional`

`findById` devuelve un `Optional<Cliente>`. Un `Optional` es una cajita que puede traer un cliente dentro... o estar vacía si no existe ese id.

Por eso, cuando lo uso, tengo que decidir qué hacer si no aparece:

```java
Cliente customer = repositorio.findById(1L).orElse(null);
```

Con `.orElse(null)` digo: "si está, dámelo; si no está, devuelve `null`".

<div class="warning">

**Ojo:** usar `.orElse(null)` funciona para un ejemplo sencillo, pero en una aplicación real es mejor devolver un código 404 o usar `orElseThrow(...)` / `ResponseEntity`. Aquí lo dejamos simple para entender bien la idea.

</div>

> **Explícamelo como si tuviera 8 años:** el repositorio es un bibliotecario. Tú le dices "búscame el cliente 1" y él va a la estantería. El `Optional` es la caja que te trae: a veces dentro está el libro, y a veces la caja viene vacía. Antes de usarlo, tienes que mirar si hay algo dentro.

<a id="controlador"></a>

## 5. El controlador REST

El controlador expone la funcionalidad por HTTP. Así puedo listar, buscar y crear clientes desde el navegador, Postman o `curl`.

```java
package ejemplo.bases.de.datos.Controller;

import ejemplo.bases.de.datos.Model.Cliente;
import ejemplo.bases.de.datos.Repository.ClienteRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public Iterable<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public Cliente obtenerPorId(@PathVariable Long id) {
        return clienteRepository.findById(id).orElse(null);
    }

    @GetMapping("/apellidos/{apellidos}")
    public List<Cliente> buscarPorApellidos(@PathVariable String apellidos) {
        return clienteRepository.findByApellidos(apellidos);
    }

    @PostMapping
    public Cliente crear(@RequestBody Cliente cliente) {
        return clienteRepository.save(cliente);
    }
}
```

### Puntos clave

- `@RestController`: indica que los métodos devuelven datos (JSON), no una vista HTML.
- `@RequestMapping("/clientes")`: todas las rutas de esta clase empiezan por `/clientes`.
- **Inyección por constructor**: Spring pasa el `ClienteRepository` al crear el controlador. Es la forma recomendada hoy en día.
- `@PathVariable`: recoge valores de la URL (`/clientes/1`).
- `@RequestBody`: convierte el JSON del cuerpo de la petición en un objeto `Cliente`.

> **Nota de buenas prácticas:** la inyección por constructor es preferible a `@Autowired` en campos porque deja claras las dependencias, facilita los tests y evita objetos a medio construir.

<a id="arranque"></a>

## 6. Carga de datos al arrancar

La clase principal arranca Spring Boot y, además, define un `CommandLineRunner` que inserta clientes de ejemplo cuando la aplicación inicia.

```java
@SpringBootApplication
public class BasesDeDatosApplication {

    private static final Logger logger = LoggerFactory.getLogger(BasesDeDatosApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(BasesDeDatosApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(ClienteRepository repositorio) {
        return (args) -> {
            repositorio.save(new Cliente("Jack", "Bauer"));
            repositorio.save(new Cliente("Chloe", "O'Brian"));
            repositorio.save(new Cliente("Kim", "Bauer"));
            repositorio.save(new Cliente("David", "Palmer"));
            repositorio.save(new Cliente("Michelle", "Dessler"));

            logger.info("Encontrar todos loos cliente con findAll():");
            repositorio.findAll().forEach(cliente -> logger.info(cliente.toString()));

            Cliente customer = repositorio.findById(1L).orElse(null);
            logger.info("Cliente encontrardo al buscar con findById(1L):");
            logger.info(customer.toString());

            logger.info("Cliente encontrado con findByLastApellidos('Bauer'):");
            repositorio.findByApellidos("Bauer").forEach(bauer -> logger.info(bauer.toString()));
        };
    }
}
```

Este bloque hace tres cosas útiles para la práctica:

1. **Guarda** cinco clientes con `save()`.
2. **Recupera todos** con `findAll()`.
3. **Busca por id** y **por apellido** para comprobar que el repositorio funciona.

<div class="warning">

**Ojo al usar MySQL:** como la base de datos ya no es en memoria, los datos pueden mantenerse entre ejecuciones. Además, este `CommandLineRunner` inserta los 5 clientes cada vez que arranca la app, así que si lo ejecutas varias veces acabarás con registros repetidos. Para una práctica está bien; en un proyecto real se controlaría con datos iniciales/migraciones.

</div>

<div class="note">

Los mensajes del `logger` conservan el texto original del proyecto (con alguna errata como "loos" o "encontrardo"). No afecta al funcionamiento: son solo trazas de consola para comprobar el resultado.

</div>

<a id="ejecucion"></a>

## 7. Cómo probarlo

### Antes de arrancar

1. Tener MySQL arrancado.
2. Crear (o tener creada) la base de datos `dwes`.
3. Comprobar que usuario y contraseña coinciden con los de `application.properties`.

La configuración del proyecto apunta a:

- URL: `jdbc:mysql://127.0.0.1:3306/dwes`
- Usuario: `daw2`
- Contraseña: `LaElipa`

### Arrancar la aplicación

Desde la carpeta del proyecto:

```bash
./gradlew bootRun
```

Si la conexión es correcta, Hibernate generará/actualizará la tabla y en consola se verán las consultas SQL (`show-sql=true`).

### Endpoints para probar

| Método | URL | Qué hace |
|---|---|---|
| GET | `http://localhost:8080/clientes` | Lista todos los clientes |
| GET | `http://localhost:8080/clientes/1` | Busca el cliente con id 1 |
| GET | `http://localhost:8080/clientes/apellidos/Bauer` | Busca clientes con apellido Bauer |
| POST | `http://localhost:8080/clientes` | Crea un cliente nuevo |

Ejemplo de cuerpo JSON para el `POST`:

```json
{
  "primerNombre": "Tony",
  "apellidos": "Almeida"
}
```

Con `curl` sería algo así:

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"primerNombre":"Tony","apellidos":"Almeida"}'
```

> **Truco práctico:** si falla la conexión, revisa primero la URL, el puerto `3306`, que el servicio MySQL esté activo y que la base `dwes` exista. El mensaje de error de arranque suele indicar exactamente qué ha fallado.

<a id="resumen"></a>

## Resumen de conceptos

| Concepto | Qué he aprendido |
|---|---|
| JPA | Permite mapear clases Java a tablas de una base de datos. |
| `@Entity` | Convierte una clase en una entidad persistente. |
| `@Id` + `@GeneratedValue` | Definen la clave primaria y su generación automática. |
| `CrudRepository` | Aporta operaciones CRUD sin escribir SQL a mano. |
| Consultas derivadas | Spring crea consultas a partir del nombre del método (`findByApellidos`). |
| `Optional` | Representa un resultado que puede existir o no; se gestiona con `orElse(...)`. |
| MySQL | Base de datos real y persistente; la app se conecta por JDBC. |
| `ddl-auto=update` | Hibernate ajusta el esquema a las entidades (cómodo en desarrollo). |
| `CommandLineRunner` | Ejecuta código justo después de arrancar la aplicación. |

<a id="repaso"></a>

## Preguntas de repaso

1. ¿Qué diferencia hay entre usar H2 en memoria y usar MySQL?
2. ¿Qué hace la propiedad `spring.datasource.url` y qué partes tiene?
3. ¿Por qué el campo `id` lleva `@Id` y `@GeneratedValue`?
4. ¿Qué ventaja tiene extender `CrudRepository` en lugar de escribir SQL manualmente?
5. ¿Por qué `findById` devuelve un `Optional` y qué hace `orElse(null)`?
6. ¿Qué puede pasar si el `CommandLineRunner` inserta datos cada vez que arranca la app con MySQL?

<a id="conclusion"></a>

## Conclusión

Esta práctica me sirve como base para todo lo que viene después con bases de datos en Spring. El cambio de H2 a MySQL deja claro lo mismo que antes, pero con un escenario más real: la aplicación Java se conecta a un servidor de base de datos externo mediante JDBC, y los datos persisten.

Lo importante es entender el camino completo: la clase `Cliente` define la forma de los datos, el repositorio los guarda y los busca, y Spring/Hibernate se encarga de traducir eso a SQL. A partir de aquí, el siguiente paso natural sería añadir un servicio, validaciones y un manejo de errores más fino (por ejemplo, devolver 404 cuando un cliente no existe).

## Recursos

- Código del proyecto: `PROYECTOS/bases-de-datos/`
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Guía: acceso a datos con JPA: https://spring.io/guides/gs/accessing-data-jpa
- MySQL Connector/J: https://dev.mysql.com/doc/connector-j/en/
- MySQL: https://www.mysql.com/
