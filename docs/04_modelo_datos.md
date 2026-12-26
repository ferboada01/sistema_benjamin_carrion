# DOCUMENTO 04 — MODELO DE DATOS INICIAL
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.1  
**Estado:** Modelo lógico revisado para la primera etapa  
**Referencia:** Documento 02 — Requisitos; Documento 03 — Arquitectura y Diseño  
**Nota:** Modelo evolutivo. Los tipos, longitudes, nulabilidad e índices definitivos se expresarán en migraciones Flyway y se validarán con pruebas de integración.

## 1. Diagrama entidad-relación

~~~mermaid
erDiagram
    USERS {
        uuid id PK
        varchar username UK
        varchar password_hash
        boolean active
        timestamptz created_at
        timestamptz updated_at
    }
    ROLES {
        uuid id PK
        varchar code UK
        varchar name
        boolean active
    }
    PERMISSIONS {
        uuid id PK
        varchar code UK
        varchar description
    }
    USER_ROLES {
        uuid user_id PK, FK
        uuid role_id PK, FK
    }
    ROLE_PERMISSIONS {
        uuid role_id PK, FK
        uuid permission_id PK, FK
    }
    IDENTIFICATION_TYPES {
        varchar code PK
        varchar name
        boolean active
    }
    STUDENTS {
        uuid id PK
        varchar identification_type_code FK
        varchar identification_number
        varchar first_name
        varchar last_name
        date birth_date
        varchar email
        varchar phone
        text address
        timestamptz created_at
        timestamptz updated_at
    }
    REPRESENTATIVES {
        uuid id PK
        varchar identification_type_code FK
        varchar identification_number
        varchar full_name
        varchar phone
        varchar email
        timestamptz created_at
    }
    STUDENT_REPRESENTATIVES {
        uuid student_id PK, FK
        uuid representative_id PK, FK
        varchar relationship
        boolean is_primary
        timestamptz created_at
    }
    SCHOOL_YEARS {
        uuid id PK
        varchar name UK
        date start_date
        date end_date
        boolean active
    }
    GRADE_LEVELS {
        uuid id PK
        varchar code UK
        varchar name
        int display_order
        boolean active
    }
    CLASS_GROUPS {
        uuid id PK
        uuid school_year_id FK
        uuid grade_level_id FK
        varchar parallel
        varchar shift
    }
    ENROLLMENTS {
        uuid id PK
        uuid student_id FK
        uuid school_year_id FK
        uuid class_group_id FK
        varchar status
        date enrolled_on
        timestamptz created_at
    }
    DOCUMENTS {
        uuid id PK
        uuid student_id FK
        uuid uploaded_by FK
        varchar doc_type
        varchar original_file_name
        varchar storage_key UK
        varchar content_type
        bigint size_bytes
        varchar sha256
        timestamptz uploaded_at
    }
    CERTIFICATES {
        uuid id PK
        uuid student_id FK
        uuid issued_by FK
        varchar serial_number UK
        varchar cert_type
        jsonb data_snapshot
        varchar storage_key UK
        varchar sha256
        varchar status
        timestamptz issued_at
        timestamptz voided_at
        text void_reason
    }
    AUDIT_EVENTS {
        uuid id PK
        uuid user_id FK
        varchar action
        varchar entity_name
        uuid entity_id
        jsonb details
        timestamptz occurred_at
    }

    USERS ||--o{ USER_ROLES : tiene
    ROLES ||--o{ USER_ROLES : asignado
    ROLES ||--o{ ROLE_PERMISSIONS : concede
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : incluye

    IDENTIFICATION_TYPES ||--o{ STUDENTS : clasifica
    IDENTIFICATION_TYPES ||--o{ REPRESENTATIVES : clasifica
    STUDENTS ||--o{ STUDENT_REPRESENTATIVES : tiene
    REPRESENTATIVES ||--o{ STUDENT_REPRESENTATIVES : representa

    SCHOOL_YEARS ||--o{ CLASS_GROUPS : contiene
    GRADE_LEVELS ||--o{ CLASS_GROUPS : define
    STUDENTS ||--o{ ENROLLMENTS : registra
    SCHOOL_YEARS ||--o{ ENROLLMENTS : agrupa
    CLASS_GROUPS ||--o{ ENROLLMENTS : recibe

    STUDENTS ||--o{ DOCUMENTS : posee
    USERS ||--o{ DOCUMENTS : carga
    STUDENTS ||--o{ CERTIFICATES : recibe
    USERS ||--o{ CERTIFICATES : emite
    USERS ||--o{ AUDIT_EVENTS : realiza
~~~

## 2. Reglas de integridad y restricciones

### 2.1 Identidad y autorización
- `USERS.username` será único después de normalización (por ejemplo, eliminación de espacios externos y comparación sin distinguir mayúsculas).
- `ROLES.code` y `PERMISSIONS.code` serán únicos y estables; el nombre visible podrá cambiar sin afectar las referencias.
- `USER_ROLES` tendrá clave primaria compuesta (`user_id`, `role_id`) para impedir asignaciones duplicadas.
- `ROLE_PERMISSIONS` tendrá clave primaria compuesta (`role_id`, `permission_id`).
- Las cuentas desactivadas no podrán autenticarse. La eliminación de un rol o permiso en uso no se hará mediante cascadas destructivas.

### 2.2 Identificaciones y representantes
- `IDENTIFICATION_TYPES` será un catálogo inicial con códigos como `CEDULA_EC`, `PASSPORT` y `OTHER`. El catálogo podrá ampliarse sin cambiar el esquema de estudiantes.
- `STUDENTS` tendrá una restricción UNIQUE compuesta sobre (`identification_type_code`, `identification_number`). La misma regla se aplicará a `REPRESENTATIVES`.
- Los números se normalizarán antes de persistirse (como mínimo, quitar espacios externos y normalizar mayúsculas cuando corresponda). No se eliminarán caracteres que puedan ser significativos para el tipo de documento.
- La validación del dígito verificador de cédulas ecuatorianas, cuando aplique, se implementará en la capa de aplicación. La restricción UNIQUE de base de datos seguirá siendo obligatoria.
- `STUDENT_REPRESENTATIVES` tendrá clave primaria compuesta (`student_id`, `representative_id`).
- Se creará un índice único parcial sobre `student_id` para las filas donde `is_primary = TRUE`, de modo que cada estudiante tenga como máximo un representante principal. La aplicación verificará que exista uno antes de completar la primera matrícula, salvo excepción institucional autorizada.

### 2.3 Años, grupos y matrículas
- `SCHOOL_YEARS.start_date` deberá ser anterior a `end_date`.
- `GRADE_LEVELS.code` será único y permitirá identificar los grados sin depender de su nombre visible.
- `CLASS_GROUPS` tendrá una restricción UNIQUE sobre (`school_year_id`, `grade_level_id`, `parallel`, `shift`). Cada grupo pertenecerá a un único año lectivo.
- `CLASS_GROUPS` expondrá una clave UNIQUE compuesta (`id`, `school_year_id`) para que `ENROLLMENTS` pueda tener una FK compuesta sobre (`class_group_id`, `school_year_id`). Esto impide matricular al estudiante en un grupo de otro año lectivo.
- `ENROLLMENTS` tendrá UNIQUE (`student_id`, `school_year_id`) para impedir más de una matrícula por estudiante en el mismo año lectivo.
- Un traslado o cambio de grupo no deberá borrar la matrícula histórica sin dejar rastro; el cambio se validará y registrará en auditoría.

### 2.4 Archivos y certificados
- `DOCUMENTS.storage_key` será una clave interna generada por la aplicación, no una ruta pública ni una ruta absoluta del servidor.
- `DOCUMENTS.size_bytes` deberá ser mayor que cero; `sha256` almacenará la huella del contenido.
- `CERTIFICATES.serial_number` será único. `data_snapshot` y `storage_key` deberán conservar la información y el archivo exactos de la emisión.
- Un certificado emitido no se actualizará ni borrará mediante las operaciones ordinarias. La anulación registrará estado, fecha y motivo; una corrección producirá una nueva emisión.
- Las referencias a estudiantes, documentos y certificados históricos deberán utilizar restricciones que eviten borrados en cascada que destruyan trazabilidad.

### 2.5 Auditoría
- `AUDIT_EVENTS.user_id` podrá ser nulo únicamente para procesos internos sin usuario humano asociado; los eventos iniciados por una persona identificarán al usuario.
- `details` contendrá metadatos técnicos mínimos y no deberá incluir contraseñas, tokens, documentos completos ni datos personales innecesarios.
- Las funciones normales de la aplicación no ofrecerán actualización ni eliminación de eventos de auditoría.

## 3. Consideraciones de implementación

1. Los identificadores serán UUID. Los campos de fecha/hora de auditoría y creación usarán `timestamptz` y se almacenarán en UTC.
2. Las restricciones críticas se definirán en migraciones Flyway, no únicamente mediante anotaciones o validaciones del backend.
3. Los nombres y formatos admitidos para tipos de identificación, jornadas, grados y documentos se cargarán como datos iniciales controlados y documentados.
4. Los archivos se guardarán en almacenamiento privado; PostgreSQL conservará metadatos y claves internas.
5. Los datos reales de estudiantes no se versionarán ni se usarán como fixtures. Las pruebas utilizarán datos ficticios.
6. Los cambios de este modelo deberán reflejarse en una nueva migración Flyway; no se editarán migraciones ya aplicadas en ambientes compartidos.

## 4. Decisiones aún sujetas a validación institucional

- Catálogo definitivo de grados/niveles y jornadas.
- Tipos de identificación y procedimiento para estudiantes que todavía no tienen documento.
- Formatos y tamaño máximo de archivos.
- Matriz de permisos por rol.
- Datos exactos que aparecerán en cada certificado y su numeración institucional.
