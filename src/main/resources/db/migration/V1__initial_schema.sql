-- =============================================================================
-- V1 - Esquema inicial del Sistema de Gestión Académica y Expedientes
-- PostgreSQL 16+
--
-- Esta migración establece tablas, claves, restricciones e índices iniciales.
-- No inserta usuarios ni contraseñas por defecto. La cuenta administradora
-- inicial deberá crearse mediante un procedimiento de bootstrap seguro.
--
-- Convenciones:
--   * UUID generados por PostgreSQL.
--   * Fechas y horas almacenadas con zona horaria (timestamptz).
--   * Restricciones críticas aplicadas en la base de datos.
--   * No se eliminan físicamente datos académicos históricos desde la app.
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1. Identidad, roles y permisos
-- ---------------------------------------------------------------------------

CREATE TABLE users (
    id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    username        varchar(80) NOT NULL,
    password_hash   varchar(255) NOT NULL,
    active          boolean NOT NULL DEFAULT true,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT ck_users_username_not_blank
        CHECK (btrim(username) <> ''),
    CONSTRAINT ck_users_password_hash_not_blank
        CHECK (btrim(password_hash) <> '')
);

-- Evita duplicados aunque el usuario escriba el nombre con distinta
-- combinación de mayúsculas/minúsculas o espacios externos.
CREATE UNIQUE INDEX uq_users_username_normalized
    ON users (lower(btrim(username)));

CREATE TABLE roles (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code        varchar(50) NOT NULL,
    name        varchar(100) NOT NULL,
    description varchar(255),
    active      boolean NOT NULL DEFAULT true,
    created_at  timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT uq_roles_code UNIQUE (code),
    CONSTRAINT ck_roles_code_not_blank CHECK (btrim(code) <> ''),
    CONSTRAINT ck_roles_name_not_blank CHECK (btrim(name) <> '')
);

CREATE TABLE permissions (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code        varchar(100) NOT NULL,
    description varchar(255) NOT NULL,

    CONSTRAINT uq_permissions_code UNIQUE (code),
    CONSTRAINT ck_permissions_code_not_blank CHECK (btrim(code) <> ''),
    CONSTRAINT ck_permissions_description_not_blank
        CHECK (btrim(description) <> '')
);

CREATE TABLE user_roles (
    user_id     uuid NOT NULL,
    role_id     uuid NOT NULL,
    assigned_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE role_permissions (
    role_id       uuid NOT NULL,
    permission_id uuid NOT NULL,

    CONSTRAINT pk_role_permissions PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id) REFERENCES permissions (id) ON DELETE RESTRICT
);

-- ---------------------------------------------------------------------------
-- 2. Catálogo de tipos de identificación
-- ---------------------------------------------------------------------------

CREATE TABLE identification_types (
    code   varchar(30) PRIMARY KEY,
    name   varchar(100) NOT NULL,
    active boolean NOT NULL DEFAULT true,

    CONSTRAINT ck_identification_types_code_not_blank
        CHECK (btrim(code) <> ''),
    CONSTRAINT ck_identification_types_name_not_blank
        CHECK (btrim(name) <> '')
);

INSERT INTO identification_types (code, name) VALUES
    ('CEDULA_EC', 'Cédula ecuatoriana'),
    ('PASSPORT',  'Pasaporte'),
    ('OTHER',     'Otro documento');

-- ---------------------------------------------------------------------------
-- 3. Estudiantes, representantes y relación entre ambos
-- ---------------------------------------------------------------------------

CREATE TABLE students (
    id                       uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    identification_type_code varchar(30) NOT NULL,
    identification_number    varchar(40) NOT NULL,
    first_name               varchar(120) NOT NULL,
    last_name                varchar(120) NOT NULL,
    birth_date               date NOT NULL,
    email                    varchar(254),
    phone                    varchar(30),
    address                  text,
    created_at               timestamptz NOT NULL DEFAULT now(),
    updated_at               timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_students_identification_type
        FOREIGN KEY (identification_type_code)
        REFERENCES identification_types (code) ON DELETE RESTRICT,
    CONSTRAINT ck_students_identification_not_blank
        CHECK (btrim(identification_number) <> ''),
    CONSTRAINT ck_students_first_name_not_blank
        CHECK (btrim(first_name) <> ''),
    CONSTRAINT ck_students_last_name_not_blank
        CHECK (btrim(last_name) <> '')
);

-- La aplicación también debe normalizar el identificador antes de persistirlo
-- y validar el formato según identification_type_code.
CREATE UNIQUE INDEX uq_students_identification
    ON students (
        identification_type_code,
        upper(btrim(identification_number))
    );

CREATE INDEX ix_students_last_name_first_name
    ON students (lower(last_name), lower(first_name));

CREATE TABLE representatives (
    id                       uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    identification_type_code varchar(30) NOT NULL,
    identification_number    varchar(40) NOT NULL,
    full_name                varchar(200) NOT NULL,
    phone                    varchar(30),
    email                    varchar(254),
    created_at               timestamptz NOT NULL DEFAULT now(),
    updated_at               timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_representatives_identification_type
        FOREIGN KEY (identification_type_code)
        REFERENCES identification_types (code) ON DELETE RESTRICT,
    CONSTRAINT ck_representatives_identification_not_blank
        CHECK (btrim(identification_number) <> ''),
    CONSTRAINT ck_representatives_full_name_not_blank
        CHECK (btrim(full_name) <> '')
);

CREATE UNIQUE INDEX uq_representatives_identification
    ON representatives (
        identification_type_code,
        upper(btrim(identification_number))
    );

CREATE TABLE student_representatives (
    student_id       uuid NOT NULL,
    representative_id uuid NOT NULL,
    relationship     varchar(50) NOT NULL,
    is_primary       boolean NOT NULL DEFAULT false,
    created_at       timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT pk_student_representatives
        PRIMARY KEY (student_id, representative_id),
    CONSTRAINT fk_student_representatives_student
        FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE RESTRICT,
    CONSTRAINT fk_student_representatives_representative
        FOREIGN KEY (representative_id) REFERENCES representatives (id) ON DELETE RESTRICT,
    CONSTRAINT ck_student_representatives_relationship_not_blank
        CHECK (btrim(relationship) <> '')
);

-- Un estudiante puede tener varios representantes, pero como máximo uno
-- marcado como principal. La existencia de uno antes de matricular se
-- validará en el caso de uso de matrícula.
CREATE UNIQUE INDEX uq_student_one_primary_representative
    ON student_representatives (student_id)
    WHERE is_primary = true;

CREATE INDEX ix_student_representatives_representative
    ON student_representatives (representative_id);

-- ---------------------------------------------------------------------------
-- 4. Estructura académica: años, grados, grupos y matrículas
-- ---------------------------------------------------------------------------

CREATE TABLE school_years (
    id         uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name       varchar(30) NOT NULL,
    start_date date NOT NULL,
    end_date   date NOT NULL,
    active     boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT uq_school_years_name UNIQUE (name),
    CONSTRAINT ck_school_years_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT ck_school_years_date_range CHECK (start_date < end_date)
);

CREATE TABLE grade_levels (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code          varchar(30) NOT NULL,
    name          varchar(100) NOT NULL,
    display_order smallint NOT NULL,
    active        boolean NOT NULL DEFAULT true,

    CONSTRAINT uq_grade_levels_code UNIQUE (code),
    CONSTRAINT ck_grade_levels_code_not_blank CHECK (btrim(code) <> ''),
    CONSTRAINT ck_grade_levels_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT ck_grade_levels_display_order CHECK (display_order >= 0)
);

CREATE TABLE class_groups (
    id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    school_year_id uuid NOT NULL,
    grade_level_id uuid NOT NULL,
    parallel       varchar(10) NOT NULL,
    shift          varchar(20) NOT NULL,
    created_at     timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_class_groups_school_year
        FOREIGN KEY (school_year_id) REFERENCES school_years (id) ON DELETE RESTRICT,
    CONSTRAINT fk_class_groups_grade_level
        FOREIGN KEY (grade_level_id) REFERENCES grade_levels (id) ON DELETE RESTRICT,
    CONSTRAINT ck_class_groups_parallel_not_blank CHECK (btrim(parallel) <> ''),
    CONSTRAINT ck_class_groups_shift_not_blank CHECK (btrim(shift) <> ''),
    CONSTRAINT uq_class_groups_year_grade_parallel_shift
        UNIQUE (school_year_id, grade_level_id, parallel, shift),
    -- Esta clave compuesta permite comprobar en ENROLLMENTS que el grupo
    -- pertenece exactamente al mismo año lectivo de la matrícula.
    CONSTRAINT uq_class_groups_id_school_year UNIQUE (id, school_year_id)
);

CREATE INDEX ix_class_groups_year
    ON class_groups (school_year_id);

CREATE TABLE enrollments (
    id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id     uuid NOT NULL,
    school_year_id uuid NOT NULL,
    class_group_id uuid NOT NULL,
    status         varchar(20) NOT NULL DEFAULT 'ACTIVE',
    enrolled_on    date NOT NULL DEFAULT current_date,
    created_at     timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE RESTRICT,
    CONSTRAINT fk_enrollments_school_year
        FOREIGN KEY (school_year_id) REFERENCES school_years (id) ON DELETE RESTRICT,
    CONSTRAINT fk_enrollments_class_group_year
        FOREIGN KEY (class_group_id, school_year_id)
        REFERENCES class_groups (id, school_year_id) ON DELETE RESTRICT,
    CONSTRAINT ck_enrollments_status
        CHECK (status IN ('ACTIVE', 'WITHDRAWN', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT uq_enrollments_student_school_year
        UNIQUE (student_id, school_year_id)
);

CREATE INDEX ix_enrollments_class_group
    ON enrollments (class_group_id);

-- ---------------------------------------------------------------------------
-- 5. Documentos privados del expediente
-- ---------------------------------------------------------------------------

CREATE TABLE documents (
    id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id         uuid NOT NULL,
    uploaded_by        uuid NOT NULL,
    doc_type           varchar(50) NOT NULL,
    original_file_name varchar(255) NOT NULL,
    storage_key        varchar(512) NOT NULL,
    content_type       varchar(120) NOT NULL,
    size_bytes         bigint NOT NULL,
    sha256             char(64) NOT NULL,
    uploaded_at        timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_documents_student
        FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE RESTRICT,
    CONSTRAINT fk_documents_uploaded_by
        FOREIGN KEY (uploaded_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT uq_documents_storage_key UNIQUE (storage_key),
    CONSTRAINT ck_documents_doc_type_not_blank CHECK (btrim(doc_type) <> ''),
    CONSTRAINT ck_documents_original_file_name_not_blank
        CHECK (btrim(original_file_name) <> ''),
    CONSTRAINT ck_documents_storage_key_not_blank CHECK (btrim(storage_key) <> ''),
    CONSTRAINT ck_documents_content_type_not_blank CHECK (btrim(content_type) <> ''),
    CONSTRAINT ck_documents_size_positive CHECK (size_bytes > 0),
    CONSTRAINT ck_documents_sha256_format CHECK (sha256 ~ '^[0-9a-fA-F]{64}$')
);

CREATE INDEX ix_documents_student_uploaded_at
    ON documents (student_id, uploaded_at DESC);

-- ---------------------------------------------------------------------------
-- 6. Certificados emitidos y trazabilidad
-- ---------------------------------------------------------------------------

CREATE TABLE certificates (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id    uuid NOT NULL,
    issued_by     uuid NOT NULL,
    serial_number varchar(80) NOT NULL,
    cert_type     varchar(50) NOT NULL,
    data_snapshot jsonb NOT NULL,
    storage_key   varchar(512) NOT NULL,
    sha256        char(64) NOT NULL,
    status        varchar(10) NOT NULL DEFAULT 'ISSUED',
    issued_at     timestamptz NOT NULL DEFAULT now(),
    voided_at     timestamptz,
    void_reason   text,

    CONSTRAINT fk_certificates_student
        FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE RESTRICT,
    CONSTRAINT fk_certificates_issued_by
        FOREIGN KEY (issued_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT uq_certificates_serial_number UNIQUE (serial_number),
    CONSTRAINT uq_certificates_storage_key UNIQUE (storage_key),
    CONSTRAINT ck_certificates_serial_not_blank CHECK (btrim(serial_number) <> ''),
    CONSTRAINT ck_certificates_type_not_blank CHECK (btrim(cert_type) <> ''),
    CONSTRAINT ck_certificates_storage_key_not_blank CHECK (btrim(storage_key) <> ''),
    CONSTRAINT ck_certificates_sha256_format CHECK (sha256 ~ '^[0-9a-fA-F]{64}$'),
    CONSTRAINT ck_certificates_snapshot_object
        CHECK (jsonb_typeof(data_snapshot) = 'object'),
    CONSTRAINT ck_certificates_status
        CHECK (
            (status = 'ISSUED' AND voided_at IS NULL AND void_reason IS NULL)
            OR
            (
                status = 'VOIDED'
                AND voided_at IS NOT NULL
                AND void_reason IS NOT NULL
                AND btrim(void_reason) <> ''
            )
        )
);

CREATE INDEX ix_certificates_student_issued_at
    ON certificates (student_id, issued_at DESC);

-- Los certificados se insertan como emitidos y solo pueden pasar una vez
-- de ISSUED a VOIDED. No se permite modificar la instantánea ni el archivo
-- final después de la emisión ni borrar el registro.
CREATE FUNCTION protect_issued_certificates()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        RAISE EXCEPTION 'Los certificados emitidos no pueden eliminarse';
    END IF;

    IF TG_OP = 'INSERT' THEN
        IF NEW.status <> 'ISSUED' THEN
            RAISE EXCEPTION 'Un certificado debe crearse inicialmente como ISSUED';
        END IF;
        RETURN NEW;
    END IF;

    IF OLD.status <> 'ISSUED' OR NEW.status <> 'VOIDED' THEN
        RAISE EXCEPTION 'Solo se permite anular un certificado emitido una vez';
    END IF;

    IF (to_jsonb(NEW) - 'status' - 'voided_at' - 'void_reason')
       IS DISTINCT FROM
       (to_jsonb(OLD) - 'status' - 'voided_at' - 'void_reason') THEN
        RAISE EXCEPTION 'Los datos y el archivo de un certificado emitido son inmutables';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_protect_issued_certificates
    BEFORE INSERT OR UPDATE OR DELETE ON certificates
    FOR EACH ROW
    EXECUTE FUNCTION protect_issued_certificates();

-- ---------------------------------------------------------------------------
-- 7. Auditoría
-- ---------------------------------------------------------------------------

CREATE TABLE audit_events (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     uuid,
    action      varchar(80) NOT NULL,
    entity_name varchar(100) NOT NULL,
    entity_id   uuid,
    details     jsonb NOT NULL DEFAULT '{}'::jsonb,
    occurred_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_audit_events_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_audit_events_action_not_blank CHECK (btrim(action) <> ''),
    CONSTRAINT ck_audit_events_entity_name_not_blank
        CHECK (btrim(entity_name) <> ''),
    CONSTRAINT ck_audit_events_details_object
        CHECK (jsonb_typeof(details) = 'object')
);

CREATE INDEX ix_audit_events_occurred_at
    ON audit_events (occurred_at DESC);

CREATE INDEX ix_audit_events_entity
    ON audit_events (entity_name, entity_id, occurred_at DESC);

-- La aplicación no podrá editar ni borrar eventos de auditoría. La cuenta
-- operativa de PostgreSQL tampoco deberá ser propietaria de estas tablas.
CREATE FUNCTION prevent_audit_event_mutation()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'Los eventos de auditoría son de solo inserción';
END;
$$;

CREATE TRIGGER trg_prevent_audit_event_mutation
    BEFORE UPDATE OR DELETE ON audit_events
    FOR EACH ROW
    EXECUTE FUNCTION prevent_audit_event_mutation();

-- ---------------------------------------------------------------------------
-- 8. Catálogos iniciales de roles y permisos
-- ---------------------------------------------------------------------------

INSERT INTO roles (code, name, description) VALUES
    ('ADMINISTRACION', 'Administración', 'Rol administrativo del sistema'),
    ('SECRETARIA', 'Secretaría', 'Rol operativo de secretaría');

INSERT INTO permissions (code, description) VALUES
    ('users.read', 'Consultar usuarios'),
    ('users.manage', 'Crear, actualizar, activar y desactivar usuarios'),
    ('roles.manage', 'Administrar roles y asignaciones de permisos'),
    ('students.read', 'Consultar expedientes estudiantiles'),
    ('students.create', 'Registrar estudiantes y representantes'),
    ('students.update', 'Actualizar expedientes y asociaciones'),
    ('academic.read', 'Consultar años lectivos, grupos y matrículas'),
    ('academic.manage', 'Administrar años lectivos, grupos y matrículas'),
    ('documents.upload', 'Cargar documentos en expedientes'),
    ('documents.read', 'Consultar metadatos de documentos'),
    ('documents.download', 'Descargar documentos autorizados'),
    ('certificates.issue', 'Emitir certificados'),
    ('certificates.void', 'Anular certificados con justificación'),
    ('audit.read', 'Consultar registros de auditoría');

-- No se asignan permisos automáticamente a ADMINISTRACION ni SECRETARIA:
-- la matriz definitiva debe aprobarla la institución antes de activar
-- usuarios reales o desplegar en producción.
