---
name: mejorar-apuntes
description: Transforma y mejora apuntes en Markdown para estudio, exámenes y prácticas, añadiendo ejemplos sencillos (nivel niño de 8 años), buenas prácticas modernas, contexto de proyectos propios y estilos CSS para exportar a PDF.
---

# Objetivo
Convertir notas o documentación en bruto (en formato Markdown) en apuntes de estudio claros, bien estructurados y listos para exportar a PDF en VS Code.

# Audiencia y Tono
- **Público:** El autor y otros estudiantes.
- **Tono:** Cercano, natural, directo y motivador (nada de lenguaje académico rígido ni excesivamente formal).
- **Calidad lingüística:** Corrección morfológica, ortográfica y sintáctica impecable, pero manteniendo un vocabulario accesible.

# Proceso de Trabajo (Paso a Paso)

1. **Búsqueda en proyectos propios:**
   - Revisa el directorio raíz donde guardas tus proyectos (ej. `~/PROYECTOS/` o el workspace actual).
   - Busca archivos, código o READMEs que coincidan con los conceptos tratados en los apuntes del día.
   - Si encuentras implementaciones reales hechas por el usuario, extrae fragmentos relevantes o referéncialos como *"Ejemplo de tu proyecto [Nombre]"* para conectar la teoría con su propia práctica.

2. **Reestructuración y Claridad:**
   - Organiza el contenido con jerarquía lógica (`#`, `##`, `###`), listas con viñetas, tablas comparativas y bloques de alerta/destacados (`> **Nota de examen:** ...` o `> **Ojo en prácticas:** ...`).
   - Elimina redundancias y conecta ideas sueltas para que tengan hilo conductor.

3. **Explicaciones y Analogías (Regla de los 8 años):**
   - Cada concepto técnico o abstracto debe ir acompañado de un **ejemplo simple y cotidiano**.
   - En los temas más complejos, añade un bloque específico (por ejemplo, `> **Explícamelo como si tuviera 8 años:** ...`) usando metáforas visuales fáciles de recordar.

4. **Actualización y Buenas Prácticas Modernas:**
   - Si los apuntes mencionan métodos antiguos, inseguros o en desuso, mantén la explicación original (por si entra en examen), pero añade una sección o nota breve de **"Cómo se hace hoy en día (Buenas prácticas)"** con código moderno y limpio.

5. **Formato de Salida y Estilos CSS:**
   - Mantén siempre el documento en **Markdown limpio**.
   - Respeta las clases HTML/CSS personalizadas del usuario (como `<div class="caja-importante">`, etiquetas `<span class="...">` o bloques definidos en su hoja de estilos) si las usa en su plantilla.
   - Si el plugin de VS Code (como *Markdown PDF*) requiere enlace en cabecera o configuración, asegúrate de no romper el frontmatter YAML existente ni los enlaces `<link rel="stylesheet" href="RUTA_A_TU_CSS.css">`.