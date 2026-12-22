<link rel="stylesheet" href="../css/guia-galactica.css">

<div class="cover">
<p class="serial">CUADERNO DE PRÁCTICAS // DESARROLLO WEB EN ENTORNO SERVIDOR</p>

# D1 · UD4<br>SPRING DATA JPA

<p class="subtitle">Consolidando el acceso a bases de datos con Spring Data JPA</p>
<p>Kerin Aguilera</p>
<p class="serial">JAVA 21 · SPRING BOOT 4 · SPRING DATA JPA · BRUNO · DICIEMBRE 2026</p>
</div>

<div class="toc">
<p class="toc-title">ÍNDICE DE RUTA</p>
<ol>
<li><a href="#objetivo">Objetivo y contenidos</a></li>
<li><a href="#estructura">Estructura del proyecto</a></li>
<li><a href="#configuracion">Configuración de la base de datos</a></li>
<li><a href="#entidad">La entidad: <code>Producto</code> y su modelo</a>
<ul>
<li><a href="#estado">El enum <code>EstadoStock</code> y la entidad <code>Categoria</code></a></li>
</ul>
</li>
<li><a href="#repositorio">El repositorio: <code>ProductoRepository</code></a></li>
<li><a href="#servicio">El servicio: <code>ServicioProducto</code></a></li>
<li><a href="#controlador">El controlador: <code>ProductoController</code></a></li>
<li><a href="#patch">La incorporación más reciente: modificar con <code>PATCH</code></a></li>
<li><a href="#recorrido">Recorrido completo de las peticiones</a></li>
<li><a href="#evidencias">Evidencias de ejecución</a></li>
<li><a href="#dificultades">Dificultades encontradas y soluciones</a></li>
<li><a href="#resumen">Resumen de conceptos</a></li>
<li><a href="#repaso">Preguntas de repaso</a></li>
<li><a href="#conclusion">Conclusiones</a></li>
<li><a href="#recursos">Recursos</a></li>
</ol>
</div>

<a id="objetivo"></a>

## Objetivo y contenidos

En las prácticas anteriores de la unidad construí una API REST con Spring Boot que respondía texto y objetos en JSON, pero todavía sin persistencia: todo vivía en memoria mientras el servidor estaba encendido. En esta entrega doy el paso que falta y conecto la aplicación con una **base de datos relacional** mediante **Spring Data JPA** y **Hibernate**.

El profesor me dio en clase el visto bueno para seguir trabajando en **API REST**, así que no monto vistas Thymeleaf: el cliente es **Bruno**, con el que lanzo peticiones `GET`, `POST` y `PATCH` contra el puerto 8080 y compruebo después el estado real de la tabla en el gestor de base de datos. El proyecto se organiza en cuatro capas (`entity`, `repository`, `service` y `controller`) para separar el modelo de datos, el acceso a la base de datos, la lógica de negocio y la interfaz HTTP.

La parte más reciente del trabajo es la **modificación parcial de precio y stock con `PATCH`**, junto con el enriquecimiento del modelo (`fechaActualizacion`, `EstadoStock` y la relación `1:N` con `Categoria`).

<div class="spec">

| Pieza | Detalle |
|---|---|
| Proyecto | `PROYECTOS/bases-de-datos` (`Ruvik.bases_de_datos`) |
| Dependencias | Spring Web MVC · Spring Data JPA · MySQL Connector/J |
| Base de datos | MySQL en clase · PostgreSQL en casa |
| Entidad principal | `Producto` (`id`, `nombre`, `precio`, `stock`, `fechaActualizacion`, `estado`, `categoria`) |
| Modelo auxiliar | `EstadoStock` (enum) · `Categoria` (relación `1:N`) |
| Repositorio | `ProductoRepository extends CrudRepository<Producto, Long>` |
| Servicio | `ServicioProducto` (con `@Transactional` en las modificaciones) |
| Controlador | `ProductoController` (`/api/producto`, con `GET`, `POST` y `PATCH`) |
| Cliente HTTP | Bruno |

</div>

<div class="note">

La idea central de esta práctica: **yo no escribo SQL para las operaciones habituales**. Declaro una interfaz de repositorio y Spring Data JPA genera la implementación; Hibernate se encarga de traducir los objetos Java a filas de la tabla `producto` y de guardar los cambios de las entidades gestionadas.

</div>

<a id="estructura"></a>

## 1. Estructura del proyecto

El proyecto es un Gradle de Spring Boot 4 con Java 21. Las dependencias clave del `build.gradle` son las que habilitan la capa web y la persistencia:

```gradle
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
	developmentOnly 'org.springframework.boot:spring-boot-devtools'
	runtimeOnly 'com.mysql:mysql-connector-j'
    //runtimeOnly 'org.postgresql:postgresql'
    testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

Y el árbol de fuentes:

```text
bases-de-datos/
├── build.gradle
└── src/
    ├── main/
    │   ├── java/Ruvik/bases_de_datos/
    │   │   ├── BasesDeDatosApplication.java
    │   │   ├── entity/
    │   │   │   ├── Producto.java          ← entidad principal
    │   │   │   ├── Categoria.java         ← relación 1:N con Producto
    │   │   │   └── EstadoStock.java       ← enum del estado del stock
    │   │   ├── repository/
    │   │   │   ├── ProductoRepository.java
    │   │   │   └── CategoriaRepository.java
    │   │   ├── service/
    │   │   │   ├── ServicioProducto.java
    │   │   │   └── ServicioCategoria.java
    │   │   └── controller/
    │   │       ├── ProductoController.java
    │   │       └── CategoriaController.java
    │   └── resources/
    │       └── application.properties
    └── test/java/Ruvik/bases_de_datos/BasesDeDatosApplicationTests.java
```

La clase de arranque es la habitual generada por Spring Initializr:

```java
package Ruvik.bases_de_datos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// PARA SUBIR ALGO
@SpringBootApplication
public class BasesDeDatosApplication {

	public static void main(String[] args) {
		SpringApplication.run(BasesDeDatosApplication.class, args);
	}

}
```

El flujo de una petición recorre siempre las mismas cuatro capas, en un solo sentido:

```text
Bruno (HTTP)  →  ProductoController  →  ServicioProducto  →  ProductoRepository  →  Hibernate  →  tabla producto
```

<a id="configuracion"></a>

## 2. Configuración de la base de datos

En `src/main/resources/application.properties` activo el log de SQL de Hibernate para poder ver exactamente qué consultas se lanzan contra la base de datos, y dejo `ddl-auto=update` para que Hibernate cree o actualice la tabla a partir de la entidad sin borrar los datos existentes:

```properties
spring.application.name=bases-de-datos
logging.level.org.hibernate.SQL=debug
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.generate_statistics=true

// MYSQL EN CLASES

spring.datasource.url=jdbc:mysql://127.0.01:3306/dwes
spring.datasource.username=daw2
spring.datasource.password=LaElipa
spring.jpa.hibernate.ddl-auto=update

# POSTGRESQL EN CASA
//spring.datasource.url=jdbc:postgresql://127.0.0.1:5432/dwes
//spring.datasource.username=postgres
//spring.datasource.password=1234
//spring.jpa.hibernate.ddl-auto=update
```

Tengo dos bloques de conexión porque **en clase trabajamos con MySQL y en casa uso PostgreSQL**. Para cambiar de entorno basta con comentar un bloque y descomentar el otro, y activar la dependencia correspondiente en `build.gradle` (`mysql-connector-j` o `postgresql`).

<div class="note">

Detalle que aprendí revisando la configuración: en los ficheros `.properties` los comentarios se escriben con `#`. Las líneas que dejé marcadas con `//` no llegan a comentarse del todo para Java, pero al llevar el prefijo delante de la clave no sobrescriben la conexión activa. En una limpieza posterior conviene pasarlas a `#` y corregir la IP de MySQL (`127.0.01` → `127.0.0.1`) para dejar el fichero limpio.

</div>

<a id="entidad"></a>

## 3. La entidad: `Producto`

La entidad representa la tabla `producto`. Con `@Entity` le indico a JPA que esta clase se persiste y con `@Table(name = "producto")` fijo el nombre de la tabla. El `@Id` con `@GeneratedValue(strategy = GenerationType.IDENTITY)` delega en la base de datos la generación del `id`, y `@Column(name = "id_producto")` fija explícitamente el nombre de esa columna.

```java
package Ruvik.bases_de_datos.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    //@Column(name = "nombre", nullable = false)
    private String nombre;
    //@Column(name = "precio", nullable = false)
    private BigDecimal precio;
    //@Column(name = "stock", nullable = false)
    private Integer stock;
    private Instant fechaActualizacion;

    // EL ENUM
    @Enumerated(EnumType.STRING)
    private EstadoStock estado;

    //CONEXIÓN CON TABLAS
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    private Categoria categoria;

    protected Producto() {}

    public Producto(String nombre, BigDecimal precio, Integer stock) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public EstadoStock getEstado() {
        return estado;
    }

    public void setEstado(EstadoStock estado) {
        this.estado = estado;
    }

    public Instant getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Instant fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
```

Decisiones que tomé aquí:

- **`BigDecimal` para el precio**, no `double`: los importes monetarios no deben arrastrar errores de redondeo de coma flotante.
- **`Instant fechaActualizacion`**: registro del momento en que se guarda el producto. `ServicioProducto.guardarProducto` lo rellena con `Instant.now()` antes de llamar a `save`.
- **`@Enumerated(EnumType.STRING)` sobre `estado`**: guarda el nombre del enum (`AGOTADO`, `BAJO`, `DISPONIBLE`) como texto en la tabla en lugar de un número, de modo que la columna se lee sin necesidad de consultar el código fuente.
- **`@ManyToOne(fetch = FetchType.LAZY, optional = false)` sobre `categoria`**: muchos productos pertenecen a una categoría. `LAZY` evita cargar la categoría hasta que se accede a ella y `optional = false` la hace obligatoria en la base de datos (`NOT NULL`).
- **`protected Producto()`**: JPA necesita un constructor sin argumentos para instanciar el objeto al leer una fila, pero lo protejo para que no se cree desde fuera del paquete sin los datos obligatorios. Jackson, al deserializar el JSON del `POST`, también puede utilizarlo.
- **`@Column` comentados en `nombre`, `precio` y `stock`**: al principio probé a declarar explícitamente las restricciones `nullable = false`; los dejé comentados para no fallar las primeras pruebas mientras comprobaba el mapeo.

<a id="estado"></a>

### El enum `EstadoStock` y la entidad `Categoria`

`EstadoStock` define los tres valores posibles del estado del stock:

```java
package Ruvik.bases_de_datos.entity;

public enum EstadoStock {
    AGOTADO, BAJO, DISPONIBLE
}
```

`Categoria` completa la relación `1:N` desde el lado «uno» con `@OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)`, e incluye métodos ayudantes para mantener ambos lados de la relación sincronizados:

```java
package Ruvik.bases_de_datos.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long id;

    //@Column(name = "nombre", nullable = false)
    private String nombre;

    //CONEXIÓN ENTRE TABLAS
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Producto> productos;

    protected Categoria() {}

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    public void addProducto(Producto producto) {
        productos.add(producto);
        producto.setCategoria(this);
    }

    public void removeProducto(Producto producto) {
        productos.remove(producto);
        producto.setCategoria(null);
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Producto> getProductos() {
        return productos;
    }
}
```

`mappedBy = "categoria"` indica que el dueño de la relación es el campo `categoria` de `Producto` (la clave foránea vive en la tabla `producto`). `CascadeType.ALL` propaga las operaciones de persistencia a los productos y `orphanRemoval = true` elimina los productos que dejen de estar en la lista.

<a id="repositorio"></a>

## 4. El repositorio: `ProductoRepository`

No escribo ninguna clase de implementación: basta una interfaz que extienda `CrudRepository<Producto, Long>`. Spring Data JPA la detecta al arrancar y genera un bean con `save`, `findById`, `findAll`, `deleteById`, etc.

```java
package Ruvik.bases_de_datos.repository;

import Ruvik.bases_de_datos.entity.Producto;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ProductoRepository extends CrudRepository<Producto, Long> {
    List<Producto> findAll();
}
```

El parámetro de tipo `Long` indica el tipo de la clave primaria. La única declaración adicional es `List<Producto> findAll()`: `CrudRepository` devuelve un `Iterable<Producto>`, pero mi servicio trabaja con una `List<Producto>` para devolverla directamente en el `ResponseEntity`, así que **redeclaro el método con el tipo de retorno más concreto**. Sin esa línea, el proyecto no compila (`Iterable<Producto> cannot be converted to List<Producto>`).

<a id="servicio"></a>

## 5. El servicio: `ServicioProducto`

El servicio agrupa las operaciones de negocio y recibe el repositorio por **inyección de dependencias en el constructor**, marcado con `@Service` para que Spring lo registre como bean. Además de las operaciones básicas, incluye los métodos de modificación de precio y stock con validación y `@Transactional`:

```java
package Ruvik.bases_de_datos.service;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class ServicioProducto {
    static ProductoRepository repository;

    public ServicioProducto(ProductoRepository repository) {
        ServicioProducto.repository = repository;
    }


    //EMPRIMIR UNO
    public Producto buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // GUARDAR INFORMACIÓN
    public void guardarProducto(Producto producto) {
        producto.setFechaActualizacion(Instant.now());
        repository.save(producto);
    }

    // LISTAR TODO
    public List<Producto> mostrarTodosLosProductos() {
        return repository.findAll();
    }

    // MODIFICAR PRECIO
    @Transactional
    public Producto cambiarPrecio(Long idProducto, BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        Producto producto = repository.findById(idProducto).orElse(null);

        producto.setPrecio(precio);

        return producto;
    }

    // MODIFICAR STOCK
    @Transactional
    public Producto cambiarStock(Long idProducto, Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        Producto producto = repository.findById(idProducto).orElse(null);

        producto.setStock(stock);

        return producto;
    }
}
```

Cada método hace una cosa concreta:

| Método | Operación | Resultado |
|---|---|---|
| `buscarPorId(Long id)` | `findById(id).orElse(null)` | Devuelve el producto o `null` si no existe |
| `guardarProducto(Producto)` | Rellena `fechaActualizacion` + `save(producto)` | Inserta o actualiza la fila según tenga `id` o no |
| `mostrarTodosLosProductos()` | `findAll()` | Devuelve todas las filas como `List<Producto>` |
| `cambiarPrecio(Long, BigDecimal)` | `@Transactional` + validación + `setPrecio` | Modifica el precio; Hibernate vuelca el cambio al terminar la transacción |
| `cambiarStock(Long, Integer)` | `@Transactional` + validación + `setStock` | Modifica el stock; Hibernate vuelca el cambio al terminar la transacción |

<div class="note">

Fíjate en la diferencia entre `guardarProducto` y los dos `cambiar...`: en el `POST` llamo explícitamente a `repository.save(producto)`; en los `PATCH` **no llamo a `save`**. Como el método está anotado con `@Transactional`, `findById` devuelve una entidad *gestionada* por Hibernate y cualquier cambio en sus campos se sincroniza con la base de datos automáticamente al hacer `commit`. La validación (`precio > 0`, `stock >= 0`) se hace antes de tocar la entidad para no persistir valores inválidos y lanzar `IllegalArgumentException`.

</div>

<a id="controlador"></a>

## 6. El controlador: `ProductoController`

El controlador expone la API REST bajo `/api/producto`. Con `@RestController` Spring devuelve el resultado directamente como JSON (no una vista), y `@RequestBody` convierte el cuerpo JSON de la petición en un objeto `Producto`:

```java
package Ruvik.bases_de_datos.controller;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.service.ServicioProducto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
public class ProductoController {

    static ServicioProducto servicioProducto;

    public ProductoController(ServicioProducto servicioProducto){
        ProductoController.servicioProducto = servicioProducto;
    }

    //mostrar por producto
    @GetMapping("/{id}")
    public ResponseEntity<Producto> mostrarProductoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicioProducto.buscarPorId(id));
    }


    //mostrarTodo
    @GetMapping()
    public ResponseEntity<List<Producto>> mostrarProductos(){
        return ResponseEntity.ok(servicioProducto.mostrarTodosLosProductos());
    }

    //Guardar datos
    @PostMapping("/guardar")
    public ResponseEntity<?> guardarUnDato(@RequestBody Producto producto){
        servicioProducto.guardarProducto(producto);
        System.out.println(producto.toString());
        return ResponseEntity.ok(producto);
    }

    // MODIFICACIONES

    @PatchMapping("/{id}/precio")
    public ResponseEntity<Producto> modificarPrecio(
            @PathVariable Long id,
            @RequestBody Producto producto
    ) {
        return ResponseEntity.ok(servicioProducto.cambiarPrecio(id,producto.getPrecio()));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Producto> modificarStock(
            @PathVariable Long id,
            @RequestBody Producto producto
    ) {
        return ResponseEntity.ok(servicioProducto.cambiarStock(id,producto.getStock()));
    }


}
```

Resumen de los endpoints disponibles:

| Método | Ruta | Qué hace | Respuesta |
|---|---|---|---|
| `GET` | `/api/producto/{id}` | Busca un producto por su `id` (`@PathVariable`) | `200 OK` con el `Producto` |
| `GET` | `/api/producto` | Lista todos los productos | `200 OK` con `List<Producto>` |
| `POST` | `/api/producto/guardar` | Guarda el producto recibido en el cuerpo JSON | `200 OK` con el objeto guardado |
| `PATCH` | `/api/producto/{id}/precio` | Actualiza solo el precio | `200 OK` con el `Producto` modificado |
| `PATCH` | `/api/producto/{id}/stock` | Actualiza solo el stock | `200 OK` con el `Producto` modificado |

<a id="patch"></a>

## 7. La incorporación más reciente: modificar con `PATCH`

La última mejora del proyecto fue pasar de «solo consultar y crear» a **modificar campos concretos sin enviar el objeto completo**. Para eso usé `@PatchMapping`, que está pensado precisamente para actualizaciones parciales, en lugar de un `PUT` que exigiría enviar todos los campos.

Los dos endpoints siguen el mismo patrón:

- `PATCH /api/producto/{id}/precio` → `modificarPrecio` toma el `id` de la URL y lee `producto.getPrecio()` del cuerpo JSON (`{"precio": 19.99}`).
- `PATCH /api/producto/{id}/stock` → `modificarStock` toma el `id` de la URL y lee `producto.getStock()` del cuerpo JSON (`{"stock": 5}`).

Ambos delegan en el servicio, que valida el dato, localiza la entidad con `findById` y modifica únicamente el campo correspondiente dentro de una transacción `@Transactional`. La ventaja frente a repetir `save` en el controlador es que la **lógica de validación y la regla de negocio viven en el servicio**, y el controlador solo se ocupa de traducir HTTP a Java y viceversa.

<div class="note">

Un `PATCH` con `{"precio": 19.99}` no sobrescribe `nombre`, `stock` ni `categoria`: se reutiliza el objeto que ya estaba en la base de datos y solo se toca el campo pedido. Es la diferencia clave respecto al `POST /guardar`, que construye un producto nuevo a partir del JSON completo.

</div>

<a id="recorrido"></a>

## 8. Recorrido completo de las peticiones

**Para dar de alta un producto (`POST /api/producto/guardar`):**

1. Escribo en Bruno el JSON con `nombre`, `precio`, `stock` y la referencia a la `categoria` y envío la petición con `Content-Type: application/json`.
2. `@RequestBody` convierte ese JSON en un `Producto` con `id = null`.
3. `guardarUnDato` llama a `servicioProducto.guardarProducto(producto)`, que rellena `fechaActualizacion` con `Instant.now()` y escribe el objeto por consola.
4. El servicio delega en `repository.save(producto)`; Hibernate lanza un `INSERT` y la base de datos asigna el `id` autogenerado (`id_producto`).
5. El controlador devuelve `ResponseEntity.ok(producto)`, ya con el `id` asignado.

**Para modificar el precio o el stock (`PATCH /api/producto/{id}/...`):**

1. Bruno envía el `PATCH` con el `id` en la URL y un JSON mínimo con el campo a cambiar.
2. `@PathVariable` entrega el `id` y `@RequestBody` deserializa el `Producto` parcial.
3. El controlador extrae solo `getPrecio()` o `getStock()` y llama a `cambiarPrecio` / `cambiarStock`.
4. El servicio valida el valor (`precio > 0`, `stock >= 0`); si no es válido lanza `IllegalArgumentException` y no se modifica nada.
5. Dentro de `@Transactional`, `findById` recupera la entidad gestionada, se aplica el `set` correspondiente y Hibernate ejecuta el `UPDATE` al cerrar la transacción, sin llamar a `save`.
6. El controlador devuelve el producto actualizado con `200 OK`.

**Para consultar (`GET /api/producto` o `GET /api/producto/{id}`):**

1. Bruno envía la petición `GET`.
2. El controlador llama a `mostrarTodosLosProductos()` o a `buscarPorId(id)` según la ruta.
3. El repositorio ejecuta el `SELECT` a través de Hibernate y Jackson serializa el resultado a JSON en la respuesta.

<a id="evidencias"></a>

## 9. Evidencias de ejecución

Todas las pruebas las hice con **Bruno** como cliente API REST y con **PostgreSQL** como base de datos en casa. Estas cuatro capturas corresponden a la fase de consulta y creación (`GET` / `POST`):

Primero compruebo la lectura con un `GET`:

![Petición GET en Bruno para consultar productos](img%20-%20documents/D1-UD4.1.png)

Después creo un registro nuevo con un `POST` a `/api/producto/guardar`:

![Petición POST en Bruno para crear un producto](img%20-%20documents/D1-UD4.2.png)

En la base de datos de PostgreSQL aparece la tabla `producto` generada por Hibernate a partir de la entidad:

![Tabla producto creada en PostgreSQL](img%20-%20documents/D1-UD4.3.png)

Y al ejecutar la consulta directa se comprueba que el producto enviado por el `POST` quedó persistido:

```sql
SELECT * FROM producto;
```

![Resultado de SELECT * FROM producto en PostgreSQL](img%20-%20documents/D1-UD4.4.png)

<div class="note">

Los `PATCH` de precio y stock son la incorporación más reciente y están implementados y compilados en `ProductoController` y `ServicioProducto`; las capturas de esta entrega documentan el flujo `GET`/`POST` sobre el que se apoyan.

</div>

<a id="dificultades"></a>

## 10. Dificultades encontradas y soluciones

**1. MySQL en clase, PostgreSQL en casa.** Es el problema que más tiempo me quitó: en el aula usamos MySQL con el usuario `daw2` y en mi equipo uso PostgreSQL con `postgres`. Tuve que cambiar la dependencia del conector en `build.gradle` y la URL, usuario y contraseña en `application.properties`, dejando preparados los dos bloques para alternar entre entornos sin reescribir la configuración cada vez.

**2. `Iterable` frente a `List` en el repositorio.** Al llamar a `repository.findAll()` desde `mostrarTodosLosProductos()`, el compilador dio el error `incompatible types: Iterable<Producto> cannot be converted to List<Producto>`. Lo solucioné redeclarando `List<Producto> findAll();` en `ProductoRepository`, porque Spring Data permite estrechar el tipo de retorno de los métodos heredados.

**3. La relación 1:N con `Categoria` y el `POST`.** Al añadir `@ManyToOne(fetch = FetchType.LAZY, optional = false)`, el `POST` dejó de admitir un JSON con solo `nombre`, `precio` y `stock`: Hibernate exige una categoría existente porque la columna foránea es obligatoria. Además, en clase empecé a probar la relación antes de tener el flujo básico cerrado y aparecieron datos que no deberían existir. Lo resolví teniendo en cuenta que el `POST` debe incluir la categoría (o crearse desde `Categoria.addProducto`), y dejando los `@Column(nullable = false)` comentados hasta cerrar la validación completa.

**4. Modificar sin llamar a `save` en los `PATCH`.** Al pasar el cambio de precio y stock al servicio con `@Transactional`, la modificación se hace sobre una entidad gestionada por Hibernate. Entender por qué no hace falta `repository.save(...)` dentro de un método transaccional fue lo más confuso de esta incorporación; comprobar el `UPDATE` en el log de SQL (`logging.level.org.hibernate.SQL=debug`) me lo aclaró.

**5. Trabajar sin navegador.** Al ser una API REST, no hay formularios ni plantillas que revisar visualmente; por eso uso Bruno y compruebo el resultado en dos sitios: la respuesta JSON y la tabla de la base de datos. Ver la fila con `SELECT * FROM producto;` es la prueba definitiva de que el `save` funcionó.

<div class="note">

Mejoras que tengo anotadas para la siguiente iteración: sustituir los campos `static` del servicio y del controlador por campos de instancia (inyectados una sola vez por Spring, sin estado compartido entre peticiones), devolver `404` cuando `buscarPorId` o los `PATCH` no encuentren el `id` (ahora `orElse(null)` provocaría una excepción), actualizar también `fechaActualizacion` en los `PATCH`, quitar el `System.out.println` del controlador en favor de un logger y pasar a `#` los comentarios de `application.properties`.

</div>

<a id="resumen"></a>

## 11. Resumen de conceptos

| Concepto | Qué hace / para qué sirve |
|---|---|
| `@Entity` | Marca una clase Java como tabla persistible |
| `@Table(name = "producto")` | Fija el nombre de la tabla en la base de datos |
| `@Id` + `@GeneratedValue(IDENTITY)` + `@Column` | Clave primaria generada por la BD con nombre de columna explícito |
| `BigDecimal` | Tipo adecuado para precios y cantidades monetarias |
| `Instant` | Marca de tiempo para `fechaActualizacion` |
| `@Enumerated(EnumType.STRING)` | Persiste el enum como texto legible, no como ordinal numérico |
| `@ManyToOne(fetch = LAZY, optional = false)` | Relación `N:1` obligatoria y cargada bajo demanda |
| `@OneToMany(mappedBy, cascade, orphanRemoval)` | Lado «uno» de la relación `1:N`, con propagación y borrado de huérfanos |
| Constructor `protected` sin args | Requerido por JPA e Jackson para crear instancias |
| `CrudRepository<T, ID>` | Interfaz con las operaciones CRUD generadas por Spring Data |
| `List<Producto> findAll()` | Estrecha el retorno de `Iterable` a `List` |
| `@Service` / inyección por constructor | Registra el bean y le pasa el repositorio |
| `@Transactional` | Gestiona la transacción y vuelca los cambios de la entidad gestionada |
| `Optional.orElse(null)` | Resuelve la ausencia de fila al buscar por `id` |
| `@RestController` | Controlador que devuelve datos (JSON), no vistas |
| `@GetMapping` / `@PostMapping` / `@PatchMapping` | Enlazan rutas y verbos HTTP con métodos Java |
| `@PathVariable` / `@RequestBody` | Toman un fragmento de la URL / deserializan el cuerpo JSON |
| `ResponseEntity.ok(...)` | Construye una respuesta `200 OK` con el cuerpo indicado |
| `spring.jpa.hibernate.ddl-auto=update` | Hibernate crea/actualiza el esquema sin borrar datos |
| `logging.level.org.hibernate.SQL=debug` | Muestra en consola el SQL generado |

Ideas clave que me llevo de la práctica:

- La **entidad** define el esquema y las relaciones; el **repositorio** abstrae el acceso; el **servicio** valida y aplica las reglas de negocio; el **controlador** solo habla HTTP.
- **No hace falta implementar el DAO**: con declarar la interfaz, Spring Data JPA resuelve `save`, `findById` y `findAll` en tiempo de arranque.
- **`PATCH` permite actualizaciones parciales** con un JSON mínimo y `@Transactional` evita tener que llamar a `save` a mano sobre una entidad gestionada.
- Ver el **SQL generado** en la consola y la **fila en PostgreSQL** confirma que el recorrido completo funciona, no solo que la respuesta JSON tenga buen aspecto.
- La **configuración depende del entorno**: misma aplicación, distinta URL y distinto driver según esté en clase o en casa.

<a id="repaso"></a>

## 12. Preguntas de repaso

1. ¿Qué diferencia hay entre una clase POJO y una entidad JPA? *(La entidad)*
2. ¿Qué hace `@Table(name = "producto")` y `@Column(name = "id_producto")`? *(La entidad)*
3. ¿Qué hace `@GeneratedValue(strategy = GenerationType.IDENTITY)` y quién asigna el `id`? *(La entidad)*
4. ¿Por qué conviene `BigDecimal` y no `double` para el campo `precio`? *(La entidad)*
5. ¿Para qué sirve `Instant fechaActualizacion` y dónde se rellena? *(La entidad / El servicio)*
6. ¿Por qué `@Enumerated(EnumType.STRING)` es más legible que el ordinal por defecto? *(El enum EstadoStock)*
7. ¿Qué significa `@ManyToOne(fetch = FetchType.LAZY, optional = false)`? *(La entidad)*
8. ¿Para qué sirven `mappedBy`, `CascadeType.ALL` y `orphanRemoval = true` en `Categoria`? *(La entidad Categoria)*
9. ¿Qué ventaja tiene extender `CrudRepository<Producto, Long>` frente a escribir el DAO a mano? *(El repositorio)*
10. ¿Por qué tuve que declarar `List<Producto> findAll();` en la interfaz? ¿Qué error daba sin ella? *(El repositorio)*
11. ¿Cómo recibe `ServicioProducto` su repositorio y por qué se hace en el constructor? *(El servicio)*
12. ¿Qué comprueban `cambiarPrecio` y `cambiarStock` antes de modificar la entidad? *(El servicio)*
13. ¿Por qué no hace falta llamar a `save` dentro de un método `@Transactional`? *(El servicio)*
14. ¿Qué diferencia hay entre `@PatchMapping` y `@PostMapping` en este controlador? ¿Por qué elegí `PATCH` para modificar? *(La incorporación más reciente)*
15. ¿Qué recibe `modificarPrecio` del cuerpo JSON y qué recibe del URL? *(La incorporación más reciente)*
16. ¿Qué hace `ResponseEntity.ok(producto)` en los cinco endpoints? *(El controlador)*
17. Describe paso a paso qué ocurre desde que envío un `PATCH /api/producto/1/stock` en Bruno hasta que se ejecuta el `UPDATE`. *(Recorrido)*
18. ¿Qué configuración necesito para pasar de MySQL en clase a PostgreSQL en casa? *(Configuración)*
19. ¿Qué hace `spring.jpa.hibernate.ddl-auto=update` y qué riesgo tiene en producción? *(Configuración)*
20. ¿Qué pasaría si enviara un `POST` sin indicar la `categoria`? ¿Y un `PATCH` con un `id` inexistente? *(Dificultades)*

<a id="conclusion"></a>

## 13. Conclusiones

Esta práctica ha cerrado el círculo de la API REST que empecé en D1-UD2: ya no solo devuelvo objetos en JSON, sino que los **guardo, consulto y modifico en una base de datos real** a través de Spring Data JPA. El montaje en cuatro capas (`entity`, `repository`, `service`, `controller`) hace que cada archivo tenga una responsabilidad clara y que el cambio de motor de base de datos no obligue a tocar ni el servicio ni el controlador.

La incorporación más reciente —los **`PATCH` de precio y stock**— me ha enseñado a pensar en la modificación parcial y en el papel de `@Transactional`: cuando el servicio recupera una entidad gestionada, basta con modificar el campo para que Hibernate sincronice el `UPDATE` al terminar la transacción, sin repetir `save` ni reenviar el objeto entero desde el cliente. También he ampliado el modelo con `fechaActualizacion`, `EstadoStock` y la relación `1:N` con `Categoria`, que es el siguiente paso hacia un dominio más completo.

Lo que más me ha costado ha sido el cambio de entorno entre MySQL en clase y PostgreSQL en casa, el detalle del `Iterable` frente a `List` en `findAll()` y la adaptación del `POST` cuando la categoría pasó a ser obligatoria. Resolverlos me ha hecho mirar la configuración y las relaciones con más atención, en lugar de conformarme con que «funcione».

Como evidencia del trabajo, las cuatro capturas muestran el recorrido `GET`/`POST` completo: petición GET, petición POST en Bruno, tabla `producto` creada por Hibernate y resultado de `SELECT * FROM producto;` con el registro persistido. Sobre esa base quedan los `PATCH` implementados y, para la siguiente iteración, el control de errores (`404` cuando no existe el `id`) y la limpieza de los campos `static` y de la configuración.

<a id="recursos"></a>

## 14. Recursos

- [Repositorio del proyecto en GitHub](https://github.com/KerinR432/DWES2)
- Apuntes y documentación del profesor en `PDFPROFESOR/UD4`: *Anotaciones JPA.md*, *Crud vs Jpa Repositories.md*, *Hibernate.pdf*, *JPA Querys.pdf*, *CascadeType en relaciones con JPA.pdf*
- [Configuración de Spring Boot y JPA — Arquitectura Java](https://www.arquitecturajava.com/spring-boot-jpa-y-su-configuracion/)
- [Spring Data JPA — Documentación oficial](https://docs.spring.io/spring-data/jpa/reference/)
- [Hibernate ORM — Guía de usuario](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)
- [Buenas prácticas de repositorios JPA — Baeldung](https://www.baeldung.com/spring-data-derived-queries)
- [Depuración del SQL de Hibernate — Mkyong](https://mkyong.com/spring-boot/spring-boot-show-hibernate-sql-query/)
- `Referencias U4.md` (lista completa de enlaces de la unidad)
- Gemini y OpenCode, como apoyo para estructurar, revisar y documentar esta entrega

<div class="endmark">
FIN DEL REGISTRO // D1 · UD4
</div>
