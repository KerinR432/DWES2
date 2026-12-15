# Apuntes definitivos — Examen práctico RA4
## Sesiones, cookies y autenticación en Spring Boot

> **Módulo:** Desarrollo Web en Entorno Servidor (DWES) · 2.º DAW
> **Resultado de aprendizaje:** RA4 — *Desarrolla aplicaciones web embebidas en lenguajes de marcas analizando e incorporando funcionalidades según especificaciones.*
> **Unidad:** UD3 — *Sesiones y autenticación*
> **Entorno:** Java 21 · Spring Boot 4.x · Thymeleaf · Gradle · Jakarta EE
> **Documento:** apuntes de estudio + recetas de examen + simulacro resuelto

---

## Cómo usar estos apuntes

Estos apuntes no son un resumen de la teoría: son un **manual de combate** para un examen práctico de 1–2 horas en el que te van a pedir construir una aplicación pequeña desde cero (o desde un proyecto ya configurado) y en la que el estado del usuario tiene que sobrevivir entre peticiones.

Orden recomendado de estudio:

1. Lee el **capítulo 1** para entender qué te van a pedir y cómo se puntúa.
2. Estudia el **capítulo 2** (apuntes del profesor vs. 2026) para no aprender técnicas muertas.
3. Domina el **capítulo 5 (sesiones)** y el **capítulo 6 (los tres métodos)**. Es el corazón del examen.
4. Practica el **capítulo 8 (recetas)** y haz el **simulacro del capítulo 9** sin mirar la solución.
5. Antes del examen, repasa el **capítulo 12 (errores)** y la **chuleta final del capítulo 15**.

> **Regla de oro del examen:** si el enunciado dice “sin parámetros en la URL”, “que lo recuerde entre peticiones” o “por usuario”, la respuesta casi siempre es **sesión**. Si dice “que se recuerde al cerrar el navegador” o “preferencia pequeña”, **cookie**.

---

# Índice

1. [Qué te van a pedir (RA4) y cómo se puntúa](#1-qué-te-van-a-pedir-ra4-y-cómo-se-puntúa)
2. [Apuntes del profesor vs. técnicas de 2026](#2-apuntes-del-profesor-vs-técnicas-de-2026)
3. [Base imprescindible: proyecto, MVC y Thymeleaf](#3-base-imprescindible-proyecto-mvc-y-thymeleaf)
4. [HTTP sin estado: el problema que resuelve la sesión](#4-http-sin-estado-el-problema-que-resuelve-la-sesión)
5. [Sesiones: el núcleo del examen](#5-sesiones-el-núcleo-del-examen)
6. [Los tres métodos de sesión (y cuál elegir)](#6-los-tres-métodos-de-sesión-y-cuál-elegir)
7. [Cookies: cuándo sí y cuándo no](#7-cookies-cuándo-sí-y-cuándo-no)
8. [Autenticación con sesión: login, logout y zonas privadas](#8-autenticación-con-sesión-login-logout-y-zonas-privadas)
9. [Recetas de examen (patrones que se repiten)](#9-recetas-de-examen-patrones-que-se-repiten)
10. [Simulacro completo resuelto: “Adivina el número” con sesión](#10-simulacro-completo-resuelto-adivina-el-número-con-sesión)
11. [Segundo ejemplo: zona privada con login y roles](#11-segundo-ejemplo-zona-privada-con-login-y-roles)
12. [Errores típicos y cómo diagnosticarlos](#12-errores-típicos-y-cómo-diagnosticarlos)
13. [Plan de examen paso a paso](#13-plan-de-examen-paso-a-paso)
14. [Ejercicios propuestos (con soluciones)](#14-ejercicios-propuestos-con-soluciones)
15. [Chuleta final de una página](#15-chuleta-final-de-una-página)

---

# 1. Qué te van a pedir (RA4) y cómo se puntúa

## 1.1. El RA4 en la programación didáctica

El RA4 aparece en la UD3 (*Sesiones y autenticación*) y en la tabla de resultados de aprendizaje pesa un **20 % del módulo**. Sus criterios de evaluación son los que el profesor puede convertir en apartados del examen:

| Criterio | Qué significa en la práctica | Probabilidad en el examen |
|---|---|---|
| **a)** Identificar mecanismos para mantener la información de un cliente y señalar ventajas | Pregunta corta de teoría: cookies vs. sesión, `hidden`, URL rewriting | Media (puede caer como pregunta teórica) |
| **b)** Utilizar mecanismos para mantener el estado | **El núcleo**: guardar estado en `HttpSession` entre peticiones | **Muy alta** |
| **c)** Utilizar mecanismos para almacenar información en el cliente y recuperarla | Cookies: crear, leer, borrar, atributos | Alta |
| **d)** Identificar y caracterizar mecanismos de autenticación | Teoría: Basic Auth, formulario + sesión, JWT; hash y salt | Media |
| **e)** Escribir aplicaciones que integren autenticación | Login con sesión, logout, proteger rutas, roles | **Alta** |
| **f)** Utilizar herramientas y entornos para programar, probar y depurar | Que la app arranque, que se pueda probar en el navegador, DevTools, tests | **Alta (implícita)** |

Además, el RA5 (que también se trabaja con Spring MVC) aporta el criterio **f) “aplicaciones web con mantenimiento de estado y separación de la lógica de negocio”**, que es exactamente lo que se evalúa cuando usas sesión sin meter la lógica en la plantilla.

## 1.2. Cómo son los exámenes del profesor (lo que se deduce de UD2)

En `EXAMENES_REPASO` está el examen de UD2. Merece la pena analizarlo porque marca el estilo:

- **Un único ejercicio**, no un cuestionario.
- Te dan un **proyecto ya configurado** con las dependencias (Spring Web, Thymeleaf, DevTools, Validation). No pierdes tiempo creando el proyecto.
- Te dan una **plantilla de ejemplo** que puedes usar o modificar.
- El enunciado es una **lista de requisitos numerados**, ordenados por dificultad, y cada uno vale puntos.
- Hay **restricciones explícitas** (“no se permite usar cookies ni sesiones ni FlashAttribute ni variables globales”).
- Se evalúa sobre todo que la app **funcione en ejecución**, no que el código sea bonito.
- Aparecen requisitos clásicos: lista ordenada, tabla, formulario que solo se muestra en una fase, validación de rango, estado que se recuerda, contador con tope, historial de intentos, mensaje final, enlace para reiniciar.

**La gran diferencia del examen de RA4:** en UD2 te prohibían cookies y sesiones (por eso había que usar campos `hidden` y pasar el estado por el formulario). En RA4, el profesor ha dicho que **será con sesiones**. Es decir: el mismo tipo de ejercicio, pero ahora la solución “buena” es guardar el estado en el servidor.

> ⚠️ **No confundas “con sesiones” con “solo sesiones”.** Puede pedir además cookies para una preferencia y un login. Lee siempre las restricciones: si prohíbe cookies, no las uses ni para el tema; si prohíbe `FlashAttribute`, no lo uses; si prohíbe variables `static`, no las uses.

## 1.3. Requisitos que suelen repetirse (y su traducción técnica)

| Lo que pide el enunciado | Cómo se resuelve |
|---|---|
| “Que lo recuerde entre peticiones” | `HttpSession` (o `@SessionAttributes`) |
| “Sin parámetros en la URL” | `POST` + sesión; nunca `?numero=...` ni `RedirectAttributes.addAttribute(...)` |
| “Que no se mezcle entre usuarios” | Nada de `static` mutable; estado en sesión |
| “Mostrar el formulario solo al principio / el resultado solo al final” | `th:if` sobre el estado, o rutas separadas + redirect |
| “Validar antes de avanzar” | Validación manual o `@Valid` + `BindingResult` |
| “Contador de intentos con tope” | Campo en el objeto de sesión + `getRestantes()` |
| “Historial de intentos” | `List<Integer>` dentro del objeto de sesión |
| “Número aleatorio que no cambie” | Generarlo **una vez** en el GET inicial y guardarlo en sesión |
| “Volver a empezar” | `session.removeAttribute("partida")` o `session.invalidate()` + redirect |
| “Zona privada” | Comprobar `session.getAttribute("usuario")` y redirigir a `/login` |
| “Cerrar sesión” | `session.invalidate()` + redirect a `/login` |
| “Preferencia que dure días” | Cookie propia con `maxAge` |
| “Mostrar una lista y una tabla” | `th:each` (un `<ol>` con un `<li>` por elemento; una `<table>` con una `<tr>` por elemento) |

---

# 2. Apuntes del profesor vs. técnicas de 2026

Los PDF de `PDFPROFESOR` son correctos en los conceptos, pero algunos ejemplos usan APIs antiguas. Esta tabla te dice **qué usar en 2026** y **qué evitar** en el examen.

## 2.1. Tabla de actualización

| Tema | Apunte antiguo / clásico | Técnica 2026 (usa esto) |
|---|---|---|
| Paquete de servlets | `javax.servlet.http.HttpSession` | **`jakarta.servlet.http.HttpSession`** |
| Validación | `javax.validation.Valid` | **`jakarta.validation.Valid`** |
| Seguridad | `WebSecurityConfigurerAdapter`, `antMatchers`, `authorizeRequests` | **`SecurityFilterChain`**, `requestMatchers`, `authorizeHttpRequests` |
| Contraseñas | `{noop}` o texto plano | **`BCryptPasswordEncoder`** (o Argon2) |
| Cookies | `new Cookie(...)` a secas | **`ResponseCookie`** (permite `SameSite`, `HttpOnly`, `Secure`) |
| Plantillas | JSP / scriptlets | **Thymeleaf** (`th:text`, `th:each`, `th:if`) |
| Configuración de seguridad | XML | **Java config** (`@Configuration` + beans) |
| Sesión en BD | `spring.session.store-type=jdbc` + esquema a mano | Spring Session JDBC con `initialize-schema=always` (opcional; en examen no hace falta) |
| Estado entre peticiones | Campos `hidden` | **Sesión** (`HttpSession`, `@SessionAttributes`, `@SessionScope`) |
| Reescritura de URL | `;jsessionid=...` | **Evitarla**; cookies `HttpOnly` + `SameSite` |
| DTOs | Clases con getters/setters a mano | Lombok `@Data` o **records** (pero un record **no** sirve para `@ModelAttribute`) |
| Inyección de dependencias | Campos con `@Autowired` | **Constructor** (campo `final`) |
| Respuestas de error | `response.getWriter().println(...)` | `@ControllerAdvice` + `ProblemDetail` (extra, no necesario en examen) |

## 2.2. Lo que sigue siendo válido (no lo tires)

- **HTTP es sin estado** y sigue necesitando cookies/sesiones.
- **`JSESSIONID`** sigue siendo el nombre por defecto de la cookie de sesión en Tomcat.
- **`session.setAttribute` / `getAttribute` / `removeAttribute` / `invalidate`** no han cambiado.
- **`@SessionAttributes`, `@SessionAttribute`, `@SessionScope`** siguen existiendo y son la forma limpia de trabajar con sesión en Spring MVC.
- **`@CookieValue`** sigue siendo la forma cómoda de leer una cookie.
- **`maxAge(0)`** sigue borrando la cookie y **`-1`** sigue creando una cookie de sesión (se borra al cerrar el navegador).
- **Basic Auth** sigue existiendo, pero para una web con navegador se prefiere **formulario + sesión** o **token**.

## 2.3. Decisión rápida: ¿qué técnica uso en el examen?

| Situación | Técnica recomendada | Por qué |
|---|---|---|
| Tengo que guardar el estado de un juego, un carrito, un formulario por pasos o un login | **`HttpSession` manual** | Es la más explícita, la más fácil de depurar y la que menos “magia” tiene. Si algo falla, ves exactamente qué hay en la sesión. |
| Tengo un formulario por pasos con `Model` y Thymeleaf y quiero menos código | `@SessionAttributes("objeto")` | Spring guarda el objeto del `Model` en sesión y lo reinyecta. Sin casts. |
| Tengo un componente reutilizable que representa el estado de la sesión | `@SessionScope` | Inyección limpia, una instancia por usuario. |
| Quiero una preferencia que dure días | Cookie con `maxAge` (mejor `ResponseCookie`) | No necesita sesión y sobrevive al cierre del navegador. |
| Quiero autenticación “de verdad” con roles y protección de rutas | Spring Security + `BCrypt` | Es el estándar. Pero si el examen pide “con sesiones” y el proyecto no trae Spring Security, hazlo manual. |

> **Consejo de examen:** elige **un solo mecanismo** y no los mezcles. El error más común es declarar `@SessionAttributes("usuario")` y además hacer `session.setAttribute("usuario", ...)` a mano. Funciona a medias y confunde. Si empiezas con `HttpSession`, termina con `HttpSession`.

---

# 3. Base imprescindible: proyecto, MVC y Thymeleaf

## 3.1. Estructura de un proyecto Spring Boot

```text
proyecto/
├── build.gradle
├── settings.gradle
├── gradlew
└── src/main/
    ├── java/com/example/demo/
    │   ├── DemoApplication.java
    │   ├── controller/MiController.java
    │   └── model/Partida.java
    └── resources/
        ├── application.properties
        ├── static/          ← CSS, JS, imágenes (se sirven tal cual)
        └── templates/       ← plantillas Thymeleaf (solo desde un controlador)
```

- `templates/` **no** se sirve directamente: `/juego.html` no existe como URL. Solo se renderiza cuando un controlador devuelve `"juego"`.
- `static/` sí se sirve: `static/css/estilo.css` → `/css/estilo.css`.

## 3.2. Dependencias que suele traer el proyecto del examen

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-starter-webmvc'
    developmentOnly 'org.springframework.boot:spring-boot-devtools'
    testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

Con esto ya tienes: Spring MVC, Tomcat embebido, Thymeleaf y Jakarta Validation. **No necesitas añadir nada para usar sesiones**: `HttpSession` viene en el servidor.

> ⚠️ **No añadas `spring-boot-starter-security` “por si acaso”.** Si lo añades sin configurar, Spring Security protege **todas** las rutas y te pide un usuario `user` con una contraseña generada en consola. Es una trampa clásica: la app “deja de funcionar” y no es tu login.

## 3.3. Arrancar y probar

```bash
./gradlew bootRun          # Linux/Mac
gradlew.bat bootRun        # Windows
```

- URL base: `http://localhost:8080`
- Cambiar puerto: `server.port=9090` en `application.properties`.
- Si el puerto está ocupado: `Port 8080 was already in use` → cambia el puerto o mata el proceso.

## 3.4. MVC en 30 segundos

```text
Navegador
   │  GET /juego
   ▼
Tomcat → DispatcherServlet → busca @GetMapping("/juego")
   ▼
Controlador: ejecuta lógica, llena el Model, devuelve "juego"
   ▼
Thymeleaf: templates/juego.html + ${...} → HTML final
   ▼
Navegador
```

| Anotación | Para qué |
|---|---|
| `@Controller` | Devuelve el **nombre de una vista** (plantilla). |
| `@RestController` | Devuelve el **cuerpo** de la respuesta (texto/JSON). Si devuelves `"juego"` verás la palabra `juego`. |
| `@GetMapping("/ruta")` | Asocia `GET` a un método. |
| `@PostMapping("/ruta")` | Asocia `POST` a un método. |
| `@RequestParam` | Lee un parámetro de la URL o del formulario. |
| `@PathVariable` | Lee un trozo de la ruta (`/producto/{id}`). |
| `@ModelAttribute` | Rellena un objeto con los campos del formulario y lo añade al `Model`. |
| `@Valid` + `BindingResult` | Valida el objeto y recoge los errores. |
| `Model` | Maleta de datos del controlador a la plantilla. |

## 3.5. Thymeleaf: lo que de verdad se usa en el examen

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Juego</title>
</head>
<body>

<!-- Texto escapado -->
<p th:text="${mensaje}">Texto por defecto</p>

<!-- Literal con variables -->
<h2 th:text="|Intentos: ${partida.intentos} de ${partida.maxIntentos}|"></h2>

<!-- Condicionales -->
<div th:if="${partida.terminada}">
    <p th:text="${partida.ganada ? '¡Ganaste!' : 'Perdiste'}"></p>
</div>
<div th:unless="${partida.terminada}">
    <form th:action="@{/juego}" method="post">
        <input type="number" name="numero" min="1" max="50" required>
        <button type="submit">Probar</button>
    </form>
</div>

<!-- Recorrer una lista -->
<ul>
    <li th:each="n : ${partida.probados}" th:text="${n}">0</li>
</ul>

<!-- Recorrer una lista con índice -->
<tr th:each="j, it : ${jugadores}">
    <td th:text="${it.count}">1</td>
    <td th:text="${j.nombre}">Nombre</td>
    <td th:text="${j.intentos}">0</td>
</tr>

<!-- Enlaces y formularios -->
<a th:href="@{/juego}">Jugar</a>
<form th:action="@{/logout}" method="post">
    <button type="submit">Salir</button>
</form>

<!-- Formulario enlazado a un objeto -->
<form th:action="@{/persona}" th:object="${persona}" method="post">
    <input type="text" th:field="*{nombre}">
    <span th:if="${#fields.hasErrors('nombre')}" th:errors="*{nombre}"></span>
    <button type="submit">Enviar</button>
</form>

</body>
</html>
```

### Errores de sintaxis que restan puntos

| Mal | Bien |
|---|---|
| `th:else` / `th:eless` | No existe. Usa `th:unless` o `th:switch`/`th:case`. |
| `${partida.intentos}` con la clave mal escrita | La clave debe coincidir con `addAttribute` o `setAttribute`. |
| `<ol th:each="j : ${jugadores}">` | `<ol><li th:each="j : ${jugadores}">...</li></ol>` |
| `th:text="${mensaje}"` dentro de un `<input>` | Para inputs: `th:value="${mensaje}"` o `th:field`. |
| `th:action="/juego"` escrito a mano | `th:action="@{/juego}"` (respeta el context path). |
| `th:object="${datos}"` sin haber añadido `datos` al Model | Añade `model.addAttribute("datos", new Datos())` en el GET. |

### Acceso directo a sesión desde Thymeleaf

En Thymeleaf 3.1 con Spring puedes usar `${session.nombre}` para leer un atributo de sesión, pero **no lo recomiendo para el examen**:

- Acopla la plantilla a la sesión.
- Es más difícil de probar.
- Si el atributo no existe, la expresión falla o sale vacía según el caso.

**Patrón recomendado:** en el controlador, lee de sesión y pásalo al `Model`:

```java
Partida p = (Partida) session.getAttribute("partida");
model.addAttribute("partida", p);
return "juego";
```

---

# 4. HTTP sin estado: el problema que resuelve la sesión

## 4.1. La explicación de examen

HTTP es un **protocolo sin estado** (*stateless*): cada petición es independiente y el servidor no recuerda nada de la anterior. El servidor recibe la petición, responde y se olvida del cliente.

Eso está muy bien para escalar, pero rompe cualquier cosa que necesite memoria:

- Un login: ¿cómo sé que ya te has autenticado?
- Un carrito: ¿cómo sé qué productos son tuyos?
- Un juego: ¿dónde guardo el número aleatorio y los intentos?
- Un formulario por pasos: ¿cómo arrastro los datos del paso 1 al paso 4?

## 4.2. Las cuatro estrategias para mantener estado

| Estrategia | Dónde vive el estado | Quién lo controla | Problema |
|---|---|---|---|
| Campos `hidden` | En el HTML del formulario | Cliente (editable) | Hay que repetirlos en cada paso; se pueden manipular |
| Cookie | En el navegador | Cliente (editable/borrable) | Límite ~4 KB; viaja en cada petición; visible |
| **Sesión** | En el servidor (HashMap por usuario) | **Servidor** | Consume memoria; se pierde al reiniciar (si es en memoria) |
| Token (JWT) | En el cliente, firmado | Servidor (firma) | Más complejo; no es el objetivo de este examen |

## 4.3. La frase que hay que saber escribir

> “Como HTTP no mantiene estado, el servidor no puede recordar por sí solo al usuario entre peticiones. Para ello se usan cookies (guardan información en el cliente) o sesiones (guardan la información en el servidor y solo envían al cliente un identificador, `JSESSIONID`, dentro de una cookie). La sesión es más segura y no tiene el límite de tamaño de las cookies, pero consume memoria del servidor.”

---

# 5. Sesiones: el núcleo del examen

## 5.1. Modelo mental: el ticket del guardarropa

La sesión es un **`HashMap` por usuario** que vive en el servidor. Para saber qué `HashMap` pertenece a cada cliente, el servidor genera un identificador único y lo manda al navegador en una cookie llamada **`JSESSIONID`**.

```text
                        SERVIDOR
                  ┌─────────────────────────┐
Cliente           │  Sesiones               │
   │              │  ┌───────────────────┐  │
   │ JSESSIONID=7 │  │ 7 → { partida: … }│  │
   │ ────────────►│  └───────────────────┘  │
   │              │  ┌───────────────────┐  │
   │              │  │ 9 → { partida: … }│  │
   │              │  └───────────────────┘  │
   │ ◄────────────│         HTML            │
   └──────────────└─────────────────────────┘
```

- El navegador **solo lleva la llave** (`JSESSIONID`), no los datos.
- El servidor busca la llave y recupera **tus** datos.
- Si la llave no existe o caduca, el servidor crea una sesión nueva.
- Cada usuario tiene su propio `HashMap`: **la información no se comparte**.
- No se puede saber cuándo el usuario cierra el navegador; por eso la sesión caduca por **inactividad** (por defecto 30 minutos en Tomcat/Spring Boot).

## 5.2. Flujo de creación y recuperación

1. Primera petición: al llamar a `request.getSession()` se crea la sesión, se genera el `JSESSIONID` y la respuesta lleva `Set-Cookie: JSESSIONID=...`.
2. Peticiones siguientes: el navegador envía `Cookie: JSESSIONID=...`; al llamar a `getSession()` el servidor recupera **la misma** sesión.
3. Si el usuario borra la cookie, pierde la sesión y se crea otra nueva.

## 5.3. API de `HttpSession` (la que hay que saber de memoria)

```java
// Obtener / crear la sesión
HttpSession session = request.getSession();       // crea si no existe
HttpSession session = request.getSession(true);   // igual
HttpSession session = request.getSession(false);  // null si no existe (útil para comprobar login)

// Guardar, leer y borrar atributos
session.setAttribute("partida", partida);         // guardar un objeto
Partida p = (Partida) session.getAttribute("partida"); // leer (devuelve Object → cast)
session.removeAttribute("partida");               // borrar solo esa clave
session.invalidate();                             // destruir toda la sesión (logout / reinicio)

// Información de la sesión
String id = session.getId();
long creacion = session.getCreationTime();        // ms desde 1970
long ultimo = session.getLastAccessedTime();      // ms desde 1970
boolean nueva = session.isNew();
Enumeration<String> nombres = session.getAttributeNames();
```

### Las tres formas de obtener la sesión en un controlador

```java
// 1) Spring te la inyecta directamente (la más cómoda)
@GetMapping("/juego")
public String juego(HttpSession session) { ... }

// 2) A través de la petición
@GetMapping("/juego")
public String juego(HttpServletRequest request) {
    HttpSession session = request.getSession();
    ...
}

// 3) Solo si ya existe (para proteger rutas)
HttpSession session = request.getSession(false);
if (session == null || session.getAttribute("usuario") == null) {
    return "redirect:/login";
}
```

> **Truco:** `getSession()` crea la sesión si no existe. Si solo quieres **comprobar** si hay usuario, usa `getSession(false)` para no crear sesiones vacías.

## 5.4. El patrón “recuperar o crear” (get-or-create)

Es el patrón más importante del examen. Aparece en el carrito, en el juego, en el contador por usuario y en cualquier estado que empiece vacío:

```java
@SuppressWarnings("unchecked")
Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
if (carrito == null) {
    carrito = new LinkedHashMap<>();
    session.setAttribute("carrito", carrito);
}
```

Y si el estado es un objeto propio:

```java
Partida partida = (Partida) session.getAttribute("partida");
if (partida == null) {
    partida = new Partida();          // estado inicial
    session.setAttribute("partida", partida);
}
```

### ¿Por qué `@SuppressWarnings("unchecked")`?

Porque `getAttribute` devuelve `Object` y el cast a `Map<Long, Integer>` o `List<String>` no se puede comprobar en compilación. La anotación solo silencia el aviso; **no cambia el comportamiento**. Se pone lo más cerca posible de la variable:

```java
@SuppressWarnings("unchecked")
List<Integer> probados = (List<Integer>) session.getAttribute("probados");
```

## 5.5. Mutar el objeto guardado: ¿hace falta volver a `setAttribute`?

Si guardas un objeto y luego lo modificas, el objeto de la sesión es **el mismo** (es una referencia), así que los cambios se ven. Pero **volver a llamar a `setAttribute` es una buena costumbre** y evita sorpresas si más adelante cambias a una sesión persistente (BD) o a otro contenedor:

```java
Partida p = (Partida) session.getAttribute("partida");
p.registrarIntento(numero);
session.setAttribute("partida", p);   // explícito y seguro
```

## 5.6. Objetos de sesión: hazlos `Serializable`

Si la sesión se guarda en disco o en base de datos (o si Tomcat persiste sesiones al reiniciar), los objetos deben ser serializables. En el examen no es obligatorio, pero es un detalle de calidad que cuesta una línea:

```java
public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}
```

## 5.7. Timeout y configuración

```properties
# application.properties
server.servlet.session.timeout=30m
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=lax
# server.servlet.session.cookie.secure=true   # solo con HTTPS
```

- `30m` = 30 minutos de inactividad. También admite `900s`.
- `http-only=true` impide que JavaScript lea la cookie (protección XSS).
- `same-site=lax` limita el envío en peticiones cruzadas (protección CSRF).
- La sesión **no** se borra al cerrar la pestaña: caduca por inactividad o con `invalidate()`.

## 5.8. Sesión en base de datos (solo si lo piden)

Por defecto la sesión vive en memoria del servidor. Si el enunciado pide que sobreviva a reinicios o que se comparta entre servidores, se puede guardar en BD con Spring Session JDBC. **No lo hagas si no lo piden**: añade dependencias, configuración y una tabla, y te puede hacer perder tiempo.

```groovy
// build.gradle
implementation 'org.springframework.boot:spring-boot-starter-jdbc'
implementation 'org.springframework.session:spring-session-jdbc'
```

```properties
spring.session.jdbc.initialize-schema=always
spring.session.timeout=900
```

Los datos se guardan en la tabla `SPRING_SESSION_ATTRIBUTES` en formato binario; no se pueden leer a ojo.

---

# 6. Los tres métodos de sesión (y cuál elegir)

En Spring MVC hay tres formas de trabajar con sesión. Las tres son válidas; cambian el nivel de “magia” y la cantidad de código.

## 6.1. Método 1 — `HttpSession` manual (el más seguro para el examen)

### Controlador

```java
@Controller
public class JuegoController {

    @GetMapping("/juego")
    public String mostrarJuego(HttpSession session, Model model) {
        Partida p = (Partida) session.getAttribute("partida");
        if (p == null) {
            return "redirect:/";        // no hay partida: vuelve al inicio
        }
        model.addAttribute("partida", p);
        return "juego";
    }

    @PostMapping("/juego")
    public String jugar(@RequestParam Integer numero,
                        HttpSession session) {
        Partida p = (Partida) session.getAttribute("partida");
        if (p == null) return "redirect:/";

        p.registrarIntento(numero);
        session.setAttribute("partida", p);
        return p.isTerminada() ? "redirect:/final" : "redirect:/juego";
    }
}
```

### Ventajas

- Control total: ves exactamente qué se guarda y cuándo.
- Fácil de depurar con `System.out.println(session.getAttribute("partida"))`.
- No hay sorpresas de nombres ni de proxies.

### Inconvenientes

- Casts y `@SuppressWarnings("unchecked")`.
- Código repetido (`getAttribute`, comprobar `null`, `setAttribute`).
- Si te equivocas en la clave (`"partida"` vs `"partidaActual"`), el estado “desaparece”.

## 6.2. Método 2 — `@SessionAttributes` (el más limpio con `Model`)

`@SessionAttributes("partida")` se pone **a nivel de clase** y declara que el atributo `partida` del `Model` debe guardarse en la sesión. Spring lo guarda al añadirlo al `Model` y lo reinyecta en las peticiones siguientes.

```java
@Controller
@SessionAttributes("partida")
public class JuegoController {

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("partida", new Partida());   // “siembra” la sesión
        return "inicio";
    }

    @PostMapping("/juego")
    public String jugar(@RequestParam Integer numero,
                        @ModelAttribute("partida") Partida p,
                        Model model,
                        SessionStatus status) {

        p.registrarIntento(numero);
        model.addAttribute("partida", p);   // se actualiza en sesión

        if (p.isTerminada()) {
            return "final";
        }
        return "juego";
    }

    @PostMapping("/reiniciar")
    public String reiniciar(SessionStatus status) {
        status.setComplete();               // limpia los @SessionAttributes
        return "redirect:/";
    }
}
```

### Reglas que hay que respetar

- El nombre de `@SessionAttributes("partida")` debe coincidir **exactamente** con la clave del `Model`.
- El objeto debe tener **constructor sin argumentos** y **setters** (Spring lo reconstruye/rellena).
- La sesión se “siembra” en el GET con `model.addAttribute("partida", new Partida())`. Si no, el primer POST llega con un objeto vacío o `null`.
- Para limpiar: `SessionStatus.setComplete()` (no invalida toda la sesión, solo los atributos declarados).
- No mezclar con `session.setAttribute("partida", ...)` a mano.

### `@SessionAttribute` (sin “s” final)

Se usa **en un parámetro** para inyectar un atributo que ya está en la sesión (por ejemplo, el usuario logueado). Es distinto de `@SessionAttributes`:

```java
@GetMapping("/perfil")
public String perfil(@SessionAttribute("usuario") Usuario usuario, Model model) {
    model.addAttribute("usuario", usuario);
    return "perfil";
}

// Si puede no existir:
@GetMapping("/saludo")
public String saludo(@SessionAttribute(name = "usuario", required = false) Usuario usuario) {
    if (usuario == null) return "redirect:/login";
    return "saludo";
}
```

> **No confundas:**
> - `@SessionAttributes` (plural, a nivel de clase) → “guarda este atributo del Model en sesión”.
> - `@SessionAttribute` (singular, en un parámetro) → “dame este atributo que ya está en sesión”.

## 6.3. Método 3 — Bean con `@SessionScope`

Se declara un bean de Spring con scope de sesión. Spring crea **una instancia por usuario** y la inyecta en el controlador.

```java
@Component
@SessionScope
public class PartidaSesion implements Serializable {
    private String jugador;
    private int objetivo;
    private int intentos;
    private final List<Integer> probados = new ArrayList<>();
    // getters y setters
}
```

```java
@Controller
public class JuegoController {

    private final PartidaSesion partida;

    public JuegoController(PartidaSesion partida) {   // inyección por constructor
        this.partida = partida;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        partida.reiniciar();          // NO hagas new: romperías la referencia de Spring
        model.addAttribute("partida", partida);
        return "inicio";
    }
}
```

### Ventajas

- Código muy limpio, sin casts ni claves.
- Ideal si el estado es un componente reutilizable.

### Inconvenientes y trampas

- El bean debe estar en un paquete escaneado por Spring (debajo de `@SpringBootApplication`), normalmente **junto al controlador** o en un subpaquete.
- **No** hagas `new PartidaSesion()` para reiniciar: estás creando otro objeto y Spring sigue usando el suyo. Reinicia los campos (`setNombre(null)`, `lista.clear()`, etc.).
- No confundir con `@RequestScope` (se recrea en cada petición) ni `@ApplicationScope` (una sola instancia para toda la app).

## 6.4. Comparativa final

| Aspecto | `HttpSession` manual | `@SessionAttributes` | Bean `@SessionScope` |
|---|---|---|---|
| Cómo se guarda | `session.setAttribute(...)` | `model.addAttribute(...)` | Spring gestiona el bean |
| Cómo se lee | `(Tipo) session.getAttribute(...)` | Parámetro `@ModelAttribute` | Campo inyectado |
| Cast / warning | Sí | No | No |
| Código | Más largo | Medio | Corto |
| Reiniciar | `removeAttribute` / `invalidate` | `SessionStatus.setComplete()` o nuevo objeto | Resetear campos |
| Acoplamiento | Bajo | Medio | Alto |
| Riesgo en examen | Bajo (todo explícito) | Medio (nombre/clave) | Medio (scope/proxy) |
| Cuándo usarlo | **Recomendado en examen** | Formularios por pasos con `Model` | Estado reutilizable |

> **Mi recomendación para el examen:** usa **`HttpSession` manual** para el estado principal (juego, carrito, login). Es la que menos te va a traicionar y la que mejor entiendes si algo falla. Menciona los otros dos en la teoría si te preguntan.

---

# 7. Cookies: cuándo sí y cuándo no

## 7.1. Qué es una cookie

Una cookie es un par **nombre=valor** que el servidor envía al navegador en la cabecera `Set-Cookie` de la respuesta. El navegador la guarda y la devuelve automáticamente en la cabecera `Cookie` de las peticiones siguientes al mismo dominio.

```http
HTTP/1.1 200 OK
Set-Cookie: tema=oscuro; Path=/; Max-Age=2592000; HttpOnly; SameSite=Lax
```

```http
GET /perfil HTTP/1.1
Host: localhost:8080
Cookie: tema=oscuro; JSESSIONID=8F3A9C2B7D1E
```

## 7.2. Atributos de una cookie

| Atributo | Para qué sirve |
|---|---|
| Nombre | Identifica la cookie. |
| Valor | El dato (solo texto). |
| `Max-Age` / `Expires` | Cuándo caduca. `0` = borrar; `-1` = cookie de sesión (se borra al cerrar el navegador). |
| `Path` | Rutas para las que se envía (`/` = toda la app). |
| `Domain` | Dominio al que pertenece. |
| `Secure` | Solo se envía por HTTPS. |
| `HttpOnly` | JavaScript no puede leerla (protege de XSS). |
| `SameSite` | `Strict` / `Lax` / `None`: limita el envío en peticiones cruzadas (protege de CSRF). |

## 7.3. Crear, leer y borrar cookies

### Forma clásica con `jakarta.servlet.http.Cookie`

```java
// Crear y enviar
Cookie cookie = new Cookie("tema", "oscuro");
cookie.setMaxAge(60 * 60 * 24 * 30);  // 30 días (segundos)
cookie.setPath("/");
cookie.setHttpOnly(true);
// cookie.setSecure(true);            // solo HTTPS
response.addCookie(cookie);

// Leer todas
Cookie[] cookies = request.getCookies();
if (cookies != null) {
    for (Cookie c : cookies) {
        if (c.getName().equals("tema")) {
            String valor = c.getValue();
        }
    }
}

// Borrar (misma cookie con maxAge 0)
Cookie borrar = new Cookie("tema", "");
borrar.setMaxAge(0);
borrar.setPath("/");
response.addCookie(borrar);
```

### Forma 2026 con `ResponseCookie` (permite `SameSite`)

```java
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import jakarta.servlet.http.HttpServletResponse;

ResponseCookie cookie = ResponseCookie.from("tema", "oscuro")
        .maxAge(60 * 60 * 24 * 30)
        .path("/")
        .httpOnly(true)
        .sameSite("Lax")
        // .secure(true)
        .build();

response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
```

### Leer una cookie con `@CookieValue`

```java
@GetMapping("/tema")
public String verTema(@CookieValue(name = "tema", required = false) String tema,
                      Model model) {
    model.addAttribute("temaActual", tema == null ? "claro" : tema);
    return "tema";
}
```

## 7.4. Controlador completo de preferencia (tema claro/oscuro)

```java
@Controller
public class TemaController {

    @GetMapping("/tema")
    public String ver(@CookieValue(name = "tema", required = false) String tema,
                      Model model) {
        model.addAttribute("temaActual", tema == null ? "claro" : tema);
        return "tema";
    }

    @PostMapping("/tema")
    public String cambiar(@RequestParam String tema, HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("tema", tema)
                .maxAge(60 * 60 * 24 * 30)
                .path("/")
                .httpOnly(true)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/tema";
    }

    @PostMapping("/tema/borrar")
    public String borrar(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("tema", "")
                .maxAge(0)
                .path("/")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/tema";
    }
}
```

## 7.5. Límites y problemas de las cookies

- Tamaño muy limitado: unos **4 KB por cookie** (y ~8 KB de cabeceras en total).
- Se envían en **cada petición**, aunque no hagan falta.
- El usuario puede **verlas, modificarlas y borrarlas**.
- No se pueden guardar objetos Java directamente: solo texto. Para guardar un objeto hay que serializarlo (JSON + Base64, por ejemplo).
- Guardar datos sensibles en una cookie es una mala idea.

> **Regla práctica:** datos pequeños y no sensibles (tema, idioma, “recordarme” sin contraseña) → cookie. Datos de usuario, carrito, login, partidas, formularios por pasos → sesión.

## 7.6. Cookie vs. sesión (la tabla que hay que saber)

| | Cookie | Sesión |
|---|---|---|
| Dónde se guarda | Cliente (navegador) | Servidor |
| Qué se guarda | Solo texto (nombre=valor) | Objetos Java |
| Seguridad | Visible y manipulable | Más segura (solo viaja el ID) |
| Tamaño | ~4 KB | Sin límite práctico (memoria) |
| Vida | Hasta `maxAge` o cierre del navegador | Hasta `invalidate()` o timeout |
| Necesita cookie | — | Sí (`JSESSIONID`) |
| Se comparte entre usuarios | No (cada navegador la suya) | No (cada usuario su HashMap) |
| Se pierde al reiniciar el servidor | No | Sí (si está en memoria) |

---

# 8. Autenticación con sesión: login, logout y zonas privadas

## 8.1. Autenticación vs. autorización

| Concepto | Pregunta | Ejemplo |
|---|---|---|
| **Autenticación** | ¿Quién eres? | Usuario y contraseña |
| **Autorización** | ¿Qué puedes hacer? | Un `USER` no puede entrar en `/admin` |

En el examen, “login con sesiones” suele significar:

1. Formulario de login (`GET /login`).
2. Validar credenciales (`POST /login`).
3. Guardar el usuario en sesión (`session.setAttribute("usuario", ...)`).
4. Redirigir a una zona privada (`redirect:/privado`).
5. Comprobar la sesión en cada ruta privada.
6. Logout (`session.invalidate()`).

## 8.2. Login manual con `HttpSession` (código completo)

### `Usuario.java`

```java
package com.example.demo.model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String rol;   // "USER", "ADMIN"

    public Usuario() {}

    public Usuario(String nombre, String rol) {
        this.nombre = nombre;
        this.rol = rol;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
```

### `LoginController.java`

```java
package com.example.demo.controller;

import com.example.demo.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class LoginController {

    // En un examen vale un Map en memoria; en producción iría a BD con BCrypt.
    private static final Map<String, String> USUARIOS = Map.of(
            "admin", "1234",
            "ruvik", "b432"
    );

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        if (session.getAttribute("usuario") != null) {
            return "redirect:/privado";
        }
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@RequestParam String nombre,
                         @RequestParam String password,
                         HttpServletRequest request,
                         Model model) {

        String esperada = USUARIOS.get(nombre);

        if (esperada == null || !esperada.equals(password)) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            model.addAttribute("nombre", nombre);
            return "login";     // no redirigimos para poder mostrar el error
        }

        // Protección básica contra session fixation: cambia el id al autenticar
        request.changeSessionId();

        Usuario usuario = new Usuario(nombre, "ADMIN".equals(nombre) ? "ADMIN" : "USER");
        request.getSession().setAttribute("usuario", usuario);

        return "redirect:/privado";
    }

    @GetMapping("/privado")
    public String privado(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", usuario);
        return "privado";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        if (!"ADMIN".equals(usuario.getRol())) {
            return "redirect:/privado";   // o lanzar 403
        }
        model.addAttribute("usuario", usuario);
        return "admin";
    }

    @PostMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
```

### `login.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Login</title>
</head>
<body>
<h1>Iniciar sesión</h1>

<p th:if="${error}" th:text="${error}" style="color:red"></p>

<form th:action="@{/login}" method="post">
    <label>Usuario:
        <input type="text" name="nombre" th:value="${nombre}" required>
    </label><br>
    <label>Contraseña:
        <input type="password" name="password" required>
    </label><br>
    <button type="submit">Entrar</button>
</form>
</body>
</html>
```

### `privado.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Zona privada</title></head>
<body>
<h1 th:text="|Bienvenido, ${usuario.nombre}|"></h1>
<p th:text="|Rol: ${usuario.rol}|"></p>

<nav>
    <a th:href="@{/admin}" th:if="${usuario.rol == 'ADMIN'}">Panel de administración</a>
    <form th:action="@{/logout}" method="post" style="display:inline">
        <button type="submit">Cerrar sesión</button>
    </form>
</nav>
</body>
</html>
```

## 8.3. Proteger muchas rutas con un interceptor

Si hay muchas páginas privadas, repetir el `if` en cada método es tedioso y fácil de olvidar. Un `HandlerInterceptor` lo centraliza:

```java
package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;   // corta la petición
        }
        return true;        // deja pasar
    }
}
```

```java
package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/css/**", "/error");
    }
}
```

> ⚠️ **Cuidado con el bucle infinito:** si proteges `/**` y no excluyes `/login`, el navegador redirige a `/login`, el interceptor vuelve a redirigir a `/login`… y tienes un bucle. Excluye siempre `/login` (y los recursos estáticos).

## 8.4. Alternativa: Spring Security (solo si el enunciado lo permite)

Si el examen pide “autenticación con Spring Security” o el proyecto ya trae la dependencia, la configuración moderna es esta:

```java
package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/css/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/privado", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        UserDetails user = User.builder()
                .username("user1")
                .password(encoder.encode("user1Pass"))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(encoder.encode("adminPass"))
                .roles("ADMIN", "USER")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }
}
```

Diferencias clave con el PDF antiguo:

| Antiguo | 2026 |
|---|---|
| `extends WebSecurityConfigurerAdapter` | Bean `SecurityFilterChain` |
| `configure(HttpSecurity http)` | `filterChain(HttpSecurity http)` |
| `antMatchers(...)` | `requestMatchers(...)` |
| `authorizeRequests()` | `authorizeHttpRequests()` |
| `httpBasic()` sin lambda | `httpBasic(Customizer.withDefaults())` |
| `{noop}` | `BCryptPasswordEncoder` / Argon2 |
| XML | Java config |

> **No mezcles** Spring Security con tu login manual: si el starter está en el classpath, Spring Security intercepta antes que tu controlador. O usas Security, o lo quitas del `build.gradle`.

## 8.5. Teoría de autenticación que puede caer

### Basic Auth

- Las credenciales viajan en **cada petición** en la cabecera `Authorization: Basic base64(usuario:contraseña)`.
- Base64 **no es cifrado**: cualquiera que intercepte la petición puede decodificarla. Solo es aceptable con **HTTPS**.
- No hay logout real: el navegador recuerda las credenciales hasta que se cierra.
- Es simple y universal, pero para una web con formulario se prefiere **formulario + sesión**.

### Hash y salt

- Un **hash** es una función unidireccional que transforma una entrada en una salida de tamaño fijo. No se puede “deshacer”.
- Un **salt** es una cadena aleatoria que se añade a la contraseña antes de hashear. Hace que dos usuarios con la misma contraseña tengan hashes distintos y evita las tablas arcoíris.
- Para contraseñas **no** se usan MD5 ni SHA-1 (son demasiado rápidos). Se usa **BCrypt** (lento a propósito) o **Argon2**.
- BCrypt guarda el salt dentro del propio hash. Al autenticar se compara el hash calculado con el guardado, nunca el texto plano.

```java
PasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode("1234");           // $2a$10$...
boolean ok = encoder.matches("1234", hash);     // true
```

### Formulario + sesión vs. JWT

| | Formulario + sesión | JWT |
|---|---|---|
| Dónde vive el estado | Servidor | Cliente (token firmado) |
| Qué viaja | `JSESSIONID` | Token en `Authorization: Bearer ...` |
| Logout | `session.invalidate()` | Difícil (hay que invalidar el token) |
| Escalabilidad | Requiere sesiones compartidas | Sin estado en servidor |
| Uso típico | Web con navegador | APIs / SPA / móvil |

---


# 9. Recetas de examen (patrones que se repiten)

Esta es la parte más importante del documento. Cada receta es un **bloque de código que puedes copiar, adaptar y pegar** en el examen. Todas están pensadas para Spring MVC + Thymeleaf y con `HttpSession` manual (el método más seguro).

## 9.1. Receta 1 — Estado que se recuerda entre peticiones

**Enunciado típico:** “El número aleatorio debe ser el mismo durante toda la partida” / “El contador debe acumular entre peticiones” / “No se puede pasar por la URL”.

```java
@Controller
public class EstadoController {

    @GetMapping("/empezar")
    public String empezar(HttpSession session) {
        // Se genera UNA sola vez y se guarda en sesión
        int objetivo = ThreadLocalRandom.current().nextInt(1, 51);
        session.setAttribute("objetivo", objetivo);
        session.setAttribute("intentos", 0);
        return "redirect:/jugar";
    }

    @GetMapping("/jugar")
    public String jugar(HttpSession session, Model model) {
        Integer objetivo = (Integer) session.getAttribute("objetivo");
        if (objetivo == null) {
            return "redirect:/empezar";   // no hay partida en curso
        }
        model.addAttribute("intentos", session.getAttribute("intentos"));
        return "jugar";
    }

    @PostMapping("/jugar")
    public String probar(@RequestParam int numero, HttpSession session) {
        Integer objetivo = (Integer) session.getAttribute("objetivo");
        Integer intentos = (Integer) session.getAttribute("intentos");

        if (objetivo == null) return "redirect:/empezar";

        intentos = (intentos == null ? 0 : intentos) + 1;
        session.setAttribute("intentos", intentos);

        if (numero == objetivo)  return "redirect:/ganar";
        if (intentos >= 10)      return "redirect:/perder";
        return "redirect:/jugar";
    }
}
```

**Claves:**
- El valor aleatorio se genera en el `GET /empezar`, **nunca en el `GET /jugar`** (si lo generas en cada GET, cambia en cada refresco).
- Todo lo que debe sobrevivir va a `session`.
- `redirect:` después de un `POST` (patrón PRG) para que recargar no reenvíe el formulario.

## 9.2. Receta 2 — Objeto de estado complejo en sesión

**Enunciado típico:** “Guarda los intentos, el historial y si ha terminado”. Mejor un objeto que muchas claves sueltas.

```java
public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;

    private int objetivo;
    private int maxIntentos = 10;
    private final List<Integer> probados = new ArrayList<>();
    private boolean terminada;
    private boolean ganada;

    public Partida() {}

    public Partida(int objetivo, int maxIntentos) {
        this.objetivo = objetivo;
        this.maxIntentos = maxIntentos;
    }

    /** Devuelve 0 si acierta, -1 si se queda corto, 1 si se pasa. */
    public int registrar(int numero) {
        probados.add(numero);
        if (numero == objetivo) {
            terminada = true;
            ganada = true;
            return 0;
        }
        if (probados.size() >= maxIntentos) {
            terminada = true;
            ganada = false;
        }
        return Integer.compare(numero, objetivo);
    }

    public int getRestantes() { return Math.max(0, maxIntentos - probados.size()); }

    // getters/setters de todos los campos
}
```

```java
@Controller
public class PartidaController {

    private static final String CLAVE = "partida";

    private Partida actual(HttpSession session) {
        return (Partida) session.getAttribute(CLAVE);
    }

    @PostMapping("/empezar")
    public String empezar(@RequestParam(defaultValue = "10") int maxIntentos,
                          HttpSession session) {
        int objetivo = ThreadLocalRandom.current().nextInt(1, 101);
        session.setAttribute(CLAVE, new Partida(objetivo, maxIntentos));
        return "redirect:/partida";
    }

    @GetMapping("/partida")
    public String ver(HttpSession session, Model model) {
        Partida p = actual(session);
        if (p == null) return "redirect:/";
        model.addAttribute("partida", p);
        return "partida";
    }

    @PostMapping("/partida")
    public String jugar(@RequestParam int numero, HttpSession session, Model model) {
        Partida p = actual(session);
        if (p == null) return "redirect:/";
        if (p.isTerminada()) return "redirect:/partida";

        p.registrar(numero);
        session.setAttribute(CLAVE, p);   // explícito, aunque sea la misma referencia
        return "redirect:/partida";
    }

    @PostMapping("/partida/reiniciar")
    public String reiniciar(HttpSession session) {
        session.removeAttribute(CLAVE);
        return "redirect:/";
    }
}
```

> **Truco de examen:** guarda el objeto completo en **una sola clave**. Así, al reiniciar, `removeAttribute("partida")` lo limpia todo de golpe y no se te queda un `intentos` huérfano de la partida anterior.

## 9.3. Receta 3 — Login, logout y zona privada (manual)

Ya está desarrollada entera en el capítulo 8. La versión mínima que debes saber escribir de memoria:

```java
@Controller
public class LoginController {

    private static final Map<String,String> USUARIOS =
            Map.of("admin", "1234", "user", "user");

    @GetMapping("/login")
    public String form() { return "login"; }

    @PostMapping("/login")
    public String entrar(@RequestParam String nombre,
                         @RequestParam String password,
                         HttpServletRequest request,
                         Model model) {
        if (!password.equals(USUARIOS.get(nombre))) {
            model.addAttribute("error", "Credenciales incorrectas");
            return "login";
        }
        request.changeSessionId();                        // anti session-fixation
        request.getSession().setAttribute("usuario", nombre);
        return "redirect:/privado";
    }

    @GetMapping("/privado")
    public String privado(HttpSession session, Model model) {
        if (session.getAttribute("usuario") == null) return "redirect:/login";
        model.addAttribute("usuario", session.getAttribute("usuario"));
        return "privado";
    }

    @PostMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
```

**Detalles que puntúan:**
- `changeSessionId()` al autenticar (evita que alguien te fije la sesión antes del login).
- Con `session.setAttribute("usuario", nombre)` guardas solo lo necesario; si quieres rol, guarda un objeto `Usuario`.
- El logout debe ser **POST** (o al menos comprobar que la sesión exista); un GET de logout se puede provocar desde un `<img src="/logout">`.

## 9.4. Receta 4 — Carrito de la compra en sesión

**Enunciado típico:** “Añadir productos a un carrito que se mantenga mientras navegas; ver total; vaciar”.

```java
@Controller
public class CarritoController {

    private static final Map<Long, Producto> CATALOGO = Map.of(
            1L, new Producto(1L, "Teclado", 25.0),
            2L, new Producto(2L, "Ratón", 15.0),
            3L, new Producto(3L, "Monitor", 180.0)
    );

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> carrito(HttpSession session) {
        Map<Long, Integer> c = (Map<Long, Integer>) session.getAttribute("carrito");
        if (c == null) {
            c = new LinkedHashMap<>();
            session.setAttribute("carrito", c);
        }
        return c;
    }

    @GetMapping("/tienda")
    public String tienda(HttpSession session, Model model) {
        model.addAttribute("productos", CATALOGO.values());
        model.addAttribute("unidades", carrito(session).values().stream().mapToInt(i -> i).sum());
        return "tienda";
    }

    @PostMapping("/carrito/add")
    public String add(@RequestParam Long id, HttpSession session) {
        if (!CATALOGO.containsKey(id)) return "redirect:/tienda";
        carrito(session).merge(id, 1, Integer::sum);
        return "redirect:/tienda";                 // PRG
    }

    @GetMapping("/carrito")
    public String ver(HttpSession session, Model model) {
        Map<Long, Integer> c = carrito(session);

        List<LineaCarrito> lineas = c.entrySet().stream()
                .map(e -> new LineaCarrito(CATALOGO.get(e.getKey()), e.getValue()))
                .toList();

        double total = lineas.stream()
                .mapToDouble(l -> l.getProducto().getPrecio() * l.getCantidad())
                .sum();

        model.addAttribute("lineas", lineas);
        model.addAttribute("total", total);
        return "carrito";
    }

    @PostMapping("/carrito/quitar")
    public String quitar(@RequestParam Long id, HttpSession session) {
        carrito(session).remove(id);
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/vaciar")
    public String vaciar(HttpSession session) {
        session.removeAttribute("carrito");
        return "redirect:/carrito";
    }
}
```

Plantilla:

```html
<table>
    <thead>
    <tr><th>Producto</th><th>Precio</th><th>Cantidad</th><th>Subtotal</th><th></th></tr>
    </thead>
    <tbody>
    <tr th:each="l : ${lineas}">
        <td th:text="${l.producto.nombre}">Producto</td>
        <td th:text="${l.producto.precio}">0</td>
        <td th:text="${l.cantidad}">0</td>
        <td th:text="${l.producto.precio * l.cantidad}">0</td>
        <td>
            <form th:action="@{/carrito/quitar}" method="post">
                <input type="hidden" name="id" th:value="${l.producto.id}">
                <button>Quitar</button>
            </form>
        </td>
    </tr>
    </tbody>
</table>
<p th:text="|Total: ${total} €|"></p>
```

**Por qué `LinkedHashMap`:** mantiene el orden de inserción (el carrito no “salta” al recargar) y permite `merge` para sumar cantidades.

## 9.5. Receta 5 — Formulario por pasos (wizard)

**Enunciado típico:** “Un formulario en 3 pasos; los datos del paso anterior deben conservarse; al final se muestra un resumen”.

**Opción A — una sola clave con el objeto:**

```java
@Controller
@SessionAttributes("solicitud")
public class WizardController {

    @ModelAttribute("solicitud")
    public Solicitud nueva() { return new Solicitud(); }   // se crea al entrar

    @GetMapping("/paso1")
    public String paso1(@ModelAttribute("solicitud") Solicitud s) { return "paso1"; }

    @PostMapping("/paso1")
    public String paso1Post(@ModelAttribute("solicitud") Solicitud s) {
        return "redirect:/paso2";
    }

    @PostMapping("/paso2")
    public String paso2Post(@ModelAttribute("solicitud") Solicitud s) {
        return "redirect:/resumen";
    }

    @GetMapping("/resumen")
    public String resumen(@ModelAttribute("solicitud") Solicitud s) { return "resumen"; }

    @PostMapping("/finalizar")
    public String finalizar(SessionStatus status) {
        status.setComplete();               // limpia el @SessionAttributes
        return "redirect:/gracias";
    }
}
```

**Opción B — `HttpSession` manual, más explícita:**

```java
@PostMapping("/paso1")
public String paso1(@ModelAttribute Datos d, HttpSession session) {
    session.setAttribute("datos", d);
    return "redirect:/paso2";
}

@GetMapping("/paso2")
public String paso2(HttpSession session, Model model) {
    Datos d = (Datos) session.getAttribute("datos");
    if (d == null) return "redirect:/paso1";
    model.addAttribute("datos", d);
    return "paso2";
}
```

> ⚠️ **Pitfall del profesor (D1-UD3):** si en un paso sobrescribes el objeto de sesión con uno nuevo que solo trae los campos de ese formulario, **pierdes los datos de los pasos anteriores**. Copia solo los campos no nulos sobre el objeto que ya tienes, o usa `@SessionAttributes` (Spring rellena el objeto existente). Nunca hagas `session.setAttribute("datos", new Datos(...))` en un paso intermedio.

## 9.6. Receta 6 — Cookie de preferencia (tema, idioma, “recordarme”)

```java
@Controller
public class PreferenciasController {

    @GetMapping("/")
    public String home(@CookieValue(name = "tema", defaultValue = "claro") String tema,
                       Model model) {
        model.addAttribute("tema", tema);
        return "home";
    }

    @PostMapping("/tema")
    public String cambiar(@RequestParam String tema, HttpServletResponse response) {
        ResponseCookie c = ResponseCookie.from("tema", tema)
                .maxAge(60 * 60 * 24 * 30)
                .path("/")
                .httpOnly(true)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, c.toString());
        return "redirect:/";
    }

    @PostMapping("/tema/reset")
    public String reset(HttpServletResponse response) {
        ResponseCookie c = ResponseCookie.from("tema", "")
                .maxAge(0).path("/").build();
        response.addHeader(HttpHeaders.SET_COOKIE, c.toString());
        return "redirect:/";
    }
}
```

En la plantilla, el `<body>` cambia de clase:

```html
<body th:class="${tema == 'oscuro'} ? 'dark' : 'light'">
```

## 9.7. Receta 7 — Contador por usuario (sin mezclar usuarios)

**Enunciado típico:** “Cada usuario debe ver cuántas veces ha visitado la página; otro usuario debe empezar de cero”.

```java
@GetMapping("/contador")
public String contador(HttpSession session, Model model) {
    Integer n = (Integer) session.getAttribute("visitas");
    n = (n == null ? 0 : n) + 1;
    session.setAttribute("visitas", n);
    model.addAttribute("visitas", n);
    return "contador";
}
```

**Lo que NO se hace (y es falta grave):**

```java
// ❌ MAL: variable de instancia/estática compartida por todos los usuarios
private int visitas = 0;          // una sola instancia de controlador
private static int visitas = 0;   // peor: static

@GetMapping("/contador")
public String contador(Model model) {
    visitas++;
    model.addAttribute("visitas", visitas);
    return "contador";
}
```

Los controladores de Spring son **singleton** por defecto: un único objeto atiende a todos los usuarios. Una variable mutable en el controlador es estado global compartido → todos ven el mismo contador y hay condiciones de carrera.

## 9.8. Receta 8 — Mostrar el estado en la plantilla

| Necesitas | Thymeleaf |
|---|---|
| Texto | `th:text="${x}"` |
| Valor de un input | `th:value="${x}"` o `th:field="*{x}"` |
| Condición | `th:if="${x}"`, `th:unless="${x}"` |
| Lista | `<li th:each="e : ${lista}" th:text="${e}">` |
| Tabla con índice | `<tr th:each="e, it : ${lista}">` + `it.count` |
| Enlace | `th:href="@{/ruta}"` |
| Formulario | `th:action="@{/ruta}" method="post"` |
| Objeto | `th:object="${obj}"` + `th:field="*{campo}"` |
| Error de validación | `th:if="${#fields.hasErrors('campo')}"` + `th:errors="*{campo}"` |
| Concatenar | `th:text="|Hola ${nombre}|"` |

---

# 10. Simulacro completo resuelto: “Adivina el número” con sesión

Este simulacro está **modelado sobre el examen de UD2** (`EXAMENES_REPASO/examenPdf/UD2.pdf`), pero resuelto con sesiones, que es lo que pide RA4. Es el mejor ensayo posible.

## 10.1. Enunciado (estilo profesor)

Crea una aplicación Spring Boot con Thymeleaf que implemente un juego de adivinar un número.

1. **(1 pt)** La página de inicio (`GET /`) muestra un formulario para indicar el nombre del jugador y el número máximo de intentos (entre 3 y 10). El formulario se envía por `POST /empezar`.
2. **(1 pt)** Al empezar, se genera un número secreto entre 1 y 100 y **se guarda en sesión**. No debe cambiar entre peticiones ni mostrarse en la URL.
3. **(1 pt)** La página `/jugar` muestra el número de intentos restantes y un formulario para introducir un número.
4. **(1 pt)** Cada intento se valida: debe estar entre 1 y 100; si no, se muestra un error sin consumir intento.
5. **(1 pt)** Tras cada intento se indica “más alto”, “más bajo” o “acertaste”.
6. **(1 pt)** Se muestra el historial de números probados en una lista ordenada.
7. **(1 pt)** El juego termina al acertar o al agotar los intentos. Entonces se muestra un mensaje final y se oculta el formulario.
8. **(1 pt)** Debe existir un botón “Volver a jugar” que reinicie la partida.
9. **(1 pt)** Si se intenta entrar en `/jugar` sin partida iniciada, se redirige a `/`.
10. **(1 pt)** Cada jugador debe tener su propia partida (pruébalo con dos pestañas/ventanas en modo incógnito). Prohibido usar variables `static` o de instancia mutables en el controlador.

## 10.2. Solución — `Partida.java`

```java
package com.example.demo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;

    private String jugador;
    private int objetivo;
    private int maxIntentos;
    private final List<Integer> probados = new ArrayList<>();
    private boolean terminada;
    private boolean ganada;
    private String pista;   // "MÁS ALTO", "MÁS BAJO", null

    public Partida() {}

    public Partida(String jugador, int maxIntentos, int objetivo) {
        this.jugador = jugador;
        this.maxIntentos = maxIntentos;
        this.objetivo = objetivo;
    }

    public void registrar(int numero) {
        probados.add(numero);
        if (numero == objetivo) {
            terminada = true;
            ganada = true;
            pista = null;
        } else {
            pista = numero < objetivo ? "MÁS ALTO" : "MÁS BAJO";
            if (probados.size() >= maxIntentos) {
                terminada = true;
                ganada = false;
            }
        }
    }

    public int getRestantes() { return maxIntentos - probados.size(); }
    public List<Integer> getProbados() { return Collections.unmodifiableList(probados); }

    // getters y setters de jugador, objetivo, maxIntentos, terminada, ganada, pista
}
```

## 10.3. Solución — `JuegoController.java`

```java
package com.example.demo.controller;

import com.example.demo.model.Partida;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

@Controller
public class JuegoController {

    private static final String CLAVE = "partida";

    @GetMapping("/")
    public String inicio(HttpSession session) {
        if (session.getAttribute(CLAVE) != null) return "redirect:/jugar";
        return "inicio";
    }

    @PostMapping("/empezar")
    public String empezar(@RequestParam String jugador,
                          @RequestParam(defaultValue = "5") int maxIntentos,
                          HttpSession session,
                          Model model) {

        if (jugador == null || jugador.isBlank()) {
            model.addAttribute("error", "El nombre es obligatorio");
            return "inicio";
        }
        if (maxIntentos < 3) maxIntentos = 3;
        if (maxIntentos > 10) maxIntentos = 10;

        int objetivo = ThreadLocalRandom.current().nextInt(1, 101);
        session.setAttribute(CLAVE, new Partida(jugador, maxIntentos, objetivo));
        return "redirect:/jugar";
    }

    @GetMapping("/jugar")
    public String jugar(HttpSession session, Model model) {
        Partida p = (Partida) session.getAttribute(CLAVE);
        if (p == null) return "redirect:/";
        model.addAttribute("partida", p);
        return "jugar";
    }

    @PostMapping("/jugar")
    public String probar(@RequestParam(required = false) Integer numero,
                         HttpSession session,
                         Model model) {

        Partida p = (Partida) session.getAttribute(CLAVE);
        if (p == null) return "redirect:/";

        if (numero == null || numero < 1 || numero > 100) {
            model.addAttribute("partida", p);
            model.addAttribute("error", "Introduce un número entre 1 y 100");
            return "jugar";                 // no consume intento
        }

        p.registrar(numero);
        session.setAttribute(CLAVE, p);
        return "redirect:/jugar";           // PRG
    }

    @PostMapping("/reiniciar")
    public String reiniciar(HttpSession session) {
        session.removeAttribute(CLAVE);
        return "redirect:/";
    }

    @PostMapping("/salir")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
```

## 10.4. Solución — `templates/inicio.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Adivina el número</title></head>
<body>
<h1>Adivina el número</h1>
<p>Piensa un número del 1 al 100. ¿Serás capaz de encontrarlo?</p>

<p th:if="${error}" th:text="${error}" style="color:red"></p>

<form th:action="@{/empezar}" method="post">
    <label>Tu nombre:
        <input type="text" name="jugador" required maxlength="30">
    </label><br>
    <label>Intentos (3–10):
        <input type="number" name="maxIntentos" value="5" min="3" max="10">
    </label><br>
    <button type="submit">Empezar</button>
</form>
</body>
</html>
```

## 10.5. Solución — `templates/jugar.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Jugando</title></head>
<body>
<h1 th:text="|Turno de ${partida.jugador}|"></h1>

<p th:text="|Intentos restantes: ${partida.restantes}|"></p>

<p th:if="${error}" th:text="${error}" style="color:red"></p>

<div th:if="${partida.terminada}">
    <p th:if="${partida.ganada}" style="color:green"
       th:text="|¡Has acertado! El número era ${partida.objetivo}|"></p>
    <p th:unless="${partida.ganada}" style="color:red"
       th:text="|Sin intentos. El número era ${partida.objetivo}|"></p>

    <form th:action="@{/reiniciar}" method="post">
        <button type="submit">Volver a jugar</button>
    </form>
</div>

<div th:unless="${partida.terminada}">
    <p th:if="${partida.pista}" th:text="${partida.pista}" style="font-weight:bold"></p>
    <form th:action="@{/jugar}" method="post">
        <input type="number" name="numero" min="1" max="100" required autofocus>
        <button type="submit">Probar</button>
    </form>
</div>

<h2>Historial</h2>
<ol>
    <li th:each="n : ${partida.probados}" th:text="${n}">0</li>
</ol>

<p th:if="${partida.probados.isEmpty()}">Todavía no has probado ningún número.</p>

<form th:action="@{/salir}" method="post">
    <button type="submit">Salir</button>
</form>
</body>
</html>
```

## 10.6. Cómo comprobar que cumple los 10 puntos

| Punto | Dónde se cumple | Cómo lo pruebas |
|---|---|---|
| 1 | `inicio.html` + `GET /` | Abres `http://localhost:8080/` |
| 2 | `empezar()` genera y guarda | Recargas `/jugar`: el número no cambia; la URL no lo lleva |
| 3 | `jugar.html` | Ves intentos restantes |
| 4 | Validación en `probar()` | Metes `0` o `200`: sale error y no baja el contador |
| 5 | `Partida.registrar` + `pista` | Pruebas un número y ves “MÁS ALTO/BAJO” |
| 6 | `<ol th:each>` | Pruebas 2 números y aparecen los 2 |
| 7 | `terminada` + `th:if` | Aciertas o agotas: se oculta el formulario |
| 8 | `POST /reiniciar` | Pulsas y vuelves al inicio con partida nueva |
| 9 | `GET /jugar` sin sesión | Abres `/jugar` directamente: redirige a `/` |
| 10 | Todo en sesión | Dos incógnitos: partidas distintas |

---

# 11. Segundo ejemplo: zona privada con login y roles

Este ejercicio cubre los criterios **d)** y **e)** del RA4 (autenticación y aplicaciones con autenticación). Es el otro gran candidato a examen.

## 11.1. Enunciado

1. `GET /login` muestra un formulario usuario/contraseña.
2. `POST /login` valida contra un `Map` en memoria (`admin/1234`, `user/user`) y guarda el usuario en sesión.
3. Si las credenciales fallan, se vuelve al formulario con un mensaje de error.
4. `GET /privado` solo es accesible con sesión iniciada; si no, redirige a `/login`.
5. `GET /admin` solo para rol `ADMIN`; un `USER` recibe un 403 o es redirigido.
6. `POST /logout` invalida la sesión y vuelve al login.
7. El nombre del usuario se muestra en todas las páginas privadas.
8. Dos usuarios en paralelo no comparten sesión.

## 11.2. Modelo

```java
package com.example.demo.model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String rol;

    public Usuario() {}
    public Usuario(String nombre, String rol) {
        this.nombre = nombre;
        this.rol = rol;
    }
    public boolean isAdmin() { return "ADMIN".equals(rol); }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
```

## 11.3. Controlador

```java
package com.example.demo.controller;

import com.example.demo.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class SeguridadController {

    private record Credencial(String password, String rol) {}

    private static final Map<String, Credencial> USUARIOS = Map.of(
            "admin", new Credencial("1234", "ADMIN"),
            "user",  new Credencial("user", "USER")
    );

    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        if (session.getAttribute("usuario") != null) return "redirect:/privado";
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String nombre,
                        @RequestParam String password,
                        HttpServletRequest request,
                        Model model) {

        Credencial c = USUARIOS.get(nombre);
        if (c == null || !c.password().equals(password)) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            model.addAttribute("nombre", nombre);
            return "login";
        }

        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute("usuario", new Usuario(nombre, c.rol()));
        return "redirect:/privado";
    }

    @GetMapping("/privado")
    public String privado(HttpSession session, Model model) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/login";
        model.addAttribute("usuario", u);
        return "privado";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/login";
        if (!u.isAdmin()) return "redirect:/privado";
        model.addAttribute("usuario", u);
        return "admin";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
```

## 11.4. Plantillas

`login.html`:

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Login</title></head>
<body>
<h1>Acceso</h1>
<p th:if="${error}" th:text="${error}" style="color:red"></p>
<form th:action="@{/login}" method="post">
    <input type="text" name="nombre" th:value="${nombre}" placeholder="Usuario" required>
    <input type="password" name="password" placeholder="Contraseña" required>
    <button type="submit">Entrar</button>
</form>
</body>
</html>
```

`privado.html`:

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Zona privada</title></head>
<body>
<h1 th:text="|Bienvenido, ${usuario.nombre}|"></h1>
<p th:text="|Rol: ${usuario.rol}|"></p>

<a th:href="@{/admin}" th:if="${usuario.admin}">Panel de administración</a>

<form th:action="@{/logout}" method="post">
    <button type="submit">Cerrar sesión</button>
</form>
</body>
</html>
```

> `th:if="${usuario.admin}"` funciona porque `Usuario` tiene `isAdmin()`; Thymeleaf llama al getter booleano. Si el getter se llamara `getAdmin()` también valdría.

## 11.5. Variante con Spring Security (si el enunciado la exige)

Mira el capítulo 8.4. Solo dos avisos:
- Si añades el starter, **todas** las rutas quedan protegidas; define `permitAll()` para `/`, `/login`, `/css/**`.
- Con Spring Security **no** uses tu propio `POST /login`: el filtro intercepta `/login` antes. Usa `formLogin()` y deja que él gestione el `SecurityContext` y la sesión.

---

# 12. Errores típicos y cómo diagnosticarlos

## 12.1. Errores de sesión

| Síntoma | Causa probable | Solución |
|---|---|---|
| El estado “desaparece” al cambiar de página | Clave distinta (`"partida"` vs `"juego"`) o sesión distinta | Usa una **constante** `private static final String CLAVE = "partida";` |
| Todos los usuarios comparten datos | `static` o campo de instancia mutable en el controlador | Mueve el estado a `HttpSession` |
| El valor aleatorio cambia al refrescar | Se genera en el `GET` de la página en lugar del inicio | Genéralo solo al iniciar la partida y guárdalo |
| El contador se reinicia en cada petición | Se lee y se reescribe desde cero, o se usa `model` en lugar de `session` | `session.getAttribute` + `+1` + `setAttribute` |
| `NullPointerException` al leer la sesión | No compruebas `null` | Patrón get-or-create + `if (p == null) return "redirect:/"` |
| Al recargar se reenvía el formulario | No usas PRG | Devuelve `"redirect:/ruta"` tras el POST |
| `@SessionAttributes` no guarda nada | El nombre no coincide con la clave del `Model` | Mismo string exacto en ambos sitios |
| `@SessionAttributes` da error “Neither BindingResult nor plain target object” | No sembraste el objeto en el `GET` | `model.addAttribute("obj", new Obj())` en el GET |
| La sesión no se borra | Usas `removeAttribute` de otra clave | `session.invalidate()` para logout completo |
| `IllegalStateException: getAttribute: Session already invalidated` | Leer la sesión después de `invalidate()` | No uses la sesión después del logout; redirige |

## 12.2. Errores de Thymeleaf

| Síntoma | Causa | Solución |
|---|---|---|
| `th:else` no funciona | No existe | Usa `th:unless` o `th:switch`/`th:case` |
| La página muestra `${...}` literal | Falta `xmlns:th="http://www.thymeleaf.org"` o falta `th:` | Revisa el namespace y el atributo |
| `th:each` pinta una sola fila | El `th:each` está en el `<table>`/`<ul>` en lugar del `<tr>`/`<li>` | Muévelo al hijo que se repite |
| El input sale vacío | Usaste `th:text` en un input | Usa `th:value` o `th:field` |
| `th:object` da error | El objeto no está en el `Model` | Añádelo en el controlador |
| `th:field` no rellena | El objeto no tiene getter/setter del campo | Añádelos (o Lombok) |
| Los enlaces pierden el context path | `href="/ruta"` escrito a mano | Usa `th:href="@{/ruta}"` |
| Error 500 al usar `session.algo` | El atributo no existe en sesión | Pásalo por el `Model` desde el controlador |

## 12.3. Errores de arranque

| Síntoma | Causa | Solución |
|---|---|---|
| `Port 8080 was already in use` | Otro proceso en el puerto | `server.port=8081` o mata el proceso |
| `Whitelabel Error Page` 404 | Ruta mal escrita o plantilla fuera de `templates/` | Revisa `@GetMapping` y la ubicación |
| 404 solo en `/juego.html` | Las plantillas no se sirven como estáticas | Entra por el controlador (`/juego`), no por el archivo |
| Pide usuario `user` y contraseña en consola | Añadiste Spring Security sin configurar | Quita el starter o configura `SecurityFilterChain` |
| `TemplateInputException` | Error de sintaxis Thymeleaf | Lee la línea que indica el stacktrace |
| `Ambiguous mapping` | Dos métodos con la misma ruta y verbo | Cambia la ruta o el verbo |
| La app no recarga cambios | DevTools no está o el IDE no compila | `developmentOnly '...devtools'` + Build automático |

## 12.4. Errores conceptuales que restan más puntos

1. **Confundir cookie con sesión.** La cookie guarda datos en el cliente; la sesión guarda datos en el servidor y usa una cookie (`JSESSIONID`) solo como identificador.
2. **Meter lógica de negocio en la plantilla.** Thymeleaf debe pintar; los cálculos van en el controlador o en el modelo.
3. **Usar `GET` para cambiar estado.** Añadir al carrito, borrar o logout deben ser `POST` (o al menos no enlaces que un crawler pueda ejecutar).
4. **No validar en el servidor.** La validación HTML (`required`, `min`) se salta fácilmente; valida siempre en el controlador.
5. **Guardar la contraseña en la sesión.** Guarda el usuario (y su rol), nunca la contraseña.
6. **Confiar en el cliente para el precio.** El precio del carrito se lee del catálogo del servidor por `id`, nunca del formulario.
7. **No cerrar la sesión al salir.** `invalidate()` es obligatorio en un logout.

---

# 13. Plan de examen paso a paso

Supongamos un examen de 90 minutos con un proyecto Spring Boot ya creado (como en UD2).

## Minuto 0–5: leer y planificar

1. Lee **todo** el enunciado y subraya:
   - Qué debe **persistir** entre peticiones.
   - Qué **restricciones** hay (¿prohíbe cookies? ¿prohíbe `static`? ¿exige POST?).
   - Qué **rutas** se piden.
2. Dibuja en un papel una tabla: `ruta | verbo | qué hace | qué guarda`.
3. Decide el mecanismo: **sesión** (casi siempre), cookie (solo preferencias), ambos (login + tema).
4. Decide la clave de sesión y el nombre del objeto. Anótalos: `"partida"`, `"carrito"`, `"usuario"`.

## Minuto 5–15: esqueleto

1. Crea el modelo (`Partida`, `Producto`, `Usuario`...) con constructor vacío, getters y setters.
2. Crea el controlador con **todas las rutas vacías** que devuelven una plantilla o un redirect.
3. Crea las plantillas mínimas con un `<h1>` para comprobar que cada ruta responde.
4. Arranca y verifica que no hay 404 ni 500. **No sigas hasta que arranque.**

## Minuto 15–60: funcionalidad, en orden de puntos

1. Empieza por lo más fácil y con más peso: guardar el estado y mostrarlo.
2. Implementa el flujo completo “feliz” (sin validaciones).
3. Añade validaciones.
4. Añade historial / listas / totales.
5. Añade reinicio / logout.

> **Regla:** después de cada funcionalidad, **prueba en el navegador**. No escribas 100 líneas y luego depures: un examen no es el sitio para un `debug` largo.

## Minuto 60–80: casos límite

- Entrar directo a una ruta privada sin sesión.
- Enviar el formulario vacío o con valores fuera de rango.
- Refrescar (F5) tras un POST.
- Abrir dos pestañas / dos incógnitos y comprobar que no se mezcla el estado.
- Pulsar “reiniciar” y verificar que empieza limpio.
- Hacer logout y comprobar que ya no entra.

## Minuto 80–90: repaso final

- ¿Hay algún `static` mutable? Elimínalo.
- ¿Hay contraseñas o datos sensibles en la sesión? Quítalos.
- ¿Todos los POST redirigen (PRG)?
- ¿La URL no lleva estado (`?numero=...`)? Cámbialo a sesión.
- ¿Las plantillas tienen `xmlns:th`?
- ¿La app arranca desde cero (`gradlew bootRun`)? Reinicia una vez para comprobarlo.

## Plantilla de chuleta para tener al lado

```text
CLAVE SESIÓN: "estado"
GET  /            -> form inicio
POST /empezar     -> crear estado en sesión -> redirect:/jugar
GET  /jugar       -> if sesión==null redirect:/ ; model.addAttribute ; vista
POST /jugar       -> validar ; mutar ; setAttribute ; redirect:/jugar
POST /reiniciar   -> removeAttribute ; redirect:/
GET  /privado     -> if usuario==null redirect:/login
POST /login       -> validar ; setAttribute("usuario") ; redirect:/privado
POST /logout      -> invalidate ; redirect:/login
```

---

# 14. Ejercicios propuestos (con soluciones)

Hazlos **sin mirar** la solución. Si te salen, el examen está aprobado.

## 14.1. Ejercicio A — Encuesta con sesión (nivel fácil)

**Enunciado:** `GET /encuesta` muestra una pregunta con 3 opciones (`POST /encuesta`). Al votar, se guarda el voto en sesión y se muestra “Ya has votado: X” con un botón para cambiar el voto. Si no ha votado, se muestra el formulario.

<details>
<summary>Solución</summary>

```java
@Controller
public class EncuestaController {

    @GetMapping("/encuesta")
    public String ver(HttpSession session, Model model) {
        model.addAttribute("voto", session.getAttribute("voto"));
        return "encuesta";
    }

    @PostMapping("/encuesta")
    public String votar(@RequestParam String opcion, HttpSession session) {
        session.setAttribute("voto", opcion);
        return "redirect:/encuesta";
    }

    @PostMapping("/encuesta/reset")
    public String reset(HttpSession session) {
        session.removeAttribute("voto");
        return "redirect:/encuesta";
    }
}
```

```html
<h1>¿Tu lenguaje favorito?</h1>

<div th:if="${voto}">
    <p th:text="|Ya has votado: ${voto}|"></p>
    <form th:action="@{/encuesta/reset}" method="post">
        <button>Cambiar voto</button>
    </form>
</div>

<form th:unless="${voto}" th:action="@{/encuesta}" method="post">
    <label><input type="radio" name="opcion" value="Java" required> Java</label>
    <label><input type="radio" name="opcion" value="Python"> Python</label>
    <label><input type="radio" name="opcion" value="JS"> JavaScript</label>
    <button>Votar</button>
</form>
```
</details>

## 14.2. Ejercicio B — Lista de tareas por usuario (nivel medio)

**Enunciado:** `GET /tareas` muestra una lista de tareas y un formulario para añadir. Cada usuario tiene su propia lista (en sesión). Se pueden marcar como hechas y borrar. Al cerrar sesión, la lista desaparece.

<details>
<summary>Solución</summary>

```java
public class Tarea implements Serializable {
    private String texto;
    private boolean hecha;
    // constructor vacío, getters/setters
}

@Controller
public class TareasController {

    @SuppressWarnings("unchecked")
    private List<Tarea> lista(HttpSession session) {
        List<Tarea> l = (List<Tarea>) session.getAttribute("tareas");
        if (l == null) {
            l = new ArrayList<>();
            session.setAttribute("tareas", l);
        }
        return l;
    }

    @GetMapping("/tareas")
    public String ver(HttpSession session, Model model) {
        model.addAttribute("tareas", lista(session));
        return "tareas";
    }

    @PostMapping("/tareas")
    public String add(@RequestParam String texto, HttpSession session) {
        if (texto != null && !texto.isBlank()) {
            lista(session).add(new Tarea(texto, false));
        }
        return "redirect:/tareas";
    }

    @PostMapping("/tareas/hecha")
    public String hecha(@RequestParam int indice, HttpSession session) {
        List<Tarea> l = lista(session);
        if (indice >= 0 && indice < l.size()) l.get(indice).setHecha(!l.get(indice).isHecha());
        return "redirect:/tareas";
    }

    @PostMapping("/tareas/borrar")
    public String borrar(@RequestParam int indice, HttpSession session) {
        List<Tarea> l = lista(session);
        if (indice >= 0 && indice < l.size()) l.remove(indice);
        return "redirect:/tareas";
    }
}
```

```html
<ul>
    <li th:each="t, it : ${tareas}">
        <span th:text="${t.texto}"
              th:style="${t.hecha} ? 'text-decoration: line-through' : ''"></span>
        <form th:action="@{/tareas/hecha}" method="post" style="display:inline">
            <input type="hidden" name="indice" th:value="${it.index}">
            <button th:text="${t.hecha} ? 'Deshacer' : 'Hecha'"></button>
        </form>
        <form th:action="@{/tareas/borrar}" method="post" style="display:inline">
            <input type="hidden" name="indice" th:value="${it.index}">
            <button>Borrar</button>
        </form>
    </li>
</ul>
```

> **Ojo:** usar el índice de la lista es frágil; en producción cada tarea tendría un `id`. Para un examen, el índice vale, pero ordénalo siempre antes de borrar.
</details>

## 14.3. Ejercicio C — Carrito con cantidades (nivel medio-alto)

**Enunciado:** Tienda con 4 productos. Añadir unidades, ver carrito con subtotales y total, quitar una línea, vaciar. El precio se toma del servidor. No se puede añadir una cantidad negativa.

<details>
<summary>Solución (esqueleto)</summary>

```java
@PostMapping("/carrito/add")
public String add(@RequestParam Long id,
                  @RequestParam(defaultValue = "1") int cantidad,
                  HttpSession session) {
    if (!CATALOGO.containsKey(id) || cantidad <= 0) return "redirect:/tienda";
    Map<Long,Integer> c = carrito(session);
    c.merge(id, cantidad, Integer::sum);
    return "redirect:/tienda";
}
```

La vista del carrito y el total están en la receta 9.4. Puntos que se evalúan: que el total se calcule en el servidor, que no se pueda inyectar un precio por formulario y que `cantidad` se valide.
</details>

## 14.4. Ejercicio D — Login con roles y “recordarme” (nivel alto)

**Enunciado:** Login con `admin/1234` (ADMIN) y `user/user` (USER). `/admin` solo ADMIN; `/privado` cualquier autenticado. Añade una cookie `recordarme` con el nombre (30 días) que rellene el campo del login. Logout invalida la sesión pero **no** borra la cookie.

<details>
<summary>Solución (partes nuevas)</summary>

```java
@GetMapping("/login")
public String form(@CookieValue(name = "recordarme", required = false) String rec,
                   Model model) {
    model.addAttribute("nombre", rec);
    return "login";
}

@PostMapping("/login")
public String login(@RequestParam String nombre,
                    @RequestParam String password,
                    @RequestParam(defaultValue = "false") boolean recordar,
                    HttpServletRequest request,
                    HttpServletResponse response,
                    Model model) {
    Credencial c = USUARIOS.get(nombre);
    if (c == null || !c.password().equals(password)) {
        model.addAttribute("error", "Credenciales incorrectas");
        return "login";
    }
    request.changeSessionId();
    request.getSession().setAttribute("usuario", new Usuario(nombre, c.rol()));

    ResponseCookie cookie = ResponseCookie.from("recordarme", recordar ? nombre : "")
            .maxAge(recordar ? 60 * 60 * 24 * 30 : 0)
            .path("/").httpOnly(true).sameSite("Lax").build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

    return "redirect:/privado";
}
```

> Un “recordarme” **seguro** no guarda la contraseña ni el nombre en claro, sino un token aleatorio que se valida contra la BD. Para el examen basta el nombre; menciónalo en un comentario para demostrar que lo sabes.
</details>

## 14.5. Ejercicio E — Cronómetro de examen (nivel alto, integrador)

**Enunciado:** Un test de 5 preguntas. Cada pregunta tiene 4 opciones. El estado (índice de pregunta, respuestas, tiempo de inicio) va en sesión. Al final se muestra la nota. No se puede volver atrás. Si se tarda más de 10 minutos, se invalida y se muestra “tiempo agotado”.

<details>
<summary>Pistas de solución</summary>

- `Examen` en sesión con `int indice`, `List<Integer> respuestas`, `long inicio = System.currentTimeMillis()`.
- En cada `GET /pregunta`, comprueba `System.currentTimeMillis() - inicio > 600_000` → `session.invalidate()` + `redirect:/tiempo`.
- `POST /responder` guarda la respuesta en la lista, incrementa el índice y redirige.
- Al llegar a `indice == total`, calcula la nota comparando con la plantilla de soluciones y muestra el resultado.
- Para “no volver atrás”, no ofrezcas enlaces de retroceso y valida en el POST que el índice recibido coincide con el actual.
</details>

---

# 15. Chuleta final de una página

## 15.1. HTTP y estado

```text
HTTP es SIN ESTADO. Para recordar al usuario:
  - Cookie  -> guarda datos en el CLIENTE (texto, ~4 KB, manipulable)
  - Sesión  -> guarda datos en el SERVIDOR, el cliente solo lleva JSESSIONID
```

## 15.2. `HttpSession` (memorizar)

```java
session.setAttribute("clave", objeto);
Tipo x = (Tipo) session.getAttribute("clave");
session.removeAttribute("clave");
session.invalidate();
session.getId(); session.isNew();
request.getSession(false);   // null si no hay
```

## 15.3. Los tres métodos

```java
// 1) Manual
@GetMapping("/x") String x(HttpSession s) { ... }

// 2) @SessionAttributes (a nivel de clase)
@Controller @SessionAttributes("obj")
class C {
    @ModelAttribute("obj") Obj nuevo() { return new Obj(); }
    @PostMapping("/x") String x(@ModelAttribute("obj") Obj o, SessionStatus st) {
        // st.setComplete() para limpiar
    }
}

// 3) Bean @SessionScope
@Component @SessionScope
class Estado implements Serializable { ... }
```

## 15.4. Cookies

```java
// crear (clásico)
Cookie c = new Cookie("tema", "oscuro");
c.setMaxAge(60*60*24*30); c.setPath("/"); c.setHttpOnly(true);
response.addCookie(c);

// crear (2026, con SameSite)
ResponseCookie rc = ResponseCookie.from("tema","oscuro")
    .maxAge(60*60*24*30).path("/").httpOnly(true).sameSite("Lax").build();
response.addHeader(HttpHeaders.SET_COOKIE, rc.toString());

// leer
@CookieValue(name="tema", defaultValue="claro") String tema

// borrar
new Cookie("tema","") con setMaxAge(0)  // o ResponseCookie.maxAge(0)
```

## 15.5. Login mínimo

```java
@PostMapping("/login")
String login(@RequestParam String nombre, @RequestParam String password,
             HttpServletRequest req, Model m) {
    if (!ok(nombre, password)) { m.addAttribute("error","..."); return "login"; }
    req.changeSessionId();
    req.getSession().setAttribute("usuario", nombre);
    return "redirect:/privado";
}

@PostMapping("/logout")
String logout(HttpSession s) { s.invalidate(); return "redirect:/login"; }
```

## 15.6. Patrón get-or-create

```java
Objeto o = (Objeto) session.getAttribute("clave");
if (o == null) {
    o = new Objeto();
    session.setAttribute("clave", o);
}
```

## 15.7. Thymeleaf esencial

```html
<html xmlns:th="http://www.thymeleaf.org">
<p th:text="${x}"></p>
<p th:if="${x}"></p>
<p th:unless="${x}"></p>
<input th:value="${x}">
<form th:action="@{/ruta}" method="post">
<a th:href="@{/ruta}">
<li th:each="e : ${lista}" th:text="${e}">
<tr th:each="e, it : ${lista}">
<form th:object="${obj}"><input th:field="*{campo}">
<span th:if="${#fields.hasErrors('campo')}" th:errors="*{campo}"></span>
```

## 15.8. PRG (Post/Redirect/Get)

```java
@PostMapping("/x")
String x(...) {
    // mutar estado
    return "redirect:/destino";   // nunca devolver la vista tras un POST
}
```

## 15.9. Reglas de oro

1. Estado de usuario → **sesión**; preferencia pequeña → **cookie**.
2. Nada de `static` mutable en el controlador.
3. POST para cambiar estado + PRG.
4. Valida siempre en el servidor.
5. Una sola clave por objeto de estado.
6. `invalidate()` en logout.
7. No guardes contraseñas en sesión ni datos sensibles en cookies.
8. Comprueba `null` antes de usar la sesión.
9. `th:` siempre con `@{}` para rutas.
10. Prueba con dos usuarios en paralelo antes de entregar.

## 15.10. Configuración útil

```properties
server.port=8081
server.servlet.session.timeout=30m
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=lax
spring.thymeleaf.cache=false
```

---

## Apéndice: checklist de entrega

- [ ] La app arranca con `gradlew.bat bootRun`.
- [ ] `GET /` responde y muestra el formulario.
- [ ] El estado sobrevive entre peticiones (recargar no lo pierde).
- [ ] El estado **no** se comparte entre dos incógnitos.
- [ ] No hay `static` mutable ni campos de instancia mutables.
- [ ] Los POST redirigen (PRG).
- [ ] Las rutas privadas redirigen a `/login` sin sesión.
- [ ] Logout invalida la sesión.
- [ ] Los formularios validan en servidor y muestran el error.
- [ ] Las plantillas están en `templates/` y llevan `xmlns:th`.
- [ ] No hay contraseñas ni datos sensibles en sesión/cookies.
- [ ] He probado refrescar (F5), valores fuera de rango y dos usuarios.

---

*Fin de los apuntes. Si dominas el capítulo 9 y el simulacro del capítulo 10, estás preparado para el examen de RA4.*
