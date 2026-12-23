# DOCUMENTO 03 — ARQUITECTURA Y DISEÑO TÉCNICO
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.0  
**Estado:** Línea base de diseño para iniciar codificación  
**Predecesores:** 01 — Visión y Alcance; 02 — Requisitos  

## 1. Decisiones arquitectónicas
- **Estilo:** Monolito modular (una sola aplicación desplegable, dividida internamente en módulos con límites claros).
- **Stack:** Java 21, Spring Boot, Spring Modulith, PostgreSQL 16 (Docker), Flyway (migraciones).
- **Capas por módulo:** api/ -> application/ -> domain/ <- infrastructure/.

## 2. Módulos iniciales
- identity: usuarios, autenticación, roles y permisos.
- students: estudiantes y representantes legales.
- academic: años lectivos, cursos, paralelos y matrículas.
- documents: carga, resguardo y descarga de archivos digitalizados.
- certificates: generación y trazabilidad de certificados.
- audit: registro de acciones críticas.

## 3. Diagrama de relaciones de base de datos (Inicial)
~~~mermaid
erDiagram
    USERS ||--o{ AUDIT_EVENTS : realiza
    STUDENTS ||--o{ STUDENT_REPRESENTATIVES : tiene
    REPRESENTATIVES ||--o{ STUDENT_REPRESENTATIVES : representa
    STUDENTS ||--o{ ENROLLMENTS : registra
    SCHOOL_YEARS ||--o{ ENROLLMENTS : agrupa
    COURSES ||--o{ ENROLLMENTS : asigna
    STUDENTS ||--o{ DOCUMENTS : posee
    STUDENTS ||--o{ CERTIFICATES : recibe
    USERS ||--o{ CERTIFICATES : emite
~~~

## 4. Primer incremento vertical (Codificación)
1. Fundación Spring Boot + conexión PostgreSQL (puerto 5433) + primera migración Flyway.
2. Módulo identity (usuarios y acceso).
3. Módulo students (expediente básico).
4. Módulo academic (años lectivos y matrículas).
