CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    must_change_password BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_users_username_normalized ON users (lower(btrim(username)));

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    CONSTRAINT ck_roles_code_not_blank CHECK (length(btrim(code)) > 0),
    CONSTRAINT ck_roles_name_not_blank CHECK (length(btrim(name)) > 0)
);

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(240) NOT NULL,
    CONSTRAINT ck_permissions_code_not_blank CHECK (length(btrim(code)) > 0)
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    CONSTRAINT pk_role_permissions PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions (id)
);

CREATE TABLE audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    CONSTRAINT fk_audit_events_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    CONSTRAINT ck_audit_events_action_not_blank CHECK (length(btrim(action)) > 0),
    CONSTRAINT ck_audit_events_entity_type_not_blank CHECK (length(btrim(entity_type)) > 0)
);

CREATE INDEX ix_audit_events_occurred_at ON audit_events (occurred_at DESC);
CREATE INDEX ix_audit_events_actor_occurred_at ON audit_events (actor_user_id, occurred_at DESC);
CREATE INDEX ix_audit_events_entity ON audit_events (entity_type, entity_id, occurred_at DESC);

ALTER TABLE students
    ADD COLUMN archived_at TIMESTAMPTZ,
    ADD COLUMN archived_by_user_id UUID,
    ADD CONSTRAINT fk_students_archived_by
        FOREIGN KEY (archived_by_user_id) REFERENCES users (id),
    ADD CONSTRAINT ck_students_archive_actor_consistency
        CHECK ((archived_at IS NULL) = (archived_by_user_id IS NULL));

CREATE INDEX ix_students_active_name
    ON students (last_name, first_name)
    WHERE archived_at IS NULL;

CREATE INDEX ix_students_archived_at
    ON students (archived_at)
    WHERE archived_at IS NOT NULL;

INSERT INTO roles (code, name)
VALUES ('ADMINISTRADOR', 'Administrador');

INSERT INTO permissions (code, description) VALUES
    ('students.read', 'Consultar y buscar expedientes de estudiantes'),
    ('students.create', 'Registrar expedientes de estudiantes'),
    ('students.update', 'Actualizar expedientes de estudiantes'),
    ('students.archive', 'Archivar expedientes de estudiantes'),
    ('students.restore', 'Restaurar expedientes archivados'),
    ('representatives.read', 'Consultar representantes'),
    ('representatives.manage', 'Administrar representantes'),
    ('academic.manage', 'Administrar años lectivos, secciones y matrículas'),
    ('documents.manage', 'Administrar documentos estudiantiles'),
    ('certificates.issue', 'Emitir certificados'),
    ('audit.read', 'Consultar auditoría'),
    ('users.manage', 'Administrar cuentas y roles');

INSERT INTO role_permissions (role_id, permission_id)
SELECT roles.id, permissions.id
FROM roles CROSS JOIN permissions
WHERE roles.code = 'ADMINISTRADOR';
