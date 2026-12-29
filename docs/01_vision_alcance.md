# 01 — Visión, alcance y evolución

**Sistema:** Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora  
**Versión:** 1.2  
**Estado:** Base de producto para iniciar diseño e implementación incremental

## 1. Propósito

Este documento define el problema que atenderá el sistema, sus límites iniciales y la forma de evolucionar el producto. Es una línea base revisable: los requisitos se precisarán con usuarios del colegio y se incorporarán mediante cambios explícitos en los documentos y el software.

## 2. Visión

Centralizar la gestión de expedientes estudiantiles, matrículas y documentos institucionales en una aplicación web interna. La información debe conservar su contexto por año lectivo, ser accesible solo por usuarios autorizados y permitir reconstruir quién realizó operaciones relevantes.

## 3. Usuarios y necesidades iniciales

- **Administración:** administra usuarios y configura periodos, cursos y paralelos.
- **Secretaría:** mantiene expedientes, representantes y matrículas; consulta y emite documentos autorizados.
- **Autoridad institucional:** consulta información y certificados de acuerdo con permisos que se definirán con el colegio.

Estos perfiles son hipótesis iniciales. Los permisos concretos deben validarse antes de habilitar operaciones en producción.

## 4. Alcance inicial

1. Inicio de sesión y autorización basada en roles y permisos.
2. Expedientes de estudiantes y datos de sus representantes.
3. Años lectivos, oferta de cursos/paralelos y matrículas con historial.
4. Registro de metadatos y almacenamiento protegido de documentos digitalizados.
5. Emisión y trazabilidad de certificados institucionales.
6. Auditoría de operaciones críticas.

El primer incremento técnico debe entregar una aplicación ejecutable, conexión y migraciones de base de datos, y al menos un flujo completo de negocio acordado. No se considerará terminado un módulo solo por tener entidades o endpoints aislados.

## 5. Fuera del alcance inicial

- Portal de autoservicio para estudiantes o representantes.
- Calificaciones, asistencia diaria o planificación docente.
- Integraciones con plataformas externas.
- Aplicación móvil nativa.
- Flujos de aprobación avanzados o reportes no validados con usuarios.

Se podrán añadir cuando exista una necesidad priorizada y se documenten sus reglas.

## 6. Principios de ingeniería

- **Evolución guiada por requisitos:** implementar necesidades observables y evitar anticipar módulos sin reglas confirmadas.
- **Diseño orientado al dominio:** expresar reglas del negocio en objetos y servicios del dominio, no dispersarlas entre controladores y SQL.
- **Responsabilidades claras:** módulos cohesionados, dependencias dirigidas hacia el dominio y cambios localizados.
- **Integridad en PostgreSQL:** las reglas que protegen consistencia deben estar respaldadas por restricciones de base de datos además de validaciones de aplicación.
- **Seguridad y privacidad desde el diseño:** mínimo privilegio, datos sensibles protegidos, archivos privados y auditoría sin secretos.
- **Historial confiable:** no sobrescribir matrículas históricas; los cambios de estado deben ser explícitos y trazables.
- **Verificabilidad:** cada requisito implementado debe tener criterios de aceptación y pruebas acordes al riesgo.
- **Cambios reversibles:** esquema de base de datos versionado y cambios compatibles siempre que sea posible.

## 7. Criterios para aceptar un incremento

Un incremento funcional debe incluir reglas y validaciones acordadas, persistencia con restricciones, autorización, respuestas de error comprensibles, migración Flyway, pruebas automatizadas pertinentes y documentación actualizada. Los criterios específicos se registrarán junto a cada requisito antes de implementarlo.

## 8. Gestión de cambios

Cuando aparezca una necesidad nueva:

1. Registrar quién la necesita, el problema, el resultado esperado y ejemplos.
2. Asignar identificador, prioridad y criterios de aceptación en `02_requisitos.md`.
3. Revisar impacto en módulos, datos, permisos, historial y operación.
4. Actualizar arquitectura/modelo si cambia una decisión; anotar la razón y consecuencias.
5. Implementar en un incremento pequeño y verificable.

Las decisiones no confirmadas se marcarán como pendientes, no como reglas del negocio.

## 9. Primera versión (MVP)

El primer MVP se centrará en la operación interna de secretaría con una cuenta inicial `ADMINISTRADOR`:

1. Inicio/cierre de sesión seguro y registro de acciones administrativas.
2. Buscar, registrar, consultar y actualizar expedientes de estudiantes.
3. Archivar y restaurar expedientes. La acción visible puede llamarse “eliminar”, pero no borrará físicamente un expediente con historia o referencias.
4. El administrador podrá realizar todas las acciones habilitadas en esta versión. Las capacidades se identificarán por permisos para permitir perfiles más acotados cuando se definan.

El siguiente incremento agregará representantes y matrículas por año lectivo. Documentos digitalizados y certificados siguen en el alcance del producto, pero su implementación se hará cuando se confirmen formatos, retención, almacenamiento y proceso institucional.

## 10. Referencias de análisis funcional

Estas referencias sirven para comparar flujos y vocabulario; no implican copiar reglas de otras instituciones:

- [openSIS — Portales y perfiles](https://help.opensis.com/portal/en/kb/articles/portals): separa datos de perfil, inscripción y acceso por rol.
- [Infinite Campus — Información de matrícula](https://kb.infinitecampus.com/help/enter-enrollment-information-student-information): presenta matrículas actuales e históricas y restringe operaciones por permisos de usuario.
- [openSIS — Perfil general del estudiante](https://help.opensis.com/portal/en/kb/articles/view-and-edit-a-student-s-general-information): distingue cambios del perfil de movimientos de salida/traslado y señala que inactivar no sustituye registrar una salida académica.
