# DOCUMENTO 01 — VISIÓN, ALCANCE Y PLANIFICACIÓN EVOLUTIVA
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.0  
**Estado:** Línea base de visión y alcance  

## 1. Propósito
Establecer la visión, objetivos, alcance inicial y límites del sistema web interno para la gestión de matrículas, expedientes estudiantiles, documentación digitalizada y emisión de certificados de la Unidad Educativa Dr. Manuel Benjamín Carrión Mora.

## 2. Visión del producto
Centralizar en una sola plataforma web la información académica y documental de los estudiantes, eliminando el manejo disperso en papel y hojas de cálculo, y asegurando trazabilidad por cada año lectivo.

## 3. Alcance inicial (Primera etapa)
- **Gestión de usuarios y acceso:** autenticación segura y control de roles (ej. secretaría, administración).
- **Expediente estudiantil:** registro de estudiantes, representantes y datos básicos.
- **Matrículas e historial académico:** registro de matrículas organizado por años lectivos, cursos y paralelos.
- **Documentación digitalizada:** carga, almacenamiento seguro y consulta de documentos (ej. cédulas, actas).
- **Emisión de certificados:** generación de certificados a partir de los datos registrados en el sistema.
- **Auditoría básica:** registro de quién realizó cambios o emisiones relevantes.

## 4. Fuera de alcance inicial
- Portal público para estudiantes o representantes.
- Gestión de calificaciones en tiempo real o asistencia diaria docente.
- Integración directa con plataformas externas del Ministerio de Educación.
- Aplicación móvil nativa.

## 5. Principios de evolución
- **Construir pequeño y verificable:** entregar incrementos funcionales completos.
- **Comprensibilidad:** mantener el código y la arquitectura claros y mantenibles.
- **Localidad del cambio:** cada módulo será responsable de sus propios datos y reglas.
- **Seguridad desde el diseño:** los datos personales y documentos sensibles estarán protegidos desde el inicio.
