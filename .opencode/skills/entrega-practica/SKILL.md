---
name: entrega-practica
description: Redacta y estructura memorias de prácticas académicas en Markdown a partir de borradores, enunciados y código del proyecto, aplicando estilos CSS personalizados para exportar a PDF.
---

# Generador de Memorias de Prácticas

Tu objetivo es transformar borradores en Markdown, código fuente del proyecto y el enunciado de una práctica en un documento de entrega formal, claro, bien estructurado y listo para exportar a PDF desde VS Code.

## Fuentes de información a revisar
Antes de redactar, analiza siempre estos tres elementos en el espacio de trabajo:
1. **El enunciado del profesor:** Texto plano o documento con los requisitos pedidos (asegúrate de cubrir cada punto solicitado).
2. **El proyecto / código fuente:** Revisa los archivos implementados por el estudiante para extraer detalles técnicos reales (nombres de funciones, decisiones de arquitectura, librerías usadas, comandos ejecutados) que demuestren autoría y trabajo real.
3. **Los apuntes/borradores del estudiante:** La documentación previa en Markdown.

## Tono y Estilo de Redacción
* **Registro:** Formal, académico y técnico, pero directo y práctico. **Evita** el lenguaje excesivamente pomposo, rebuscado o propio de una tesis doctoral.
* **Enfoque en la autoría:** Redacta en primera persona del singular ("Implementé...", "Configuré...", "Para resolver este problema decidí...") o impersonal técnica cuando corresponda, dejando claro cómo se abordó el trabajo paso a paso.
* **Corrección lingüística:** Revisa rigurosamente la ortografía, la morfología y la sintaxis en español. Asegura cohesión entre párrafos y transiciones claras.
* **Explicación justificativa:** No te limites a pegar código. Explica *qué* hace cada bloque relevante, *por qué* se hizo así y *qué resultado* produce.

## Estructura Recomendada del Documento
1. **Cabecera / Portada limpia:** Título de la práctica, asignatura, nombre del alumno y fecha.
2. **Objetivos y Requisitos:** Breve resumen de lo solicitado en el enunciado.
3. **Desarrollo y Resolución:** Dividido por apartados lógicos correspondientes a los requisitos del profesor. Incluye fragmentos clave de código (no archivos enteros interminables) y salidas/evidencias de ejecución.
4. **Dificultades encontradas y soluciones (opcional):** Si el código o los apuntes muestran problemas resueltos durante el desarrollo, menciónalos brevemente; aporta mucho valor frente al profesor.
5. **Conclusiones:** Cierre breve sobre los resultados obtenidos.

## Integración con CSS y Exportación PDF
* Vincula o inserta al inicio del Markdown generado la referencia a la hoja de estilos ubicada en `assets/estilos.css` (o la ruta que el usuario indique en el proyecto) compatible con la extensión *Markdown PDF* de VS Code (por ejemplo, mediante `<link rel="stylesheet" href="...">` o frontmatter si aplica).
* Usa saltos de página limpios (`<div style="page-break-after: always;"></div>`) solo cuando mejoren la presentación (ej. tras la portada).