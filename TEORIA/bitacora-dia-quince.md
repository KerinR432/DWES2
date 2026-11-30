# DÍA QUINCE — ESTRUCTURAS DE DATOS: ARRAYS, LISTAS Y MAPAS (TABLAS HASH)

## Índice

1. [Resumen de la sesión](#resumen-de-la-sesión)
2. [Arrays: tamaño fijo y acceso directo O(1)](#arrays-tamaño-fijo-y-acceso-directo-o1)
3. [ArrayList: búsqueda lineal O(n)](#arraylist-búsqueda-lineal-on)
4. [Map / HashMap: acceso por clave O(1)](#map--hashmap-acceso-por-clave-o1)
5. [La tabla hash por dentro: buckets, hash y colisiones](#la-tabla-hash-por-dentro-buckets-hash-y-colisiones)
6. [El contrato `equals()` y `hashCode()`](#el-contrato-equals-y-hashcode)
7. [Ejemplo del proyecto: `Producto` como clave del carrito](#ejemplo-del-proyecto-producto-como-clave-del-carrito)
8. [Tabla comparativa: Array vs ArrayList vs HashMap](#tabla-comparativa-array-vs-arraylist-vs-hashmap)
9. [Colisiones y cómo las resuelve Java](#colisiones-y-cómo-las-resuelve-java)
10. [Buenas prácticas modernas](#buenas-prácticas-modernas)
11. [Comparación con las bitácoras anteriores](#comparación-con-las-bitácoras-anteriores)
12. [Chuleta de código](#chuleta-de-código)
13. [Pendientes y preguntas](#pendientes-y-preguntas)

---

## Resumen de la sesión

Hoy cambiamos de tema: dejamos un momento la web (controladores, sesiones, seguridad) y miramos **por dentro** las estructuras de datos que usamos todos los días sin pensar: `Array`, `ArrayList` y `Map`/`HashMap`.

La libreta original de este día era muy corta y decía, literalmente:

> «Un array tiene una posición de tamaño fijo, se ve que el acceso es directo y no se tiene que recorrer. En un Mapa es igual, es constante el acceso.»
>
> «Para buscar en ArrayList es recorrer una lista y tiene una complejidad O(n). Por eso existen los mapas: el tiempo de acceso es O(1).»
>
> «En cada fila tiene un tamaño fijo y tiene Clave y Value»
>
> ```text
> | FRESA   | 1 |
> | LIMON   | 3 |
> |         |   |
> | PLATANO | 5 |
> ```
>
> «Transforma el número de 0 a 1000 mediante hash: o sumar el código de las letras, sacar un número y restringirlo a ese valor. Y con una operación sabe dónde está. Gracias a esto ayuda a no recorrer una tabla entera, sino ir directo al elemento.»

La intuición es **correcta y muy buena**: un `HashMap` es, en el fondo, un **array de cubos (buckets)** al que se le añade una **función hash** que convierte la clave en un índice. Eso es lo que permite el acceso en O(1).

Lo que vimos (y lo que aquí se deja ordenado y ampliado):

- Por qué un **array** tiene acceso directo O(1) y qué limitación tiene (tamaño fijo).
- Por qué un **ArrayList** busca en O(n) y cuándo eso es un problema.
- Qué es un **Map** y por qué su acceso es O(1) de media.
- Cómo funciona una **tabla hash** por dentro: buckets, función hash, colisiones.
- El **contrato** entre `equals()` y `hashCode()` y por qué romperlo rompe el `HashMap`.
- Cómo se aplica todo esto en nuestro proyecto `Carrito-compra-gemini` (el `Producto` como clave).
- Buenas prácticas modernas: `LinkedHashMap`, `TreeMap`, `ConcurrentHashMap`, `Map.of`, streams.

> 💡 **Idea clave del día:** un `HashMap` **no es magia**: es un array de cubos + una función hash. La clave no se busca; se **calcula** dónde está. Por eso es O(1)… casi siempre.

> 🧒 **Explícamelo como si tuviera 8 años:** imagina un armario con 1000 cajones numerados del 0 al 999. Si te digo «dame la fresa», en un armario normal tendrías que abrir cajón por cajón hasta encontrarla (eso es O(n)). En un armario con «hash», la fresa **lleva su número escrito en la etiqueta**: lees la etiqueta (la clave), haces una cuenta rápida (el hash) y vas directo al cajón. Ese cajón es el *bucket*. La cuenta es tan rápida que da igual que haya 3 cosas o 3 millones: siempre vas directo.

---

## Arrays: tamaño fijo y acceso directo O(1)

Un **array** en Java es una estructura de tamaño **fijo** que se crea con un número concreto de posiciones:

```java
int[] numeros = new int[5];          // 5 posiciones, todas a 0
String[] frutas = {"fresa", "limon", "platano"};  // 3 posiciones
```

### Por qué el acceso es O(1)

Las posiciones de un array se guardan **contiguas en memoria**. Si el array empieza en la dirección `D` y cada elemento ocupa `S` bytes, la posición `i` está en `D + i * S`. **Una sola operación aritmética** y ya sabes dónde está el dato: no hay que recorrer nada.

```text
Memoria:  [ D ] [D+S] [D+2S] [D+3S] [D+4S]
Índice:     0      1       2       3       4
```

Por eso se dice que el acceso a un array es **O(1)** (tiempo constante): tarda lo mismo accediendo a la posición 0 que a la posición 1000.

### La limitación: tamaño fijo

El precio de esa velocidad es que el tamaño se decide **al crearlo** y no cambia:

```java
int[] a = new int[3];
a[3] = 99;   // ❌ ArrayIndexOutOfBoundsException
```

Si necesitas más espacio, hay que crear un array nuevo más grande y copiar los datos. Eso es exactamente lo que hace `ArrayList` por ti por debajo.

> 📌 En los apuntes originales puse «posición de tamaño fijo». Lo que quería decir es que **el array tiene un número fijo de posiciones** y que cada posición da acceso directo al dato. La frase correcta sería: «un array tiene un tamaño fijo y el acceso a cualquier posición es directo (O(1))».

---

## ArrayList: búsqueda lineal O(n)

`ArrayList` es un array **redimensionable** que crece solo cuando se llena. Sigue teniendo acceso directo por índice (`get(i)` es O(1)), pero **buscar un elemento por su valor** obliga a recorrer la lista de principio a fin:

```java
List<String> frutas = new ArrayList<>(List.of("fresa", "limon", "platano"));
boolean tiene = frutas.contains("platano");   // recorre hasta encontrarlo
int pos = frutas.indexOf("platano");          // igual, recorre
```

En el peor caso (el elemento está al final o no está), se recorren **todos** los elementos: **O(n)**. Si la lista tiene 1 elemento, 1 paso; si tiene 1 millón, hasta 1 millón de pasos.

### Cuándo es un problema

- Búsquedas frecuentes sobre colecciones grandes.
- Comprobar «¿ya existe este usuario?» en un bucle.
- Buscar por una clave (nombre, id, email) dentro de una lista de objetos.

### La alternativa ingenua: lista de pares clave-valor

Se podría hacer una lista de objetos `{clave, valor}` y buscar recorriendo. Pero eso sigue siendo O(n). La idea del `Map` es **no buscar**: calcular dónde está.

> 🧒 **Explícamelo como si tuviera 8 años:** una `ArrayList` es como una fila de niños en el patio. Para saber si «María» está en la fila, miras uno por uno. Si la fila tiene 3 niños, rápido; si tiene 300, tardas. Un `Map` es como un armario con cajones numerados: le preguntas a la etiqueta dónde va María y vas directo.

---

## Map / HashMap: acceso por clave O(1)

Un `Map<K, V>` es una colección de **pares clave-valor**: a cada clave le corresponde un valor. La clave debe ser **única**; el valor puede repetirse.

```java
Map<String, Integer> frutas = new HashMap<>();
frutas.put("FRESA", 1);
frutas.put("LIMON", 3);
frutas.put("PLATANO", 5);

int cantidad = frutas.get("LIMON");   // 3, sin recorrer nada
boolean existe = frutas.containsKey("FRESA");  // true
```

Operaciones típicas y su coste **medio**:

| Operación | Coste medio | Por qué |
| --- | --- | --- |
| `put(clave, valor)` | O(1) | Se calcula el cubo y se guarda |
| `get(clave)` | O(1) | Se calcula el cubo y se lee |
| `containsKey(clave)` | O(1) | Igual que `get` |
| `remove(clave)` | O(1) | Se calcula el cubo y se borra |
| Recorrer todo (`entrySet`) | O(n) | Hay que visitar todos los elementos |

> ⚠️ El O(1) es el **caso medio**. En el peor caso (todas las claves colisionan) puede degradarse a O(n). Más abajo se explica por qué casi nunca pasa.

### La estructura visual (la de la libreta)

Cada fila tiene un índice (el *bucket*) y guarda una clave y su valor. Algunas filas están vacías:

```text
Índice (bucket)   Clave      Valor
────────────────────────────────────
0                 FRESA      1
1                 LIMON      3
2                 (vacío)
3                 PLATANO    5
...
999               (vacío)
```

El índice **no** lo elige el programador: lo calcula el `HashMap` a partir de la clave mediante la función **hash**. Por eso no hay que recorrer la tabla: con la clave se sabe el índice directamente.

---

## La tabla hash por dentro: buckets, hash y colisiones

Un `HashMap` es, internamente, un **array de cubos (buckets)**. Cada cubo puede guardar una o varias entradas (clave-valor). El tamaño inicial por defecto es **16** (potencia de 2).

### Paso 1: calcular el hash de la clave

```java
int h = clave.hashCode();   // número entero (puede ser negativo y muy grande)
```

`hashCode()` es un método de `Object`. Para `String`, Java suma los códigos de los caracteres con una fórmula. Para un `int`, es el propio número. Para un objeto propio, **tú decides** qué campos entran en el hash.

### Paso 2: restringir el hash al tamaño del array

El hash puede ser enorme (hasta ~2.000 millones). Hay que **restringirlo** al número de cubos disponibles (por ejemplo 0..15). Se hace con una operación de bits (o módulo):

```text
índice = hash & (capacidad - 1)     // si capacidad es potencia de 2
```

Eso es exactamente lo que la libreta intuía: «transforma el número de 0 a 1000 mediante hash… y restringirlo a ese valor». En Java el rango es 0..(capacidad-1), no 0..1000, pero la idea es idéntica: **de un número grande se obtiene un índice pequeño y válido**.

### Paso 3: ir al cubo e insertar / leer

```text
clave "LIMON"
   │
   ▼
hashCode()  →  75638941
   │
   ▼
restringir  →  índice 3   (75638941 & 15)
   │
   ▼
cubo[3]     →  guarda { "LIMON" -> 3 }
```

### Diagrama completo

```text
HashMap (capacidad 16)
┌─────┬──────────────────────────────┐
│  0  │                              │
│  1  │                              │
│  2  │  { "FRESA" -> 1 }            │
│  3  │  { "LIMON" -> 3 }            │
│  4  │                              │
│ ... │                              │
│  7  │  { "PLATANO" -> 5 }          │
│ ... │                              │
│ 15  │                              │
└─────┴──────────────────────────────┘
```

> 💡 **Idea clave:** el `HashMap` no busca la clave; **calcula** en qué cubo debería estar y va directo. Por eso es O(1) de media.

### ¿Y si dos claves caen en el mismo cubo?

Eso es una **colisión**. Se resuelve guardando **varias entradas encadenadas** en ese cubo (una lista enlazada, y desde Java 8, un árbol si hay muchas). Más abajo.

> 🧒 **Explícamelo como si tuviera 8 años:** el hash es como una **máquina que convierte un nombre en un número de cajón**. «Fresa» → máquina → cajón 2. «Limón» → máquina → cajón 3. Si dos nombres dan el mismo cajón (colisión), se ponen **en fila dentro del mismo cajón**. Por eso casi siempre vas directo, y solo a veces hay que mirar 2 o 3 cosas en el mismo cajón.

---

## El contrato `equals()` y `hashCode()`

Para que un `HashMap` funcione, la clave debe cumplir un **contrato** entre dos métodos de `Object`:

1. **Si `a.equals(b)` es `true`, entonces `a.hashCode() == b.hashCode()`** (obligatorio).
2. Si dos objetos tienen el mismo `hashCode`, **no** tienen por qué ser iguales (colisión legítima).

La regla práctica: **campos iguales ⇒ hash igual**. Si sobrescribes `equals()` para comparar por `id`, **debes** sobrescribir `hashCode()` usando los mismos campos.

### Ejemplo correcto

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Producto p = (Producto) o;
    return Objects.equals(id, p.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);   // mismos campos que equals
}
```

### Lo que rompe todo

```java
// ❌ equals por id, pero hashCode por defecto (dirección de memoria)
@Override
public boolean equals(Object o) { ... por id ... }
// hashCode() no sobrescrito
```

Consecuencia: dos `Producto` con el mismo `id` son `equals` pero tienen hash distinto → caen en cubos distintos → el `HashMap` los trata como claves distintas → **duplicados en el carrito**. Ese es el bug clásico.

> ⚠️ **Regla de oro:** cada vez que sobrescribas `equals()`, sobrescribe `hashCode()` con los mismos campos. Y viceversa. En IntelliJ: *Generate → equals() and hashCode()*.

> 💡 **Nota para el examen:** `String`, `Integer`, `Long`, etc. ya implementan bien el contrato. El problema solo aparece con clases propias (POJOs) usadas como clave.

---

## Ejemplo del proyecto: `Producto` como clave del carrito

En `PROYECTOS/Carrito-compra-gemini` el carrito es un `Map<Producto, Integer>` (producto → cantidad). Por eso `Producto` **debe** implementar bien `equals()` y `hashCode()`.

```java
public class Producto {
    private Long id;
    private String nombre;
    private double precio;

    // constructor, getters...

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Producto producto = (Producto) o;
        return Objects.equals(id, producto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
```

### Por qué se compara solo por `id`

Dos productos con el mismo `id` son **el mismo producto**, aunque el nombre o el precio difieran (por ejemplo, si se actualizó el catálogo). Comparar por `id` evita líneas duplicadas en el carrito: al añadir el mismo producto dos veces, `getOrDefault(producto, 0)` encuentra la entrada existente y suma la cantidad.

```java
int cantidadActual = carrito.getOrDefault(productoSeleccionado, 0);
carrito.put(productoSeleccionado, cantidadActual + 1);
```

Si `equals`/`hashCode` estuvieran mal, `getOrDefault` devolvería siempre 0 y el carrito tendría una línea por cada clic en «Añadir».

> 🔗 Esto conecta con el **día 13**: allí el carrito era `Map<Producto, Integer>` y se mencionaba la importancia de `equals`/`hashCode`. Hoy se entiende **por qué** era importante: sin el contrato correcto, el `HashMap` no encuentra la clave.

> 📌 En el proyecto `ejemplos/dominio/Producto.java` se puede revisar si implementa el contrato correctamente. Es un buen ejercicio de auditoría.

---

## Tabla comparativa: Array vs ArrayList vs HashMap

| Aspecto | `Array` | `ArrayList` | `HashMap` |
| --- | --- | --- | --- |
| Tamaño | Fijo | Dinámico | Dinámico |
| Acceso por índice | O(1) | O(1) | No aplica (acceso por clave) |
| Búsqueda por valor | O(n) | O(n) | O(1) medio |
| Inserción al final | O(1) (si hay hueco) | O(1) amortizado | O(1) medio |
| Inserción en medio | O(n) | O(n) | O(1) medio |
| Orden | Por índice | Por índice de inserción | **Sin orden** (salvo `LinkedHashMap`) |
| Claves duplicadas | N/A | N/A | No (la última sobrescribe) |
| Memoria | Mínima | Más que array | Más que lista (buckets + nodos) |
| Cuándo usarlo | Tamaño conocido, rendimiento crítico | Lista ordenada, acceso por índice | Búsqueda por clave, diccionario, caché |

> 💡 **Regla mental:** si vas a **buscar** por algo que no es la posición, usa `Map`. Si vas a **recorrer en orden**, usa `List`. Si el tamaño es fijo y conocido, usa array.

---

## Colisiones y cómo las resuelve Java

Una colisión ocurre cuando dos claves distintas producen el mismo índice. No es un error: es inevitable (hay infinitas claves y finitos cubos).

### Resolución: encadenamiento (chaining)

Cada cubo guarda una **lista** de entradas. Al buscar, se va al cubo y se recorre la lista comparando con `equals()`:

```text
cubo[3]:  ("LIMON"->3) -> ("CEREZA"->2) -> null
```

- Inserción: se añade al final de la lista del cubo.
- Búsqueda: se recorre la lista comparando claves con `equals()`.

### Optimización de Java 8+: de lista a árbol

Si un cubo acumula **más de 8 entradas** (y la tabla tiene al menos 64 cubos), Java convierte la lista enlazada en un **árbol rojo-negro** (búsqueda O(log n) en lugar de O(n)). Esto protege contra ataques de colisión maliciosa (hash flooding).

### Rehashing (redimensionado)

Cuando el `HashMap` se llena (por defecto al **75%** de capacidad, factor de carga `0.75`), se crea un array **del doble de tamaño** y se reubican todas las entradas (rehash). Es costoso (O(n)), pero ocurre pocas veces y se amortiza.

```java
Map<String, Integer> m = new HashMap<>(16, 0.75f);  // capacidad inicial 16
```

> ⚠️ Si sabes cuántos elementos va a tener el mapa, inicialízalo con esa capacidad para evitar rehashings: `new HashMap<>(1000)`.

---

## Buenas prácticas modernas

### Elegir la implementación adecuada

| Necesidad | Implementación |
| --- | --- |
| Mapa general, sin orden | `HashMap` |
| Mapa que recuerda el orden de inserción | `LinkedHashMap` |
| Mapa ordenado por clave (natural o `Comparator`) | `TreeMap` (O(log n)) |
| Mapa seguro para varios hilos | `ConcurrentHashMap` |
| Mapa de un solo elemento / inmutable | `Map.of(k, v)` (Java 9+) |
| Mapa mutable pero pequeño y fijo | `Map.ofEntries(...)` + envolver si hace falta |

### Mapas inmutables (Java 9+)

```java
Map<String, Integer> frutas = Map.of(
    "FRESA", 1,
    "LIMON", 3,
    "PLATANO", 5
);
// frutas.put(...)  →  UnsupportedOperationException
```

Más seguros y expresivos que `Collections.unmodifiableMap(...)`.

### Operaciones modernas sobre Map

```java
// getOrDefault: evitar null
int c = frutas.getOrDefault("MANGO", 0);

// putIfAbsent: solo si no existe
frutas.putIfAbsent("MANGO", 1);

// computeIfAbsent: calcular el valor si no existe
map.computeIfAbsent(clave, k -> new ArrayList<>()).add(elemento);

// merge: sumar cantidades (típico en contadores)
map.merge(clave, 1, Integer::sum);

// forEach
frutas.forEach((k, v) -> System.out.println(k + " -> " + v));
```

`computeIfAbsent` y `merge` son especialmente útiles para agrupar y contar, y evitan el patrón antiguo de «si es null, crea la lista y luego añade».

### Iterar correctamente

```java
// ✅ Recorrer entradas (más eficiente)
for (Map.Entry<String, Integer> e : frutas.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}

// ❌ Evitar: get() dentro del bucle sobre keySet (doble búsqueda)
for (String k : frutas.keySet()) {
    System.out.println(k + " = " + frutas.get(k));
}
```

### No usar objetos mutables como clave

Si la clave cambia de estado tras insertarla, su hash cambia y **el mapa deja de encontrarla**. Las claves deben ser inmutables (o al menos no modificar los campos que entran en `equals`/`hashCode`). Por eso `String`, `Integer`, `Long` son claves ideales.

> ⚠️ **Anti-patrón:** usar un objeto mutable (por ejemplo, un `Producto` cuyo `id` puede cambiar) como clave. Si cambia el `id`, el cubo calculado deja de coincidir y la entrada se pierde.

### Concurrencia

`HashMap` **no** es thread-safe. Si varios hilos leen y escriben a la vez, puede corromperse (bucles infinitos en versiones antiguas). Para concurrencia usar `ConcurrentHashMap` (mejor que sincronizar un `HashMap` con `Collections.synchronizedMap`).

---

## Comparación con las bitácoras anteriores

### Línea temporal

| Día | Qué se aprendió | Relación con hoy |
| --- | --- | --- |
| **7** | Primer endpoint, formularios, `@RequestParam` | Hoy se entiende por qué `Map` aparece en formularios |
| **10** | `th:each` sobre listas, `AtomicInteger` (concurrencia) | Hoy se ve por qué `AtomicInteger` y no `int` compartido |
| **11** | Lombok `@Data` (genera `equals`/`hashCode`) | Hoy se entiende qué genera y por qué importa |
| **12** | `@ModelAttribute` vs `@RequestParam` | Los objetos se enlazan; el `Map` es otra forma de agrupar |
| **13** | `HttpSession` con `Map<Producto, Integer>` como carrito | Hoy se entiende por qué ese `Map` es O(1) y qué exige a `Producto` |
| **14** | Spring Security, BCrypt (hash de contraseñas) | Hoy se distingue el hash de contraseñas del hash de tablas |

### Lo que se mantiene

- **Lombok `@Data`** genera `equals()` y `hashCode()` automáticamente usando todos los campos. Útil, pero cuidado: si la clase es clave de un `Map`, conviene limitar los campos (por ejemplo, solo `id`) con `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` + `@EqualsAndHashCode.Include`.
- **Thymeleaf** recorre `Map` con `entrySet()` y accede a `entry.key` / `entry.value`.
- **Streams** (`stream()`, `filter()`, `mapToDouble`, `sum()`) se apoyan en las colecciones.

### Lo que cambia de verdad

1. **De «recorrer» a «calcular»**: la diferencia entre O(n) y O(1) no es un detalle: es la diferencia entre un carrito que tarda 1 ms y uno que tarda 1 s con 100 000 productos.
2. **El contrato `equals`/`hashCode`** deja de ser un formalismo: es lo que hace que el `HashMap` encuentre (o no) la clave.
3. **El orden no está garantizado**: si necesitas orden, hay que pedirlo explícitamente (`LinkedHashMap`, `TreeMap`).

> 🧠 **Conclusión:** los días anteriores usaban `Map` como si fuera magia. Hoy se ha visto que es un array con una función hash encima. Saber esto permite diagnosticar bugs (duplicados, claves perdidas, rendimiento) que de otro modo parecen inexplicables.

---

## Chuleta de código

### Crear y usar un Map

```java
Map<String, Integer> frutas = new HashMap<>();
frutas.put("FRESA", 1);
frutas.put("LIMON", 3);
int c = frutas.get("LIMON");          // 3
boolean b = frutas.containsKey("FRESA"); // true
frutas.remove("LIMON");
```

### Operaciones modernas

```java
int c = frutas.getOrDefault("MANGO", 0);
frutas.putIfAbsent("MANGO", 1);
frutas.computeIfAbsent("MANGO", k -> new ArrayList<>()).add("x");
frutas.merge("FRESA", 1, Integer::sum);
frutas.forEach((k, v) -> System.out.println(k + " -> " + v));
```

### Iterar

```java
for (Map.Entry<String, Integer> e : frutas.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

### Mapas inmutables y ordenados

```java
Map<String, Integer> inmutable = Map.of("FRESA", 1, "LIMON", 3);
Map<String, Integer> ordenado = new LinkedHashMap<>();
Map<String, Integer> porClave = new TreeMap<>();
Map<String, Integer> concurrente = new ConcurrentHashMap<>();
```

### equals / hashCode correctos (solo por id)

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Producto p = (Producto) o;
    return Objects.equals(id, p.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
```

### Lombok con clave limitada

```java
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Producto {
    @EqualsAndHashCode.Include
    private Long id;
    private String nombre;
    private double precio;
}
```

---

## Pendientes y preguntas

- [ ] Auditar `PROYECTOS/ejemplos/dominio/Producto.java`: ¿implementa bien `equals()`/`hashCode()`?
- [ ] Probar en `Carrito-compra-gemini` qué pasa si se quita `hashCode()` de `Producto` y se añade el mismo producto dos veces.
- [ ] Comparar el tiempo de búsqueda en `ArrayList` vs `HashMap` con 100 000 elementos (microbenchmark sencillo).
- [ ] Probar `LinkedHashMap` en el carrito y comprobar que el orden de inserción se mantiene.
- [ ] Reescribir el carrito basado en lista (`ejemplos/dominio/Carrito.java`) usando `Map<Producto, Integer>` y comparar.
- [ ] Investigar `ConcurrentHashMap` y cuándo es necesario frente a sincronizar un `HashMap`.
- [ ] ¿Qué pasa si se usa un objeto mutable (con `id` que puede cambiar) como clave de un `HashMap`?
- [ ] ¿Cuándo conviene `TreeMap` (ordenado) frente a `HashMap` + ordenar al final?

---

<div class="endmark">
FIN DE LA TRANSMISIÓN // DÍA QUINCE
</div>