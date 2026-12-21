<link rel="stylesheet" href="../css/guia-galactica.css">

<div class="cover">
<p class="serial">CUADERNO DE PRÁCTICAS // DESARROLLO WEB EN ENTORNO SERVIDOR</p>

# D4 · UD2<br>SPRING BOOT

<p class="subtitle">Parámetros HTTP e internacionalización</p>
<p>Kerin Aguilera</p>
<p class="serial">JAVA 21 · SPRING BOOT · THYMELEAF · OCTUBRE 2026</p>
</div>

<div class="toc">
<p class="toc-title">ÍNDICE DE RUTA</p>
<ol>
<li><a href="#objetivo">Objetivo y contenidos</a></li>
<li><a href="#procesamiento-http">Procesamiento de datos en HTTP</a>
<ul>
<li><a href="#post">Envío mediante POST</a></li>
<li><a href="#error-405">Un error real: el 405 del formulario GET</a></li>
<li><a href="#get">Envío mediante GET</a></li>
</ul>
</li>
<li><a href="#query-string">Codificación y Query String</a>
<ul>
<li><a href="#codificar">El controlador que codifica</a></li>
<li><a href="#round-trip">El viaje de ida y vuelta de un parámetro</a></li>
</ul>
</li>
<li><a href="#internacionalizacion">Internacionalización (i18n)</a>
<ul>
<li><a href="#recorrido-i18n">Cómo decide la aplicación el idioma</a></li>
<li><a href="#mensajes">Los archivos de mensajes</a></li>
<li><a href="#alternativa-a">Alternativa A · Cambiar el idioma con ?lang=</a></li>
<li><a href="#alternativa-b">Alternativa B · La cabecera Accept-Language</a></li>
<li><a href="#plantilla-i18n">La plantilla: la sintaxis #{...}</a></li>
</ul>
</li>
<li><a href="#resumen">Resumen de conceptos</a></li>
<li><a href="#repaso">Preguntas de repaso</a></li>
<li><a href="#conclusion">Conclusiones</a></li>
<li><a href="#recursos">Recursos</a></li>
</ol>
</div>



Me diste en clase el visto bueno para realizarlo todo en **APIREST** asi que segui con eso he divido el proyecto esta primera parte en 4 carpetas:

```text
|
|
|---- entity
        ------ Producto
|
|
|---- Repostory
        ------ ProductoRepository
|
|
|---- Service
        ------ ProducoServicio
|
|
|---- Controller
        ------ ProductoController
```


de momento en producto tenemos lo siguiete:

**PRODUCTO**

```JAVA

package Ruvik.bases_de_datos.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@Column(name = "nombre", nullable = false)
    private String nombre;
    //@Column(name = "precio", nullable = false)
    private BigDecimal precio;
    //@Column(name = "stock", nullable = false)
    private Integer stock;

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
}

```

**REPOSITORY**

```JAVA
package Ruvik.bases_de_datos.repository;

import Ruvik.bases_de_datos.entity.Producto;
import org.springframework.data.repository.CrudRepository;

public interface ProductoRepository extends CrudRepository<Producto, Long> {

}
```
**SERVICIO**

```JAVA
package Ruvik.bases_de_datos.service;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.repository.ProductoRepository;
import org.springframework.stereotype.Service;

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
        repository.save(producto);
    }

    // LISTAR TODO
    public List<Producto> mostrarTodosLosProductos() {
        return repository.findAll();
    }
}

```

**CONTROLLER**

```JAVA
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


}
```
# PROBLEMA
Exisito un problema con la bases de datos, en clases usabamos MYSQL y en casa uso POSTGRESQL asi que tuve que cambiar el tema de de usuarios y mas movidas...
Tambien en clases empece haciendo el 1:N asi que veremos datos que no deberia de existir.


Yo hice un APIREST, asi que uso BRUNO.

el GET es así:
![Código del objeto Quizz](img%20-%20documents/D1-UD4.1.png)

y el POST para crear es el siguiente:
![Código del objeto Quizz](img%20-%20documents/D1-UD4.2.png)


en mi bases de datos de POST la siugiente tabla
![Código del objeto Quizz](img%20-%20documents/D1-UD4.3.png)


y haciendo lo siguiente
```sql
SELECT * FROM producto;
```

tenemos los siguiente resultado:
![Código del objeto Quizz](img%20-%20documents/D1-UD4.4.png)


# INFORMACIÓN

la información sale de la teoria que el profe tiene el aulavirtual.
mi propia teoria en ApuntesConIA gracias a OpenCode
y información y estructura sacada de Gemini