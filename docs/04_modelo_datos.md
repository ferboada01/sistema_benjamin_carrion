# 04 — Modelo de datos inicial

**Versión:** 1.2  
**Estado:** Modelo inicial de estudiantes/identidad implementado con Flyway; validar reglas restantes antes de nuevos módulos  
**Predecesores:** `02_requisitos.md`, `03_arquitectura_diseno.md`

## 1. Criterios de modelado

- PostgreSQL es la fuente de verdad. Integridad referencial y unicidad se expresan con constraints, además de validaciones de aplicación.
- Las entidades usan UUID como identificador interno para facilitar referencias y evitar exponer secuencias. Identificaciones personales son atributos de negocio, no claves primarias.
- Campos de fecha/hora de eventos usan `timestamptz`; fechas civiles (nacimiento, inicio/fin de año lectivo) usan `date`.
- Cada tabla tiene PK. Las FK no se eliminan en cascada por defecto: la política de baja/retención se definirá con la institución.
- `created_at` y `updated_at` se agregan donde la entidad se modifica. Auditoría de negocio no se sustituye por estas columnas.
- Normalizar identificaciones (espacios, guiones y mayúsculas según tipo) antes de persistir; la forma exacta depende de tipos aceptados.
- No guardar documentos binarios en PostgreSQL. Guardar clave privada opaca y metadatos.

## 2. Entidades y responsabilidades

| Entidad | Datos principales | Reglas/índices iniciales |
|---|---|---|
| `users` | `id`, `username`, `password_hash`, `active`, `must_change_password`, marcas de tiempo | Username normalizado único. Desactivar, no borrar, para preservar trazabilidad. |
| `roles` | `id`, `code`, `name` | `code` único y estable. |
| `permissions` | `id`, `code`, `description` | `code` único y estable, por acción de negocio. |
| `user_roles` | `user_id`, `role_id`, asignación | PK compuesta; FK con borrado restringido. Permite varios roles por usuario. |
| `role_permissions` | `role_id`, `permission_id` | PK compuesta; define capacidades de cada rol. |
| `students` | `id`, `identification_type`, `identification_country`, `identification_value`, nombres, nacimiento, contacto, dirección, `archived_at`, `archived_by_user_id`, marcas de tiempo | Unicidad sobre tipo + país + valor normalizado; el archivo conserva la fila y su historial. Índice parcial para activos. |
| `representatives` | `id`, datos de identificación/contacto, marcas de tiempo | Unicidad de identificación solo cuando los tipos/reglas institucionales estén definidos. |
| `student_representatives` | `student_id`, `representative_id`, relación, principal | PK compuesta; no duplicar pareja. Índice único parcial para máximo un representante principal por estudiante, si la regla se confirma. |
| `school_years` | `id`, `name`, `start_date`, `end_date`, `active` | `name` único; `start_date < end_date`. No asumir que solo puede existir un año activo hasta confirmar regla. |
| `class_sections` | `id`, `school_year_id`, `grade`, `parallel`, `shift` | Oferta de paralelo dentro del año. Unicidad inicial por año + grado + paralelo + turno, sujeta a reglas institucionales. |
| `enrollments` | `id`, estudiante, sección, estado, `enrolled_at`, usuario creador | FK a estudiante/sección; unicidad estudiante + año lectivo para impedir duplicados. Índices en estudiante/año y sección/estado. |
| `documents` | `id`, `student_id`, tipo, nombre original, `storage_key`, MIME, tamaño, hash opcional, cargador, fecha | FK a estudiante/usuario; `storage_key` único; tamaño positivo. Archivo privado fuera de DB. |
| `certificates` | `id`, estudiante, emisor, tipo, fecha, `storage_key`/huella opcionales | FKs a estudiante/usuario; conservar la emisión como evento histórico. Reglas de número y reimpresión pendientes. |
| `audit_events` | `id`, actor, acción, tipo/ID entidad, fecha, metadatos acotados | Índices por fecha, actor y entidad; solo inserción desde flujos autorizados. No incluir secretos ni documentos completos. |

Los nombres físicos y campos finales se pueden adaptar durante el diseño de migración, manteniendo las invariantes documentadas.

La migración `V1` implementa `students`, `representatives` y `student_representatives`, incluidas sus claves, unicidad de identificación estudiantil y validaciones básicas. La migración `V2` implementa `users`, `roles`, `permissions`, sus tablas de asignación, `audit_events` y los campos de archivo/restauración del expediente. `ADMINISTRADOR` recibe el catálogo completo de permisos inicial. Matrículas, documentos y certificados permanecen como modelo lógico para sus incrementos correspondientes.

## 3. Relaciones

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : asigna
    ROLES ||--o{ USER_ROLES : contiene
    ROLES ||--o{ ROLE_PERMISSIONS : concede
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : habilita
    USERS ||--o{ DOCUMENTS : carga
    USERS ||--o{ CERTIFICATES : emite
    USERS ||--o{ AUDIT_EVENTS : realiza
    USERS ||--o{ STUDENTS : archiva
    STUDENTS ||--o{ STUDENT_REPRESENTATIVES : tiene
    REPRESENTATIVES ||--o{ STUDENT_REPRESENTATIVES : representa
    STUDENTS ||--o{ ENROLLMENTS : registra
    SCHOOL_YEARS ||--o{ CLASS_SECTIONS : ofrece
    CLASS_SECTIONS ||--o{ ENROLLMENTS : recibe
    STUDENTS ||--o{ DOCUMENTS : posee
    STUDENTS ||--o{ CERTIFICATES : recibe
```

## 4. Restricciones importantes

1. Claves foráneas para toda referencia; no aceptar matrículas, documentos o certificados huérfanos.
2. Unicidad normalizada de identificación estudiantil dentro de su tipo/país.
3. Unicidad de matrícula por estudiante y año lectivo. Se deriva de `class_sections.school_year_id`; si los traslados requieren varias asignaciones históricas, modelar movimientos explícitos en lugar de quitar la restricción sin análisis.
4. `CHECK` para rangos de fechas y valores numéricos válidos; `NOT NULL` para campos confirmados como obligatorios.
5. Restricciones únicas para username y claves de catálogo. No usar `UNIQUE` nullable como sustituto de reglas de identificación sin especificar comportamiento de nulos.
6. Índices adicionales solo para consultas identificadas; cada índice tiene costo de escritura y almacenamiento.

## 5. Transacciones e historial

La creación de matrícula valida estudiante, año y sección en una transacción, con constraints como última defensa ante concurrencia. El historial se conserva: anulaciones o cambios de estado son transiciones registradas, no eliminación silenciosa. Si el colegio necesita historial de cambios de sección dentro del mismo año, se agregará una entidad de movimientos con fechas y motivo antes de desarrollar traslados.

Los eventos de auditoría registran actor, acción, referencia de entidad y momento. No se copiarán indiscriminadamente campos personales a `metadata`; el nivel de detalle se definirá según acceso y retención.

## 6. Migraciones y evolución del esquema

- Migraciones SQL versionadas en `src/main/resources/db/migration`, con nombres descriptivos (`V1__...sql`).
- Nunca editar una migración aplicada en un entorno compartido; agregar una nueva que evolucione el esquema.
- Evitar `ddl-auto=create`/`update` fuera de experimentos locales descartables. Flyway controla el esquema.
- Para cambios incompatibles, separar expansión, migración de datos y contracción cuando sea necesario para despliegues seguros.
- Revisar migraciones con datos representativos y mantener respaldo antes de cambios operativos de riesgo.

## 7. Pendientes de validación

- Identificaciones aceptadas, normalización, unicidad y casos sin identificación.
- Campos obligatorios y política de corrección, anonimización o baja de expedientes.
- Definición de grado, paralelo, jornada y oferta académica anual.
- Estados de matrícula, anulaciones, traslados y múltiples representantes principales.
- Tipos, límites, retención, versionado y ubicación de archivos.
- Numeración y conservación de certificados, y retención/protección de auditoría.
