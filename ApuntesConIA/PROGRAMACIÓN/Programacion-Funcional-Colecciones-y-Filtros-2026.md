# Programación funcional, colecciones y filtros en Java — Apuntes 2026

> **Asignatura:** Desarrollo de Aplicaciones Web (2º DAW) — DWES
>
> **Tema:** programación funcional, arrays, colecciones, filtros y todo lo que hay en medio
>
> **Objetivo:** entender el modelo mental, saber **implementar** lo visto en código y, sobre todo, **recordar los pasos** cuando te sientes delante del editor. No son apuntes para mirar: son apuntes para *programar con ellos al lado* hasta que ya no los necesites.
>
> **Fecha:** 2026-12 — contrastado con la documentación oficial de Java SE (Oracle/OpenJDK), Spring Framework 7 / Spring Boot 4, artículos de la comunidad y foros (con su toque de humor incluido).
>
> **Basado en:** los PDFs del profesor en `PDFPROFESOR/PROGRAMACIÓN` (interfaces funcionales, lambdas, Streams, BufferedInputStream) **+ investigación actualizada**. Lo antiguo no se borra: se marca y se explica.

---

## Índice

1. El clic: de "cómo lo hago" a "qué quiero"
2. Stack 2026: qué versión toca y por qué
3. Arrays: la base que todo el mundo se salta
4. Colecciones: elegir la estructura correcta
5. Interfaces funcionales y expresiones lambda
6. Referencias a métodos (`NombreClase::metodo`)
7. Streams: el pipeline mental
8. Filtros: recetas de la vida real
9. `Optional`: el miedo a los nulos
10. Datos de verdad: fechas, dinero, records y enums
11. Tabla grande: qué está deprecated, por qué y qué lo sustituye
12. En Spring Boot 4: dónde encaja todo esto
13. Rendimiento: cuándo un stream te hace más lento
14. La receta mental: los "clics" paso a paso
15. Errores típicos de examen y de producción
16. Chuleta rápida
17. Ejercicios para que el cuerpo aprenda
18. Recursos y referencias

---

## 1. El clic: de "cómo lo hago" a "qué quiero"

Antes de escribir ni una línea, entiende este cambio de mentalidad. Es **el** clic de programador de este tema.

**Forma imperativa (cómo lo hago):** tú dices a la máquina los pasos exactos.

```java
List<Persona> mayores = new ArrayList<>();
for (int i = 0; i < personas.size(); i++) {     // controlo el índice
    Persona p = personas.get(i);                 // y el acceso
    if (p.edad() >= 18) {                        // y la condición
        mayores.add(p);                          // y el acumulado
    }
}
```

**Forma declarativa/funcional (qué quiero):** describes el resultado y el motor hace los pasos.

```java
List<Persona> mayores = personas.stream()
        .filter(p -> p.edad() >= 18)
        .toList();
```

Mismo resultado. Pero la segunda frase la puedes leer en voz alta: *"de las personas, filtrando las que tienen 18 o más, dame la lista"*. **Esa es la idea.** No es magia, es cambiar el rol: dejas de ser el conductor del bucle y te conviertes en quien da la receta.

### Los 3 conceptos que sostienen todo el tema

```
   FUENTE ──► OPERACIONES INTERMEDIAS ──► OPERACIÓN TERMINAL
  (colec-       (transforman, devuelven       (producen el
   ción)         OTRO stream, perezosos)        resultado)
```

1. **Perezosidad (lazy):** nada se ejecuta hasta que llegas a la terminal. `filter` solo *apunta* a lo que hará.
2. **Inmutabilidad del stream:** un stream no se puede recorrer dos veces, y **nunca modifica** la colección de origen. Es una vista, no un cubo.
3. **Composición:** las intermedias se encadenan; la terminal rompe la cadena y devuelve algo concreto (`List`, `long`, `boolean`, `Optional`, un número...).

> 💡 **Regla de oro para recordar:** *el stream es una cinta transportadora, no un contenedor*. Si necesitas **cambiar** la colección original, estás en el sitio equivocado: usa `removeIf`, un `for` clásico o un `add`.

> 🗣️ **Toque Reddit:** *"Streams are just for loops with extra steps and a worse debugger"* es la frase que verás cada dos por tres en r/java. Es exagerada, pero contiene una verdad útil: si no puedes poner un breakpoint a mitad de la cadena y leer qué está pasando, **simplifica**. La comunidad no odia los streams: odia los streams usados como religión.

---

## 2. Stack 2026: qué versión toca y por qué

Esto importa porque **los apuntes viejos del profe pueden estar enseñando cosas que ya cambieron**. Este es el mapa a diciembre de 2026:

| Pieza | Versión actual (dic 2026) | Notas |
|---|---|---|
| **Java (JDK)** | **25 = LTS** (sept 2025, soporte hasta 2033) | JDK 27 es la última *feature* (sept 2026), pero **no es LTS**. En clase/empresa: **Java 25** o 21. |
| **Spring Framework** | **7.1** (nov 2026) | Baseline: Jakarta EE 11, JSpecify (null-safety), Jackson 3. |
| **Spring Boot** | **4.2.0** (19 nov 2026) | Sobre Framework 7.1. Java 17+ (recomendado 25). |
| **Hibernate / JPA** | Hibernate ORM 7.x, **JPA 3.2** | `jakarta.persistence.*` (¡nada de `javax.persistence`!). |
| **Jakarta EE** | 11 (Servlet 6.1, Validation 3.1) | El paquete `javax.*` desapareció en Spring Boot 3. |
| **Jackson** | **Jackson 3** (`tools.jackson`) | Cambió de paquete: `com.fasterxml.jackson` → `tools.jackson`. `JsonMapper` sustituye a `ObjectMapper`. |
| **JUnit** | 6.0 | `@MockBean` → `@MockitoBean`. |

### Qué te cambia esto en el día a día

```java
// ❌ 2019 (apuntes antiguos, sigue "funcionando" en proyectos viejos)
import javax.persistence.Entity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestTemplate;

// ✅ 2026
import jakarta.persistence.Entity;
import tools.jackson.databind.json.JsonMapper;   // Jackson 3
import org.springframework.web.client.RestClient; // RestTemplate está deprecado
```

> ⚠️ **No borres lo viejo, entiéndelo.** Si mañana tocas un proyecto heredado, ahí seguirá `RestTemplate` y `SimpleDateFormat`. Saber *qué* es legacy y *por qué* te ahorra la cara de susto. Eso es exactamente lo que hacemos en la sección 11.

---

## 3. Arrays: la base que todo el mundo se salta

El array es **la única estructura de datos real** que tiene Java por dentro. `ArrayList` es un array con teatro encima. Si entiendes el array, entiendes el 80% del rendimiento de las colecciones.

### 3.1 Declarar y crear

```java
int[] notas = new int[5];                 // 5 ceros: {0,0,0,0,0}
String[] nombres = {"Ana", "Luis", "Eva"}; // literal, tamaño fijo = 3
double[] notasD = new double[10];          // 0.0
boolean[] flags = new boolean[3];          // false
Persona[] people = new Persona[3];         // ¡null! (objetos, no primitivos)
int[] copia = notas.clone();               // copia profunda del array de primitivos

// La forma "de profesor viejo" (válida, pero no la uses tú)
String nombres2[] = new String[3];         // ⚠️ estilo antiguo: el tipo es int[]...
```

**Valores por defecto** (muy de examen):

| Tipo | Valor inicial al crear `new T[n]` |
|---|---|
| `int`, `short`, `byte`, `long` | `0` |
| `float`, `double` | `0.0` |
| `boolean` | `false` |
| `char` | `'\u0000'` (nulo) |
| **objetos** (`Persona`, `String`...) | **`null`** ← origina el temido `NullPointerException` |

### 3.2 Los tres detalles que confunden siempre

```java
int[] a = new int[3];
System.out.println(a.length);   // ✅ campo, SIN parénteses: 3
// System.out.println(a.length());  ❌ no compila

List<Integer> l = new ArrayList<>();
System.out.println(l.size());   // ✅ método, CON parénteses: 0
```

- **El array no tiene métodos.** `length` es un campo. Las colecciones sí tienen métodos (`size()`).
- **No puedes cambiar el tamaño.** `a.length = 5;` no compila. Por eso existe `ArrayList`.
- **`int[3]` es un objeto.** Se pasa por referencia como cualquier otro objeto.

### 3.3 Recorrer un array: tres formas correctas

```java
String[] frutas = {"manzana", "pera", "uva"};

// 1) Bucle enhancer-for (la mayoría de casos) ✅
for (String f : frutas) {
    System.out.println(f);
}

// 2) Con índice (solo si necesitas la posición) ✅
for (int i = 0; i < frutas.length; i++) {
    System.out.println(i + ": " + frutas[i]);
}

// 3) Funcional / stream ✅
Arrays.stream(frutas).forEach(System.out::println);
Arrays.stream(frutas).filter(f -> f.startsWith("m")).toList();
```

### 3.4 La caja de herramientas `java.util.Arrays` (apréndete estas 8)

```java
int[] nums = {5, 3, 9, 1};

Arrays.sort(nums);                                  // {1,3,5,9} — ordena en sitio
Arrays.sort(nums, 1, 3);                            // ordena solo el subrango [1,3)
int pos = Arrays.binarySearch(nums, 5);             // búsqueda binaria → REQUIERE orden previo
boolean iguales = Arrays.equals(nums, otro);        // compara contenido (no referencias)
boolean igualProfundo = Arrays.deepEquals(m2, otroM2); // para arrays 2D o de objetos
Arrays.fill(nums, 0);                               // rellena todo con 0
int[] copia = Arrays.copyOf(nums, 10);              // copia (rellena con 0 si crece)
int[] sub = Arrays.copyOfRange(nums, 1, 3);         // copia del rango
System.out.println(Arrays.toString(nums));          // "[5, 3, 9, 1]"  ← sin esto verías "[I@1b6d3586"
```

> 🧠 **Truco de memoria:** *"`Arrays` = todo lo que el array no puede hacer solo"*. Ordenar, comparar, copiar, buscar, imprimir.

### 3.5 Arrays ↔ Streams y arrays ↔ List

```java
// Array → Stream
IntStream enteros = Arrays.stream(new int[]{1, 2, 3});
Stream<String>  strs = Arrays.stream(new String[]{"a", "b"});
Stream<Integer> rango = IntStream.range(0, 5).boxed();   // 0,1,2,3,4

// Array → List (¡ojo con cuál eliges!)
List<String> fija  = Arrays.asList(frutas);   // tamaño FIJO: set() vale, add() revienta
List<String> libre = new ArrayList<>(Arrays.asList(frutas));  // copia editable ✅
List<String> inmut = List.of(frutas);         // inmutable + sin nulls ✅ (Java 9+)

// List → Array
String[] arr = frutasList.toArray(new String[0]);   // la forma moderna (tamaño 0 = que lo calcule)
```

### 3.6 Los errores clásicos del array

| Error | Qué pasa | Solución |
|---|---|---|
| `ArrayIndexOutOfBoundsException` | `i <= arr.length` (¡se te coló el igual!) | `i < arr.length` |
| `NullPointerException` al leer `personas[i].getNombre()` | El hueco es `null` | Inicializar o comprobar `!= null` |
| `ArrayStoreException` | Arrays **covariantes**: `Persona[] p = new Alumno[5]; p[0] = new Persona(...)` | Usar `List<Alumno>` (los genéricos NO son covariantes) |
| Ver `[I@1b6d3586` por consola | Estás imprimiendo el objeto, no el contenido | `Arrays.toString(arr)` |

> ⚠️ **Por qué existe `ArrayStoreException`:** en Java, `String[]` **es** un `Object[]`. Eso se decidió antes de los genéricos (Java 5) y ya no se puede quitar. Las colecciones `List<String>` **no** son `List<Object>` → no tienen ese problema. Este es el motivo por el que los genéricos ganaron.

---

## 4. Colecciones: elegir la estructura correcta

### 4.1 El árbol (mémtalo como un mapa, no como una lista)

```
Iterable
└── Collection
    ├── List      → orden SÍ, duplicados SÍ, índice SÍ
    │     ├── ArrayList      ← el caballo de batalla
    │     ├── LinkedList     ← solo como Deque (raro)
    │     └── Vector/Stack   ← LEGACY (sección 11)
    ├── Set       → orden NO (o sí según impl.), duplicados NO
    │     ├── HashSet         → más rápido, orden arbitrario
    │     ├── LinkedHashSet   → respeta orden de inserción
    │     └── TreeSet         → ordena por Comparable/Comparator (O(log n))
    ├── Queue     → FIFO (cola)
    └── Deque     → doble extremo (cola + pila)
          └── ArrayDeque     ← sustituye a Stack y LinkedList

Map (NO hereda de Collection)
├── HashMap          → rápido, orden arbitrario
├── LinkedHashMap    → orden de inserción o de acceso
├── TreeMap          → ordena por clave
├── Hashtable/Properties → LEGACY (Properties sigue útil para config)
└── ConcurrentHashMap→ multihilo
```

### 4.2 La pregunta que te ahorra la mitad del código

Antes de escribir, responde en tu cabeza estas 4 preguntas en orden:

1. **¿Necesito posición/índice?** → Sí: `List`. No: sigue.
2. **¿Pueden haber repetidos?** → No: `Set`. Sí: sigue.
3. **¿Son pares clave→valor?** → Sí: `Map`.
4. **¿Acceso por los dos extremos (pila/cola)?** → Sí: `Deque` (`ArrayDeque`).

> 🗣️ **Toque Reddit:** el clásico *"Use an ArrayList unless you have a specific reason not to"* aparece en cada hilo de r/learnjava. Y la contraparte, también cierta: *"LinkedList is the class everybody adds to their code and nobody has a reason for."* **`ArrayList` es la respuesta por defecto.** Gana casi siempre: su array interno es contiguo en memoria → recorrerlo es caché amable, mientras que `LinkedList` salta de nodo en nodo con punteros.

### 4.3 Elegir por coste (esto va a examen y a entrevistas)

| Operación | ArrayList | LinkedList | HashSet | TreeSet | HashMap |
|---|---|---|---|---|---|
| Acceso por índice `get(i)` | **O(1)** | O(n) ❌ | — | — | — |
| `add` al final | **amort. O(1)** | O(1) | O(1) | O(log n) | O(1) |
| `add` en el medio | O(n) (mueve) | O(1)* | — | — | — |
| `contains` / `get(clave)` | O(n) | O(n) | **O(1)** | O(log n) | **O(1)** |
| `remove(Object)` | O(n) | O(n) | **O(1)** | O(log n) | O(1) |

\* O(1) solo si ya tienes la referencia del nodo (casi nunca la tienes).

**Conclusión operativa:** recorres mucho y accedes por posición → `ArrayList`. Buscas mucho por valor/clave → `HashSet`/`HashMap`. Necesitas orden constante → `TreeSet`/`TreeMap`. Nunca `LinkedList` por costumbre.

### 4.4 `ArrayList`: los métodos que de verdad usas

```java
List<Persona> personas = new ArrayList<>();

// Añadir
personas.add(p);                 // al final
personas.add(0, p);              // en la posición 0 (desplaza el resto)
personas.addAll(otraLista);      // añade toda una colección
personas.set(2, p);              // SUSTITUYE la posición 2 (no añade)

// Leer
Persona p = personas.get(0);
personas.size();                 // nº de elementos
personas.isEmpty();
personas.contains(p);            // usa equals()
personas.indexOf(p);

// Borrar  ⚠️ ZONA MINADA
personas.remove(0);              // ¿por ÍNDICE o por OBJETO? → por índice (int)
personas.remove(Integer.valueOf(0)); // borra el elemento con valor 0
personas.removeIf(x -> x.edad() < 18); // ✅ borra según condición (Java 8+)
personas.clear();

// Ordenar / transformar
personas.sort(Comparator.comparing(Persona::getNombre));
personas.replaceAll(p -> p);                     // muta cada elemento in situ
personas.forEach(p -> System.out.println(p));

// Java 21+ (SequencedCollection)
personas.getFirst();   // igual que get(0) pero lanza NoSuchElementException si vacío
personas.getLast();    // igual que get(size()-1)
personas.reversed();   // vista invertida
personas.removeFirst(); personas.removeLast();
```

#### ⚠️ La trampa nº 1 de `ArrayList`: `remove(Object)` vs `remove(int)`

```java
List<Integer> nums = new ArrayList<>(List.of(1, 2, 3, 4));

nums.remove(1);                    // ¿borra el "2"? NO: borra por ÍNDICE → [1,3,4]
nums.remove(Integer.valueOf(1));   // borra el elemento 1 → [2,3,4] ✅
nums.removeIf(n -> n % 2 == 0);    // la forma honesta y legible ✅✅
```

**Por qué pasa esto:** `Integer` es un objeto, pero hay una sobrecarga `remove(int)`. Java prefiere la más específica → se va por índice. Es el error que más puntos cuesta en prácticas.

### 4.5 Inmutabilidad: `List.of` vs `Arrays.asList` vs `new ArrayList`

| Comportamiento | `List.of(...)` | `Arrays.asList(...)` | `Collections.unmodifiableList(l)` | `new ArrayList<>(l)` |
|---|---|---|---|---|
| `add()` / `remove()` | 💥 excepción | 💥 excepción | 💥 excepción | ✅ funciona |
| `set(i, x)` | 💥 excepción | ✅ funciona | 💥 excepción | ✅ funciona |
| Elementos `null` | 💥 `NullPointerException` | ✅ permitido | ✅ permitido | ✅ permitido |
| ¿Cambia si cambia el origen? | No (copia) | **Sí** (es un *wrapper* del array) | Sí (es una vista) | No (copia) |
| Uso recomendado | Constantes, listas fijas, devolver | ⚠️ evitar en 2026 | proteger una lista | cuando necesitas mutar |

```java
// ✅ La forma moderna
List<String> dias = List.of("lun", "mar", "mié");
List<String> editable = new ArrayList<>(dias);      // si luego vas a tocarla
Set<String>  set = Set.of("a", "b");
Map<String, Integer> edades = Map.of("Ana", 30, "Luis", 25);
Map.Entry<String, Integer> e = Map.entry("Ana", 30);

// ⚠️ Lo que verás en apuntes antiguos (sigue compilando, pero...)
List<String> viejo = Arrays.asList("a", "b");  // tamaño fijo: add() → UnsupportedOperationException
```

> 🧠 **Mnemotecnia:** `List.of` = **"of" = terminado, no lo toques**. `new ArrayList<>(...)` = **"quiero manos en él"**.

### 4.6 `Map`: los 6 métodos que valen oro

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("manzana", 5);
stock.put("pera", 0);

stock.get("manzana");                       // 5  (o null si no existe → cuidado)
stock.getOrDefault("uva", 0);               // 0  ← evita el null ✅
stock.containsKey("pera");                  // true
stock.remove("pera");                       // borra y devuelve el valor
stock.merge("manzana", 1, Integer::sum);    // suma 1 si existe, o lo crea con 1  ✅✅
stock.computeIfAbsent("uva", k -> 10);      // solo si no está
stock.forEach((k, v) -> System.out.println(k + "=" + v));

// Recorrer para trabajar con claves y valores
for (Map.Entry<String, Integer> en : stock.entrySet()) {
    System.out.println(en.getKey() + " → " + en.getValue());
}
```

```java
// Contar ocurrencias: LA receta clásica (recórdala de memoria)
Map<String, Long> porGrupo = personas.stream()
        .collect(Collectors.groupingBy(Persona::getApellidos, Collectors.counting()));

// Contar con un bucle "de toda la vida" (también válido)
Map<String, Integer> conteo = new HashMap<>();
for (Persona p : personas) {
    conteo.merge(p.getNombre(), 1, Integer::sum);   // ¡merge es magia!
}
```

### 4.7 Genéricos en 30 segundos

```java
List<String> lista = new ArrayList<>();   // <> = diamond: el compilador infiere el tipo
lista.add("hola");
// lista.add(5);                         ❌ no compila: protección en tiempo de compilación

// ¿Por qué no puedo meter un Integer en una List<String>?
// Porque String y Integer NO están en la misma rama del árbol.
// ¿Y por qué puedo meter cualquier cosa en un List<Object>? Porque Object es la raíz de todo.

// Extends = "hasta aquí" (covariancia útil solo en lectura)
void imprimir(List<? extends Number> nums) { ... }   // Number, Integer, Double...
// Super = "desde aquí abajo"
void meter(List<? super Integer> nums) { ... }        // Integer, Number, Object
```

**Regla PECS** (Producer Extends, Consumer Super): si la lista **produce** datos para ti → `? extends`. Si la **alimentas** → `? super`.

---

## 5. Interfaces funcionales y expresiones lambda

### 5.1 Definición (tal cual la da el profe, y sigue siendo exacta)

> Una **interfaz funcional** es una interfaz con **un y sólo un método abstracto**. Opcionalmente se anota con `@FunctionalInterface` (que solo sirve para que el compilador te avise si metes un segundo método).

```java
@FunctionalInterface          // opcional, pero recomendable
interface MiFuncion {
    int aplicar(int x);       // único método abstracto
}
```

**¿Por qué existe esto?** Porque si solo hay un método, el compilador sabe que tu lambda *es* ese método. No hay ambigüedad.

### 5.2 Las 4 interfaces del profe + las que faltan

| Interfaz | Entrada | Salida | Método | Analogía |
|---|---|---|---|---|
| `Function<T,R>` | T | R | `apply(T)` | "una máquina que transforma" |
| `Predicate<T>` | T | **boolean** | `test(T)` | "un filtro / una pregunta" |
| `Consumer<T>` | T | **void** | `accept(T)` | "un vertedero / imprimir, guardar" |
| `Supplier<R>` | **ninguna** | R | `get()` | "una fábrica / proveedor" |

Y sus hermanos que usarás en Spring sin darte cuenta:

| Variante | Para qué |
|---|---|
| `BiFunction<T,U,R>`, `BiConsumer<T,U>`, `BiPredicate<T,U>` | dos argumentos (`Map::merge`, `putIfAbsent`) |
| `UnaryOperator<T>` = `Function<T,T>` | transforma al mismo tipo (`String::toUpperCase`) |
| `BinaryOperator<T>` = `BiFunction<T,T,T>` | combina dos del mismo tipo (`Integer::sum`, `reduce`) |
| `IntPredicate`, `ToIntFunction`, `IntConsumer`... | **evitan autoboxing** → más rápidos |
| `Comparator<T>` | no es funcional (tiene muchos métodos), pero se usa con lambda |

### 5.3 De clase con nombre → lambda (la evolución que enseña el profe)

**Paso 1 — clase aparte (verbose, pero se puede reutilizar y testear):**

```java
public class FiltroMayorEdad implements Predicate<Persona> {
    @Override
    public boolean test(Persona p) {
        return p.edad() >= 18;
    }
}
Predicate<Persona> mayorEdad = new FiltroMayorEdad();
```

**Paso 2 — lambda (una línea, sin clase):**

```java
Predicate<Persona> mayorEdad = p -> p.edad() >= 18;
boolean cumple = mayorEdad.test(personas.get(0));
```

**Paso 3 — referencia a método (más legible si la lógica ya existe):**

```java
Predicate<Persona> mayorEdad = Persona::esMayorDeEdad;   // el método ya está escrito en Persona
```

> 🧠 **El clic:** *una lambda es una función que puedes guardar en una variable, pasar como parámetro y devolver.* Antes de Java 8 eso obligaba a crear una clase por cada comportamiento (cinco criterios de ordenación = cinco clases `Comparator`). Ahora: cinco líneas.

### 5.4 Sintaxis: las 4 reglas que se olvidan

```java
// (parámetros) -> { cuerpo }

z -> z + 2                                    // 1 parámetro: sin paréntesis
() -> System.out.println("Hola")              // 0 parámetros: paréntesis obligatorios
(double b, double h) -> { return b * h; }     // 2+: paréntesis obligatorios
(a, b) -> a + b                               // tipos INFERIDOS: no los escribas
p -> p.edad() >= 18                           // cuerpo de 1 línea: sin llaves, sin return
p -> {                                        // cuerpo de varias líneas:
    p.setNombre("x");                         //   llaves OBLIGATORIAS
    return p;                                 //   return OBLIGATORIO si devuelve algo
}
```

1. Un parámetro → sin paréntesis. Cero o varios → paréntesis.
2. Una línea → sin llaves ni `return`. Varias → llaves y `return` explícito.
3. **No escribas los tipos** si el compilador los infiere (más limpio).
4. Los parámetros capturados deben ser **effectively final**:

```java
int limite = 18;
Predicate<Persona> f = p -> p.edad() >= limite;  // ✅ (limite no cambia)
// limite = 21;                                   ❌ si lo reasignas, NO compila la lambda
```

### 5.5 Ejemplos con la clase `Persona` del profe (para que encaje con sus PDFs)

```java
List<Persona> personas = List.of(
    new Persona(11, "Paco", "Gento",      LocalDate.of(1933, 10, 21)),
    new Persona(9,  "Alfredo", "Di Stéfano", LocalDate.of(1926, 7, 4)),
    new Persona(5,  "Zinedine", "Zidane",  LocalDate.of(1972, 6, 23)),
    new Persona(10, "Luka", "Modric",      LocalDate.of(1985, 9, 9)),
    new Persona(7,  "Raúl", "González Blanco", LocalDate.of(1977, 6, 27))
);

// Function: Persona → String
Function<Persona, String> nombreCompleto = p -> p.getNombre() + " " + p.getApellidos();

// Predicate: Persona → boolean
Predicate<Persona> mayorDeEdad = p -> p.edad() >= 18;

// Consumer: Persona → void (efecto secundario)
Consumer<Persona> presentarse = p -> System.out.println(p);

// Supplier: () → Persona
Supplier<Persona> anonimo = () -> new Persona(0, "Anónimo", "¿?", LocalDate.now());

// Usos
String n = nombreCompleto.apply(personas.get(0));
boolean ok = mayorDeEdad.test(personas.get(0));
personas.forEach(presentarse);
Persona nueva = anonimo.get();
```

### 5.6 Combinar predicados: la parte que casi nadie explota

```java
Predicate<String> esLargo     = s -> s.length() > 5;
Predicate<String> empiezaJava = s -> s.startsWith("Java");

esLargo.and(empiezaJava)      // Y lógico
esLargo.or(empiezaJava)       // O lógico
esLargo.negate()              // NO lógico
esLargo.and(empiezaJava).negate()   // combinable hasta el infinito

personas.removeIf(p -> p.edad() >= 18 && p.getNombre().equals("Paco"));  // sin guardar nada
```

```java
// ✅ Predicados reutilizables como constantes (principio DRY)
public final class FiltrosPersona {
    public static final Predicate<Persona> MAYOR_EDAD  = p -> p.edad() >= 18;
    public static final Predicate<Persona> NACIDO_XX   = p -> p.getFechaNacimiento().getYear() >= 1970;
    public static final Predicate<Persona> FIEBRE_1977 = MAYOR_EDAD.and(NACIDO_XX);
}
```

> 🗣️ **Toque Reddit:** en r/java hay un hilo eterno que dice: *"Predicates are great until your codebase has 400 of them and nobody knows which one does what"*. Cierto. **Nómbralos bien y agrúpalos en una clase de filtros**; no los sueltes pegoteados por ahí.

---

## 6. Referencias a métodos (`NombreClase::metodo`)

Una referencia a método es "lambda con nombre". Suele ser más legible y a veces más rápido (el JIT la reconoce mejor).

| Tipo | Sintaxis | Ejemplo | Equivalente en lambda |
|---|---|---|---|
| Estático | `Clase::metodoEstatico` | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Instancia de un objeto concreto | `obj::metodo` | `System.out::println` | `x -> System.out.println(x)` |
| Instancia de un tipo (sin-bound) | `Tipo::metodo` | `Persona::getNombre` | `p -> p.getNombre()` |
| Constructor | `Clase::new` | `ArrayList::new` | `() -> new ArrayList<>()` |

```java
// El ejemplo del profe, y sigue siendo perfecto:
personas.forEach(System.out::println);                    // en vez de p -> System.out.println(p)
personas.stream().mapToInt(Persona::edad).sum();          // en vez de p -> p.edad()

// Otros habituales
List<String> minus = mayus.stream().map(String::toLowerCase).toList();
List<Persona> ordenadas = personas.stream()
        .sorted(Comparator.comparing(Persona::getFechaNacimiento))
        .toList();

// Referencia a constructor: muy útil con Supplier
Supplier<ArrayList<String>> fabrica = ArrayList::new;
List<String> l = fabrica.get();

// Método de instancia SIN receptor → el primer parámetro es el receptor
Function<Persona, String> f = Persona::getNombre;   // f.apply(p) == p.getNombre()
```

> 🧠 **Truco para distinguir:** si la lambda empieza con el mismo nombre que el parámetro (`p -> p.getNombre()`), casi seguro puedes convertirla en `Persona::getNombre`.

---

## 7. Streams: el pipeline mental

### 7.1 El esquema que hay que poder dibujar en una servilleta

```
        FUENTE              INTERMEDIAS (devuelven Stream, perezosas)        TERMINAL
  ─────────────────        ───────────────────────────────────────      ────────────────
  personas.stream()   →    filter → map → sorted → distinct → limit  →  toList()
  Arrays.stream(arr)  →    flatMap → skip → takeWhile → peek        →  count()
  Stream.of(...)      →    mapToInt → boxed                         →  anyMatch()
  Stream.iterate(...) →                                         →  reduce()
  collector.stream()
```

**Tres reglas de oro:**

1. **Nada se ejecuta hasta la terminal.** Si quitas `.toList()`, no pasa absolutamente nada.
2. **Un stream = un solo recorrido.** Intentar recorrerlo dos veces → `IllegalStateException: stream has already been operated upon`.
3. **Nunca muta la fuente.** El stream *lee* `personas`; no lo toca.

```java
Stream<Persona> s = personas.stream().filter(p -> p.edad() >= 18);
// Aquí NO se ha filtrado nada todavía. Es una receta, no un plato.
List<Persona> mayores = s.toList();   // ← AQUÍ se ejecuta todo
// s.toList();                        // ❌ IllegalStateException: ya fue usada
```

### 7.2 Cómo se crea un stream

```java
personas.stream()                        // desde una colección
personas.parallelStream()                // paralelo (¡con cuidado! sección 13)
Arrays.stream(new int[]{1,2,3})          // desde un array → IntStream si es primitivo
Stream.of("a", "b", "c")                 // desde literales
Stream.<Persona>empty()                  // vacío
Stream.iterate(1, x -> x + 2).limit(10)  // infinito, ordenado: 1,3,5,... (limit OBLIGATORIO)
Stream.generate(() -> Math.random())     // infinito, no ordenado (usa Supplier)
IntStream.range(0, 10)                   // 0..9 (rangeClosed = hasta el 10)
list.stream().flatMap(x -> x.getHijos().stream())  // aplanar listas anidadas
```

### 7.3 Catálogo de operaciones (con su signo y su devolución)

#### Intermedias — **siempre devuelven `Stream`**

| Método | Qué hace | Ejemplo |
|---|---|---|
| `filter(Predicate)` | se queda con los que cumplen | `.filter(p -> p.edad() > 85)` |
| `map(Function)` | transforma T → R | `.map(Persona::getNombre)` |
| `flatMap(Function)` | transforma T → Stream y **aplana** | `.flatMap(p -> p.getTelefonos().stream())` |
| `distinct()` | quita duplicados (usa `equals`/`hashCode`) | `.distinct()` |
| `sorted()` / `sorted(Comparator)` | ordena | `.sorted(Comparator.comparing(Persona::getNombre))` |
| `limit(n)` | corta a n elementos | `.limit(3)` |
| `skip(n)` | descarta los n primeros | `.skip(2)` |
| `takeWhile(Predicate)` | se queda **mientras** cumpla (para al primer `false`) | `.takeWhile(p -> p.edad() < 30)` |
| `dropWhile(Predicate)` | descarta **mientras** cumple | `.dropWhile(p -> p.edad() < 18)` |
| `peek(Consumer)` | observa sin cambiar (depurar/log) | `.peek(System.out::println)` |
| `boxed()` / `mapToObj()` | primitivo → objeto | `.mapToObj(Integer::valueOf)` |

#### Terminales — **rompen la cadena y devuelven un valor**

| Método | Devuelve | Cuándo |
|---|---|---|
| `toList()` / `collect(Collectors.toList())` | `List<T>` | quiero la lista resultante |
| `toUnmodifiableList()` | `List<T>` inmutable | lista que no se debe tocar |
| `forEach(Consumer)` | `void` | efecto secundario (imprimir, log) |
| `count()` | `long` | **cuántos** (no hagas `filter().collect().size()`) |
| `anyMatch/allMatch/noneMatch(Predicate)` | `boolean` | comprobaciones → **cortan en seco** |
| `findFirst()` / `findAny()` | `Optional<T>` | "el primero que cumpla" |
| `min/max(Comparator)` | `Optional<T>` | extremos según criterio |
| `reduce(...)` | `Optional<T>` o `T` | sumar, concatenar, fusionar |
| `collect(Collectors....)` | lo que pida el collector | agrupar, unir, resumir |
| `toArray()` | `Object[]` / `T[]` | raro, pero existe |

### 7.4 Los `Collectors` que necesitas sí o sí

```java
import static java.util.stream.Collectors.*;

List<Persona> l = personas.stream().filter(...).collect(toList());   // → List
String csv = personas.stream().map(Persona::getNombre).collect(joining(", "));  // "Paco,Zinedine,..."
long n     = personas.stream().collect(counting());                  // igual que .count()

// AGRUPAR — la estrella
Map<String, List<Persona>> porApellido = personas.stream()
        .collect(groupingBy(Persona::getApellidos));

Map<String, Long> cuenta = personas.stream()
        .collect(groupingBy(Persona::getApellidos, counting()));

Map<Integer, List<String>> nombresPorDni = personas.stream()
        .collect(groupingBy(Persona::getDni, mapping(Persona::getNombre, toList())));

// PARTICIONAR: la función de clasificación es un predicado → claves true/false
Map<Boolean, List<Persona>> mayoresMenores = personas.stream()
        .collect(partitioningBy(p -> p.edad() >= 18));

// RESÚMENES numéricos
int suma = personas.stream().collect(summingInt(Persona::edad));
double media = personas.stream().collect(averagingInt(Persona::edad));
IntSummaryStatistics res = personas.stream().collect(summarizingInt(Persona::edad));
// res.getCount(), res.getSum(), res.getAverage(), res.getMax(), res.getMin()

// A MAP
Map<String, Persona> porNombre = personas.stream()
        .collect(toMap(Persona::getNombre, Function.identity(), (a, b) -> a)); // colisión → quedarse con a
```

> 🧠 **Cuándo `groupingBy` y cuándo `partitioningBy`:** *agrupar* = N grupos posibles (por apellido, por ciudad). *Particionar* = exactamente 2 grupos, **true/false**.

### 7.5 Streams primitivos: evita el autoboxing

```java
// ❌ boxing: cada int se convierte en objeto Integer (malloc + GC)
int suma1 = personas.stream().map(p -> p.edad()).reduce(0, Integer::sum);

// ✅ sin boxing: trabaja con int puro de principio a fin
int suma2 = personas.stream().mapToInt(Persona::edad).sum();

// Disponibles: IntStream, LongStream, DoubleStream
long    cuenta  = personas.stream().mapToLong(p -> p.getFechaNacimiento().getEpochDay()).count();
double  media   = personas.stream().mapToDouble(Persona::edad).average().orElse(0.0);
IntStream.rangeClosed(1, 100).sum();          // 5050
```

**Regla:** si vas a hacer operaciones matemáticas sobre números → `mapToInt/Long/Double`. Si solo transformas objetos → `map`.

### 7.6 `reduce`: el concepto que entiendes una vez y no olvidas nunca

```java
// reduce(acumulador, BinaryOperator) →  empieza en un valor y va mezclando
List<Integer> nums = List.of(1, 2, 3, 4);

int suma   = nums.stream().reduce(0, (a, b) -> a + b);        // 10
int suma2  = nums.stream().reduce(0, Integer::sum);           // 10 (mismo, más limpio)
int maximo = nums.stream().reduce(Integer::min, Integer::max);

String todo = nums.stream().map(String::valueOf).reduce("", (a, b) -> a + b);
String join = nums.stream().map(String::valueOf).collect(joining());  // más idiomático

Optional<Integer> sinValorInicial = nums.stream().reduce(Integer::sum);  // si está vacío → Optional
```

**Mentalízalo así:** *reduce = "coge un montón de cosas y devuélveme UNA"*.

### 7.7 El pipeline completo, comentado

```java
List<String> top = personas.stream()                     // fuente
        .filter(p -> p.edad() >= 18)                     // 1. me quedo con mayores
        .filter(p -> !p.getNombre().isBlank())           // 2. y sin nombres vacíos
        .sorted(Comparator.comparing(Persona::getFechaNacimiento))  // 3. ordeno por fecha
        .map(Persona::getNombre)                         // 4. me quedo solo con el nombre
        .distinct()                                      // 5. sin repetidos
        .limit(3)                                        // 6. los 3 primeros
        .toList();                                       // 7. terminal: materializo

// ¿Cuántos nacidos en 1977?  (versión eficiente, sin crear listas intermedias)
long n = personas.stream()
        .filter(p -> p.getFechaNacimiento().getYear() == 1977)
        .count();

// ¿Alguno tiene el DNI impar?  (corta en el primero que cumpla)
boolean alguno = personas.stream().anyMatch(p -> p.getDni() % 2 != 0);

// ¿La primera con DNI impar?  (filter + findFirst = el patrón "buscar")
Optional<Persona> primero = personas.stream()
        .filter(p -> p.getDni() % 2 != 0)
        .findFirst();
```

> ⚠️ **El orden importa.** `.filter(...).map(...)` no es lo mismo que `.map(...).filter(...)`: la primera filtra *antes* de transformar (menos trabajo). Pon `filter` lo más arriba que puedas.

> 🗣️ **Toque Reddit:** el meme recurrente es *"I wrote a 12-line stream pipeline and now nobody on the team can tell what it does, including me six months later"*. Solución práctica: **si la cadena no cabe en dos líneas pantalla, extráelo a un método con nombre** (`filtrarMayoresDe1977(...)`). El nombre del método es documentación gratis.

---

## 8. Filtros: recetas de la vida real

Esta sección es la que usarás cada día. Guarda mentalmente **la receta, no el código**: el código lo reescribes en dos segundos.

### 8.1 Recetario

```java
// ── ¿Existe alguno que cumpla? ─────────────────────────────────
boolean hay = personas.stream().anyMatch(p -> p.edad() >= 18);
// ❌ personas.stream().filter(p -> p.edad() >= 18).collect(toList()).size() > 0
//    (procesa TODO, crea una lista entera, para devolver un booleano)

// ── ¿Todos cumplen? ────────────────────────────────────────────
boolean todos = personas.stream().allMatch(p -> p.edad() >= 18);
// noneMatch = ninguno cumple

// ── Dame el PRIMERO que cumpla ─────────────────────────────────
Optional<Persona> p = personas.stream().filter(filtro).findFirst();

// ── Dame el PRIMERO sin importar el orden (más rápido en paralelo)
Optional<Persona> p2 = personas.stream().filter(filtro).findAny();

// ── TOP N ──────────────────────────────────────────────────────
List<Persona> podio = personas.stream()
        .sorted(Comparator.comparing(Persona::getFechaNacimiento).reversed())
        .limit(3)
        .toList();

// ── SIN DUPLICADOS ─────────────────────────────────────────────
List<Persona> unicas = personas.stream().distinct().toList();   // requiere equals/hashCode

// ── QUITAR NULLS y blancos ─────────────────────────────────────
List<String> limpio = nombres.stream()
        .filter(Objects::nonNull)
        .filter(s -> !s.isBlank())
        .toList();

// ── FILTRAR Y TRANSFORMAR A LA VEZ ─────────────────────────────
List<String> nombresMayores = personas.stream()
        .filter(p -> p.edad() >= 18)
        .map(Persona::getNombre)
        .toList();

// ── FILTRAR UN MAPA ────────────────────────────────────────────
Map<String, Integer> conStock = stock.entrySet().stream()
        .filter(e -> e.getValue() > 0)
        .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));

// ── FILTRAR Y AGRUPAR ──────────────────────────────────────────
Map<String, List<Persona>> porGrupo = personas.stream()
        .filter(p -> p.edad() >= 18)
        .collect(groupingBy(Persona::getApellidos));

// ── CONTAR POR GRUPO ───────────────────────────────────────────
Map<String, Long> cuenta = personas.stream()
        .collect(groupingBy(Persona::getApellidos, counting()));

// ── FILTRAR CADENAS ────────────────────────────────────────────
List<String> java = lenguajes.stream()
        .filter(s -> s.toLowerCase().contains("java"))
        .filter(s -> s.length() > 4)
        .toList();

// ── FILTRAR POR FECHAS ─────────────────────────────────────────
List<Persona> de2000 = personas.stream()
        .filter(p -> p.getFechaNacimiento().isAfter(LocalDate.of(1999, 12, 31)))
        .toList();

// ── ELIMINAR de la colección original (aquí NO hay stream) ────
personas.removeIf(p -> p.edad() < 18);      // ✅ la forma correcta
```

### 8.2 `filter` + `sorted` + `limit` = "los 3 mejores"

```java
// Los 3 productos más caros
List<Producto> top3 = productos.stream()
        .filter(p -> p.getPrecio().compareTo(BigDecimal.ZERO) > 0)
        .sorted(Comparator.comparing(Producto::getPrecio).reversed())
        .limit(3)
        .toList();
```

> 🧠 **Orden mental:** primero **reducir** el universo (`filter`), luego **ordenar**, luego **cortar** (`limit`). Si haces `limit` antes de `sorted`, te quedas con 3 cualquiera.

### 8.3 Filtrar con predicados guardados (reutilización)

```java
public class Filtros {
    public static final Predicate<Persona> MAYOR_DE_EDAD = p -> p.edad() >= 18;
    public static final Predicate<Persona> NACIDO_ANTES_DE_1980 =
            p -> p.getFechaNacimiento().getYear() < 1980;
    public static final Predicate<Persona> NOMBRE_NO_VACIO =
            p -> p.getNombre() != null && !p.getNombre().isBlank();

    public static List<Persona> aplicar(List<Persona> origen, Predicate<Persona> criterio) {
        return origen.stream().filter(criterio).toList();
    }
}

// Uso
List<Persona> res = Filtros.aplicar(personas, Filtros.MAYOR_DE_EDAD.and(Filtros.NACIDO_ANTES_DE_1980));
```

### 8.4 Filtros en Spring Data JPA: **que filtre la base de datos, no Java**

Este es el salto de calidad. Cargar 50.000 filas en memoria y filtrarlas con un stream es **el pecado capital** de las aplicaciones web.

```java
// ❌ MAL: trae TODO y filtra en Java
public List<Producto> caros() {
    return productoRepository.findAll().stream()
            .filter(p -> p.getPrecio().compareTo(min) > 0)
            .toList();
}

// ✅ BIEN: el WHERE lo hace la BD (una sola query, solo los que interesan)
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByPrecioGreaterThan(BigDecimal min);
    List<Producto> findByNombreContainingIgnoreCase(String texto);
    List<Producto> findByCategoriaAndPrecioLessThan(String categoria, BigDecimal max);
}

// ✅ También: Specification (filtros dinámicos combinables)
Specification<Producto> spec = (root, q, cb) ->
        cb.and(cb.greaterThan(root.get("precio"), min),
               cb.equal(root.get("activo"), true));
List<Producto> res = productoRepository.findAll(spec);
```

> 🗣️ **Toque Reddit:** *"Your database has an index for that. Your ArrayList does not."* — frase que aparece cada vez que alguien sube un `findAll()` de 200 MB para filtrar tres registros. **Filtra lo más cerca posible del dato.**

---

## 9. `Optional`: el miedo a los nulos

### 9.1 Qué es

Un contenedor que puede tener **un valor** o estar **vacío**. Nació para eliminar los `NullPointerException` y para forzarte a mirar la ausencia de datos.

```java
Optional<Persona> p = personas.stream().filter(x -> x.getDni() == 5).findFirst();

if (p.isPresent()) {
    Persona persona = p.get();        // ⚠️ funciona, pero es la forma "a vieja"
}
p.ifPresent(persona -> System.out.println(persona));     // ✅ si hay
p.ifPresentOrElse(
        System.out::println,
        () -> System.out.println("no encontrada"));      // ✅ si hay / si no hay
```

### 9.2 Los métodos que sí usas

```java
Optional<String> nombre = Optional.ofNullable(buscar(nombreDado));

nombre.map(String::toUpperCase).orElse("SIN NOMBRE");   // transformar + valor por defecto
nombre.filter(s -> s.length() > 3);                    // filtrar dentro del Optional
nombre.orElseGet(() -> calcularPorDefecto());          // perezoso: solo se calcula si hace falta
nombre.orElseThrow(() -> new PersonaNoEncontrada());   // explota si está vacío
nombre.ifPresent(System.out::println);
nombre.isPresent(); nombre.isEmpty();
```

### 9.3 `orElse` vs `orElseGet` vs `orElseThrow`

```java
Optional<Persona> op = buscarPersona(id);

op.orElse(new Persona());                 // ⚠️ CREA el objeto SIEMPRE, aunque haya valor
op.orElseGet(() -> new Persona());        // ✅ solo lo crea si el Optional está vacío
op.orElseThrow(() -> new NoExiste());     // ✅ si no hay valor, no hay retorno implícito
```

> 🧠 **Regla:** el argumento de `orElse` es **eager** (se evalúa ya). Si construirlo es caro (consulta, `new`, lectura de fichero) → `orElseGet`.

### 9.4 Prohibiciones (lo verás en code reviews)

```java
// ❌ Optional como campo de clase
private Optional<String> email;

// ❌ Optional como parámetro de método
public void enviar(Optional<String> email) { ... }

// ❌ Optional dentro de una entidad JPA (rompe el mapeo)

// ❌ new Optional<>()  → el constructor es privado

// ❌ Optional.get() sin comprobar → exactamente el NPE que querías evitar,
//    solo que ahora con una pila de excepción más larga

// ✅ Optional es para DEVOLVER de un método que puede no encontrar nada
public Optional<Persona> findById(long id) { ... }
```

> 🗣️ **Toque Reddit:** el comentario clásico es *"Optional is Java's way of saying 'I know this might be null, but I refuse to deal with it here'"*. Exagerado, pero en el fondo: **`Optional` no arregla un diseño con nulos por todas partes; solo señala el punto donde algo puede faltar.**

### 9.5 `Optional<List<T>>` → casi siempre es `List<T>`

```java
// ❌ redundante: un Optional que contiene una colección que ya puede estar vacía
Optional<List<Persona>> raro;

// ✅ una lista vacía ya significa "no hay nada"
List<Persona> normal = List.of();
```

---

## 10. Datos de verdad: fechas, dinero, records y enums

### 10.1 Fechas: `java.time` (Java 8+, JSR-310) — único correcto desde 2016

| Clase | Para qué | Ejemplo |
|---|---|---|
| `LocalDate` | solo fecha (cumpleaños, vencimientos) | `LocalDate.of(1985, 9, 9)` |
| `LocalTime` | solo hora (horario de apertura) | `LocalTime.of(9, 30)` |
| `LocalDateTime` | fecha+hora **sin zona** (¡cuidado!) | `LocalDateTime.now()` |
| `Instant` | punto exacto en la línea UTC (auditorías, `created_at`) | `Instant.now()` |
| `ZonedDateTime` | fecha+hora+zona (eventos globales) | `ZonedDateTime.now(ZoneId.of("Europe/Madrid"))` |
| `Duration` | cantidad de tiempo (timeouts) | `Duration.ofMinutes(30)` |
| `Period` | cantidad de años/meses/días (edad) | `Period.ofYears(18)` |
| `DateTimeFormatter` | formatear/parsear (inmutable, thread-safe) | `DateTimeFormatter.ofPattern("dd/MM/yyyy")` |

```java
LocalDate nacimiento = LocalDate.of(1985, 9, 9);
LocalDate hoy        = LocalDate.now();

int edad = (int) ChronoUnit.YEARS.between(nacimiento, hoy);   // forma robusta de calcular edad
nacimiento.plusYears(1).minusMonths(2).withDayOfMonth(1);
nacimiento.isBefore(hoy); nacimiento.getDayOfWeek(); nacimiento.getYear();

// Formato
DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
String txt = nacimiento.format(f);           // "09/09/1985"
LocalDate otra = LocalDate.parse("09/09/1985", f);

// ISO-8601 (lo que devuelven y esperan las APIs REST)
LocalDate.parse("1985-09-09");
Instant.parse("2026-12-15T10:00:00Z");
```

**Regla para no equivocarte nunca:** *si el usuario lo ve en el calendario → `LocalDate`. Si es un momento exacto del universo → `Instant`. Si cruza zonas horarias → `ZonedDateTime`. Evita `LocalDateTime` salvo que la zona sea fija e implícita.*

### 10.2 Dinero: `BigDecimal` (y por qué `double` es un crimen)

```java
// ❌ 0.1 + 0.2 != 0.3 en coma flotante
double precio = 0.1 + 0.2;      // 0.30000000000000004

// ✅
BigDecimal a = new BigDecimal("0.1");        // desde String
BigDecimal b = BigDecimal.valueOf(0.2);      // desde double (usa la representación decimal exacta)
BigDecimal c = a.add(b);                     // 0.3

// ⚠️ NUNCA uses new BigDecimal(0.1) → arrastra el error de punto flotante
// Comparar
a.compareTo(c);    // ✅ compara VALOR: -1, 0, 1   ← usa esto
a.equals(c);       // ⚠️ compara valor Y escala: 1.0 vs 1.00 → FALSE

// Redondeo siempre explícito
BigDecimal total = precio.multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
```

> 🧠 **`compareTo` para comparar, `equals` solo si el escala también debe coincidir.** Es el fallo clásico de los carritos de la compra (y de la UD del proyecto).

### 10.3 `record`: el constructor que no tienes que escribir

```java
// Antes (20 líneas de boilerplate)
public class Persona {
    private final int dni;
    private final String nombre;
    // constructor, getters, equals, hashCode, toString...
}

// Ahora (una línea)
public record Persona(int dni, String nombre, String apellidos, LocalDate fechaNacimiento) {

    // El compilador te da: constructor, accessors nombre(), apellidos(),
    // equals(), hashCode(), toString()  → y es INMUTABLE y final

    // Compact constructor = validación / copia defensiva en la creación
    public Persona {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("nombre obligatorio");
        }
        apellidos = apellidos == null ? "" : apellidos.strip();
    }

    // Métodos propios: los records son clases normales
    public int edad() {
        return (int) ChronoUnit.YEARS.between(fechaNacimiento, LocalDate.now());
    }
}

var p = new Persona(5, "Zinedine", "Zidane", LocalDate.of(1972, 6, 23));
p.nombre();   // accessor, NO getNombre()  ← ¡cambio importante!
```

**Cuándo:** DTOs de entrada/salida, valores inmutables, resultado de una query con proyección, enums con comportamiento... **Cuándo NO:** entidades JPA (necesitan constructor sin argumentos y setters), clases con herencia, objetos que necesitas mutar.

> 💡 **Copia defensiva en records:** `record Pedido(List<String> tags)` es **inmutable solo en la referencia**. Si la lista es mutable, mete `tags = List.copyOf(tags);` en el compact constructor. Es el detalle que separa un junior de un mid.

### 10.4 Pattern matching: `instanceof` y `switch` modernos

```java
// ❌ Antes
if (obj instanceof Persona) {
    Persona p = (Persona) obj;      // cast manual, y si te equivocas → ClassCastException
    System.out.println(p.nombre());
}

// ✅ Java 16+ (final)
if (obj instanceof Persona p) {
    System.out.println(p.nombre()); // el binding se crea solo si el instanceof es true
}

// ✅ Java 21+ switch con patrones (final) + records
sealed interface Resultado permits Exito, ErrorCarga {}
record Exito(String datos) implements Resultado {}
record ErrorCarga(String motivo) implements Resultado {}

String mensaje = switch (resultado) {
    case Exito e       -> "OK: " + e.datos();
    case ErrorCarga er -> "Fallo: " + er.motivo();
    // sin default: si añades un 3º caso, TODO switch deja de compilar → el compilador te avisa
};
```

### 10.5 Enums con lógica (no son solo constantes)

```java
public enum EstadoPedido {
    NUEVO("Pendiente de preparar"),
    ENVIADO("En camino"),
    ENTREGADO("Completado");

    private final String descripcion;
    EstadoPedido(String descripcion) { this.descripcion = descripcion; }
    public String getDescripcion() { return descripcion; }

    public boolean esFinal() { return this == ENTREGADO; }
}

// Recorrer, filtrar, buscar
List<EstadoPedido> finales = Arrays.stream(EstadoPedido.values())
        .filter(EstadoPedido::esFinal)
        .toList();

// Con pattern matching (Java 21+)
String txt = switch (estado) {
    case NUEVO, ENVIADO -> "En curso";
    case ENTREGADO      -> "Cerrado";
};
```

---

## 11. Tabla grande: qué está deprecated, por qué y qué lo sustituye

> **Cómo leer esta tabla:** 🗑️ = **deprecated / retirado** (el compilador o la doc lo avisa). ⚠️ = **legacy / desaconsejado** (no está marcado como `@Deprecated`, pero es de otro siglo). ✅ = lo que se usa hoy.
>
> **No lo borres de tu cabeza: guárdalo con su sustituto.** Verás estas cosas en los PDFs del profe y en proyectos reales.

### 11.1 Colecciones y estructuras

| ¿Qué? | Estado | ¿Por qué está malo? | Sustituto actual (✅) |
|---|---|---|---|
| `Vector<T>` | ⚠️ legacy (Java 1.0) | Cada método es `synchronized` → candados innecesarios; API antigua (`addElement`, `elementAt`); sincronizado ≠ seguro en hilos | `ArrayList` (+ `CopyOnWriteArrayList` si necesitas hilo) |
| `Stack<T>` | ⚠️ legacy (doc recomienda `Deque`) | Hereda de `Vector` (mismo problema) y su API mezcla pila con lista | `ArrayDeque` (`push`/`pop`/`peek`) |
| `Hashtable<K,V>` | ⚠️ legacy | Sincronizado por defecto, no acepta `null`, API pre-Collections (`keys()`, `elements()`) | `HashMap` / `ConcurrentHashMap` |
| `Dictionary`, `Enumeration` | ⚠️ legacy | Predecesores de `Map` e `Iterator` | `Map`, `Iterator` |
| `Properties` | ✅ sigue vivo | Extiende `Hashtable`, pero **se usa** para ficheros de configuración | `Properties` + `@ConfigurationProperties` en Spring |
| `Observable`, `Observer` | 🗑️ **deprecated for removal** (Java 9) | API no extensible, problemas de concurrencia | `Flow` API (Java 9), `CompletableFuture`, reactive streams |
| `Arrays.asList(...)` como lista editable | ⚠️ trampa | Tamaño fijo: `add()`/`remove()` lanzan `UnsupportedOperationException` | `List.of(...)` (inmutable) o `new ArrayList<>(List.of(...))` |
| `Collections.sort(lista)` | ⚠️ innecesario | Estilo pre-Java 8 | `lista.sort(comparator)` o `stream().sorted()` |
| `Comparator` anónimo con 20 líneas | ⚠️ verboso | Boilerplate enorme | `Comparator.comparing(Persona::getNombre)` / lambda |
| `Iterator.remove()` | ⚠️ innecesario | Hay que gestionar el iterador a mano | `lista.removeIf(predicado)` |
| Bucles indexados "por costumbre" | ⚠️ no es error, pero... | Más ruido, más errores de índice | `for (T x : lista)` o `stream()` |

### 11.2 Fechas y horas

| ¿Qué? | Estado | ¿Por qué? | Sustituto (✅) |
|---|---|---|---|
| `java.util.Date` | ⚠️ **de facto obsoleto** (muchos métodos 🗑️ desde JDK 1.1) | Mutable, sin zona clara, API confusa (meses desde 0) | `Instant`, `LocalDate`, `ZonedDateTime` |
| `Calendar` / `GregorianCalendar` | ⚠️ legacy | Verboso, mutable, no tipado, errores garrafales | `LocalDate` / `ZonedDateTime` |
| `SimpleDateFormat` | 🗑️ obsoleto + **no es thread-safe** | Tiene estado mutable → en un `@Service` singleton produce fechas **rotas intermitentemente** en producción | `DateTimeFormatter` (inmutable, se puede compartir como `static final`) |
| `java.sql.Date/Time/Timestamp` | ⚠️ | Subclases raras de `Date` | `LocalDate`, `LocalTime`, `Instant` |
| `new Date()` en entidades JPA | ⚠️ | Mutable + problemas de zona | `Instant` (columna `TIMESTAMP`) |
| `date.getTime()` / `after()`/`before()` | ⚠️ | API primitiva | `isBefore()`, `isAfter()`, `until()` |

```java
// ❌ El error que parte servidores
private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");  // compartido por todos los hilos
// ✅
private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");
```

### 11.3 Strings, primitivos y numéricos

| ¿Qué? | Estado | Sustituto (✅) |
|---|---|---|
| `StringBuffer` | ⚠️ sincronizado sin necesidad | `StringBuilder` |
| Concatenar en bucle con `+` | ⚠️ crea un objeto nuevo por iteración | `StringBuilder` (o `Collectors.joining()` en streams) |
| `new Integer(5)`, `new Double(...)` | 🗑️ **deprecated desde Java 9** | `Integer.valueOf(5)`, autoboxing `5`, `Integer.parseInt("5")` |
| `String.equals` con `==` | ❌ error garrafal | `equals()` / `equalsIgnoreCase()` / `Objects.equals()` |
| `==` con `Integer` en rangos > 127 | ❌ trampa del *cache de autoboxing* | `Integer.valueOf(x).equals(y)` o `x.compareTo(y) == 0` |
| `float`/`double` para dinero | ❌ imprecisión binaria | `BigDecimal` |
| `Class.newInstance()` | 🗑️ **deprecated desde Java 9** | `cls.getDeclaredConstructor().newInstance()` |
| `finalize()` | 🗑️ **deprecated para eliminación**; deshabilitado por defecto desde Java 18 | `java.lang.ref.Cleaner` o gestionar recursos con `try-with-resources` |
| `Thread.stop()/suspend()/resume()` | 🗑️ **retirados** | `java.util.concurrent`, `ReentrantLock`, `ExecutorService` |
| `wait()/notify()` a mano | ⚠️ fácil de equivocarse | `BlockingQueue`, `CountDownLatch`, `CompletableFuture` |
| `Math.random()` | ⚠️ limitado y lento | `RandomGenerator` / `ThreadLocalRandom.current().nextInt(n)` |

### 11.4 E/S de ficheros

| ¿Qué? | Estado | Sustituto (✅) |
|---|---|---|
| `new File(...)` | ⚠️ API antigua (métodos de directorio rotos en Windows) | `java.nio.file.Path`, `Files` |
| `BufferedReader` + `while(readLine())` para todo | ⚠️ verboso | `Files.readAllLines(p)`, `Files.lines(p)` (¡con stream!), `Files.writeString(p, txt)` |
| **`BufferedInputStream` / `BufferedOutputStream`** (PDF del profe) | ✅ **sigue siendo válido** y explica muy bien el buffer | Alternativa moderna para copiar: **`entrada.transferTo(salida)`** (Java 9) o `Files.copy(origen, destino, REPLACE_EXISTING)` |
| Copiar a mano con bucle de `byte[]` | ⚠️ | `InputStream.transferTo(OutputStream)` |
| `URL.openConnection()` / `URLConnection` | ⚠️ API antigua, bloqueante, con problemas TLS | `java.net.http.HttpClient` (Java 11) / `RestClient` (Spring) |
| `mark()` / `reset()` de `BufferedInputStream` | ✅ válido ( multimedia, retroceso) | Sigue existiendo; en Spring, para streams HTTP usa `InputStream` + buffers |

> 📝 **Nota sobre el PDF del profesor:** lo de `BufferedInputStream` **no está obsoleto**. Es exacto: el buffer intermedio ajusta velocidades y `mark()/reset()` permite retroceder. Lo que ha cambiado es *cómo se copian ficheros hoy* (una línea con `transferTo`). **Conserva el concepto, actualiza la línea de código.**

### 11.5 Lenguaje y estilo

| ¿Qué? | Estado | Sustituto (✅) |
|---|---|---|
| `if (o instanceof Persona) { Persona p = (Persona) o; }` | ⚠️ | `if (o instanceof Persona p)` (Java 16+) |
| `if/else if` encadenado sobre tipos | ⚠️ | `switch` con patrones (Java 21+) |
| `equals`/`hashCode` escritos a mano | ⚠️ | `record` (se generan) o `Objects.hash(...)` si es clase mutable |
| `getX()`/`setX()` en DTOs | ⚠️ boilerplate | `record` |
| `try { ... } catch { ... } finally { cerrar }` | ⚠️ propenso a errores | **try-with-resources** (Java 7): `try (var in = Files.newInputStream(p)) { ... }` |
| `e.printStackTrace()` | 🗑️ desaconsejado en producción | `log.error("fallo al cargar {}", id, e);` |
| `System.out.println` para depurar | ⚠️ | `Logger` (ya lo pide la hoja de ampliación del profe) / `log.debug()` |
| `var` por todas partes | ⚠️ | Úsalo donde el tipo es obvio (`var p = new Persona(...)`), no donde lo oculta |
| Comentarios `// TODO` eternos | ⚠️ | o se resuelve, o se crea issue |

### 11.6 Java SE retirado de verdad (para que sepas por qué tu profe dice "esto ya no existe")

| Característica | Estado | Motivo / sustituto |
|---|---|---|
| **API Applet** | 🗑️ **eliminada en Java 26** (JEP 504, mar 2026) | Los applets murieron hace 15 años con el fin de Flash. Ya no existe ni la clase `java.applet.Applet` |
| **`SecurityManager`** | 🗑️ **deshabilitado permanentemente desde Java 24** (JEP 486) | Nunca funcionó bien como seguridad real. Alternativa: módulos JPMS, políticas del contenedor, `SecurityManager` de JVM para herramientas |
| API de módulos (`module-info.java`) | ✅ recomendada en librerías | No es obligatoria en apps, pero ordena el classpath |
| Java 8 (`1.8`) | ⚠️ sin soporte de seguridad desde 2022 | **Java 17 / 21 / 25** |
| `javax.*` (Servlet, JPA, Validation) | 🗑️ **eliminado en Spring Boot 3** (2022) | `jakarta.*` |

### 11.7 Spring Boot / Spring Framework

| ¿Qué? | Estado | Sustituto (✅) |
|---|---|---|
| `javax.servlet.*`, `javax.persistence.*`, `javax.validation.*` | 🗑️ eliminado desde Boot 3 | `jakarta.servlet.*`, `jakarta.persistence.*`, `jakarta.validation.*` |
| `RestTemplate` | 🗑️ **deprecated en Spring Framework 7.1 / Boot 4.2** (nov 2026), se eliminará en 8.0 | **`RestClient`** (API fluida y bloqueante) o **HTTP Service Clients** (`@HttpExchange`) |
| `TestRestTemplate` | 🗑️ deprecated en Boot 4.2 | **`RestTestClient`** |
| `WebClient` para llamadas bloqueantes | ⚠️ | `RestClient`; `WebClient` **solo** si ya estás en reactivo (WebFlux) |
| Jackson 2 (`com.fasterxml.jackson.databind.ObjectMapper`) | ⚠️ **vende deprecated** en Boot 4 (va a Jackson 3) | Jackson 3: `tools.jackson.databind.json.JsonMapper` |
| `@MockBean` / `@SpyBean` (Spring) | 🗑️ deprecated desde Boot 3.4 | **`@MockitoBean` / `@MockitoSpyBean`** (Spring Framework 6.2+) |
| `META-INF/spring.factories` para autoconfiguración | 🗑️ Boot 3 ya no lo lee | `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` |
| `spring-boot-autoconfigure` monolítico | ⚠️ Boot 3 y anteriores | Boot 4: starters modulares (`spring-boot-starter-webmvc`, etc.) |
| Inyección por campo `@Autowired private X x;` | ⚠️ desaconsejado (no testeable, oculta dependencias) | **inyección por constructor** (con `record` o `final` fields) |
| Entidad JPA devuelta tal cual por el REST | ⚠️ | **DTO con `record`** + mapeo explícito |
| `Hibernate Criteria` API antigua | 🗑️ eliminada en Hibernate 5 | JPA `CriteriaBuilder` / JPQL / Spring Data `Specification` |
| `SessionFactory` + `Session` a mano | ⚠️ | `EntityManager` / repositorios Spring Data |
| `spring.jpa.open-in-view=true` (default) | ⚠️ esconde problemas de rendimiento | `false` + `@Transactional` bien colocado (ver apuntes UD4) |
| Hilos: crear `Thread` a mano | ⚠️ | `ExecutorService` y, en 2026, **virtual threads**: `spring.threads.virtual.enabled=true` |

> 🗣️ **Toque Reddit (el mejor del tema):** en r/SpringBoot hay un mensaje que se repite cada vez que sale una versión nueva: *"Every Spring Boot upgrade is just renaming half your imports and pretending it was always like that"*. Y la contraparte útil: *"RestTemplate is not dead, it's just deprecated, which in Spring terms means 'we'll remove it in three major versions while you write new code with it anyway'"*. **Ríete, pero apunta el sustituto.**

---

## 12. En Spring Boot 4: dónde encaja todo esto

Hasta aquí es Java puro. Ahora, cómo se ve **en una aplicación web real de 2026**.

### 12.1 El mapa mental completo (de la petición al dato)

```
Petición HTTP  /api/productos?cat=libros&precioMin=10
      ↓
@RestController          ← recibe, valida (@Valid), no piensa
      ↓  record DTO de entrada (con jakarta.validation)
@Service                 ← LÓGICA: aquí viven los filtros, streams y reglas
      ↓  Specification / query derivada  ← ¡el filtro baja a la BD!
@Repository              ← genera el SQL
      ↓
@Entity (JPA)            ← la fila
      ↓
record DTO de salida     ← lo que el cliente se lleva (¡nunca la entidad!)
```

### 12.2 Ejemplo completo: filtrar productos (el escenario típico de DAW)

**DTOs (records, inmutables):**

```java
public record ProductoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotNull @DecimalMin("0.01") BigDecimal precio,
        String categoria
) {}

public record ProductoResponse(
        Long id, String nombre, BigDecimal precio, String categoria
) {}
```

**Controlador (recibe y valida, no filtra):**

```java
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {   // inyección por constructor ✅
        this.servicio = servicio;
    }

    @GetMapping
    public List<ProductoResponse> buscar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) BigDecimal precioMin) {
        return servicio.buscar(categoria, precioMin);   // el controlador solo delega
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(req));
    }
}
```

**Servicio (aquí vive lo funcional):**

```java
@Service
public class ProductoService {

    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) { this.repo = repo; }

    public List<ProductoResponse> buscar(String categoria, BigDecimal precioMin) {
        // 1) Filtro DINÁMICO → Specification (lo traduce la BD a WHERE)
        Specification<Producto> spec = Specification.where(null);

        if (categoria != null && !categoria.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("categoria"), categoria));
        }
        if (precioMin != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("precio"), precioMin));
        }

        // 2) Consulta + 3) transformación a DTO en el mismo pipeline
        return repo.findAll(spec).stream()
                .map(this::toResponse)          // Function entidad → DTO
                .toList();
    }

    public ProductoResponse crear(ProductoRequest req) {
        Producto p = new Producto(req.nombre(), req.precio(), req.categoria());
        return toResponse(repo.save(p));
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getPrecio(), p.getCategoria());
    }
}
```

**Repositorio:**

```java
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Consultas derivadas: el nombre ES la query (sin escribir SQL)
    List<Producto> findByCategoria(String categoria);
    List<Producto> findByPrecioGreaterThanEqual(BigDecimal min);
    List<Producto> findByNombreContainingIgnoreCase(String texto);

    // Contar sin traer los objetos
    long countByCategoria(String categoria);
}
```

### 12.3 Las 5 reglas de oro del código funcional en Spring

1. **El filtro pesado va a la BD** (`findBy...`, `Specification`). En Java solo lo que ya vino.
2. **`stream()` en el servicio está bien** para *transformar* (entidad → DTO), no para *consultar*.
3. **`@Transactional` en el servicio**, nunca en el controlador ni en el repositorio.
4. **Devuelve `record` DTOs**, no entidades: evitas `LazyInitializationException`, fugas de datos y acoples a la BD.
5. **`Optional` solo en métodos de servicio/repositorio que pueden no encontrar nada.** En el controlador, `orElseThrow` + `@ResponseStatus` o `ResponseEntity.notFound()`.

### 12.4 Virtual threads: la novedad que sí te afecta (2026)

```yaml
# application.yml
spring:
  threads:
    virtual:
      enabled: true     # sigue siendo opt-in (false por defecto incluso en Boot 4.2)
```

- Cada petición corre en un **hilo virtual** → cientos de miles de peticiones esperando I/O sin comerse hilos del SO.
- **No acelera el CPU.** Solo acelera lo que *espera* (BD, llamadas REST, disco).
- **Trampa:** un `synchronized` alrededor de I/O "clava" el hilo virtual → usa `ReentrantLock`.
- **Trampa 2:** con 100.000 hilos virtuales, el **pool de conexiones de la BD** se convierte en el cuello de botella. Ajústalo a lo que la BD aguanta, no al número de hilos.

> 🧠 **Mentalízalo:** *antes teníamos pocos hilos y mucha espera; ahora tenemos hilos de sobra y la limitación es la base de datos.* Por eso, otra vez: **filtra en la BD**.

### 12.5 Dónde usas lo de estos apuntes en el proyecto de clase

| Parte del proyecto | Qué de aquí aplica |
|---|---|
| Recorrer un carrito y calcular totales | `stream()` + `reduce` / `BigDecimal` |
| Listar productos filtrados por categoría | `filter` en BD (`findBy...`) + `stream()` para el DTO |
| Validar el pedido antes de guardarlo | `record` + `jakarta.validation` + `Predicate` |
| Agrupar líneas del pedido por producto | `Collectors.groupingBy` |
| Mostrar los 5 más vendidos | `sorted(...).limit(5)` |
| Sesión del usuario | no toques colecciones compartidas sin sincronizar |
| Fechas de pedido | `Instant` + `DateTimeFormatter` |

---

## 13. Rendimiento: cuándo un stream te hace más lento

### 13.1 Datos reales (medidos, no de oídas)

Benchmark publicado en 2026 con **1 millón** de elementos (Java 21):

| Operación | `for` clásico | Stream (`mapToDouble`) | Stream con boxing |
|---|---|---|---|
| filtrar + sumar | 11,6 ms | 18,2 ms | 21,3 ms |
| agrupar por ciudad | 20,5 ms | 22,0 ms | — |

**Qué dicen los números:**

1. El bucle es más rápido, **pero la diferencia son milisegundos**. Una consulta a la BD cuesta más que todo eso junto.
2. **Cómo escribes el stream importa más que stream vs bucle**: `.mapToInt(...).sum()` gana a `.map(...).reduce(0, Integer::sum)` por el autoboxing.
3. `parallelStream()` en una máquina de pocos núcleos **no aporta nada** (18,4 vs 18,2 ms).

> 🗣️ **Toque Reddit:** la frase mítica de r/java: *"Premature optimization is the root of all evil, but so is premature pessimism about streams"* — y en el otro extremo, el hilo *"Never. Ever. Ever."* donde alguien prohíbe streams en todo su proyecto. **Ambos extremos están mal.** La respuesta adulta: *legibilidad primero, medición después*.

### 13.2 Cuándo SÍ usar stream

- Filtrar, transformar, resumir o agrupar una colección.
- Cuando el código se lee como una secuencia de pasos.
- Cuando no has medido un problema real de rendimiento.

### 13.3 Cuándo NO (usa un `for`)

- Necesitas **salir anticipadamente** con lógica compleja (`break`, `continue`, `return` desde dentro).
- Estás **mutando** estado local de forma complicada (una lambda no puede tocar variables no `final`).
- La versión con stream necesita 3 lambdas anidadas y un collector imposible de leer.
- Estás en un **camino crítico** y ya has medido que es lento.

```java
// Mejor como bucle: salir en cuanto encuentres
for (Persona p : personas) {
    if (p.getNombre().equals("buscar")) {
        encontrado = p;
        break;                     // ← un stream no puede hacer esto limpiamente
    }
}

// Mejor como stream: filtrar + transformar + recolectar
List<String> nombres = personas.stream()
        .filter(p -> p.edad() >= 18)
        .map(Persona::getNombre)
        .toList();
```

### 13.4 Reglas de oro de rendimiento

1. **`filter` antes que `map`** → procesas menos elementos.
2. **Streams primitivos** (`mapToInt`, `mapToDouble`) → evita boxing.
3. **`count()` en vez de `collect().size()`** → no materializa nada.
4. **`anyMatch/findFirst` en vez de `filter().collect()`** → cortan en el primero.
5. **`parallelStream()` solo si:** muchos datos + coste alto por elemento + núcleos de sobra + medido. Y **no** con `limit`, `findFirst`, `sorted`, `distinct` (son operaciones que cuestan en paralelo).
6. **Estructuras fáciles de partir** para paralelo: `ArrayList` ✅, `HashSet`/`TreeSet` ✅, `LinkedList` ❌.
7. **El mejor filtro es el `WHERE` de la BD**, no un `filter()` de Java.

---

## 14. La receta mental: los "clics" paso a paso

Esto es lo que querías: **el guion que sigues en tu cabeza** cuando te sientas a programar.

### Clic 1 — Antes de escribir: la pregunta de la colección

```
Tengo una colección y necesito algo de ella.
│
├─ ¿Quiero CAMBIARLA (añadir/borrar/modificar)?
│    └─ SÍ → NO uses stream. Usa removeIf(), add(), set() o un for clásico.
│
├─ ¿Quiero transformar cada elemento a otro tipo?
│    └─ map()   (o mapToInt si es número)
│
├─ ¿Quiero quedarme solo con algunos?
│    └─ filter(predicado)
│
├─ ¿Quiero saber SI CUMPLEN algo?
│    ├─ ¿Al menos uno?   → anyMatch()
│    ├─ ¿Todos?          → allMatch()
│    ├─ ¿Ninguno?        → noneMatch()
│    └─ (NUNCA: filter + collect + size() > 0)
│
├─ ¿Quiero CONTAR?
│    └─ count()   (nunca filter + collect + size)
│
├─ ¿Quiero el PRIMERO que cumpla?
│    └─ filter(...).findFirst()  → Optional
│
├─ ¿Quiero ORDENAR y quedarme con N?
│    └─ sorted(comparator).limit(N)     ← ¡ordenar ANTES de cortar!
│
├─ ¿Quiero AGRUPAR?
│    └─ Collectors.groupingBy(clave, downcollector)
│
├─ ¿Quiero UNIR todo en un String?
│    └─ Collectors.joining(", ")
│
└─ ¿Quiero reducirlo a UN valor?
     └─ reduce(...) / sum() / max() / min()
```

### Clic 2 — El orden de la cadena (léelo como una frase)

```
fuente → [filtrar] → [transformar] → [ordenar] → [cortar] → terminal
         filter      map              sorted      limit      toList/count/anyMatch
```

*Regla:* **cuanto más arriba filtras, menos trabajo.** Y **nunca** hagas `limit()` antes de `sorted()` si querías "los N mejores".

### Clic 3 — ¿Esto es Java o es la base de datos?

```
¿El filtro depende de datos que YA están cargados en memoria?
   ├─ SÍ (pocos elementos, lógica de negocio) → stream en Java ✅
   └─ NO (pueden ser miles desde la BD) → consulta JPA / Specification ❌ no stream
```

### Clic 4 — Al escribir una lambda, pregúntate 3 cosas

1. **¿Cuál es mi interfaz funcional?** → `Predicate` (boolean), `Function` (transforma), `Consumer` (hace algo), `Supplier` (crea).
2. **¿Necesito los tipos?** → No. Borra `String`, `Integer`... el compilador infiere.
3. **¿Puedo usar referencia a método?** → Si la lambda solo llama a un método existente (`p -> p.getNombre()` → `Persona::getNombre`), úsala.

### Clic 5 — Antes de dar por bueno el código

- [ ] ¿He **mutado** algo dentro de una lambda? (casi siempre es un error)
- [ ] ¿He usado `.get()` sobre un `Optional` sin comprobar?
- [ ] ¿He cargado **toda** la BD para filtrar en Java?
- [ ] ¿He usado `==` con Strings o con `Integer`?
- [ ] ¿He usado `double` para dinero?
- [ ] ¿He puesto `limit` **después** de `sorted`?
- [ ] ¿La cadena cabe en pantalla o hay que extraerla a un método?
- [ ] ¿Esto es legacy (`Date`, `Vector`, `RestTemplate`) y lo he marcado?

---

## 15. Errores típicos de examen y de producción

| # | Error | Qué pasa realmente | Solución |
|---|---|---|---|
| 1 | `nums.remove(1)` en `List<Integer>` | borra por **índice**, no por valor | `remove(Integer.valueOf(1))` o `removeIf` |
| 2 | `if (s == "hola")` | compara **referencias**, no contenido | `s.equals("hola")` o `"hola".equals(s)` |
| 3 | `Integer a = 128, b = 128; a == b` | fuera del cache (-128..127) son objetos distintos | `a.equals(b)` / `a.compareTo(b) == 0` |
| 4 | `list.get(list.size())` | `IndexOutOfBounds` | el último es `size() - 1` |
| 5 | Recorrer con `i <= array.length` | `ArrayIndexOutOfBoundsException` | `i < array.length` |
| 6 | `filter(...).collect(toList()).size() > 0` | procesa todo y crea lista para un boolean | `anyMatch(...)` |
| 7 | `filter(...).collect(toList()).size()` para contar | materializa todo | `.count()` |
| 8 | `limit(3)` antes de `sorted()` | te quedas 3 **cualesquiera** | `sorted(...).limit(3)` |
| 9 | Recorrer un stream dos veces | `IllegalStateException` | crea otro stream o guarda el resultado |
| 10 | `stream()` para borrar elementos de la lista | `UnsupportedOperationException` | `removeIf(...)` |
| 11 | Lambda que modifica una variable exterior | no compila (effectively final) | copia a otra variable o usa un array de 1 elemento |
| 12 | `List.of(...).add(x)` | `UnsupportedOperationException` | `new ArrayList<>(List.of(...))` |
| 13 | `Arrays.asList(...).add(x)` | igual: tamaño fijo | igual que arriba |
| 14 | `new BigDecimal(0.1)` | arrastra el error binario | `new BigDecimal("0.1")` o `valueOf` |
| 15 | `1.0` `.equals(1.00)` en `BigDecimal` | **false** (escala distinta) | `compareTo(...) == 0` |
| 16 | `SimpleDateFormat` en un campo `static` de un `@Service` | fechas rotas **solo en producción** | `DateTimeFormatter` |
| 17 | `p.getNombre()` sobre `record` | no compila | `p.nombre()` (accessor sin `get`) |
| 18 | `Optional.get()` sin comprobar | NPE con otra cara | `orElseThrow()` / `ifPresent` |
| 19 | Imprimir un array | `[I@1b6d3586` | `Arrays.toString(arr)` |
| 20 | `equals()` sin `hashCode()` (o al revés) | el `HashMap`/`distinct()` no encuentra nada | implementa **los dos**, o usa `record` |
| 21 | Cachear `stream()` en un campo | stream de un solo uso → excepción | crea el stream en cada llamada |
| 22 | `import javax.persistence.*` | no compila en Boot 3+ | `import jakarta.persistence.*` |
| 23 | `new Thread(...)` en un `@Service` | cuelgues y recursos perdidos | `ExecutorService` / virtual threads |
| 24 | Devolver la entidad JPA por REST | `LazyInitializationException`, fuga de datos | DTO `record` + mapeo |
| 25 | `e.printStackTrace()` | se pierde en los logs del contenedor | `log.error("...", e)` |

> 🗣️ **Toque Reddit:** el comentario que resume la tabla entera: *"Half of Java bugs are either `==` on Strings, `remove(int)` on a boxed list, or a date formatter shared across threads. The other half is N+1."* — y no exagera.

---

## 16. Chuleta rápida

### Lambda: sintaxis en una línea

```java
(parámetros) -> expresión          // 1 línea, sin return
(parámetros) -> { varias; líneas; return x; }
x -> x * 2                         // 1 parámetro: sin paréntesis
() -> algo                         // 0 parámetros: paréntesis obligatorios
```

### Las 4 interfaces (memoriza la tabla)

```
Function<T,R>    T -> R       apply()
Predicate<T>     T -> boolean test()
Consumer<T>      T -> void    accept()
Supplier<R>     () -> R      get()
```

### Streams: fuente → intermedias → terminal

```java
coleccion.stream().filter(...).map(...).sorted(...).limit(n).toList();
//          filtrar    transformar  ordenar     cortar    materializar
```

### Trampa → solución

```java
filter().collect().size() > 0   →   anyMatch()
filter().collect().size()       →   count()
filter().findFirst()            →   Optional<T>
removeIf(pred)                  →   borrar según condición
sorted().limit(n)               →   top N
groupingBy(clave)               →   Map<clave, List<T>>
List.of(...)                    →   lista inmutable
record Clase(...)               →   DTO sin boilerplate
LocalDate / Instant             →   en vez de Date
BigDecimal                      →   en vez de double
RestClient / @HttpExchange      →   en vez de RestTemplate
jakarta.*                       →   en vez de javax.*
```

### Fechas en una frase

```java
LocalDate → calendario (fecha visible)      LocalTime → hora
Instant   → momento UTC (auditorías)        ZonedDateTime → con zona
Duration  → cuánto tiempo (duración)        Period   → años/meses/días
DateTimeFormatter → formatear (thread-safe)
```

### El orden mental de un filtro

```java
1. ¿Lo hace la BD?   →  sí → Specification / findBy...
2. ¿Lo hace Java?    →  filter → map → sorted → limit → toList
3. ¿Es una consulta? →  anyMatch / allMatch / count / findFirst
4. ¿Es una modificación? → removeIf / add / set (¡nunca stream!)
```

---

## 17. Ejercicios para que el cuerpo aprenda

> Hazlos **sin mirar**, luego compara. Si aciertas a la primera, ya está en tu memoria muscular.

**1.** Dada `List<Integer> nums`, devuelve solo los pares, ordenados de mayor a menor.

<details><summary>Solución</summary>

```java
List<Integer> res = nums.stream()
        .filter(n -> n % 2 == 0)
        .sorted(Comparator.reverseOrder())
        .toList();
```
</details>

**2.** Cuenta cuántas personas nacieron en 1977 **sin crear listas intermedias**.

<details><summary>Solución</summary>

```java
long n = personas.stream()
        .filter(p -> p.getFechaNacimiento().getYear() == 1977)
        .count();
```
</details>

**3.** Devuelve un `Map<String, Long>` con cuántas personas hay por apellido.

<details><summary>Solución</summary>

```java
Map<String, Long> porApellido = personas.stream()
        .collect(Collectors.groupingBy(Persona::getApellidos, Collectors.counting()));
```
</details>

**4.** Borra de la lista (sin stream) todas las personas menores de 18.

<details><summary>Solución</summary>

```java
personas.removeIf(p -> p.edad() < 18);
```
</details>

**5.** Devuelve `true` si **alguna** persona tiene el nombre vacío o nulo.

<details><summary>Solución</summary>

```java
boolean hayRara = personas.stream()
        .anyMatch(p -> p.getNombre() == null || p.getNombre().isBlank());
```
</details>

**6.** Dado un `Map<String, Integer> stock`, devuelve un `List<String>` con las claves que tengan stock > 0, ordenadas alfabéticamente.

<details><summary>Solución</summary>

```java
List<String> conStock = stock.entrySet().stream()
        .filter(e -> e.getValue() > 0)
        .map(Map.Entry::getKey)
        .sorted()
        .toList();
```
</details>

**7.** Escribe la versión **incorrecta** de la 5 y explica por qué es incorrecta.

<details><summary>Solución</summary>

```java
// ❌ procesa TODOS los elementos y construye una lista completa para devolver un booleano
boolean hay = personas.stream()
        .filter(p -> p.getNombre() == null || p.getNombre().isBlank())
        .collect(Collectors.toList()).size() > 0;
// Corte en seco con anyMatch → para en el primero que encuentre.
```
</details>

**8.** Calcula la suma de precios de un carrito usando `BigDecimal` (nunca `double`).

<details><summary>Solución</summary>

```java
BigDecimal total = carrito.getLineas().stream()
        .map(Linea::subtotal)                       // ya viene en BigDecimal
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
```
</details>

---

## 18. Recursos y referencias

### Documentación oficial (la que manda)

- **Java SE API (JDK 25):** <https://docs.oracle.com/en/java/javase/25/docs/api/>
- **Tutorial de lambdas (Oracle):** <https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html>
- **`Stream` (java.util.stream):** <https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html>
- **Colecciones inmutables (Oracle):** <https://docs.oracle.com/en/java/javase/21/core/creating-immutable-lists-sets-and-maps.html>
- **SequencedCollection (JEP 431):** <https://openjdk.org/jeps/431>
- **`java.time` (dev.java):** <https://dev.java/learn/date-time/>
- **Lista de APIs deprecated (JDK):** <https://docs.oracle.com/en/java/javase/25/docs/api/deprecated-list.html>

### Spring

- **Spring Boot 4.2.0 (nov 2026):** <https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now>
- **Spring Boot 4.0 Release Notes:** <https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Release-Notes>
- **Migration Guide (3.5 → 4.0):** <https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide>
- **Spring Framework 7.0 GA:** <https://spring.io/blog/2025/11/13/spring-framework-7-0-general-availability>
- **The future of HTTP clients (RestTemplate → RestClient):** <https://spring.io/blog/2025/09/30/the-state-of-http-clients-in-spring/>
- **Spring Boot Reference — Calling REST services:** <https://docs.spring.io/spring-boot/reference/io/rest-client.html>

### Comunidad y contraste (para el toque humano)

- **Baeldung — Streams vs Loops:** <https://www.baeldung.com/java-streams-vs-loops>
- **r/java, r/learnjava, r/SpringBoot** — busca *"when should I use streams"*, *"ArrayList vs LinkedList"*, *"RestTemplate deprecated"*: ahí está la opinión real (y el humor).
- **Error Prone — `JdkObsolete`:** <https://errorprone.info/bugpattern/JdkObsolete> (la lista que usan las herramientas para avisarte de `Vector`/`Hashtable`).
- **Libro de referencia:** *Java 8 in Action* (Urma, Fusco, Mycroft) — antiguo pero sigue siendo el mejor para entender lambdas y streams **por dentro**.

### Apuntes del profesor (en `PDFPROFESOR/PROGRAMACIÓN`)

| PDF | Qué aporta | Estado en 2026 |
|---|---|---|
| *1. Interfaces funcionales. Expresiones lambda en Java* | Definición, `Function`/`Predicate`/`Consumer`/`Supplier`, buenas prácticas | ✅ **Todo vigente.** Es la base exacta |
| *2. Streams en Java* | `filter`, `map`, `sorted`, `count`, `distinct`, `takeWhile`, referencias a métodos | ✅ Vigente. **Añade:** `dropWhile`, `toList()` directo, `Collectors` modernos, records |
| *Introducción a Lambda y API Stream (Oracle, 2015)* | Pipeline filtro/mapeo/reducción, `Collectors`, streams paralelos | ✅ Conceptos intactos. ⚠️ ejemplos Java 8: hoy hay `toList()`, `takeWhile` (9+), `dropWhile` (16+) |
| *BufferedInputStream* | Buffer intermedio, `mark()`/`reset()`, copia de binarios | ✅ Concepto vigente. ⚠️ para copiar hoy: `transferTo()` / `Files.copy` |
| *Referencia ampliación* (patrón Builder, Logger) | Builder y Logger | ✅ Vigente — el Builder con `record` es más limpio hoy |

---

> **Última reflexión:** estos apuntes existen para que un día los cierres. Cuando dejes de necesitar mirar `filter` para acordarte de `filter`, habrás ganado lo importante: **no memorizar sintaxis, sino reconocer el problema y saber qué pieza le corresponde**. Ese es el clic.
>
> *Y si algún día en un code review te dicen "esto mejor con un stream", ya sabrás contestar: "depende de si hay que salir antes o si la BD puede filtrarlo mejor". Ahí ya no eres junior.*

---

*Generado el 2026-12-15 · contrastado con documentación oficial de Java SE 25/27, Spring Boot 4.2.0, Spring Framework 7.1 y comunidad (r/java, r/SpringBoot, Stack Overflow, Baeldung).*




