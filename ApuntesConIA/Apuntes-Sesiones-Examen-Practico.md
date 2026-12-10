# Apuntes de Sesiones — Examen práctico DWES
## Las 3 formas de sesión + todos los escenarios que pueden caer

> **Módulo:** Desarrollo Web en Entorno Servidor (DWES) · 2.º DAW  
> **Entorno:** Java 21 · Spring Boot 4.x · Thymeleaf · Gradle · Jakarta EE  
> **Documento:** apuntes de combate para examen práctico. Incluye las tres técnicas nuevas de sesión, los ejercicios que ya has hecho y una chuleta final para tener al lado.

---

## Cómo usar este documento

- **Si tienes 2 minutos antes de entrar:** lee el [mapa de emergencia](#0-mapa-de-emergencia-si-el-enunciado-dice) y la [chuleta final](#12-chuleta-final-de-una-página).
- **Si tienes 20 minutos:** lee los capítulos [2](#2-los-tres-métodos-de-sesión) y [3](#3-thymeleaf-plantillas-que-funcionan-a-la-primera).
- **Si estás practicando:** copia las recetas de los capítulos [4](#4-escenario-a--formulario-encadenado--quiz), [5](#5-escenario-b--login-logout-y-zonas-privadas) y [6](#6-escenario-c--carrito-de-la-compra).
- **Si algo falla:** ve directo al [capítulo 10](#10-errores-excepciones-y-su-solución).

> **Regla de oro:** si el enunciado dice “que se recuerde entre peticiones”, “sin campos hidden”, “sin parámetros en la URL” o “por usuario”, la respuesta es **sesión**. Si dice “que dure días” o “preferencia pequeña”, es **cookie**. Si dice “bean” o “componente de sesión”, es **`@SessionScope`**.

## Qué hay de nuevo en estos apuntes

- Los **tres métodos de sesión** explicados desde cero y aplicados al **mismo ejercicio** (quiz de varios pasos), para que veas la diferencia exacta.
- El **login con los tres métodos**: `HttpSession`, `@SessionAttributes` y bean `@SessionScope`.
- **BCrypt** integrado con el login y la sesión: registro, `matches`, las tres variantes y las trampas típicas.
- El patrón **get-or-create** para no repetir `NullPointerException`.
- **Plantillas Thymeleaf** que funcionan a la primera (selects, checkboxes, `th:object`, `th:field`).
- Recetas de **carrito**, **juego con intentos**, **cookies** y **migración de hidden a sesión**.
- Una **chuleta final** y una **checklist de todos los flancos** para el examen.

---

## Índice

0. [Mapa de emergencia: si el enunciado dice…](#0-mapa-de-emergencia-si-el-enunciado-dice)
1. [Qué es una sesión y qué pasa por debajo](#1-qué-es-una-sesión-y-qué-pasa-por-debajo)
2. [Los tres métodos de sesión](#2-los-tres-métodos-de-sesión)
3. [Thymeleaf: plantillas que funcionan a la primera](#3-thymeleaf-plantillas-que-funcionan-a-la-primera)
4. [Escenario A — Formulario encadenado / quiz](#4-escenario-a--formulario-encadenado--quiz)
5. [Escenario B — Login, logout y zonas privadas (+ BCrypt)](#5-escenario-b--login-logout-y-zonas-privadas)
6. [Escenario C — Carrito de la compra](#6-escenario-c--carrito-de-la-compra)
7. [Escenario D — Juego, contador e intentos](#7-escenario-d--juego-contador-e-intentos)
8. [Escenario E — Cookies cuando el enunciado las pida](#8-escenario-e--cookies-cuando-el-enunciado-las-pida)
9. [Escenario F — Migrar campos hidden a sesión](#9-escenario-f--migrar-campos-hidden-a-sesión)
10. [Errores, excepciones y su solución](#10-errores-excepciones-y-su-solución)
11. [Plan de examen minuto a minuto](#11-plan-de-examen-minuto-a-minuto)
12. [Chuleta final de una página](#12-chuleta-final-de-una-página)
13. [Checklist: todos los flancos cubiertos](#13-checklist-todos-los-flancos-cubiertos)

---

# 0. Mapa de emergencia: si el enunciado dice…

| Lo que pide el enunciado | Técnica que debes usar | Dónde está |
|---|---|---|
| “Que se recuerde entre peticiones”, “sin hidden”, “sin parámetros en la URL” | `HttpSession` manual | [2.1](#21-método-1--httpsession-manual) |
| “Formulario por pasos con `Model` y Thymeleaf”, “que no se pierdan los datos” | `@SessionAttributes` | [2.2](#22-método-2--sessionattributes) |
| “Un bean/componente que dure toda la sesión”, “estado reutilizable” | `@SessionScope` | [2.3](#23-método-3--bean-con-sessionscope) |
| “Login”, “zona privada”, “no entrar sin usuario” | `HttpSession` + comprobar atributo | [5](#5-escenario-b--login-logout-y-zonas-privadas) |
| “Contraseña”, “BCrypt”, “hash”, “no guardar en claro” | `BCryptPasswordEncoder` + `matches` | [5.11](#511-bcrypt-contraseñas-hasheadas-en-el-login) |
| “Cerrar sesión”, “logout”, “volver a empezar de cero” | `session.invalidate()` o `SessionStatus.setComplete()` | [5.10](#510-logout-y-reset-en-cada-método) |
| “Carrito”, “añadir/quitar productos”, “total” | `Map` dentro de `HttpSession` | [6](#6-escenario-c--carrito-de-la-compra) |
| “Número secreto”, “intentos”, “historial”, “contador por usuario” | Objeto de estado en sesión | [7](#7-escenario-d--juego-contador-e-intentos) |
| “Preferencia que dure días”, “recordarme”, “tema/idioma” | Cookie (mejor `ResponseCookie`) | [8](#8-escenario-e--cookies-cuando-el-enunciado-las-pida) |
| “Ya tienes el proyecto con campos `hidden`, cámbialo” | Sustituir hidden por sesión | [9](#9-escenario-f--migrar-campos-hidden-a-sesión) |
| “No se puede usar sesión” | Campos `hidden` + `@RequestParam` | [9](#9-escenario-f--migrar-campos-hidden-a-sesión) |
| “No se puede usar `FlashAttribute`” | No lo uses: guarda en sesión o en `Model` | [3.4](#34-redirect-prg-y-datos-que-se-pierden) |

> **Consejo:** elige **un solo método** para el estado principal y no lo mezcles. Si empiezas con `HttpSession`, termina con `HttpSession`. Mezclar `@SessionAttributes` con `session.setAttribute` para la misma clave es la forma más rápida de perder datos y de no saber qué está pasando.

---

# 1. Qué es una sesión y qué pasa por debajo

## 1.1. HTTP no recuerda

HTTP es **sin estado**: cada petición es independiente. El servidor recibe, responde y se olvida. Por eso un carrito, un login o un formulario por pasos necesitan un mecanismo que recuerde al usuario.

Las cuatro estrategias clásicas:

| Estrategia | Dónde vive el estado | Seguridad | Uso en el examen |
|---|---|---|---|
| Campos `hidden` | En el HTML | Baja: el usuario puede editarlos | Solo si prohíben sesiones |
| Cookie | En el navegador | Baja/media: el usuario puede verla y cambiarla | Preferencias pequeñas |
| **Sesión** | **En el servidor**, con un id en cookie | **Alta** | **La opción normal** |
| Reescritura de URL | En la URL (`;jsessionid=...`) | Media | Curiosidad/fallback |

## 1.2. El ticket del guardarropa

La sesión funciona como un guardarropa:

1. El servidor crea una **sesión** y le asigna un identificador.
2. Manda ese identificador al navegador en una cookie llamada **`JSESSIONID`**.
3. El navegador devuelve la cookie en cada petición.
4. El servidor busca la sesión por el id y recupera **los datos de ese usuario**.
5. Si el id no existe o caducó, el servidor crea una sesión nueva.

```text
Cliente                                   Servidor
   │  GET /login ───────────────────────►  │
   │  ◄──── 200 OK + Set-Cookie: JSESSIONID=ABC
   │                                        │
   │  POST /login (Cookie: JSESSIONID=ABC) ►│  busca ABC
   │                                        │  guarda usuario en ABC
   │  ◄──── 302 / ──────────────────────────│
   │                                        │
   │  GET / (Cookie: JSESSIONID=ABC) ──────►│  recupera ABC
   │  ◄──── 200 OK (ya sabe quién eres) ────│
```

> **Frase de examen:** “La sesión guarda los datos en el servidor; el cliente solo lleva el identificador en la cookie `JSESSIONID`.”

## 1.3. API de `HttpSession` que hay que saber de memoria

```java
import jakarta.servlet.http.HttpSession;

session.setAttribute("clave", objeto);   // guardar
Object dato = session.getAttribute("clave"); // leer (devuelve Object)
session.removeAttribute("clave");        // borrar solo ese dato
session.invalidate();                    // destruir toda la sesión
session.getId();                         // id de la sesión
session.isNew();                         // ¿recién creada?
session.setMaxInactiveInterval(1800);    // timeout en segundos
```

- `getAttribute()` devuelve `Object`: hay que **castear**.
- `setAttribute("x", null)` equivale a borrar el atributo.
- Después de `invalidate()`, no puedes seguir usando esa sesión: lanza `IllegalStateException`.
- La sesión por defecto caduca a los **30 minutos** en Spring Boot.

## 1.4. Configuración útil

En `src/main/resources/application.properties`:

```properties
# Puerto si el 8080 está ocupado
server.port=8081

# Duración de la sesión (30m por defecto)
server.servlet.session.timeout=60m

# Seguridad de la cookie de sesión (solo si usas HTTPS)
# server.servlet.session.cookie.secure=true
# server.servlet.session.cookie.http-only=true
```

> **No añadas `spring-boot-starter-security` “por si acaso”.** Si lo añades sin configurar, Spring Security protege todas las rutas y te pide un usuario `user` con una contraseña generada en consola. Es una trampa clásica: la app “deja de funcionar” y no es tu login.

## 1.5. Lo que nunca debes hacer

| Error | Por qué está mal | Qué hacer |
|---|---|---|
| Guardar el estado en un campo `static` del controlador | Lo comparten todos los usuarios | Guardarlo en sesión |
| Guardar el estado en un campo normal del controlador | El controlador es singleton: también se comparte | Guardarlo en sesión |
| Guardar la contraseña en sesión | Se queda en el servidor y se puede filtrar | Guardar solo nombre/rol, nunca la contraseña |
| Usar `@ApplicationScope` para estado de usuario | Es global para todos | `@SessionScope` |
| Mezclar `@SessionAttributes` y `setAttribute` para la misma clave | Dos fuentes de verdad | Elegir un método |
| Confiar en campos `hidden` para datos importantes | El usuario los edita | Sesión |

---

# 2. Los tres métodos de sesión

## 2.0. Comparativa rápida

| Aspecto | 1. `HttpSession` manual | 2. `@SessionAttributes` | 3. Bean `@SessionScope` |
|---|---|---|---|
| Cómo se guarda | `session.setAttribute("x", obj)` | `model.addAttribute("x", obj)` | Spring gestiona el bean |
| Cómo se lee | `(Tipo) session.getAttribute("x")` | Parámetro `Tipo x` o `@ModelAttribute("x")` | Campo inyectado |
| Cast/warning | Sí | No | No |
| Código | Más largo | Medio | Corto |
| Reiniciar | `invalidate()` o borrar atributo | Objeto nuevo en el GET o `SessionStatus.setComplete()` | Resetear campos o `invalidate()` |
| Acoplamiento | Bajo (Servlet API) | Medio (Spring MVC) | Alto (Spring) |
| Cuándo usarlo | Control total, examen seguro | Formulario por pasos con `Model` | Estado reutilizable/bean |

**Regla práctica:**

- Si quieres **control total** y ver exactamente qué hay en sesión → **método 1**.
- Si tienes un **formulario por pasos con Thymeleaf y `Model`** → **método 2**.
- Si el enunciado dice **bean/componente de sesión** o quieres inyección limpia → **método 3**.

> Los tres métodos guardan el estado **en el servidor**. La diferencia es solo cómo lo gestiona Spring. El resultado para el usuario es el mismo.

---

## 2.1. Método 1 — `HttpSession` manual

### Esqueleto mínimo

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MiController {

    // Recuperar o crear: el patrón que evita NullPointerException
    private MiEstado getEstado(HttpSession session) {
        MiEstado estado = (MiEstado) session.getAttribute("estado");
        if (estado == null) {
            estado = new MiEstado();
            session.setAttribute("estado", estado);
        }
        return estado;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        MiEstado estado = new MiEstado();       // empezar de cero
        session.setAttribute("estado", estado);
        model.addAttribute("estado", estado);
        return "inicio";
    }

    @PostMapping("/")
    public String procesar(MiEstado form, HttpSession session, Model model) {
        MiEstado estado = getEstado(session);
        estado.setNombre(form.getNombre());     // actualizar
        model.addAttribute("estado", estado);
        return "resultado";
    }

    @PostMapping("/reset")
    public String reset(HttpSession session) {
        session.invalidate();                   // borra TODO
        return "redirect:/";
    }
}
```

### Las tres formas de obtener la sesión

```java
// 1. Parámetro del método (la más usada)
@GetMapping("/a")
public String a(HttpSession session) { ... }

// 2. A través de la petición
@GetMapping("/b")
public String b(HttpServletRequest request) {
    HttpSession session = request.getSession(); // getSession(true)
    ...
}

// 3. Inyectada como dependencia (menos habitual)
@Autowired
private HttpSession session;
```

> En el examen usa la **1**: es la más clara y no necesita imports raros.

### Cast y `@SuppressWarnings`

```java
@SuppressWarnings("unchecked")
Map<Producto, Integer> carrito =
        (Map<Producto, Integer>) session.getAttribute("carrito");
```

El warning no es un error: el compilador no puede saber qué tipo había dentro de `Object`. `@SuppressWarnings("unchecked")` le dice “sé lo que hago”. Si el tipo real no coincide, tendrás un `ClassCastException` en ejecución.

### Cuándo mutar y cuándo volver a `setAttribute`

```java
// Si recuperas el objeto, lo modificas y es el mismo objeto:
MiEstado estado = (MiEstado) session.getAttribute("estado");
estado.setNombre("Nuevo");        // ya está modificado en sesión

// Si creas uno nuevo, tienes que volver a guardarlo:
MiEstado nuevo = new MiEstado();
session.setAttribute("estado", nuevo);
```

> Si guardas una `List` o un `Map` y lo modificas (`add`, `put`), el cambio se ve en sesión porque es el mismo objeto. Si reasignas la variable a otra lista, tienes que volver a hacer `setAttribute`.

### Reset y logout

```java
// Borrar solo el estado del juego, sin cerrar sesión
session.removeAttribute("partida");

// Cerrar sesión entera
session.invalidate();
```

---

## 2.2. Método 2 — `@SessionAttributes`

### Qué hace

- Se pone **a nivel de clase** del controlador.
- Declara qué atributos del `Model` deben vivir en la sesión.
- Cuando ese atributo se añade al `Model`, Spring lo guarda en la sesión.
- En las peticiones siguientes, Spring lo recupera y lo inyecta como parámetro.
- No hay casts ni `getAttribute`.

```java
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@SessionAttributes("estado")   // el nombre debe coincidir con el del Model
public class MiController {

    @GetMapping("/")
    public String inicio(Model model) {
        MiEstado estado = new MiEstado();
        model.addAttribute("estado", estado); // esto lo siembra en sesión
        return "inicio";
    }

    @PostMapping("/")
    public String procesar(@ModelAttribute("estado") MiEstado estado, Model model) {
        // Spring ya te ha dado el objeto que estaba en sesión
        // y le ha aplicado los campos del formulario.
        model.addAttribute("estado", estado);
        return "resultado";
    }
}
```

### Reglas que hay que respetar

1. **El nombre coincide exactamente**: `@SessionAttributes("estado")` ↔ `model.addAttribute("estado", ...)` ↔ `@ModelAttribute("estado")` ↔ `th:object="${estado}"`.
2. **Se siembra en el GET**: en la primera petición la sesión está vacía; crea el objeto y añádelo al `Model`.
3. **El objeto se actualiza solo**: al ser el mismo objeto de sesión, los cambios de los setters se conservan.
4. **No mezcles** con `session.setAttribute("estado", ...)` para la misma clave.
5. **`@SessionAttributes` es de ese controlador**. Si otro controlador necesita leerlo, usa `@SessionAttribute` (singular).

### `@SessionAttribute` (sin “s”) no es lo mismo

| Anotación | Dónde va | Qué hace |
|---|---|---|
| `@SessionAttributes("x")` | En la clase | Declara que `x` del `Model` se guarde en sesión |
| `@SessionAttribute("x")` | En un parámetro | Inyecta un atributo **ya existente** de la sesión |

```java
@GetMapping("/")
public String inicio(
        @SessionAttribute(value = "usuario", required = false) Usuario usuario) {
    if (usuario == null) {
        return "redirect:/login";
    }
    return "index";
}
```

> **Trampa:** si pones `@SessionAttribute("usuario")` sin `required = false` y el usuario no ha hecho login, Spring lanza una excepción. En rutas públicas/protegidas usa siempre `required = false` y comprueba `null`.

### Reiniciar con `@SessionAttributes`

```java
import org.springframework.web.bind.support.SessionStatus;

@PostMapping("/reset")
public String reset(SessionStatus status) {
    status.setComplete();   // borra los atributos gestionados por @SessionAttributes
    return "redirect:/";
}
```

- `setComplete()` solo borra los atributos declarados en **ese** controlador.
- Si quieres cerrar sesión entera (login), es más seguro `session.invalidate()`.

### Errores típicos de `@SessionAttributes`

| Error | Causa | Solución |
|---|---|---|
| El GET recibe `null` | La sesión aún no tiene el objeto | Crear `new` en el GET y añadirlo al `Model` |
| Los datos no se guardan | El nombre del `Model` no coincide con el de la anotación | Revisar nombres |
| `SessionRequiredException` | Usas `@SessionAttribute` sin `required=false` | Añadir `required=false` |
| Sigue habiendo datos viejos | No has reiniciado el objeto/sesión | `setComplete()` o nuevo objeto en el GET |
| `Neither BindingResult nor plain target object...` | `th:object` apunta a un atributo que no está en el `Model` | Añadirlo con `model.addAttribute` |

---

## 2.3. Método 3 — Bean con `@SessionScope`

### El bean

```java
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;

@Component
@SessionScope
public class EstadoSesion implements Serializable {
    private String nombre;
    private Integer paso;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getPaso() { return paso; }
    public void setPaso(Integer paso) { this.paso = paso; }
}
```

- `@Component`: Spring lo detecta como bean.
- `@SessionScope`: **una instancia por sesión de usuario**.
- `Serializable`: recomendable si la sesión se persiste/replica; no cuesta nada.
- Debe estar dentro del paquete raíz de la aplicación o de un subpaquete escaneado.

### El controlador

```java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MiController {

    private final EstadoSesion estado;   // inyección por constructor

    public MiController(EstadoSesion estado) {
        this.estado = estado;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        estado.setNombre(null);   // reiniciar el bean, NO hacer new
        estado.setPaso(1);
        model.addAttribute("estado", estado);
        return "inicio";
    }

    @PostMapping("/")
    public String procesar(Formulario form, Model model) {
        estado.setNombre(form.getNombre());
        model.addAttribute("estado", estado);
        return "resultado";
    }
}
```

### Reglas y trampas

- **No hagas `new EstadoSesion()`** en el controlador: romperías la referencia que gestiona Spring. Para reiniciar, pon los campos a `null`/valores iniciales o llama a un método `reset()`.
- **No lo guardes en un campo `static`**.
- **No uses `@RequestScope`**: se recrea en cada petición y pierdes el estado.
- **No uses `@ApplicationScope`**: sería global para todos los usuarios.
- Si necesitas logout, inyecta `HttpSession` y haz `session.invalidate()`; la próxima petición creará un bean nuevo.
- En un interceptor, no busques el bean por un nombre en `HttpSession`: Spring lo guarda con una clave interna. Inyecta el bean en el interceptor o usa un atributo marcador.

---

# 3. Thymeleaf: plantillas que funcionan a la primera

## 3.1. Las cinco etiquetas que más vas a usar

```html
<!-- Texto -->
<p th:text="${mensaje}"></p>

<!-- Condición -->
<p th:if="${usuario != null}" th:text="|Hola ${usuario.nombre}|"></p>

<!-- Repetir -->
<li th:each="item : ${items}" th:text="${item}"></li>

<!-- Enlace -->
<a th:href="@{/pagina1}">Ir a página 1</a>

<!-- Formulario con objeto -->
<form method="post" th:action="@{/guardar}" th:object="${datos}">
    <input type="text" th:field="*{nombre}">
    <button type="submit">Enviar</button>
</form>
```

## 3.2. `th:object` + `th:field` (la pareja clave)

- `th:object="${datos}"` declara el objeto del formulario.
- `th:field="*{nombre}"` genera automáticamente `name="nombre"`, `id="nombre"` y el `value` actual.
- El atributo `datos` **tiene que estar en el `Model`**. Si no, error:
  `Neither BindingResult nor plain target object for bean name 'datos' available as request attribute`.

```java
model.addAttribute("datos", datos);   // obligatorio antes de devolver la vista
return "formulario";
```

## 3.3. Selects, checkboxes y radios

### Select simple

```html
<select th:field="*{signo}">
    <option th:each="s, i : ${signos}"
            th:value="${i.index}"
            th:text="${s}"></option>
</select>
```

- `i.index` empieza en **0**.
- Si el primer elemento es `""`, la opción 0 queda vacía y la validación la rechaza.

### Checkboxes que se guardan en una lista

```html
<label th:each="a : ${aficciones}">
    <input type="checkbox" th:field="*{aficciones}" th:value="${a}">
    <span th:text="${a}"></span>
</label>
```

- `aficciones` debe ser `List<String>` en el objeto.
- Si usas `th:name` en vez de `th:field`, pierdes el “marcado” automático al volver con error. Usa `th:field`.

### Radios

```html
<label th:each="opcion : ${opciones}">
    <input type="radio" th:field="*{respuesta}" th:value="${opcion}">
    <span th:text="${opcion}"></span>
</label>
```

## 3.4. Redirect, PRG y datos que se pierden

**PRG = Post / Redirect / Get.** Después de un POST correcto, redirige para que el usuario no reenvíe el formulario al refrescar.

```java
@PostMapping("/guardar")
public String guardar(Datos datos, HttpSession session) {
    session.setAttribute("datos", datos);
    return "redirect:/resultado";   // 302 + GET
}
```

> **Ojo:** en un `redirect:` el `Model` normal **se pierde**. Si necesitas mostrar un mensaje una sola vez, usa `RedirectAttributes.addFlashAttribute(...)`; pero si el examen prohíbe `FlashAttribute`, no lo uses: guarda el dato en sesión o vuelve a calcularlo en el GET.

### Cuándo devolver vista y cuándo redirigir

| Situación | Qué devolver |
|---|---|
| POST correcto y quieres evitar reenvío | `"redirect:/siguiente"` |
| POST con error de validación | `"formulario"` (misma vista, con `errores`) |
| GET normal | nombre de la plantilla |
| Logout/reset | `"redirect:/login"` o `"redirect:/"` |

## 3.5. Mostrar datos de sesión en la plantilla

Lo normal es pasarlos por el `Model`:

```java
model.addAttribute("usuario", session.getAttribute("usuario"));
```

Pero Thymeleaf también puede leer la sesión directamente:

```html
<p th:text="${session.usuario.nombre}"></p>
```

> Úsalo solo para depurar o para un dato suelto. Para el examen es más limpio pasar el objeto por el `Model`; así la plantilla no depende de la sesión.

## 3.6. Errores de sintaxis que restan puntos

| Mal | Bien |
|---|---|
| `th:obeject="${datos}"` | `th:object="${datos}"` |
| `th:field="nombre"` | `th:field="*{nombre}"` |
| `th:action="/guardar"` | `th:action="@{/guardar}"` |
| `th:each="item in ${items}"` | `th:each="item : ${items}"` |
| `th:text="${item.nombre}"` dentro de un `th:each` sin cerrar | Cerrar bien la etiqueta |
| `th:if="${usuario}"` cuando puede ser `null` | `th:if="${usuario != null}"` |

---

# 4. Escenario A — Formulario encadenado / quiz

Este es el escenario más probable: un formulario de varios pasos (nombre → signo → aficiones → resultado) que debe recordar lo anterior sin campos `hidden` ni parámetros en la URL.

## 4.1. El modelo

```java
import java.util.ArrayList;
import java.util.List;

public class Quizz {
    private String nombre;
    private Integer signo;
    private List<String> aficciones = new ArrayList<>();
    private Integer numEtapa;

    public Quizz() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getSigno() { return signo; }
    public void setSigno(Integer signo) { this.signo = signo; }

    public List<String> getAficciones() { return aficiones; }
    public void setAficciones(List<String> aficciones) { this.aficciones = aficiones; }

    public Integer getNumEtapa() { return numEtapa; }
    public void setNumEtapa(Integer numEtapa) { this.numEtapa = numEtapa; }
}
```

Constantes del quiz:

```java
static final String[] SIGNOS = {
    "", "Aries", "Tauro", "Géminis", "Cáncer", "Leo", "Virgo",
    "Libra", "Escorpio", "Sagitario", "Capricornio", "Acuario", "Piscis"
};
static final String[] AFICCIONES = {
    "Deportes", "Juerga", "Lectura", "Relaciones sociales"
};
```

## 4.2. Versión 1 — `HttpSession` manual

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class QuizController1 {

    static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer",
        "Leo", "Virgo", "Libra", "Escorpio", "Sagitario", "Capricornio", "Acuario", "Piscis" };
    static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

    private Quizz getQuizz(HttpSession session) {
        Quizz q = (Quizz) session.getAttribute("quizz");
        if (q == null) {
            q = new Quizz();
            q.setNumEtapa(1);
            session.setAttribute("quizz", q);
        }
        return q;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        Quizz q = new Quizz();
        q.setNumEtapa(1);
        session.setAttribute("quizz", q);
        model.addAttribute("quizz", q);
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);
        return "etapa1";
    }

    @PostMapping("/")
    public String procesar(Quizz form, HttpSession session, Model model) {
        Quizz q = getQuizz(session);
        int etapa = q.getNumEtapa() == null ? 1 : q.getNumEtapa();

        // Copiar solo lo que llega en este paso
        if (form.getNombre() != null && !form.getNombre().isBlank()) {
            q.setNombre(form.getNombre());
        }
        if (form.getSigno() != null) {
            q.setSigno(form.getSigno());
        }
        if (form.getAficciones() != null && !form.getAficciones().isEmpty()) {
            q.setAficciones(form.getAficciones());
        }

        model.addAttribute("quizz", q);
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);

        String error = validar(q, etapa);
        if (error != null) {
            model.addAttribute("errores", error);
            return "etapa" + etapa;
        }

        q.setNumEtapa(etapa + 1);
        if (q.getNumEtapa() == 4) {
            model.addAttribute("respuestas", List.of(
                q.getNombre(),
                SIGNOS[q.getSigno()],
                String.join(", ", q.getAficciones())
            ));
            return "etapa4";
        }
        return "etapa" + q.getNumEtapa();
    }

    private String validar(Quizz q, int etapa) {
        if (etapa == 1) {
            if (q.getNombre() == null || q.getNombre().isBlank()) {
                return "El nombre no puede estar vacío";
            }
            if (q.getNombre().length() < 3 || q.getNombre().length() > 10) {
                return "La longitud del nombre debe estar entre 3 y 10";
            }
        }
        if (etapa == 2 && (q.getSigno() == null || q.getSigno() == 0)) {
            return "Debes seleccionar un signo";
        }
        if (etapa == 3 && (q.getAficciones() == null || q.getAficciones().isEmpty())) {
            return "Debes elegir al menos una afición";
        }
        return null;
    }

    @PostMapping("/reset")
    public String reset(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
```

**Qué mirar:**

- `getQuizz` es el patrón **get-or-create**.
- `numEtapa` vive dentro del objeto, así no hay que guardar dos atributos.
- Tras el último paso devolvemos `etapa4` directamente. Si el usuario refresca, el navegador reenviará el POST. Para evitarlo, usa la versión con `redirect:/resultado` que explico en [4.5](#45-versión-robusta-para-el-último-paso).
- `session.invalidate()` borra todo y vuelve a empezar.

## 4.3. Versión 2 — `@SessionAttributes`

```java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

import java.util.List;

@Controller
@SessionAttributes("quizz")
public class QuizController2 {

    static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer",
        "Leo", "Virgo", "Libra", "Escorpio", "Sagitario", "Capricornio", "Acuario", "Piscis" };
    static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

    @GetMapping("/")
    public String inicio(Model model) {
        Quizz q = new Quizz();
        q.setNumEtapa(1);
        model.addAttribute("quizz", q);   // esto lo guarda en sesión
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);
        return "etapa1";
    }

    @PostMapping("/")
    public String procesar(@ModelAttribute("quizz") Quizz q, Model model) {
        int etapa = q.getNumEtapa() == null ? 1 : q.getNumEtapa();
        model.addAttribute("quizz", q);
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);

        String error = validar(q, etapa);
        if (error != null) {
            model.addAttribute("errores", error);
            return "etapa" + etapa;
        }

        q.setNumEtapa(etapa + 1);
        if (q.getNumEtapa() == 4) {
            model.addAttribute("respuestas", List.of(
                q.getNombre(),
                SIGNOS[q.getSigno()],
                String.join(", ", q.getAficciones())
            ));
            return "etapa4";
        }
        return "etapa" + q.getNumEtapa();
    }

    private String validar(Quizz q, int etapa) {
        if (etapa == 1) {
            if (q.getNombre() == null || q.getNombre().isBlank()) {
                return "El nombre no puede estar vacío";
            }
            if (q.getNombre().length() < 3 || q.getNombre().length() > 10) {
                return "La longitud del nombre debe estar entre 3 y 10";
            }
        }
        if (etapa == 2 && (q.getSigno() == null || q.getSigno() == 0)) {
            return "Debes seleccionar un signo";
        }
        if (etapa == 3 && (q.getAficciones() == null || q.getAficciones().isEmpty())) {
            return "Debes elegir al menos una afición";
        }
        return null;
    }

    @PostMapping("/reset")
    public String reset(SessionStatus status) {
        status.setComplete();
        return "redirect:/";
    }
}
```

**Qué mirar:**

- El parámetro `@ModelAttribute("quizz") Quizz q` **es el objeto de sesión** y Spring le aplica los campos del formulario.
- No hay `getAttribute` ni cast.
- `@SessionAttributes("quizz")` a nivel de clase es lo que hace la magia.
- Si el usuario entra directamente al POST sin pasar por el GET, `q` se crea nuevo y `numEtapa` puede ser `null`: por eso el `?: 1`.

## 4.4. Versión 3 — Bean `@SessionScope`

```java
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class QuizzSesion implements Serializable {
    private String nombre;
    private Integer signo;
    private List<String> aficciones = new ArrayList<>();
    private Integer numEtapa;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getSigno() { return signo; }
    public void setSigno(Integer signo) { this.signo = signo; }

    public List<String> getAficciones() { return aficciones; }
    public void setAficciones(List<String> aficciones) { this.aficciones = aficciones; }

    public Integer getNumEtapa() { return numEtapa; }
    public void setNumEtapa(Integer numEtapa) { this.numEtapa = numEtapa; }
}
```

```java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class QuizController3 {

    static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer",
        "Leo", "Virgo", "Libra", "Escorpio", "Sagitario", "Capricornio", "Acuario", "Piscis" };
    static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

    private final QuizzSesion sesion;

    public QuizController3(QuizzSesion sesion) {
        this.sesion = sesion;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        sesion.setNombre(null);
        sesion.setSigno(null);
        sesion.setNumEtapa(1);
        sesion.getAficciones().clear();   // no hacer new QuizzSesion()
        model.addAttribute("quizz", sesion);
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);
        return "etapa1";
    }

    @PostMapping("/")
    public String procesar(Quizz form, Model model) {
        int etapa = sesion.getNumEtapa() == null ? 1 : sesion.getNumEtapa();

        if (form.getNombre() != null && !form.getNombre().isBlank()) {
            sesion.setNombre(form.getNombre());
        }
        if (form.getSigno() != null) {
            sesion.setSigno(form.getSigno());
        }
        if (form.getAficciones() != null && !form.getAficciones().isEmpty()) {
            sesion.setAficciones(form.getAficciones());
        }

        model.addAttribute("quizz", sesion);
        model.addAttribute("signos", SIGNOS);
        model.addAttribute("aficciones", AFICCIONES);

        String error = validar(sesion, etapa);
        if (error != null) {
            model.addAttribute("errores", error);
            return "etapa" + etapa;
        }

        sesion.setNumEtapa(etapa + 1);
        if (sesion.getNumEtapa() == 4) {
            model.addAttribute("respuestas", List.of(
                sesion.getNombre(),
                SIGNOS[sesion.getSigno()],
                String.join(", ", sesion.getAficciones())
            ));
            return "etapa4";
        }
        return "etapa" + sesion.getNumEtapa();
    }

    private String validar(QuizzSesion q, int etapa) {
        if (etapa == 1) {
            if (q.getNombre() == null || q.getNombre().isBlank()) {
                return "El nombre no puede estar vacío";
            }
            if (q.getNombre().length() < 3 || q.getNombre().length() > 10) {
                return "La longitud del nombre debe estar entre 3 y 10";
            }
        }
        if (etapa == 2 && (q.getSigno() == null || q.getSigno() == 0)) {
            return "Debes seleccionar un signo";
        }
        if (etapa == 3 && (q.getAficciones() == null || q.getAficciones().isEmpty())) {
            return "Debes elegir al menos una afición";
        }
        return null;
    }

    @PostMapping("/reset")
    public String reset(HttpSession session) {
        session.invalidate();   // destruye la sesión y el bean
        return "redirect:/";
    }
}
```

**Qué mirar:**

- El bean se inyecta por constructor y es **el mismo** durante toda la sesión.
- En el GET **no se crea** un bean nuevo: se reinician sus campos.
- `session.invalidate()` es la forma más limpia de cerrar sesión; el siguiente GET crea un bean nuevo.

---

## 4.5. Versión robusta para el último paso

El código anterior devuelve `etapa4` directamente después del POST. Si el usuario refresca, el navegador reenvía el POST y puede intentar avanzar a la etapa 5 (plantilla inexistente). Para evitarlo, separa el resultado:

```java
@PostMapping("/")
public String procesar(Quizz form, HttpSession session, Model model) {
    Quizz q = getQuizz(session);
    int etapa = q.getNumEtapa();

    // ... copiar datos y validar ...

    if (etapa == 3) {
        q.setNumEtapa(4);
        session.setAttribute("quizz", q);
        return "redirect:/resultado";   // PRG
    }

    q.setNumEtapa(etapa + 1);
    return "etapa" + q.getNumEtapa();
}

@GetMapping("/resultado")
public String resultado(HttpSession session, Model model) {
    Quizz q = (Quizz) session.getAttribute("quizz");
    if (q == null || q.getNumEtapa() == null || q.getNumEtapa() < 4) {
        return "redirect:/";
    }
    model.addAttribute("respuestas", List.of(
        q.getNombre(), SIGNOS[q.getSigno()], String.join(", ", q.getAficciones())
    ));
    return "resultado";
}
```

> Si usas `@SessionAttributes` o `@SessionScope`, cambia solo la forma de obtener `q`; el resto es igual.

## 4.6. Plantillas del quiz

### `etapa1.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Quiz — paso 1</title></head>
<body>
<h1>Paso 1: tu nombre</h1>

<form method="post" th:action="@{/}" th:object="${quizz}">
    <p th:if="${errores != null}" th:text="${errores}" style="color:red"></p>

    <label for="nombre">Nombre:</label>
    <input type="text" id="nombre" th:field="*{nombre}">

    <button type="submit">Siguiente</button>
</form>
</body>
</html>
```

### `etapa2.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Quiz — paso 2</title></head>
<body>
<h1>Paso 2: tu signo</h1>

<form method="post" th:action="@{/}" th:object="${quizz}">
    <p th:if="${errores != null}" th:text="${errores}" style="color:red"></p>

    <label for="signo">Signo:</label>
    <select id="signo" th:field="*{signo}">
        <option th:each="s, i : ${signos}"
                th:value="${i.index}"
                th:text="${s}"></option>
    </select>

    <button type="submit">Siguiente</button>
</form>
</body>
</html>
```

### `etapa3.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Quiz — paso 3</title></head>
<body>
<h1>Paso 3: tus aficiones</h1>

<form method="post" th:action="@{/}" th:object="${quizz}">
    <p th:if="${errores != null}" th:text="${errores}" style="color:red"></p>

    <label th:each="a : ${aficciones}">
        <input type="checkbox" th:field="*{aficciones}" th:value="${a}">
        <span th:text="${a}"></span>
    </label>

    <button type="submit">Siguiente</button>
</form>
</body>
</html>
```

### `etapa4.html` / `resultado.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Quiz — resultado</title></head>
<body>
<h1>Resultado</h1>

<ul>
    <li th:each="r : ${respuestas}" th:text="${r}"></li>
</ul>

<a th:href="@{/}">Volver a empezar</a>
</body>
</html>
```

## 4.7. Errores típicos del quiz

| Síntoma | Causa | Solución |
|---|---|---|
| `numEtapa` es `null` | No se inicializó en el GET | `q.setNumEtapa(1)` |
| La sesión recuerda el quiz anterior | No se reinicia al empezar | Nuevo objeto en el GET, `invalidate()` o `setComplete()` |
| El nombre no se guarda | El campo no llega o el `name` no coincide | Revisar `th:field` y el nombre del atributo |
| El signo se guarda como texto y falla el índice | `signo` es `String` en el modelo | Usar `Integer` o `Integer.parseInt(...)` |
| Los checkboxes no se marcan al volver con error | Usas `th:name` en vez de `th:field` | `th:field="*{aficciones}"` |
| `th:object` no encuentra `quizz` | No está en el `Model` | `model.addAttribute("quizz", q)` |
| Se ve la etapa 5 | Refresco del POST final | PRG + `/resultado` |
| Falla solo con otro usuario | Estado en `static` o en el controlador | Estado en sesión |
| `ClassCastException` | La clave `quizz` guarda otro tipo | No reutilizar la misma clave para tipos distintos |

---

# 5. Escenario B — Login, logout y zonas privadas

## 5.1. Modelo `Usuario`

```java
public class Usuario {
    private String nombre;
    private String password;
    private String rol;   // opcional: "USER", "ADMIN"

    public Usuario() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
```

> **Importante:** en sesión guarda el usuario **sin la contraseña**. En el examen, si quieres simplificar, guarda solo el nombre o un objeto con nombre/rol y deja `password` a `null`.

## 5.2. Versión 1 — `HttpSession` manual

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class AuthController1 {

    private static final Map<String, String> USUARIOS = Map.of(
        "admin", "admin",
        "user", "user"
    );

    private boolean estaAutenticado(HttpSession session) {
        return session.getAttribute("usuario") != null;
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario form,
                        HttpSession session, Model model) {
        if (form.getNombre() == null || form.getPassword() == null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
        String pass = USUARIOS.get(form.getNombre());
        if (pass != null && pass.equals(form.getPassword())) {
            Usuario enSesion = new Usuario();
            enSesion.setNombre(form.getNombre());
            enSesion.setRol("ADMIN".equals(form.getNombre()) ? "ADMIN" : "USER");
            session.setAttribute("usuario", enSesion);
            return "redirect:/";
        }
        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        if (!estaAutenticado(session)) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", session.getAttribute("usuario"));
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1(HttpSession session) {
        if (!estaAutenticado(session)) {
            return "redirect:/login";
        }
        return "pagina1";
    }

    @GetMapping("/pagina2")
    public String pagina2(HttpSession session) {
        if (!estaAutenticado(session)) {
            return "redirect:/login";
        }
        return "pagina2";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
```

**Puntos clave:**

- El login correcto guarda el usuario en sesión y **redirige** (PRG).
- Las rutas privadas comprueban `session.getAttribute("usuario")`.
- El logout invalida toda la sesión.
- Si quieres que `/login` redirija al inicio cuando ya estás logueado, compruébalo en el GET.

## 5.3. Versión 2 — `@SessionAttributes`

```java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

import java.util.Map;

@Controller
@SessionAttributes("usuarioAutenticado")
public class AuthController2 {

    private static final Map<String, String> USUARIOS = Map.of(
        "admin", "admin",
        "user", "user"
    );

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario form, Model model) {
        if (form.getNombre() == null || form.getPassword() == null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
        String pass = USUARIOS.get(form.getNombre());
        if (pass != null && pass.equals(form.getPassword())) {
            Usuario enSesion = new Usuario();
            enSesion.setNombre(form.getNombre());
            enSesion.setRol("ADMIN".equals(form.getNombre()) ? "ADMIN" : "USER");
            model.addAttribute("usuarioAutenticado", enSesion); // se guarda en sesión
            return "redirect:/";
        }
        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/")
    public String index(
            @SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario,
            Model model) {
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", usuario);
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1(
            @SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario) {
        return usuario == null ? "redirect:/login" : "pagina1";
    }

    @GetMapping("/pagina2")
    public String pagina2(
            @SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario) {
        return usuario == null ? "redirect:/login" : "pagina2";
    }

    @GetMapping("/logout")
    public String logout(SessionStatus status) {
        status.setComplete();
        return "redirect:/login";
    }
}
```

**Puntos clave:**

- `@SessionAttributes("usuarioAutenticado")` a nivel de clase.
- `model.addAttribute("usuarioAutenticado", enSesion)` en el POST correcto.
- `@SessionAttribute(..., required = false)` para leerlo sin excepción.
- `SessionStatus.setComplete()` para borrarlo en el logout.
- La ruta `/login` **no** debe comprobar `@SessionAttribute` (o si lo hace, con `required=false`).

## 5.4. Versión 3 — Bean `@SessionScope`

```java
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;

@Component
@SessionScope
public class UsuarioSesion implements Serializable {
    private String nombre;
    private String rol;

    public boolean estaAutenticado() {
        return nombre != null;
    }

    public void limpiar() {
        this.nombre = null;
        this.rol = null;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
```

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class AuthController3 {

    private static final Map<String, String> USUARIOS = Map.of(
        "admin", "admin",
        "user", "user"
    );

    private final UsuarioSesion usuarioSesion;

    public AuthController3(UsuarioSesion usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario form, Model model) {
        if (form.getNombre() == null || form.getPassword() == null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
        String pass = USUARIOS.get(form.getNombre());
        if (pass != null && pass.equals(form.getPassword())) {
            usuarioSesion.setNombre(form.getNombre());
            usuarioSesion.setRol("ADMIN".equals(form.getNombre()) ? "ADMIN" : "USER");
            return "redirect:/";
        }
        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/")
    public String index(Model model) {
        if (!usuarioSesion.estaAutenticado()) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", usuarioSesion);
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1() {
        return usuarioSesion.estaAutenticado() ? "pagina1" : "redirect:/login";
    }

    @GetMapping("/pagina2")
    public String pagina2() {
        return usuarioSesion.estaAutenticado() ? "pagina2" : "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();   // destruye la sesión y el bean
        return "redirect:/login";
    }
}
```

**Puntos clave:**

- El bean se inyecta y se usa directamente: no hay `getAttribute`.
- `estaAutenticado()` encapsula la comprobación.
- `session.invalidate()` destruye el bean; la siguiente petición crea uno nuevo.
- Si no quieres invalidar toda la sesión, usa `usuarioSesion.limpiar()`.

---

## 5.5. Plantillas de login y zona privada

### `login.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Login</title></head>
<body>
<h1>Iniciar sesión</h1>

<form method="post" th:action="@{/login}" th:object="${usuario}">
    <p th:if="${error != null}" th:text="${error}" style="color:red"></p>

    <label for="nombre">Usuario:</label>
    <input type="text" id="nombre" th:field="*{nombre}"><br>

    <label for="password">Contraseña:</label>
    <input type="password" id="password" th:field="*{password}"><br>

    <button type="submit">Entrar</button>
</form>
</body>
</html>
```

### `index.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Inicio</title></head>
<body>
<h1>Bienvenido</h1>

<p th:if="${usuario != null}" th:text="|Hola, ${usuario.nombre}|"></p>
<p th:if="${usuario != null and usuario.rol == 'ADMIN'}"
   th:text="|Eres administrador|"></p>

<a th:href="@{/pagina1}">Ir a página 1</a>
<a th:href="@{/pagina2}">Ir a página 2</a>
<a th:href="@{/logout}">Cerrar sesión</a>
</body>
</html>
```

### `pagina1.html` / `pagina2.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Página privada</title></head>
<body>
<h1>Zona privada</h1>
<a th:href="@{/}">Inicio</a>
<a th:href="@{/logout}">Cerrar sesión</a>
</body>
</html>
```

> En los ejemplos el logout es un enlace GET para que sea simple. En una aplicación real con Spring Security, cambia el enlace por un formulario `POST` y el controlador a `@PostMapping("/logout")` para evitar que un enlace externo cierre la sesión.

## 5.6. Proteger muchas rutas sin repetir código

### Opción A: método auxiliar (la más simple)

```java
private boolean noLogueado(HttpSession session) {
    return session.getAttribute("usuario") == null;
}

@GetMapping("/pagina1")
public String pagina1(HttpSession session) {
    if (noLogueado(session)) return "redirect:/login";
    return "pagina1";
}
```

### Opción B: interceptor (si hay muchas rutas)

```java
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
            return false;
        }
        return true;
    }
}
```

```java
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
                .excludePathPatterns("/login", "/css/**", "/js/**", "/error");
    }
}
```

> **Ojo con los métodos 2 y 3:** el interceptor lee `HttpSession` directamente. Con `@SessionAttributes`, el atributo `"usuario"` sí está en `HttpSession`, así que funciona. Con `@SessionScope`, el bean **no** está guardado con un nombre legible; inyecta el bean en el interceptor o guarda además un atributo marcador en sesión.

## 5.7. Roles (solo si el enunciado los pide)

```java
@GetMapping("/admin")
public String admin(HttpSession session) {
    Usuario u = (Usuario) session.getAttribute("usuario");
    if (u == null) {
        return "redirect:/login";
    }
    if (!"ADMIN".equals(u.getRol())) {
        return "redirect:/";   // o devolver un 403
    }
    return "admin";
}
```

En la plantilla:

```html
<a th:if="${usuario != null and usuario.rol == 'ADMIN'}"
   th:href="@{/admin}">Zona de administración</a>
```

## 5.8. Errores típicos del login

| Síntoma | Causa | Solución |
|---|---|---|
| Bucle infinito a `/login` | `/login` también está protegida | Excluir `/login` del interceptor o no comprobar allí |
| `SessionRequiredException` | `@SessionAttribute` sin `required=false` | Añadirlo |
| El login correcto no guarda nada | Usas `@SessionAttributes` pero añades el atributo con otro nombre | Mismo nombre exacto |
| Logout no cierra | Borras una clave y compruebas otra | Usar la misma clave o `invalidate()` |
| La contraseña aparece en sesión | Guardas el `Usuario` del formulario tal cual | Crear un usuario nuevo sin password |
| `@SessionScope` no se detecta | Falta `@Component` o está fuera del paquete escaneado | Moverlo al paquete raíz/subpaquete |
| Spring pide usuario `user` | Añadiste Spring Security sin configurar | Quitar la dependencia o configurarla |
| `/` redirige a login estando logueado | El atributo se guardó en otro nombre | Revisar nombres |

## 5.9. Seguridad que puedes mencionar (no imprescindible)

- **No guardes contraseñas en texto plano** en una aplicación real: usa `BCryptPasswordEncoder`. Receta completa en [5.11](#511-bcrypt-contraseñas-hasheadas-en-el-login).
- **Session fixation:** tras el login, puedes llamar a `request.changeSessionId()` para cambiar el id de sesión.
- **HttpOnly** en la cookie de sesión: Spring Boot ya la pone `HttpOnly` por defecto.
- **CSRF:** si usas Spring Security, los POST necesitan token. Si no usas Security, no te preocupes en el examen.
- **No metas datos sensibles en cookies**: el usuario puede leerlas.

## 5.10. Logout y reset en cada método

| Método | Logout / empezar de cero | Qué borra |
|---|---|---|
| `HttpSession` | `session.invalidate()` | Toda la sesión |
| `HttpSession` (solo estado) | `session.removeAttribute("quizz")` | Solo ese atributo |
| `@SessionAttributes` | `SessionStatus.setComplete()` | Atributos gestionados por ese controlador |
| `@SessionAttributes` (todo) | `session.invalidate()` | Toda la sesión |
| `@SessionScope` | `session.invalidate()` | Toda la sesión (y el bean) |
| `@SessionScope` (solo estado) | `bean.limpiar()` / resetear campos | Solo los campos del bean |

---

## 5.11. BCrypt: contraseñas hasheadas en el login

> **Idea clave:** BCrypt **no sustituye a la sesión**. BCrypt solo cambia **cómo guardas y verificas la contraseña**. El flujo sigue siendo: registro → guardar `hash` → login → `matches()` → guardar el usuario **sin contraseña** en sesión.

### 5.11.1. Qué es y por qué se usa

- Un **hash** es una función unidireccional: de la contraseña sale una cadena, pero de la cadena no se puede volver a la contraseña.
- El **salt** es un valor aleatorio que se añade antes de hashear. Hace que dos usuarios con la misma contraseña tengan hashes distintos y evita las tablas precalculadas (rainbow tables).
- **BCrypt** es lento a propósito (coste configurable) y guarda el salt **dentro del propio hash**:

```text
$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
 │   │  └── salt + hash
 │   └── coste (10 = 2^10 rondas)
 └── versión del algoritmo
```

| Algoritmo | ¿Vale para contraseñas? | Motivo |
|---|---|---|
| MD5 / SHA-1 | ❌ | Demasiado rápidos, sin salt |
| SHA-256 “a pelo” | ❌ | Rápido y sin KDF; se prueba por fuerza bruta |
| **BCrypt** | ✅ | Lento, con salt, estándar en Spring |
| Argon2 | ✅ | Moderno, también recomendado |

> En el examen: **nunca** guardes la contraseña en texto plano ni la metas en sesión. Guarda el hash y, en sesión, solo el nombre/rol.

### 5.11.2. Dependencia: dos caminos (elige el A)

**Camino A — solo el módulo de criptografía (recomendado para sesiones manuales):**

```groovy
dependencies {
    // ... tus dependencias actuales
    implementation 'org.springframework.security:spring-security-crypto'
}
```

- Aporta `BCryptPasswordEncoder` y `PasswordEncoder`.
- **No** activa el login automático de Spring Security, ni el usuario `user`, ni CSRF.
- La versión la gestiona el BOM de Spring Boot: **no pongas versión** salvo que tu profesor lo exija.

**Camino B — starter completo de Spring Security (solo si el enunciado lo pide):**

```groovy
implementation 'org.springframework.boot:spring-boot-starter-security'
```

> ⚠️ **Trampa clásica:** si añades el starter “por si acaso”, Spring Security protege **todas** las rutas, te pide el usuario `user` con una contraseña generada en consola y activa CSRF en los POST. Tu login manual deja de ejecutarse. Si solo quieres BCrypt, usa el **camino A**.

### 5.11.3. El bean `PasswordEncoder`

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();   // coste 10 por defecto
    }
}
```

- `new BCryptPasswordEncoder(12)` = más lento y más seguro; `4` = mínimo (no usar).
- Inyéctalo por constructor en el controlador: `private final PasswordEncoder encoder;`.
- También puedes crear `new BCryptPasswordEncoder()` en el controlador, pero el bean es más limpio y reutilizable.

### 5.11.4. Registro + login completos (con `HttpSession`)

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthBcryptController {

    private final PasswordEncoder encoder;

    // En el examen vale un Map en memoria; en producción sería una tabla de BD.
    // OJO: esto es la "base de datos" de usuarios, NO estado de sesión.
    private final Map<String, String> usuarios = new HashMap<>();

    public AuthBcryptController(PasswordEncoder encoder) {
        this.encoder = encoder;
        // Usuario de prueba: admin / admin123
        usuarios.put("admin", encoder.encode("admin123"));
    }

    // ---------- REGISTRO ----------
    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registro(@ModelAttribute("usuario") Usuario form, Model model) {
        if (form.getNombre() == null || form.getNombre().isBlank()
                || form.getPassword() == null || form.getPassword().length() < 4) {
            model.addAttribute("error", "Usuario y contraseña (mínimo 4) obligatorios");
            form.setPassword(null);   // no devolver la contraseña a la vista
            return "registro";
        }
        if (usuarios.containsKey(form.getNombre())) {
            model.addAttribute("error", "Ese usuario ya existe");
            form.setPassword(null);
            return "registro";
        }

        // CLAVE: se guarda el HASH, nunca la contraseña
        usuarios.put(form.getNombre(), encoder.encode(form.getPassword()));
        return "redirect:/login";
    }

    // ---------- LOGIN ----------
    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario form,
                        HttpSession session, Model model) {
        if (form.getNombre() == null || form.getPassword() == null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }

        String hash = usuarios.get(form.getNombre());

        // CLAVE: matches(textoPlano, hashGuardado)  ->  ¡en ese orden!
        if (hash != null && encoder.matches(form.getPassword(), hash)) {
            Usuario enSesion = new Usuario();
            enSesion.setNombre(form.getNombre());
            // NO copies la contraseña ni el hash a la sesión
            session.setAttribute("usuario", enSesion);
            return "redirect:/";
        }

        model.addAttribute("error", "Usuario o contraseña incorrectos");
        form.setPassword(null);
        return "login";
    }

    // ---------- ZONA PRIVADA ----------
    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", u);
        return "index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
```

**Lo que demuestra este ejemplo (y suele puntuar):**

1. Al registrarse se llama a `encoder.encode(...)` **una sola vez**.
2. Al hacer login se llama a `encoder.matches(...)`, **nunca** a `equals` ni a `encode`.
3. En sesión se guarda un `Usuario` **sin contraseña**.
4. El mensaje de error es el mismo para usuario inexistente y contraseña mala (no revela qué falló).
5. `form.setPassword(null)` evita que Thymeleaf vuelva a pintar la contraseña tras un error.

### 5.11.5. Plantillas

`registro.html`:

```html
<form method="post" th:action="@{/registro}" th:object="${usuario}">
    <p th:if="${error != null}" th:text="${error}" style="color:red"></p>

    <label for="nombre">Usuario:</label>
    <input type="text" id="nombre" th:field="*{nombre}" autocomplete="username">

    <label for="password">Contraseña:</label>
    <input type="password" id="password" th:field="*{password}"
           autocomplete="new-password">

    <button type="submit">Crear cuenta</button>
</form>

<a th:href="@{/login}">Ya tengo cuenta</a>
```

`login.html` es igual, cambiando `th:action="@{/login}"`, el botón y `autocomplete="current-password"`.

> **No pongas la contraseña en un campo `text`** ni la muestres en la página de resultado. Si usas `th:field` con la contraseña y no la limpias en el controlador, tras un error se vuelve a rellenar: por eso `form.setPassword(null)`.

### 5.11.6. Cómo adaptarlo a `@SessionAttributes` y a `@SessionScope`

La parte de BCrypt **no cambia**: cambia solo dónde guardas al usuario autenticado.

#### Con `@SessionAttributes`

```java
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
@SessionAttributes("usuarioAutenticado")
public class AuthBcryptController2 {

    private final PasswordEncoder encoder;
    private final Map<String, String> usuarios = new HashMap<>();

    public AuthBcryptController2(PasswordEncoder encoder) {
        this.encoder = encoder;
        usuarios.put("admin", encoder.encode("admin123"));
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("form", new Usuario());   // nombre DISTINTO al de sesión
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("form") Usuario form, Model model) {
        String hash = form.getNombre() == null ? null : usuarios.get(form.getNombre());

        if (form.getPassword() != null && hash != null
                && encoder.matches(form.getPassword(), hash)) {
            Usuario enSesion = new Usuario();
            enSesion.setNombre(form.getNombre());
            model.addAttribute("usuarioAutenticado", enSesion); // se guarda en sesión
            return "redirect:/";
        }

        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/")
    public String index(
            @SessionAttribute(value = "usuarioAutenticado", required = false) Usuario u,
            Model model) {
        if (u == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", u);
        return "index";
    }

    @GetMapping("/logout")
    public String logout(SessionStatus status) {
        status.setComplete();   // borra usuarioAutenticado
        return "redirect:/login";
    }
}
```

En la plantilla, el formulario usa `th:object="${form}"` (no `${usuario}`).

> ⚠️ **Trampa real (aparece en `PROYECTOS/seguridad`):** si el formulario se llama `usuario` y además declaras `@SessionAttributes("usuario")`, al hacer `model.addAttribute("usuario", new Usuario())` en el GET de login Spring guarda un **`Usuario` vacío** en la sesión. Entonces `session.getAttribute("usuario") != null` es cierto **sin haber hecho login** y las rutas privadas dejan pasar. Solución: usa nombres distintos (`form` para el formulario, `usuarioAutenticado` para la sesión) o no declares el formulario en `@SessionAttributes`.

#### Con bean `@SessionScope`

```java
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.io.Serializable;

@Component
@SessionScope
public class UsuarioSesion implements Serializable {
    private String nombre;
    private String rol;

    public boolean estaAutenticado() { return nombre != null; }

    public void limpiar() {
        this.nombre = null;
        this.rol = null;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
```

```java
@Controller
public class AuthBcryptController3 {

    private final PasswordEncoder encoder;
    private final Map<String, String> usuarios = new HashMap<>();
    private final UsuarioSesion usuarioSesion;

    public AuthBcryptController3(PasswordEncoder encoder, UsuarioSesion usuarioSesion) {
        this.encoder = encoder;
        this.usuarioSesion = usuarioSesion;
        usuarios.put("admin", encoder.encode("admin123"));
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario form, Model model) {
        String hash = usuarios.get(form.getNombre());

        if (form.getPassword() != null && hash != null
                && encoder.matches(form.getPassword(), hash)) {
            usuarioSesion.setNombre(form.getNombre());
            usuarioSesion.setRol("ADMIN".equals(form.getNombre()) ? "ADMIN" : "USER");
            return "redirect:/";
        }

        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/")
    public String index(Model model) {
        if (!usuarioSesion.estaAutenticado()) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", usuarioSesion);
        return "index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();   // destruye la sesión y el bean
        return "redirect:/login";
    }
}
```

### 5.11.7. Trampas de examen (BCrypt)

| Síntoma | Causa | Solución |
|---|---|---|
| `matches()` siempre `false` | Argumentos invertidos: `matches(hash, raw)` | Es `matches(contraseñaEscrita, hashGuardado)` |
| `encode(x).equals(hash)` siempre `false` | Cada `encode` genera un salt distinto | Comparar con `matches()`, nunca con `equals` |
| El usuario ya no entra tras cambiar el código | Llamaste a `encode` en el login y guardaste otro hash | `encode` solo en registro/cambio de contraseña |
| `IllegalArgumentException: rawPassword cannot be null` | La contraseña llegó `null` | Comprueba `getPassword() != null` antes de `matches` |
| Pide el usuario `user` y no ejecuta tu login | Añadiste `spring-boot-starter-security` | Quita el starter o configura `SecurityFilterChain` |
| 403/401 en los POST | CSRF o filtros del starter | Quita el starter; si es obligatorio, desactiva CSRF solo si el examen lo permite |
| Entra sin login con `@SessionAttributes` | El formulario vacío se guardó en sesión con el mismo nombre | Nombres distintos (`form` / `usuarioAutenticado`) |
| `matches` falla con un hash `{bcrypt}$2a$...` | Prefijo de `DelegatingPasswordEncoder` | Quita el prefijo o usa `DelegatingPasswordEncoder` |
| Contraseñas muy largas fallan o se ignoran | BCrypt solo usa los primeros 72 bytes | Limita la longitud en el registro (p. ej. 4–64) |
| El login tarda ~100 ms | Es normal: BCrypt es lento a propósito | No lo llames en bucles ni por cada petición |
| La contraseña aparece en la página | `th:field` la repinta tras el error | `form.setPassword(null)` antes de volver a la vista |
| El hash o la contraseña están en sesión | Copiaste el `Usuario` del formulario | Guarda solo nombre/rol |

**Las 4 reglas que no puedes romper:**

1. `encode` **solo** al registrar o cambiar contraseña.
2. `matches` **siempre** para comprobar.
3. La contraseña **nunca** se guarda en claro ni se mete en sesión.
4. `encode` no se compara con `equals`: usa `matches`.

### 5.11.8. Cómo probarlo en 30 segundos

Sin levantar el navegador, un test mínimo:

```java
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class BcryptTest {

    @Test
    void hashYVerificacion() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        String hash = encoder.encode("1234");

        assertNotEquals("1234", hash);                  // no está en claro
        assertTrue(encoder.matches("1234", hash));      // coincide
        assertFalse(encoder.matches("12345", hash));    // no coincide
        assertNotEquals(hash, encoder.encode("1234"));  // salt aleatorio
    }
}
```

Si no hay tests, imprime el hash **una vez** al arrancar (`System.out.println(encoder.encode("admin123"))`), cópialo y verifica que empieza por `$2a$10$`.

### 5.11.9. Si el examen ya trae BCrypt o si prohíbe Spring Security

**Pistas de que el proyecto ya trae BCrypt:**

- `build.gradle` con `spring-security-crypto` o `spring-boot-starter-security`.
- Un `@Bean PasswordEncoder` o `new BCryptPasswordEncoder()` en algún sitio.
- Hashes con pinta `$2a$10$...` en un `Map`, en `application.properties` o en la BD.
- Un `UserDetailsService` o `InMemoryUserDetailsManager`.

En ese caso **no montes otro login**: usa el `PasswordEncoder` que ya existe y llama a `matches(...)` en tu controlador de sesión.

**Si el enunciado prohíbe Spring Security**, puedes usar jBCrypt (no es Spring):

```groovy
implementation 'org.mindrot:jbcrypt:0.4'
```

```java
import org.mindrot.jbcrypt.BCrypt;

String hash = BCrypt.hashpw("1234", BCrypt.gensalt());      // al registrar
boolean ok = BCrypt.checkpw("1234", hash);                  // al login
// BCrypt.gensalt(12) para más coste
```

**Si el proyecto usa `{bcrypt}` en los hashes**, está usando `DelegatingPasswordEncoder`:

```java
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
// guarda "{bcrypt}$2a$..." y matches() entiende el prefijo
```

> **Frase para el examen:** BCrypt resuelve “no guardar contraseñas en claro”; la sesión resuelve “recordar quién eres”. Son dos capas distintas y se usan juntas: `encode` al registrar, `matches` al entrar, y a la sesión solo el nombre/rol.

---

# 6. Escenario C — Carrito de la compra

## 6.1. Modelo `Producto`

```java
public class Producto {
    private Long id;
    private String nombre;
    private double precio;

    public Producto() {}

    public Producto(Long id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
}
```

## 6.2. Controlador con `Map` en sesión

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/tienda")
public class TiendaController {

    private static final List<Producto> CATALOGO = List.of(
        new Producto(1L, "Portátil", 899.99),
        new Producto(2L, "Ratón", 25.50),
        new Producto(3L, "Teclado", 75.00)
    );

    @GetMapping("/productos")
    public String productos(Model model) {
        model.addAttribute("productos", CATALOGO);
        return "productos";
    }

    @PostMapping("/carrito/agregar/{id}")
    public String agregar(@PathVariable Long id, HttpSession session) {
        Map<Long, Integer> carrito = getCarrito(session);
        carrito.merge(id, 1, Integer::sum);
        session.setAttribute("carrito", carrito);
        return "redirect:/tienda/carrito";
    }

    @PostMapping("/carrito/quitar/{id}")
    public String quitar(@PathVariable Long id, HttpSession session) {
        Map<Long, Integer> carrito = getCarrito(session);
        carrito.computeIfPresent(id, (k, cantidad) -> cantidad > 1 ? cantidad - 1 : null);
        session.setAttribute("carrito", carrito);
        return "redirect:/tienda/carrito";
    }

    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {
        Map<Long, Integer> carrito = getCarrito(session);
        List<LineaCarrito> lineas = new ArrayList<>();

        for (Map.Entry<Long, Integer> e : carrito.entrySet()) {
            Producto p = buscar(e.getKey());
            if (p != null) {
                lineas.add(new LineaCarrito(p, e.getValue()));
            }
        }

        double total = lineas.stream().mapToDouble(LineaCarrito::getSubtotal).sum();
        model.addAttribute("lineas", lineas);
        model.addAttribute("total", total);
        return "carrito";
    }

    @PostMapping("/carrito/vaciar")
    public String vaciar(HttpSession session) {
        session.removeAttribute("carrito");
        return "redirect:/tienda/carrito";
    }

    private Producto buscar(Long id) {
        return CATALOGO.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCarrito(HttpSession session) {
        Map<Long, Integer> carrito =
                (Map<Long, Integer>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new LinkedHashMap<>();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }
}
```

### `LineaCarrito`

```java
public class LineaCarrito {
    private Producto producto;
    private int cantidad;

    public LineaCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getSubtotal() { return producto.getPrecio() * cantidad; }
}
```

## 6.3. Plantillas del carrito

### `productos.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Tienda</title></head>
<body>
<h1>Productos</h1>

<table>
    <tr>
        <th>Nombre</th>
        <th>Precio</th>
        <th></th>
    </tr>
    <tr th:each="p : ${productos}">
        <td th:text="${p.nombre}"></td>
        <td th:text="${p.precio}"></td>
        <td>
            <form method="post" th:action="@{/tienda/carrito/agregar/{id}(id=${p.id})}">
                <button type="submit">Añadir</button>
            </form>
        </td>
    </tr>
</table>

<a th:href="@{/tienda/carrito}">Ver carrito</a>
</body>
</html>
```

### `carrito.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Carrito</title></head>
<body>
<h1>Tu carrito</h1>

<p th:if="${#lists.isEmpty(lineas)}">El carrito está vacío.</p>

<table th:if="${not #lists.isEmpty(lineas)}">
    <tr>
        <th>Producto</th>
        <th>Cantidad</th>
        <th>Subtotal</th>
        <th></th>
    </tr>
    <tr th:each="linea : ${lineas}">
        <td th:text="${linea.producto.nombre}"></td>
        <td th:text="${linea.cantidad}"></td>
        <td th:text="${linea.subtotal}"></td>
        <td>
            <form method="post"
                  th:action="@{/tienda/carrito/quitar/{id}(id=${linea.producto.id})}">
                <button type="submit">Quitar uno</button>
            </form>
        </td>
    </tr>
</table>

<p th:if="${not #lists.isEmpty(lineas)}">
    Total: <strong th:text="${total}"></strong>
</p>

<form method="post" th:action="@{/tienda/carrito/vaciar}">
    <button type="submit">Vaciar carrito</button>
</form>

<a th:href="@{/tienda/productos}">Seguir comprando</a>
</body>
</html>
```

## 6.4. Errores típicos del carrito

| Síntoma | Causa | Solución |
|---|---|---|
| El carrito se comparte entre usuarios | `static` o estado de aplicación | `HttpSession` |
| Se pierde al añadir | Creas un `Map` nuevo cada vez | `getOrCreate` |
| `ClassCastException` | La clave `carrito` guarda otro tipo | No reutilizar la clave |
| El total no coincide | Precio o cantidad mal | Revisar `subtotal` |
| `Producto` como clave no funciona | Falta `equals/hashCode` | Usar `Map<Long, Integer>` o implementarlos |
| Al quitar queda cantidad 0 | No eliminas la entrada | `computeIfPresent` devolviendo `null` |
| El carrito no se vacía | Solo haces `clear()` pero no actualizas | `removeAttribute` o `session.setAttribute` |

---

# 7. Escenario D — Juego, contador e intentos

## 7.1. Modelo `Partida`

```java
import java.util.ArrayList;
import java.util.List;

public class Partida {
    private int numeroSecreto;
    private int intentos;
    private List<Integer> historial = new ArrayList<>();
    private String estado;      // null = jugando, "GANADO", "PERDIDO"
    private String mensaje;

    public int getNumeroSecreto() { return numeroSecreto; }
    public void setNumeroSecreto(int numeroSecreto) { this.numeroSecreto = numeroSecreto; }

    public int getIntentos() { return intentos; }
    public void setIntentos(int intentos) { this.intentos = intentos; }

    public List<Integer> getHistorial() { return historial; }
    public void setHistorial(List<Integer> historial) { this.historial = historial; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
```

## 7.2. Controlador

```java
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Random;

@Controller
public class JuegoController {

    private static final int MAX_INTENTOS = 6;
    private final Random random = new Random();

    @GetMapping("/jugar")
    public String inicio(HttpSession session, Model model) {
        Partida p = new Partida();
        p.setNumeroSecreto(random.nextInt(1, 51)); // SOLO una vez
        p.setIntentos(0);
        p.setHistorial(new ArrayList<>());
        session.setAttribute("partida", p);
        model.addAttribute("partida", p);
        model.addAttribute("maxIntentos", MAX_INTENTOS);
        return "jugar";
    }

    @PostMapping("/jugar")
    public String jugar(@RequestParam int numero,
                        HttpSession session, Model model) {
        Partida p = (Partida) session.getAttribute("partida");
        if (p == null) {
            return "redirect:/jugar";
        }
        if (p.getEstado() != null) {
            // Si ya terminó, no permitir más intentos
            model.addAttribute("partida", p);
            model.addAttribute("maxIntentos", MAX_INTENTOS);
            return "jugar";
        }

        p.setIntentos(p.getIntentos() + 1);
        p.getHistorial().add(numero);

        if (numero == p.getNumeroSecreto()) {
            p.setEstado("GANADO");
            p.setMensaje("¡Acertaste!");
        } else if (p.getIntentos() >= MAX_INTENTOS) {
            p.setEstado("PERDIDO");
            p.setMensaje("Sin intentos. El número era " + p.getNumeroSecreto());
        } else if (numero < p.getNumeroSecreto()) {
            p.setMensaje("Tu número es menor");
        } else {
            p.setMensaje("Tu número es mayor");
        }

        model.addAttribute("partida", p);
        model.addAttribute("maxIntentos", MAX_INTENTOS);
        return "jugar";
    }

    @PostMapping("/reiniciar")
    public String reiniciar(HttpSession session) {
        session.removeAttribute("partida");
        return "redirect:/jugar";
    }
}
```

## 7.3. Plantilla

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Adivina el número</title></head>
<body>
<h1>Adivina el número (1–50)</h1>

<p th:if="${partida.mensaje != null}" th:text="${partida.mensaje}"></p>
<p th:text="|Intentos: ${partida.intentos} / ${maxIntentos}|"></p>

<form method="post" th:action="@{/jugar}" th:if="${partida.estado == null}">
    <label for="numero">Tu número:</label>
    <input type="number" id="numero" name="numero" min="1" max="50" required>
    <button type="submit">Probar</button>
</form>

<div th:if="${partida.estado != null}">
    <p th:text="|Fin: ${partida.estado}|"></p>
    <form method="post" th:action="@{/reiniciar}">
        <button type="submit">Jugar otra vez</button>
    </form>
</div>

<h2>Historial</h2>
<ol>
    <li th:each="n : ${partida.historial}" th:text="${n}"></li>
</ol>
</body>
</html>
```

## 7.4. Errores típicos

| Error | Causa | Solución |
|---|---|---|
| El número cambia en cada intento | Lo generas en el POST | Generarlo en el GET y guardarlo |
| Todos los usuarios comparten número | `static` | Sesión |
| Los intentos no bajan | No incrementas o no guardas | `setIntentos(...)` en el mismo objeto |
| Se puede seguir jugando tras ganar | No compruebas `estado` | `if (p.getEstado() != null) ...` |
| El historial es `null` | No lo inicializas | `new ArrayList<>()` |
| Reiniciar no funciona | Borras una clave distinta | `removeAttribute("partida")` |
| Se pierde la partida al recargar | La generas en el GET cada vez | El GET `/jugar` debe ser solo para empezar; para recargar usa otro método o PRG |

> **Matiz:** si el GET `/jugar` reinicia siempre, recargar la página empieza una partida nueva. Es aceptable si el botón “empezar” es ese GET. Si quieres conservar la partida al recargar, separa `GET /jugar` (inicio) y `GET /jugar/estado` (mostrar) o usa PRG.

---

# 8. Escenario E — Cookies cuando el enunciado las pida

## 8.1. Cuándo usar cookie y cuándo sesión

| Necesidad | Cookie | Sesión |
|---|---|---|
| Preferencia de tema/idioma | Sí | También, pero no hace falta |
| “Recordarme” durante días | Sí | No: la sesión caduca |
| Login | No guardes la contraseña | Sí |
| Carrito | No (datos grandes) | Sí |
| Estado por usuario | No | Sí |
| Dato pequeño y no sensible | Sí | Sí |

> **Regla:** cookie para lo que debe sobrevivir al cierre del navegador; sesión para el estado de la aplicación.

## 8.2. Crear, leer y borrar cookies

```java
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TemaController {

    @GetMapping("/tema")
    public String verTema(
            @CookieValue(value = "tema", defaultValue = "claro") String tema,
            Model model) {
        model.addAttribute("tema", tema);
        return "tema";
    }

    @PostMapping("/tema")
    public String cambiarTema(@RequestParam String tema,
                              HttpServletResponse response) {
        Cookie cookie = new Cookie("tema", tema);
        cookie.setMaxAge(60 * 60 * 24 * 30); // 30 días
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        // cookie.setSecure(true); // solo con HTTPS
        response.addCookie(cookie);
        return "redirect:/tema";
    }

    @PostMapping("/tema/borrar")
    public String borrarTema(HttpServletResponse response) {
        Cookie cookie = new Cookie("tema", "");
        cookie.setMaxAge(0);   // 0 = borrar
        cookie.setPath("/");
        response.addCookie(cookie);
        return "redirect:/tema";
    }
}
```

### `maxAge`

| Valor | Significado |
|---|---|
| `> 0` | Dura esos segundos |
| `0` | Borra la cookie |
| `-1` (por defecto) | Cookie de sesión: se borra al cerrar el navegador |

## 8.3. `ResponseCookie` (forma moderna)

```java
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

ResponseCookie cookie = ResponseCookie.from("tema", tema)
        .path("/")
        .maxAge(java.time.Duration.ofDays(30))
        .httpOnly(true)
        .sameSite("Lax")
        // .secure(true) // solo HTTPS
        .build();

response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
```

- `ResponseCookie` permite `SameSite`, `HttpOnly`, `Secure` de forma cómoda.
- `SameSite=Lax` es un buen valor por defecto.
- `SameSite=None` exige `Secure` (HTTPS).

## 8.4. Plantilla de preferencia

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><title>Tema</title></head>
<body th:class="${tema}">
<h1>Tema actual: <span th:text="${tema}"></span></h1>

<form method="post" th:action="@{/tema}">
    <select name="tema">
        <option value="claro">Claro</option>
        <option value="oscuro">Oscuro</option>
    </select>
    <button type="submit">Guardar</button>
</form>

<form method="post" th:action="@{/tema/borrar}">
    <button type="submit">Borrar preferencia</button>
</form>
</body>
</html>
```

## 8.5. Errores típicos de cookies

| Síntoma | Causa | Solución |
|---|---|---|
| No se lee la cookie | `@CookieValue` sin `defaultValue` y no existe | `required=false` o `defaultValue` |
| No se guarda | Falta `response.addCookie` | Añadirla |
| No se borra | `maxAge` distinto de 0 o path distinto | `setMaxAge(0)` y mismo `path` |
| No llega en otra ruta | `path` limitado | `setPath("/")` |
| No llega en HTTPS | `Secure` mal configurado | Ajustar según entorno |
| El usuario la modifica | Guardas datos sensibles | No guardar datos sensibles |

---

# 9. Escenario F — Migrar campos hidden a sesión

Si el examen te da un proyecto que ya funciona con `<input type="hidden">` y te pide “quitar los hidden y usar sesión”, el cambio es mecánico.

## 9.1. Tabla de equivalencia

| Antes (hidden) | Después (sesión) |
|---|---|
| `<input type="hidden" name="nombre" th:value="${nombre}">` | `session.setAttribute("nombre", nombre)` |
| `@RequestParam("nombre") String nombre` | `(String) session.getAttribute("nombre")` |
| Repetir el hidden en cada etapa | Ya está en sesión: no se repite |
| `@RequestParam("numEtapa") Integer numEtapa` | `Integer numEtapa = (Integer) session.getAttribute("numEtapa")` |
| `model.addAttribute("datos", datos)` | `session.setAttribute("datos", datos)` |
| Borrar el estado al empezar | `session.invalidate()` o `removeAttribute` |

## 9.2. Antes y después

### Antes

```html
<form method="post" th:action="@{/paso2}">
    <input type="hidden" name="nombre" th:value="${nombre}">
    <input type="text" name="signo">
    <button type="submit">Siguiente</button>
</form>
```

```java
@PostMapping("/paso2")
public String paso2(@RequestParam String nombre,
                    @RequestParam String signo,
                    Model model) {
    model.addAttribute("nombre", nombre);
    model.addAttribute("signo", signo);
    return "paso3";
}
```

### Después

```html
<form method="post" th:action="@{/paso2}">
    <input type="text" name="signo">
    <button type="submit">Siguiente</button>
</form>
```

```java
@PostMapping("/paso2")
public String paso2(@RequestParam String signo,
                    HttpSession session,
                    Model model) {
    session.setAttribute("signo", signo);
    model.addAttribute("nombre", session.getAttribute("nombre"));
    model.addAttribute("signo", signo);
    return "paso3";
}
```

## 9.3. Qué quitar y qué dejar

- **Quita** los `<input type="hidden">` que solo servían para arrastrar estado.
- **Deja** los hidden que sean necesarios para otra cosa (por ejemplo, un token CSRF, si usas Spring Security).
- **Quita** los `@RequestParam` de los datos que ya están en sesión.
- **Mantén** los `@RequestParam` de los datos nuevos que llegan en ese paso.
- **No cambies** los nombres de los campos sin motivo: el binding de Spring depende de ellos.

## 9.4. Si el examen prohíbe sesiones

Entonces la solución es la contraria: campos `hidden` + `@RequestParam` + `model.addAttribute`. Pero como el enunciado de RA4 es “con sesiones”, esto solo es un plan B.

---

# 10. Errores, excepciones y su solución

## 10.1. Tabla maestra

| Síntoma / excepción | Causa probable | Solución |
|---|---|---|
| `NullPointerException` al leer de sesión | El atributo no existe | Patrón get-or-create |
| `ClassCastException` | La clave guarda otro tipo | No reutilizar claves; revisar el cast |
| `SessionRequiredException: Expected session attribute 'x'` | `@SessionAttribute("x")` sin `required=false` | Añadir `required=false` |
| `IllegalStateException: Session already invalidated` | Usas la sesión después de `invalidate()` | Volver inmediatamente con `redirect` |
| `Neither BindingResult nor plain target object...` | `th:object` apunta a un atributo que no está en el `Model` | `model.addAttribute(...)` |
| `TemplateInputException` / `Error resolving template` | Nombre de plantilla mal o no existe | Devolver el nombre exacto sin `.html` |
| 404 | Ruta del `@GetMapping` no coincide con la URL | Revisar `@RequestMapping` y `th:action` |
| 405 Method Not Allowed | Formulario POST contra un `@GetMapping` (o al revés) | Igualar método y mapping |
| 400 Bad Request | Falta un `@RequestParam` obligatorio | `required=false` o enviar el campo |
| 500 Internal Server Error | Null, cast o error de plantilla | Leer la traza en consola |
| Whitelabel Error Page | No hay mapping o hay excepción | Mirar logs y rutas |
| La sesión no guarda | Nombre distinto entre `@SessionAttributes`, `Model` y `@ModelAttribute` | Unificar nombres |
| La sesión guarda datos viejos | No se reinicia | `invalidate()`, `setComplete()` o nuevo objeto |
| El estado se comparte entre usuarios | `static` o `@ApplicationScope` | `HttpSession` o `@SessionScope` |
| El login entra en bucle | `/login` está protegida | Excluirla |
| El logout no funciona | Clave distinta o no se invalida | Misma clave o `invalidate()` |
| `@SessionScope` no se detecta | Falta `@Component` o paquete no escaneado | Mover al paquete raíz/subpaquete |
| `@SessionScope` se reinicia en cada petición | Usaste `@RequestScope` | Cambiar a `@SessionScope` |
| La cookie no se guarda | Falta `response.addCookie` | Añadirla |
| La cookie no se lee | Nombre/path/dominio distintos | Revisar |
| La cookie no se borra | `maxAge` distinto de 0 | `setMaxAge(0)` |
| Spring Security pide `user` | Dependencia añadida sin configurar | Quitar o configurar |

## 10.2. Cómo depurar en 60 segundos

1. **Mira la consola**: la traza te dice la línea y la excepción.
2. **Mira la URL**: ¿es la ruta que espera el `@GetMapping`?
3. **Mira el método**: ¿POST del formulario contra `@PostMapping`?
4. **Mira el nombre del atributo**: `@SessionAttributes("x")`, `model.addAttribute("x", ...)`, `th:object="${x}"`, `@ModelAttribute("x")` deben coincidir.
5. **Mira la sesión**: añade logs temporales:
   ```java
   System.out.println("Sesión: " + session.getAttribute("quizz"));
   ```
6. **Prueba en incógnito**: así eliminas la sesión vieja.
7. **Reinicia el servidor**: si cambiaste clases o configuración.
8. **Mira DevTools → Application → Cookies**: comprueba `JSESSIONID`.
9. **Mira DevTools → Network**: comprueba que el formulario envía los campos y que la respuesta es 302/200.
10. **Comprueba mayúsculas**: en Linux, `Etapa1.html` y `etapa1.html` son distintos.

## 10.3. Los cinco errores conceptuales que más restan

1. **Guardar el estado en `static`** o en un campo del controlador. El controlador es singleton: se comparte entre usuarios.
2. **Mezclar métodos de sesión** para la misma clave.
3. **No reiniciar la sesión** al empezar un flujo nuevo: el usuario ve datos del intento anterior.
4. **Guardar la contraseña** en sesión.
5. **No proteger las rutas privadas**: basta con escribir la URL para entrar.

---

# 11. Plan de examen minuto a minuto

## Minuto 0–5: leer y planificar

- Lee **todo** el enunciado antes de escribir.
- Subraya las restricciones: “sin cookies”, “sin sesiones”, “sin `FlashAttribute`”, “sin `static`”, “sin parámetros en la URL”.
- Haz una lista de **rutas** y **pantallas**.
- Identifica el **estado**: ¿qué datos deben sobrevivir entre peticiones?
- Elige el método:
  - Estado general + login + carrito → `HttpSession`.
  - Formulario por pasos con `Model` → `@SessionAttributes`.
  - El enunciado dice bean/componente → `@SessionScope`.

## Minuto 5–15: esqueleto

1. Crea el modelo (`Quizz`, `Usuario`, `Partida`, `Producto`...).
2. Crea el controlador con las rutas vacías.
3. Crea las plantillas mínimas.
4. Arranca y comprueba que `/` responde.

## Minuto 15–55: funcionalidad, en orden de puntos

1. GET inicial.
2. POST del primer paso.
3. Validación y mensaje de error.
4. Avance de paso.
5. Resultado final.
6. Reset / volver a empezar.
7. Login/logout si lo piden.
8. Cookies si lo piden.
9. Roles si lo piden.

> **Consejo:** prueba cada paso en el navegador antes de pasar al siguiente. No escribas los cinco pasos y luego pruebes todo: si falla, no sabrás dónde.

## Minuto 55–75: casos límite

- Enviar el formulario vacío.
- Meter un nombre demasiado corto/largo.
- No seleccionar signo.
- No marcar ninguna afición.
- Refrescar el resultado.
- Entrar directo a una URL privada sin login.
- Logout y volver atrás.
- Abrir una ventana incógnita y comprobar que el estado no se mezcla.
- Reiniciar el flujo y comprobar que no quedan datos viejos.

## Minuto 75–85: repaso final

- ¿Todas las rutas devuelven una plantilla existente?
- ¿Los `th:action` coinciden con los `@PostMapping`?
- ¿Los `th:object` coinciden con los `Model`?
- ¿Los nombres de sesión coinciden en todos los sitios?
- ¿Hay algún `static` con estado?
- ¿Se guarda la contraseña?
- ¿Las rutas privadas comprueban sesión?
- ¿El logout invalida o limpia?
- ¿La app arranca sin errores?

## Minuto 85–90: entrega

- Para el servidor y vuelve a arrancar (`gradlew.bat bootRun`) para comprobar que no depende de estado en memoria.
- Abre en incógnito y prueba el flujo completo.
- Si hay tests, ejecuta `gradlew.bat test`.

---

# 12. Chuleta final de una página

## 12.1. Los tres métodos en 10 líneas

```java
// 1) HttpSession manual
MiEstado e = (MiEstado) session.getAttribute("estado");
if (e == null) { e = new MiEstado(); session.setAttribute("estado", e); }

// 2) @SessionAttributes
@Controller
@SessionAttributes("estado")
class C {
    @GetMapping("/") String get(Model m) { m.addAttribute("estado", new MiEstado()); return "v"; }
    @PostMapping("/") String post(@ModelAttribute("estado") MiEstado e) { return "v"; }
}

// 3) @SessionScope
@Component
@SessionScope
class MiEstado implements Serializable { /* campos + getters/setters */ }
```

## 12.2. API de `HttpSession`

```java
session.setAttribute("clave", objeto);
Object o = session.getAttribute("clave");
session.removeAttribute("clave");
session.invalidate();
```

## 12.3. Anotaciones y imports

```java
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.stereotype.Component;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpHeaders;
```

## 12.4. Thymeleaf

```html
<form method="post" th:action="@{/ruta}" th:object="${estado}">
    <input th:field="*{nombre}">
    <p th:if="${errores != null}" th:text="${errores}"></p>
    <button>Siguiente</button>
</form>

<li th:each="x : ${lista}" th:text="${x}"></li>
<a th:href="@{/ruta}">Ir</a>
```

## 12.5. Login mínimo

```java
@PostMapping("/login")
public String login(@ModelAttribute Usuario u, HttpSession s) {
    if (esValido(u)) {
        s.setAttribute("usuario", u.getNombre());
        return "redirect:/";
    }
    return "login";
}

@GetMapping("/logout")
public String logout(HttpSession s) {
    s.invalidate();
    return "redirect:/login";
}
```

## 12.6. Reglas de oro

1. **HTTP no recuerda** → sesión.
2. **Sesión = servidor**; cookie = solo el id (`JSESSIONID`).
3. **No `static`** para estado de usuario.
4. **Un método por flujo**; no mezcles.
5. **GET siembra, POST actualiza**.
6. **Valida antes de avanzar**.
7. **PRG** después de POST correcto.
8. **Logout = invalidate** (o `setComplete`).
9. **Prueba en incógnito** para ver si el estado se mezcla.
10. **Si algo falla, mira la consola y los nombres**.

## 12.7. Comandos

```bash
# Windows
gradlew.bat bootRun

# Linux/Mac
./gradlew bootRun

# Tests
gradlew.bat test
```

## 12.8. BCrypt en 6 líneas

```java
// build.gradle: implementation 'org.springframework.security:spring-security-crypto'
@Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

// Alta: se guarda el hash
usuarios.put(nombre, encoder.encode(password));

// Login: se comprueba el hash (nunca equals, nunca encode)
if (encoder.matches(password, usuarios.get(nombre))) {
    session.setAttribute("usuario", nombre);   // sin contraseña ni hash
}
```

---

# 13. Checklist: todos los flancos cubiertos

| Flanco | ¿Cubierto? | Dónde |
|---|---|---|
| Guardar estado entre peticiones | ✅ | [2.1](#21-método-1--httpsession-manual) |
| Formulario por pasos | ✅ | [4](#4-escenario-a--formulario-encadenado--quiz) |
| `@SessionAttributes` | ✅ | [2.2](#22-método-2--sessionattributes) |
| Bean `@SessionScope` | ✅ | [2.3](#23-método-3--bean-con-sessionscope) |
| Login | ✅ | [5](#5-escenario-b--login-logout-y-zonas-privadas) |
| Contraseñas con BCrypt | ✅ | [5.11](#511-bcrypt-contraseñas-hasheadas-en-el-login) |
| Logout | ✅ | [5.10](#510-logout-y-reset-en-cada-método) |
| Zonas privadas | ✅ | [5.2](#52-versión-1--httpsession-manual) |
| Roles | ✅ | [5.7](#57-roles-solo-si-el-enunciado-los-pide) |
| Carrito | ✅ | [6](#6-escenario-c--carrito-de-la-compra) |
| Contador/intentos/historial | ✅ | [7](#7-escenario-d--juego-contador-e-intentos) |
| Cookies | ✅ | [8](#8-escenario-e--cookies-cuando-el-enunciado-las-pida) |
| Migrar hidden → sesión | ✅ | [9](#9-escenario-f--migrar-campos-hidden-a-sesión) |
| Validación | ✅ | [4.2](#42-versión-1--httpsession-manual) |
| PRG / refresco | ✅ | [3.4](#34-redirect-prg-y-datos-que-se-pierden) |
| Reiniciar flujo | ✅ | [4.5](#45-versión-robusta-para-el-último-paso) |
| Thymeleaf | ✅ | [3](#3-thymeleaf-plantillas-que-funcionan-a-la-primera) |
| Errores | ✅ | [10](#10-errores-excepciones-y-su-solución) |
| Plan de examen | ✅ | [11](#11-plan-de-examen-minuto-a-minuto) |
| Chuleta | ✅ | [12](#12-chuleta-final-de-una-página) |

## 13.1. Las preguntas que debes poder responder

1. ¿Por qué HTTP necesita sesiones?
2. ¿Qué es `JSESSIONID` y quién la crea?
3. ¿Qué diferencia hay entre `HttpSession`, `@SessionAttributes` y `@SessionScope`?
4. ¿Qué hace `session.invalidate()`?
5. ¿Qué diferencia hay entre `@SessionAttributes` y `@SessionAttribute`?
6. ¿Cómo se reinicia un flujo con cada método?
7. ¿Cómo proteges una ruta privada?
8. ¿Cómo funciona un carrito en sesión?
9. ¿Cuándo usarías una cookie en vez de una sesión?
10. ¿Qué es PRG y por qué se usa?
11. ¿Cómo se guarda y se verifica una contraseña con BCrypt?
12. ¿Por qué no se compara un hash con `equals`?

## 13.2. Último repaso de 60 segundos

- [ ] El proyecto arranca.
- [ ] `/` muestra el primer paso.
- [ ] El POST guarda en sesión.
- [ ] El paso 2 recuerda el paso 1.
- [ ] La validación muestra error sin avanzar.
- [ ] El resultado muestra todos los datos.
- [ ] “Volver a empezar” limpia la sesión.
- [ ] Login/logout funcionan (si aplica).
- [ ] BCrypt: el registro guarda el hash y el login usa `matches` (si aplica).
- [ ] Rutas privadas redirigen sin login.
- [ ] Cookie se guarda/lee/borra (si aplica).
- [ ] Incógnito no comparte estado.
- [ ] No hay `static` con estado.
- [ ] No hay contraseña en sesión.
- [ ] Los nombres de atributos coinciden.
- [ ] `gradlew.bat test` pasa (si hay tests).

---

## Apéndice: imports que suelen fallar

| Clase | Import correcto |
|---|---|
| `HttpSession` | `jakarta.servlet.http.HttpSession` |
| `Cookie` | `jakarta.servlet.http.Cookie` |
| `HttpServletResponse` | `jakarta.servlet.http.HttpServletResponse` |
| `@SessionAttributes` | `org.springframework.web.bind.annotation.SessionAttributes` |
| `@SessionAttribute` | `org.springframework.web.bind.annotation.SessionAttribute` |
| `@SessionScope` | `org.springframework.web.context.annotation.SessionScope` |
| `SessionStatus` | `org.springframework.web.bind.support.SessionStatus` |
| `@CookieValue` | `org.springframework.web.bind.annotation.CookieValue` |
| `ResponseCookie` | `org.springframework.http.ResponseCookie` |
| `HttpHeaders` | `org.springframework.http.HttpHeaders` |
| `PasswordEncoder` | `org.springframework.security.crypto.password.PasswordEncoder` |
| `BCryptPasswordEncoder` | `org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder` |

> **Si algo no compila:** revisa primero el import. `javax.servlet` ya no existe en Spring Boot 4; es `jakarta.servlet`.

---

## Apéndice: proyectos del repositorio que puedes mirar

| Proyecto | Qué contiene |
|---|---|
| `PROYECTOS/formularios-encadenados` | El quiz con los tres métodos (`/`, `/version2`, `/version3`) |
| `PROYECTOS/Carrito-compra-gemini` | Carrito con `HttpSession` |
| `PROYECTOS/seguridad` | Login/logout con `HttpSession` (contraseñas en claro: ver [5.11](#511-bcrypt-contraseñas-hasheadas-en-el-login) para pasarlo a BCrypt) |
| `EXAMENES_REPASO/codigo/Autentifación con sesión` | Login con `HttpSession` |
| `EXAMENES_REPASO/codigo/Autentifación con @Sesion` | Login con `@SessionAttributes` |
| `EXAMENES_REPASO/codigo/Autentifación con sesión Bean` | Login con `@SessionScope` |
| `EXAMENES_REPASO/codigo/formularios-encadenados_seision` | Quiz con `HttpSession` |
| `EXAMENES_REPASO/codigo/formularios-encadenados-@sesiones` | Quiz con `@SessionAttributes` |
| `EXAMENES_REPASO/codigo/formularios-encadenados-beanSesion` | Quiz con `@SessionScope` |

---

> **Última frase para recordar:** la sesión no es magia; es un `Map` en el servidor con una llave en el navegador. Si sabes dónde está la llave, sabes dónde está el estado.


