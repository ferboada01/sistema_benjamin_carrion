CREATE TABLE students (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    identification_type VARCHAR(30) NOT NULL,
    identification_country CHAR(2) NOT NULL,
    identification_value VARCHAR(40) NOT NULL,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120) NOT NULL,
    birth_date DATE,
    email VARCHAR(254),
    phone VARCHAR(40),
    address TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_students_identification
        UNIQUE (identification_type, identification_country, identification_value),
    CONSTRAINT ck_students_identification_type_not_blank
        CHECK (length(btrim(identification_type)) > 0),
    CONSTRAINT ck_students_identification_value_not_blank
        CHECK (length(btrim(identification_value)) > 0),
    CONSTRAINT ck_students_names_not_blank
        CHECK (length(btrim(first_name)) > 0 AND length(btrim(last_name)) > 0)
);

CREATE TABLE representatives (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    identification_type VARCHAR(30),
    identification_country CHAR(2),
    identification_value VARCHAR(40),
    full_name VARCHAR(240) NOT NULL,
    phone VARCHAR(40),
    email VARCHAR(254),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_representatives_identification_complete
        CHECK (
            (identification_type IS NULL AND identification_country IS NULL AND identification_value IS NULL)
            OR
            (identification_type IS NOT NULL AND identification_country IS NOT NULL AND identification_value IS NOT NULL
                AND length(btrim(identification_type)) > 0 AND length(btrim(identification_value)) > 0)
        ),
    CONSTRAINT ck_representatives_full_name_not_blank
        CHECK (length(btrim(full_name)) > 0)
);

CREATE TABLE student_representatives (
    student_id UUID NOT NULL,
    representative_id UUID NOT NULL,
    relationship VARCHAR(80) NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_student_representatives PRIMARY KEY (student_id, representative_id),
    CONSTRAINT fk_student_representatives_student
        FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_representatives_representative
        FOREIGN KEY (representative_id) REFERENCES representatives (id),
    CONSTRAINT ck_student_representatives_relationship_not_blank
        CHECK (length(btrim(relationship)) > 0)
);

CREATE INDEX ix_student_representatives_representative
    ON student_representatives (representative_id);
