# DWES2 · Desarrollo Web en Entorno Servidor

Repositorio de prácticas del módulo **Desarrollo Web en Entorno Servidor (DWES2)**: aplicaciones con **Java 21** y **Spring Boot**, apuntes de clase, bitácoras de aprendizaje, apuntes del profesor y de IA, y proyectos de repaso de examen.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-green)
![Gradle](https://img.shields.io/badge/Build-Gradle-blue)
![Thymeleaf](https://img.shields.io/badge/Vistas-Thymeleaf-005F0F)

> 👨‍🏫 **Profesor**: cada práctica de `PROYECTOS/` indica los conceptos que trabaja y sus rutas principales. La progresión completa del curso está en [`TEORIA/`](TEORIA/) (bitácoras por días).
>
> 🧑‍🎓 **Compañeros**: si solo quieres ver y ejecutar una práctica, ve al apartado [Cómo ejecutar un proyecto](#cómo-ejecutar-un-proyecto).

---

## Índice

- [Mapa del repositorio](#mapa-del-repositorio)
- [Prácticas (PROYECTOS)](#prácticas-proyectos)
- [Teoría y bitácoras](#teoría-y-bitácoras)
- [Apuntes del profesor (PDFPROFESOR)](#apuntes-del-profesor-pdfprofesor)
- [Apuntes generados con IA (ApuntesConIA)](#apuntes-generados-con-ia-apuntonesia)
- [Exámenes de repaso (EXAMENES_REPASO)](#exámenes-de-repaso-examenespaso)
- [Cómo ejecutar un proyecto](#cómo-ejecutar-un-proyecto)
- [Rutas de cada práctica](#rutas-de-cada-práctica)

---

## Mapa del repositorio

```text
DWES2/
├── PROYECTOS/                        # Prácticas Spring Boot (cada una con Gradle wrapper)
│   ├── HolaMundoConPlantilla/       #   Primer proyecto: plantilla Thymeleaf
│   ├── contadorVisita/              #   Sesión y contador de visitas
│   ├── demoFormulario/              #   Formulario con objeto (@ModelAttribute)
│   ├── PracticandoFormulario/       #   Formularios GET/POST
│   ├── ValidacionFormulario/       #   Validación con Spring Validation
│   ├── fuerzaDelImperio/           #   Formulario + lógica de presentación
│   ├── D1-UD2/                     #   Práctica integradora UD1–UD2
│   ├── D3-UD2/                     #   Formularios encadenados en varios pasos
│   ├── D4-UD2/                     #   i18n y codificación
│   ├── demo/                       #   Proyecto base de demostración
│   ├── ejemplos/                   #   Ejemplos sueltos en Java (sin Gradle)
│   ├── seguridad/                  #   Login con sesión y páginas protegidas
│   ├── Carrito-compra-gemini/      #   Tienda y carrito de la compra
│   ├── D4-UD3-Carrito-de-la-compra/ #   Carrito de la compra con repositorio de stock
│   └── formularios-encadenados/    #   Formularios encadenados con quizzes (versiones 1–3)
├── TEORIA/
│   ├── Bitacora-dia-*.md           # Bitácoras por sesión (día 1 a 14)
│   ├── D1 -UD2.md
│   ├── css/                        # Estilos de las bitácoras
│   ├── imagenes/
│   └── documentación - profe/      # Documentación aportada en clase
├── ApuntesConIA/
│   ├── PROGRAMACIÓN/
│   ├── UD3/
│   └── UD4/
├── PDFPROFESOR/
│   ├── PROGRAMACIÓN/
│   ├── UD3/
│   └── UD4/
├── EXAMENES_REPASO/
│   ├── codigo/
│   └── examenPdf/
└── README.md
```

---

## Prácticas (PROYECTOS)

Ordenadas aproximadamente por dificultad y por el momento del curso en que se hicieron:

| Práctica | Conceptos que trabaja |
|---|---|
| [`HolaMundoConPlantilla`](PROYECTOS/HolaMundoConPlantilla) | Primer proyecto Spring Boot. Controlador `@GetMapping`, vista HTML con **Thymeleaf**. |
| [`contadorVisita`](PROYECTOS/contadorVisita) | Sesión HTTP y estado compartido en el servidor con un contador de accesos. |
| [`demoFormulario`](PROYECTOS/demoFormulario) | Envío de formulario con **objeto** (`@ModelAttribute`) y respuesta en otra vista. |
| [`PracticandoFormulario`](PROYECTOS/PracticandoFormulario) | Formularios GET/POST básicos con Spring MVC. |
| [`ValidacionFormulario`](PROYECTOS/ValidacionFormulario) | Validación de campos con anotaciones de **Spring Validation** y mensajes de error. |
| [`fuerzaDelImperio`](PROYECTOS/fuerzaDelImperio) | Formulario + lógica de presentación en MVC (con temática Star Wars 🌌). |
| [`D1-UD2`](PROYECTOS/D1-UD2) | Práctica integradora de las unidades didácticas 1 y 2. |
| [`D3-UD2`](PROYECTOS/D3-UD2) | **Formularios encadenados** en varios pasos: los datos se conservan entre pantallas. |
| [`D4-UD2`](PROYECTOS/D4-UD2) | **Internacionalización (i18n)** con `messages.properties` y manejo de codificación. |
| [`demo`](PROYECTOS/demo) | Proyecto base de demostración y configuración inicial. |
| [`ejemplos`](PROYECTOS/ejemplos) | Ejemplos sueltos: formulario con objeto (`BeanController`), cookies/quizz (`FormsCookiesEjemplo`) y `@SessionAttribute`. |
| [`seguridad`](PROYECTOS/seguridad) | Login con sesión (usuarios `admin`/`1234` y `ruvik`/`b432`), `@SessionAttributes` y páginas protegidas. |
| [`Carrito-compra-gemini`](PROYECTOS/Carrito-compra-gemini) | Tienda y carrito de la compra sobre sesión (`/tienda`, `/tienda/productos`, `/tienda/carrito`). |
| [`D4-UD3-Carrito-de-la-compra`](PROYECTOS/D4-UD3-Carrito-de-la-compra) | Carrito de la compra sobre un repositorio de stock (persistido en `stock.txt`/`stock.data`). |
| [`formularios-encadenados`](PROYECTOS/formularios-encadenados) | Formularios encadenados con quizzes en varios pasos (versiones 1–3), migrados a sesión. |

> ℹ️ `PROYECTOS/ejemplos` contiene clases sueltas (sin `build.gradle`); no se ejecuta con el wrapper.

---

## Teoría y bitácoras

En [`TEORIA/`](TEORIA/) está el aprendizaje del curso día a día.

### Bitácoras por sesión

| Día | Tema |
|---|---|
| [Día 1](TEORIA/Bitacora-dia-uno.md) | Servidores de desarrollo web |
| [Día 2](TEORIA/Bitacora-dia-dos.md) | El protocolo HTTP |
| [Día 3](TEORIA/Bitacora-dia-tres.md) | Anatomía de una URL |
| [Día 4](TEORIA/bitacora-dia-cuatro.md) | Presentaciones de compañeros |
| [Día 5](TEORIA/Bitacora-dia-cinco.md) | Conceptos de las presentaciones (CLI y más) |
| [Día 6](TEORIA/bitacpra-dia-seis.md) | Backend en Java: hilos, servlets y Spring Boot |
| [Día 7](TEORIA/Bitacora-dia-siete.md) | Spring Boot puro: primeros endpoints y formularios |
| [Día 8](TEORIA/Bitacora-dia-ocho.md) | Familiarización con Spring Boot |
| [Día 9](TEORIA/Bitacora-dia-nueve.md) | Repaso D1-UD2, JAR, puerto 80 y teoría MVC |
| [Día 10](TEORIA/Bitacora-dia-diez.md) | Plantillas Thymeleaf, `Model` y contador thread-safe |
| [Día 11](TEORIA/Bitacora-dia-once.md) | Lombok (`@Data`) y `@ModelAttribute` en formularios |
| [Día 12](TEORIA/Bitacora-dia-doce.md) | `redirect`, PRG y `@ModelAttribute` vs `@RequestParam` |
| [Día 13](TEORIA/Bitacora-dia-trece.md) | Cookies, sesiones y carrito de la compra |
| [Día 14](TEORIA/bitacora-dia-catorce.md) | Autenticación, hash y seguridad básica |

### Documentación por unidad

- `documentación - profe/` — apuntes aportados en clase (UD1-UD2, D1-UD3, D2-UD2, D3-UD2, D4-UD2 y D4-UD3 Carrito de la compra en `.md` y `.pdf`).
- [`css/`](TEORIA/css) — hojas de estilo usadas en las bitácoras.
- [`imagenes/`](TEORIA/imagenes) — capturas de pantalla.

---

## Apuntes del profesor (PDFPROFESOR)

Estructurados por unidad:

```text
PDFPROFESOR/
├── PROGRAMACIÓN/      # Programación funcional: lambda, streams, BufferedInputStream
├── UD3/              # Sesiones, cookies, Spring Security y 2DAW
└── UD4/              # Hibernate, JPA, mapeos y repositorios
```

Archivos principales:

- `PROGRAMACIÓN/`: `Referenica_amplicación.md`, `1 Interfaces funcionales. Expresiones lambda en Java.pdf`, `2 Streams en Java.pdf`, `Introducción a Expresiones Lambda y API Stream en Java SE 8.pdf`, `BufferedInputStream.pdf`.
- `UD3/`: `2DAW-8-Desarrollo web en entorno servidor-2026-2027.pdf`, `Cookies y Session.pdf`, `INTRO-SPRING-SECURITY.pdf`, `Sesiones.pdf`, `referencias/`.
- `UD4/`: `Anotaciones JPA.md`, `Crud vs Jpa Repositories.md`, `Hibernate.pdf`, `Hibernate mapeo OneToMany.pdf`, `Hibernate mapeo @ManyToMany.pdf`, `Hibernate mapeoV1.pdf`, `CascadeType en relaciones con JPA.pdf`, `JPA Querys.pdf`, `matización de los documentos.md`, `Referencias U4.md`.

---

## Apuntes generados con IA (ApuntesConIA)

Estructurados por unidad:

```text
ApuntesConIA/
├── PROGRAMACIÓN/      # Programación funcional, colecciones y filtros
├── UD3/              # Sesiones, cookies y examen RA4
└── UD4/              # Acceso a datos con Spring Boot y JPA
```

Archivos principales:

- `PROGRAMACIÓN/`: `Programacion-Funcional-Colecciones-y-Filtros-2026.md`, `Programacion-Funcional-Colecciones-y-Filtros-2026.html`, `Programacion-Funcional-Colecciones-y-Filtros-2026.pdf`.
- `UD3/`: `Apuntes-Examen-RA4-Sesiones.md`, `Apuntes-Examen-RA4-Sesiones.pdf`, `Apuntes-Sesiones-Examen-Practico.html`, `Apuntes-Sesiones-Examen-Practico.md`, `Apuntes-Sesiones-Examen-Practico.pdf`, `Cookies-y-Sesiones.md`, `FuerzaDelImperio-con-Sesiones.md`.
- `UD4/`: `Acceso-a-Datos-Spring-Boot-JPA.md`, `Acceso-a-Datos-Spring-Boot-JPA.html`, `Acceso-a-Datos-Spring-Boot-JPA.pdf`.

---

## Exámenes de repaso (EXAMENES_REPASO)

```text
EXAMENES_REPASO/
├── codigo/          # Proyectos de examen
└── examenPdf/       # PDFs del examen UD2
```

- `codigo/`: `Autentifacción con sesión`, `Autentifacción con sesión Bean`, `Autentifacción con sesión`, `ExamenUD2`, `formularios-encadenados_seision`, `formularios-encadenados-@sesiones`, `formularios-encadenados-beanSesion`, `Autentifacción con sesión.zip`, `formularios-encadenados.zip`.
- `examenPdf/`: `UD2.pdf`, `examen-UD2-1.pdf`.

---

## Cómo ejecutar un proyecto

**Requisitos:** Java 21+ y conexión a internet (Gradle descarga las dependencias la primera vez). No hace falta instalar Gradle: cada práctica incluye su *wrapper*.

1. Clona el repositorio:

   ```bash
   git clone https://github.com/KerinR432/DWES2.git
   cd DWES2
   ```

2. Entra en la práctica que quieras probar y arráncala:

   ```bash
   cd PROYECTOS/ValidacionFormulario   # o la que quieras
   ./gradlew bootRun
   ```

   En Windows: `gradlew.bat bootRun`

3. Abre el navegador en la ruta indicada (puerto por defecto `8080`):

   ```text
   http://localhost:8080/
   ```

4. Para ejecutar los tests del proyecto:

   ```bash
   ./gradlew test
   ```

> 💡 Solo se puede ejecutar **una práctica a la vez** si ambas usan el puerto 8080. Detén una (`Ctrl + C`) antes de arrancar otra, o cambia el puerto con `--args='--server.port=8081'`.

---

## Rutas de cada práctica

Puerto por defecto: **http://localhost:8080**

| Práctica | Ruta principal | Qué verás |
|---|---|---|
| `HolaMundoConPlantilla` | `/saludo` | Saludo renderizado con Thymeleaf |
| `contadorVisita` | `/` | Contador que aumenta en cada visita |
| `demoFormulario` | `/saludos` | Formulario y resultado con objeto |
| `PracticandoFormulario` | `/` | Formulario GET/POST |
| `ValidacionFormulario` | `/` | Formulario con validaciones y errores |
| `fuerzaDelImperio` | `/` | Cartilla imperial (formulario temático) |
| `D1-UD2` | — | Contenido documental de la práctica |
| `D3-UD2` | `/formulario1` | Cadena de formularios en varios pasos |
| `D4-UD2` | `/i18n` | Página internacionalizada (`/codificacion` para codificación) |
| `demo` | — | Proyecto base de demostración |
| `ejemplos` | varios (`/`, `/registro`, `/carrito`, `/cookies/quizz`, `/login`, ...) | Formularios con objeto, cookies y `@SessionAttribute` |
| `seguridad` | `/login`, `/pagina1`, `/pagina2` | Login con sesión; páginas protegidas |
| `Carrito-compra-gemini` | `/tienda/productos`, `/tienda/carrito` | Catálogo de productos y carrito de la tienda |
| `D4-UD3-Carrito-de-la-compra` | `/tienda` | Tienda con carrito y stock |
| `formularios-encadenados` | `/`, `/version2/quizz`, `/version3/quizz` | Formularios encadenados con quizzes |

---

## Objetivo del repositorio

Servir como **portfolio de aprendizaje** del módulo: muestra la progresión desde conceptos básicos de HTTP y Java hasta formularios validados, sesiones, plantillas, seguridad y acceso a datos con Spring Boot.

## Autor

**KerinR432** · [github.com/KerinR432](https://github.com/KerinR432)

## Licencia

Sin licencia especificada por el momento (uso académico).
