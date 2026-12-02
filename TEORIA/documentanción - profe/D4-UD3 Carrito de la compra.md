<link rel="stylesheet" href="../css/guia-galactica.css">

<div class="cover">
<p class="serial">CUADERNO DE PRÁCTICAS // DESARROLLO WEB EN ENTORNO SERVIDOR</p>

# D4 · UD3<br>SPRING BOOT

<p class="subtitle">Carrito de la compra: stock, estado y persistencia</p>
<p>Kerin Aguilera</p>
<p class="serial">JAVA 21 · SPRING BOOT · THYMELEAF · DICIEMBRE 2026</p>
</div>

<div class="toc">
<p class="toc-title">ÍNDICE DE RUTA</p>
<ol>
<li><a href="#objetivo">Objetivo y contenidos</a></li>
<li><a href="#estructura">Estructura del proyecto</a></li>
<li><a href="#modelo">El modelo: Producto</a></li>
<li><a href="#repositorio">El repositorio de stock</a>
<ul>
<li><a href="#serializacion">Serialización binaria: RepositorioStock</a></li>
<li><a href="#texto">Alternativa en texto: RepositorioStockEnTxt</a></li>
</ul>
</li>
<li><a href="#controlador">El controlador</a>
<ul>
<li><a href="#get-tienda">GET /tienda · mostrar la tienda</a></li>
<li><a href="#post-tienda">POST /tienda · procesar la compra</a></li>
</ul>
</li>
<li><a href="#plantilla">La plantilla tienda.html</a></li>
<li><a href="#recorrido">El recorrido completo de una compra</a></li>
<li><a href="#sesion">La sesión: @SessionAttributes</a></li>
<li><a href="#ejecucion">Cómo ejecutar la práctica</a></li>
<li><a href="#dificultades">Dificultades encontradas y ayuda recibida</a></li>
<li><a href="#resumen">Resumen de conceptos</a></li>
<li><a href="#repaso">Preguntas de repaso</a></li>
<li><a href="#conclusion">Conclusiones</a></li>
<li><a href="#recursos">Recursos</a></li>
</ol>
</div>

<a id="objetivo"></a>

## Objetivo y contenidos

Esta práctica construye una tienda sencilla en la que el cliente ve el **stock disponible** de cada producto, escribe las cantidades que quiere comprar y, al pulsar el botón, el servidor **descuenta ese stock y lo guarda en disco**. El objetivo es trabajar con dos ideas que hasta ahora no había manejado juntas: un **mapa (`Map`) como modelo de datos** y la **persistencia del estado** de la aplicación en un fichero, de modo que el stock no se pierde al reiniciar el servidor.

El recorrido es el de siempre en Spring MVC: un controlador prepara el modelo, una plantilla Thymeleaf lo pinta, el formulario devuelve los datos por POST y el controlador vuelve a pintar la página con el stock ya actualizado.

<div class="spec">

| Pieza | Detalle |
|---|---|
| Proyecto | `D4-UD3-Carrito-de-la-compra` (`PROYECTOS/D4-UD3-Carrito-de-la-compra`) |
| Controlador | `CarritoController` (`GET /tienda`, `POST /tienda`) |
| Modelo | `Producto` · repositorios `RepositorioStock` y `RepositorioStockEnTxt` |
| Vista | `templates/tienda.html` |
| Persistencia | `stock.data` (serialización binaria) y `stock.txt` (texto `clave:valor`) |
| Novedades | `Map<String,Integer>` como modelo · `@RequestParam Map<String,String>` · serialización de Java · `@SessionAttributes` |

</div>

<a id="estructura"></a>

## 1. Estructura del proyecto

Proyecto Gradle con Spring Boot 4, Java 21, Spring Web MVC y Thymeleaf. Las dependencias relevantes del `build.gradle` son:

```gradle
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	testImplementation 'org.springframework.boot:spring-boot-starter-thymeleaf-test'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

Y el árbol de fuentes queda así:

```text
D4-UD3-Carrito-de-la-compra/
├── build.gradle
├── stock.data                     ← stock persistido (serialización binaria)
├── stock.txt                      ← versión en texto (todavía vacío)
└── src/
    ├── main/
    │   ├── java/Ruvik/D4_UD3/Carrito/de/la/compra/
    │   │   ├── D4Ud3CarritoDeLaCompraApplication.java
    │   │   ├── controller/CarritoController.java
    │   │   ├── model/Producto.java
    │   │   └── repository/
    │   │       ├── RepositorioStock.java
    │   │       └── RepositorioStockEnTxt.java
    │   └── resources/
    │       ├── application.properties
    │       └── templates/tienda.html
    └── test/java/.../D4Ud3CarritoDeLaCompraApplicationTests.java
```

La clase de arranque es la habitual, generada por Spring Initializr:

```java
package Ruvik.D4_UD3.Carrito.de.la.compra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class D4Ud3CarritoDeLaCompraApplication {

	public static void main(String[] args) {
		SpringApplication.run(D4Ud3CarritoDeLaCompraApplication.class, args);
	}

}
```

Y la configuración es mínima, porque no hace falta nada más para este ejercicio:

```properties
spring.application.name=D4-UD3-Carrito-de-la-compra
```

<div class="note">

El nombre del paquete original —`Ruvik.D4-UD3 Carrito de la compra`— no es válido en Java por los guiones y los espacios, así que el proyecto usa en su lugar `Ruvik.D4_UD3.Carrito.de.la.compra`. Es el aviso que recoge el `HELP.md` generado por Initializr.

</div>

<a id="modelo"></a>

## 2. El modelo: `Producto`

El objeto de dominio de la práctica es una clase `Producto` con sus cuatro atributos, constructor por defecto, *getters* y *setters*, más un `toString()` legible para las trazas por consola:

```java
package Ruvik.D4_UD3.Carrito.de.la.compra.model;

public class Producto {
    private int id;
    private String nombre;
    private double precio;
    private int stock;

    public Producto() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Producto{");
        sb.append("id=").append(id);
        sb.append(", nombre='").append(nombre).append('\'');
        sb.append(", precio=").append(precio);
        sb.append(", stock=").append(stock);
        sb.append('}');
        return sb.toString();
    }
}
```

<div class="warning">

**Honestidad sobre el estado actual:** en la versión entregada, `CarritoController` hace el `import` de `Producto` pero todavía no lo utiliza: el modelo real que circula entre controlador y vista es un `Map<String, Integer>` (nombre → stock). La clase está preparada para dar el siguiente paso — modelar el pedido como objetos con precio, cantidades y total — y esa es una de las partes que dejé pendientes (ver §10).

</div>

<a id="repositorio"></a>

## 3. El repositorio de stock

En lugar de guardar el stock en el propio controlador, la práctica lo separa en una clase de repositorio que se encarga de **cargar el mapa al arrancar y guardarlo tras cada cambio**. Ambas variantes mantienen un `Map<String, Integer>`, donde la clave es el nombre del producto y el valor su stock:

```java
protected Map<String, Integer> stock;
```

Al ser un `Map`, **no admite claves repetidas**: dos entradas con el mismo nombre se pisarían entre sí, lo que es justo lo que se quiere para un inventario.

<a id="serializacion"></a>

### Serialización binaria: `RepositorioStock`

Es la versión que usa el controlador. Persiste el mapa completo con la **serialización de Java** (`ObjectOutputStream` / `ObjectInputStream`) en el fichero `stock.data`:

```java
package Ruvik.D4_UD3.Carrito.de.la.compra.repository;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

/*
 Ejemplo de clase para mantener un mapa de productos, cargarlo de disco en el constructor
 y guardar en disco tras cada cambio.

 De esta manera vuestro controlador puede definir una variable global repositorioStock

 Al ser un mapa no permite repetidos
*/

public class RepositorioStock {
	protected Map<String, Integer> stock;
	protected final static String RUTA_FICHERO = "stock.data";

	public RepositorioStock() {
		super();
		stock = load();
	}

	public Map<String,Integer> load() {
		// TRAZA PARA SABER DÓNDE RESUELVE LA RUTA RELATIVA:
        // System.out.println((new File(RUTA_FICHERO)).getAbsolutePath());
		// intentamos leer el mapa del archivo, si no podemos quedará vacío
		try (
			ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(RUTA_FICHERO))
		) {
			return (HashMap<String, Integer>) entrada.readObject();
		} catch (ClassNotFoundException | IOException e) {
			System.err.println("Problema leyendo archivo " + RUTA_FICHERO);
             return new HashMap<String,Integer>();
		}
       
	}

	public boolean save() {
		try (
				ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(RUTA_FICHERO))
		) {
			salida.writeObject(stock);
		} catch (IOException e1) {
			System.err.println("ERROR GUARDANDO STOCK");
			return false;
		}
		return true;
	}

	public Map<String, Integer> getAll() {
		return stock;
	}

	public Integer getOne(String producto) {
		return stock.get(producto);
	}

	public void add(String producto, Integer cantidad) {
		stock.put(producto, cantidad);
		save();
	}

	public void del(String producto) {
	        stock.remove(producto);
	    	save();
		}

	public void modify(String producto, Integer cantidad) {
			stock.put(producto, cantidad);
	    	save();
		}
}
```

Ideas clave de esta clase:

| Método | Qué hace |
|---|---|
| `RepositorioStock()` | El constructor llama a `load()`: el mapa está listo en cuanto se crea el objeto |
| `load()` | Intenta leer `stock.data`; si el fichero no existe o está corrupto, **no lanza excepción**: devuelve un `HashMap` vacío y la tienda se inicializará después |
| `save()` | Escribe el mapa entero con `writeObject`; devuelve `true`/`false` según haya podido |
| `getAll()` / `getOne()` | Lectura del mapa completo o de un producto (`null` si no existe) |
| `add()` / `del()` / `modify()` | Modifican el mapa **y guardan a disco inmediatamente** |

El uso de *try-with-resources* (`try ( ... )`) garantiza que los flujos se cierren solos, incluso si algo falla: no hay que recordar el `close()`.

Conviene notar que `save()` usa `FileOutputStream` **sin** `append`, es decir, **sobrescribe el fichero completo** en cada guardado. Para un mapa pequeño es la solución más simple; con inventarios grandes sería mejor guardar solo los cambios.

<a id="texto"></a>

### Alternativa en texto: `RepositorioStockEnTxt`

La segunda variante hace exactamente lo mismo, pero el fichero es **legible por una persona**: una línea por producto con el formato `nombre:cantidad`. Se puede abrir con el Bloc de notas y ver el inventario sin herramientas especiales:

```java
package Ruvik.D4_UD3.Carrito.de.la.compra.repository;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class RepositorioStockEnTxt {
	protected Map<String, Integer> stock;
	protected final static String RUTA_FICHERO = "stock.txt";

	public RepositorioStockEnTxt() {
		super();
		stock = load();
	}

	public Map<String,Integer> load() {
		Map<String,Integer> res = new HashMap<String,Integer>();
		try (
			BufferedReader entrada = new BufferedReader(new FileReader(RUTA_FICHERO))
		) {
			String línea;
			while ( (línea=entrada.readLine())!=null) {
				String[] campos = línea.split(":");
				if (campos.length>1) res.put(campos[0],Integer.parseInt(campos[1]));
				else System.err.println("Error leída línea no válida " + línea);
			}
		} catch (FileNotFoundException e) {
			System.err.println("Problema no existe archivo " + RUTA_FICHERO);
		} catch (IOException e) {
			System.err.println("Problema leyendo archivo " + RUTA_FICHERO);
		}
		return res;
	}

	public boolean save() {
		try (
				PrintWriter salida = new PrintWriter(new FileWriter(RUTA_FICHERO))
		) {
			for (Map.Entry valor : stock.entrySet()) {
				salida.printf("%s:%d\n",valor.getKey(),valor.getValue());
			}
		} catch (IOException e1) {
			System.err.println("ERROR GUARDANDO STOCK");
			return false;
		}
		return true;
	}

	public Map<String, Integer> getAll() {
		return stock;
	}

	public Integer getOne(String producto) {
		return stock.get(producto);
	}

	public void add(String producto, Integer cantidad) {
		stock.put(producto, cantidad);
		save();
	}

	public void del(String producto) {
	        stock.remove(producto);
	    	save();
		}

	public void modify(String producto, Integer cantidad) {
			stock.put(producto, cantidad);
	    	save();
		}

	// Prueba de concepto para ejecutar desde Eclipse o Visual Studio Code
	public static void main(String[] args) {
		RepositorioStockEnTxt repo = new RepositorioStockEnTxt();
		System.out.println(repo.getAll());
	}
}
```

Las diferencias con la versión binaria se concentran en `load()` y `save()`; la API pública (`getAll`, `add`, `modify`…) es idéntica, lo que permite sustituir una por otra sin tocar el controlador:

| Aspecto | `RepositorioStock` (binario) | `RepositorioStockEnTxt` (texto) |
|---|---|---|
| Fichero | `stock.data` | `stock.txt` |
| Formato | Bytes serializados por Java | Líneas `nombre:cantidad` |
| ¿Se puede leer a mano? | No | Sí |
| Lectura | `ObjectInputStream.readObject()` + *cast* a `HashMap` | `BufferedReader.readLine()` + `split(":")` |
| Escritura | `writeObject(mapa)` | Bucle `printf("%s:%d\n", ...)` |
| Robustez | Si falta el fichero, devuelve mapa vacío | Además avisa si una línea no tiene dos campos |
| En la práctica | **En uso** por el controlador | Variante de prueba con su propio `main()` |

<div class="note">

En la práctica, `RepositorioStockEnTxt` es una **prueba de concepto**: incluye su propio `main()` para poder ejecutarla de forma aislada desde el IDE y comprobar cómo se lee y se escribe el fichero de texto, sin arrancar Spring. El controlador trabaja con `RepositorioStock`.

</div>

<a id="controlador"></a>

## 4. El controlador

`CarritoController` es el centro de la práctica. Gestiona las dos caras de la misma URL (`GET` y `POST` de `/tienda`), monta el repositorio y pone el mapa de productos en el modelo para que Thymeleaf lo pinte:

```java
package Ruvik.D4_UD3.Carrito.de.la.compra.controller;

import Ruvik.D4_UD3.Carrito.de.la.compra.model.Producto;
import Ruvik.D4_UD3.Carrito.de.la.compra.repository.RepositorioStock;
import Ruvik.D4_UD3.Carrito.de.la.compra.repository.RepositorioStockEnTxt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.List;
import java.util.Map;

@Controller
@SessionAttributes
public class CarritoController {
    static RepositorioStock repositorioStock;

    public CarritoController() {
        this.repositorioStock = new RepositorioStock();
    }

    @GetMapping("/tienda")
    public String mostrarTienda(Model model) {
        System.out.println(repositorioStock.getAll());
        if (repositorioStock.getAll().isEmpty()) {
            inicializarRepositorioStock();
        }
        model.addAttribute("producto", repositorioStock.getAll());
        return "tienda";
    }

    @PostMapping("/tienda")
    public String procesarTienda(@RequestParam Map<String, String> parametros,
                                 Model modelo) {
        parametros.forEach((clave,valor) -> {
            if(clave.startsWith("cantidad_")) {
                String nombre = clave.substring("cantidad_".length());
                int cantidad = (valor == null || valor.isBlank()) ? 0 : Integer.parseInt(valor);
                Integer stockActual = repositorioStock.getOne(nombre);
                if(stockActual != null) {
                    int pedida = Math.max(cantidad,0);
                    int aDescontar = Math.min(pedida,stockActual);
                    repositorioStock.modify(nombre,stockActual-aDescontar);
                }
            }
        });
        modelo.addAttribute("producto", repositorioStock.getAll());
        return"tienda";
    }
    private void inicializarRepositorioStock() {
        repositorioStock.add("Hamburgesa de MOA", 100);
        repositorioStock.add("Bistec de Gúta", 50);
        repositorioStock.add("Carne de Bestia Espina", 41);
        repositorioStock.add("crustáceos de Balaho", 12);
        repositorioStock.save();
    }
}
```

<a id="get-tienda"></a>

### GET /tienda · mostrar la tienda

El flujo del `GET` es:

1. Se crea el repositorio (una sola vez, en el constructor), que **carga `stock.data` de disco**.
2. Si el mapa llega **vacío** (primera ejecución, o fichero borrado), `inicializarRepositorioStock()` siembra el inventario con cuatro productos y guarda el fichero.
3. Se pone el mapa completo en el modelo con la clave `"producto"`.
4. Se devuelve la vista `tienda`.

```java
@GetMapping("/tienda")
public String mostrarTienda(Model model) {
    System.out.println(repositorioStock.getAll());
    if (repositorioStock.getAll().isEmpty()) {
        inicializarRepositorioStock();
    }
    model.addAttribute("producto", repositorioStock.getAll());
    return "tienda";
}
```

El `System.out.println` es una traza de depuración: en consola se ve el mapa tal cual está en ese momento. El catálogo inicial es temático (el universo de Halo) y así queda guardado en `stock.data`:

```java
private void inicializarRepositorioStock() {
    repositorioStock.add("Hamburgesa de MOA", 100);
    repositorioStock.add("Bistec de Gúta", 50);
    repositorioStock.add("Carne de Bestia Espina", 41);
    repositorioStock.add("crustáceos de Balaho", 12);
    repositorioStock.save();
}
```

<a id="post-tienda"></a>

### POST /tienda · procesar la compra

Aquí está lo más interesante de la práctica. En lugar de declarar un parámetro por cada producto —algo imposible cuando no se sabe de antemano cuántos habrá—, el controlador recibe **todos los parámetros de la petición en un solo `Map<String, String>`**:

```java
@PostMapping("/tienda")
public String procesarTienda(@RequestParam Map<String, String> parametros,
                             Model modelo) {
    parametros.forEach((clave, valor) -> {
        if (clave.startsWith("cantidad_")) {
            String nombre = clave.substring("cantidad_".length());
            int cantidad = (valor == null || valor.isBlank()) ? 0 : Integer.parseInt(valor);
            Integer stockActual = repositorioStock.getOne(nombre);
            if (stockActual != null) {
                int pedida = Math.max(cantidad, 0);
                int aDescontar = Math.min(pedida, stockActual);
                repositorioStock.modify(nombre, stockActual - aDescontar);
            }
        }
    });
    modelo.addAttribute("producto", repositorioStock.getAll());
    return "tienda";
}
```

Paso a paso:

1. **Filtrado por prefijo.** El formulario envía claves con la forma `cantidad_NombreDelProducto`. Solo se procesan las que empiezan por `cantidad_`; cualquier otro parámetro (por ejemplo los que añade Spring) se ignora.
2. **Recuperación del nombre.** `clave.substring("cantidad_".length())` recorta el prefijo y deja solo el nombre del producto.
3. **Conversión robusta.** Si el valor es `null` o está en blanco (el cliente dejó el campo vacío), la cantidad es `0`. Si no, se convierte con `Integer.parseInt`.
4. **Límites de stock.** Se leen dos números con dos funciones de `Math` muy útiles:
   - `Math.max(cantidad, 0)` → nunca se pide una cantidad negativa (evita que alguien *aumente* el stock pidiendo `-5`).
   - `Math.min(pedida, stockActual)` → nunca se descuenta más de lo que hay (evita stock negativo).
5. **Persistencia.** `modify()` actualiza el mapa **y escribe el fichero** en la misma llamada.
6. **Vuelta a la vista.** Se vuelve a poner el mapa actualizado en el modelo y se devuelve `tienda`, que ahora pinta los stocks ya descontados.

<div class="warning">

Al devolver directamente `"tienda"` en lugar de hacer `redirect:/tienda`, el resultado del POST **no tiene URL propia**: si el usuario pulsa F5, el navegador reenvía el formulario y se descontaría el stock otra vez. Es el clásico patrón **POST-Redirect-GET (PRG)** que no he aplicado aquí y que corregiría con `return "redirect:/tienda";`.

</div>

<a id="plantilla"></a>

## 5. La plantilla `tienda.html`

La vista es deliberadamente mínima: un título, un formulario `POST` a `/tienda` y una lista generada con `th:each` sobre el mapa de productos:

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>TIENDA</title>
</head>
<body>
    <h1>TIENDA MAS HAYA DEL BORDE GALACTICO</h1>

    <form method="post" th:action="@{/tienda}">
        <ul>
            <li th:each="p : ${producto}">
                <span th:text="${p.key}"></span> (stock: <span th:text="${p.value}"></span>)
                <input th:name="'cantidad_' + ${p.key}" type="number" min="0">
            </li>

        </ul>

        <button type="submit">COMPRAR</button>
    </form>
</body>
</html>
```

Cada línea de la lista es una iteración sobre el mapa (`p` es una entrada `clave → valor`):

| Expresión | Resultado |
|---|---|
| `th:each="p : ${producto}"` | Recorre todas las entradas del mapa que preparó el controlador |
| `${p.key}` | El nombre del producto |
| `${p.value}` | Su stock actual |
| `th:name="'cantidad_' + ${p.key}"` | **Construye el nombre del campo**, p. ej. `cantidad_Hamburgesa de MOA` — es el contrato con el controlador |
| `type="number" min="0"` | El navegador ya impide cantidades negativas (la segunda barrera, junto a `Math.max`) |

Ese `th:name` concatenado es la pieza de unión de toda la práctica: la plantilla **inventa dinámicamente** los nombres de parámetro y el controlador **los reconstruye** con `startsWith("cantidad_")` y `substring(...)`. Si se cambia el prefijo en un sitio, hay que cambiarlo en el otro.

<a id="recorrido"></a>

## 6. El recorrido completo de una compra

```text
Navegador                      Controlador                     Disco
────────                       ───────────                     ────
GET /tienda  ──────────────►  mostrarTienda()
                              ├─ repositorio.load()  ────────►  stock.data (HashMap)
                              ├─ ¿mapa vacío? → sembrar inventario y save()
                              └─ model: producto = mapa
                ◄──────────  vista tienda.html (lista + inputs)

POST /tienda (cantidad_X=3) ► procesarTienda()
  cantidad_Hamburgesa=3        ├─ filtra claves "cantidad_*"
  cantidad_Bistec=0            ├─ descuenta con max/min
  ...                          ├─ modify() → save()  ────────►  stock.data (actualizado)
                              └─ model: producto = mapa nuevo
                ◄──────────  tienda.html con el stock ya descontado
```

Y en consola se ve el mapa antes y después de cada operación, gracias al `System.out.println` del `GET`.

<a id="sesion"></a>

## 7. La sesión: `@SessionAttributes`

El controlador lleva la anotación en la clase:

```java
@Controller
@SessionAttributes
public class CarritoController {
```

`@SessionAttributes` indica a Spring que los atributos que indique se guardan en la **sesión HTTP** y no solo en el modelo de una petición concreta. En esta versión está declarada **sin valores**, es decir, todavía no se está usando activamente: el estado compartido entre peticiones lo resuelve por otro lado el repositorio, que tiene el mapa en memoria y lo escribe a disco. Es el sitio donde encajaría el carrito propiamente dicho (los artículos que *yo* voy añadiendo antes de pagar), tal como vimos con `HttpSession` y `@SessionAttributes` en D1-UD3.

<a id="ejecucion"></a>

## 8. Cómo ejecutar la práctica

Desde la carpeta del proyecto, con el wrapper de Gradle:

```powershell
.\gradlew bootRun
```

Y en el navegador:

```text
http://localhost:8080/tienda
```

Comprobaciones que hice:

1. **Primera visita:** aparecen los cuatro productos con su stock inicial; en la raíz del proyecto se crea/actualiza `stock.data`.
2. **Compra parcial:** pido 3 unidades de un producto con stock 100 y dejo el resto vacío → el stock pasa a 97 y los demás no cambian.
3. **Campo vacío:** no se descuenta nada (se interpreta como 0).
4. **Pedir más de lo que hay:** con stock 12, pedir 50 deja el stock en 0, nunca en negativo.
5. **Reiniciar el servidor:** el stock **se mantiene**, porque vino de `stock.data`.
6. **Borrar `stock.data` y recargar:** vuelve a aparecer el inventario inicial (el repositorio arranca vacío y el `GET` lo siembra).

Los tests automatizados son los que genera Initializr (`contextLoads()`), que comprueban que el contexto de Spring arranca sin errores:

```java
@Test
void contextLoads() {
}
```

<a id="dificultades"></a>

## 9. Dificultades encontradas y ayuda recibida

Esta es la parte que quiero dejar clara, porque la práctica me resultó difícil y prefiero explicarlo a no hacerlo.

**Lo que sí conseguí entender y hacer:**

- Montar el **mapa de stock** con su repositorio y ver por qué un `Map` no admite repetidos.
- La **persistencia**: cargar el mapa en el constructor y guardarlo tras cada cambio, primero con serialización binaria y luego con la versión de texto.
- El **procesamiento de la compra por POST**: recibir todos los parámetros en un `Map<String,String>`, filtrarlos por el prefijo `cantidad_` y descontar el stock con `Math.max` / `Math.min`. Esto fue lo que más me costó de depurar, porque hay que pensar que el nombre del producto «viaja» dentro del nombre del parámetro.
- Que el stock **cambia cada vez que se compra** y que el cambio llega al fichero, no solo a la pantalla.

**Lo que no llegué a completar del enunciado:**

- El **patrón Builder** para construir el mapa de productos: no lo apliqué, mi versión crea el inventario con llamadas directas a `add()` en `inicializarRepositorioStock()`.
- El **pedido como objeto** (el «pedido por procesar»): ahora mismo solo se descuenta stock; no hay un objeto `Pedido` con líneas, cantidades y total que procesar.
- El **apartado de administrador** (alta, baja y modificación de productos desde una interfaz propia): queda pendiente.

**Cómo pedí ayuda:** usé **Gemini** y **OpenCode** (asistente de código) para que me explicaran el enunciado y el código, pero intenté que no me hicieran el trabajo entero: leía lo que proponían, lo adaptaba a mi proyecto y lo probaba corriendo el servidor y mirando la consola. Donde no entendía algo —sobre todo el recorrido de los parámetros por POST— lo he dejado explicado arriba con detalle para que se vea que lo he terminado de asimilar.

<a id="resumen"></a>

## Resumen de conceptos

### Las dos caras de `/tienda`

| Aspecto | `GET /tienda` | `POST /tienda` |
|---|---|---|
| Método del controlador | `mostrarTienda` | `procesarTienda` |
| Parámetros | Ninguno | Todos, en un `Map<String,String>` |
| Qué hace | Carga/semeilla el stock y lo pone en el modelo | Descuenta lo pedido y guarda en disco |
| Devuelve | Vista `tienda` | Vista `tienda` con los datos actualizados |

### Piezas de la práctica

| Elemento | Papel |
|---|---|
| `Map<String,Integer>` | Modelo de datos: nombre del producto → stock; sin claves repetidas |
| `RepositorioStock` | Carga y guarda el mapa en `stock.data` (serialización de Java) |
| `RepositorioStockEnTxt` | Igual, pero en `stock.txt` con líneas `nombre:cantidad` |
| `ObjectInputStream` / `ObjectOutputStream` | Lectura y escritura del mapa serializado |
| `BufferedReader` / `PrintWriter` | Lectura y escritura del fichero de texto |
| `@RequestParam Map<String,String>` | Recibe **todos** los parámetros del formulario de golpe |
| `startsWith("cantidad_")` + `substring(...)` | Recupera el nombre del producto desde el nombre del parámetro |
| `Math.max` / `Math.min` | Evitan cantidades negativas y stock negativo |
| `th:each` sobre `${producto}` | Pinta una línea por entrada del mapa |
| `th:name="'cantidad_' + ${p.key}"` | Genera dinámicamente los nombres de campo del formulario |
| `@SessionAttributes` | Marca dónde encajaría el estado de sesión (todavía sin uso) |
| `try-with-resources` | Cierra los flujos de fichero automáticamente |

Ideas clave que me llevo de la práctica:

- El **repositorio** separa la persistencia de la lógica de negocio: el controlador solo pide y modifica, no sabe cómo se guarda.
- **`load()` nunca lanza excepción**: si falta el fichero, devuelve un mapa vacío y la aplicación sigue funcionando.
- Recibir un formulario **dinámico** (número de productos desconocido) se resuelve con un `Map` de parámetros, no con parámetros declarados uno a uno.
- El **nombre del parámetro transporta información**: `cantidad_Hamburgesa de MOA` es un pequeño protocolo acordado entre la plantilla y el controlador.
- La **seguridad de los datos** se defiende en capas: `min="0"` en el HTML y `Math.max`/`Math.min` en Java, porque el navegador no es de fiar.
- Guardar tras **cada** cambio (`modify()` → `save()`) hace el estado resistente a reinicios, a costa de reescribir el fichero entero.

<a id="repaso"></a>

## Preguntas de repaso

1. ¿Por qué se usa un `Map<String,Integer>` para el stock y no una lista de `Producto`? ¿Qué garantía da el mapa sobre las claves? *(El repositorio de stock)*
2. ¿Qué hace `load()` si `stock.data` no existe? ¿Por qué es importante que no lance una excepción? *(Serialización binaria)*
3. ¿En qué se diferencian `ObjectOutputStream` y `PrintWriter` al guardar? ¿Cuál de los dos ficheros se puede abrir con el Bloc de notas? *(Repositorios binario y de texto)*
4. ¿Por qué `save()` sobrescribe el fichero completo y no añade al final? ¿Qué problema tendría con un inventario enorme? *(Serialización binaria)*
5. ¿Qué recibe `procesarTienda` en su primer argumento y por qué no declara un parámetro por producto? *(POST /tienda)*
6. Explica el recorrido de la clave `cantidad_Bistec de Gúta` hasta convertirse en el nombre de producto. *(POST /tienda)*
7. ¿Qué papel juegan `Math.max(cantidad, 0)` y `Math.min(pedida, stockActual)`? ¿Qué pasa si no están? *(POST /tienda)*
8. ¿Cómo consigue la plantilla que cada campo se llame `cantidad_` más el nombre del producto? *(La plantilla)*
9. ¿Por qué el stock se mantiene al reiniciar el servidor? ¿Y por qué vuelve el inventario inicial si borramos `stock.data`? *(Recorrido completo)*
10. ¿Qué inconveniente tiene devolver `"tienda"` en el POST en lugar de un `redirect:`? *(POST /tienda)*
11. ¿Qué hace `@SessionAttributes` sin valores y por qué todavía no afecta al funcionamiento? *(La sesión)*
12. ¿Qué partes del enunciado quedaron pendientes y qué enfoque seguirías para implementar el objeto pedido con el patrón Builder? *(Dificultades)*

<a id="conclusion"></a>

## Conclusiones

Esta práctica me ha servido para coger soltura con el lado «con datos» de Spring MVC: un modelo que no es una lista de objetos sino un **mapa**, un repositorio que lo **persiste en disco** y un controlador que lo mueve entre los dos. El punto que más me costó —y del que más aprendí— fue el procesamiento por POST: recibir todos los parámetros de golpe en un `Map<String,String>`, filtrarlos por el prefijo `cantidad_` y recuperar el nombre del producto del propio nombre del parámetro. Cuando lo entendí, la pieza de la plantilla (`th:name="'cantidad_' + ${p.key}")`) encajó con él y quedó claro que forman un mismo protocolo.

También me ha resultado útil escribir la versión en texto del repositorio: comparar la serialización binaria con un bucle de `printf` me hizo ver que la persistencia es un problema con muchas soluciones y que lo importante es que la API del repositorio (`getAll`, `add`, `modify`) no cambie.

Me queda claro lo que falta: aplicar el **patrón Builder** para construir el mapa, modelar el **pedido** como objeto con sus líneas y total, y montar el **administrador** de la tienda. Son los siguientes pasos, y esta vez sé exactamente dónde encajan: en el modelo y en nuevos métodos del controlador, sin tocar el repositorio.

Sobre la ayuda de IA: la usé para entender, no para copiar. Donde no lo tenía claro lo he reproducido y explicado aquí con detalle, y he comprobado cada cambio ejecutando el servidor y mirando el stock antes y después de comprar.

<a id="recursos"></a>

## Recursos

- [Repositorio del proyecto en GitHub](https://github.com/KerinR432/DWES2)
- [Documentación de Spring: Passing Data to the View](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet/modelandview.html)
- [Documentación de Spring: `@SessionAttributes`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-sessionattributes.html)
- [Javadoc de `java.io.ObjectOutputStream`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/ObjectOutputStream.html)
- [Javadoc de `java.util.Map`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Map.html)
- Guía *Handling Form Submission* de Spring, enlazada desde el `HELP.md` del proyecto
- Gemini y OpenCode, como apoyo para entender el enunciado y depurar el procesamiento de parámetros por POST

<div class="endmark">
FIN DEL REGISTRO DE NAVEGACIÓN // D4 · UD3
</div>
