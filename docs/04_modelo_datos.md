# DOCUMENTO 04 — MODELO DE DATOS INICIAL (MINIMO)
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.0  
**Estado:** Modelo base evolutivo (sujeto a ajustes con Flyway)

~~~mermaid
erDiagram
    USERS {
        uuid id PK
        varchar username UK
        varchar password_hash
        varchar role
        boolean active
        timestamp created_at
    }
    STUDENTS {
        uuid id PK
        varchar identification UK
        varchar first_name
        varchar last_name
        date birth_date
        varchar email
        varchar phone
        text address
        timestamp created_at
    }
    REPRESENTATIVES {
        uuid id PK
        varchar identification UK
        varchar full_name
        varchar phone
        varchar email
    }
    STUDENT_REPRESENTATIVES {
        uuid student_id PK, FK
        uuid representative_id PK, FK
        varchar relationship
        boolean is_primary
    }
    SCHOOL_YEARS {
        uuid id PK
        varchar name UK
        date start_date
        date end_date
        boolean active
    }
    COURSES {
        uuid id PK
        varchar grade
        varchar parallel
        varchar shift
    }
    ENROLLMENTS {
        uuid id PK
        uuid student_id FK
        uuid school_year_id FK
        uuid course_id FK
        varchar status
        timestamp enrolled_at
    }
    DOCUMENTS {
        uuid id PK
        uuid student_id FK
        varchar doc_type
        varchar file_name
        varchar storage_path
        timestamp uploaded_at
    }
    CERTIFICATES {
        uuid id PK
        uuid student_id FK
        uuid issued_by FK
        varchar cert_type
        timestamp issued_at
    }
    AUDIT_EVENTS {
        uuid id PK
        uuid user_id FK
        varchar action
        varchar entity_name
        uuid entity_id
        timestamp occurred_at
    }

    USERS ||--o{ AUDIT_EVENTS : realiza
    USERS ||--o{ CERTIFICATES : emite
    STUDENTS ||--o{ STUDENT_REPRESENTATIVES : tiene
    REPRESENTATIVES ||--o{ STUDENT_REPRESENTATIVES : representa
    STUDENTS ||--o{ ENROLLMENTS : registra
    SCHOOL_YEARS ||--o{ ENROLLMENTS : agrupa
    COURSES ||--o{ ENROLLMENTS : asigna
    STUDENTS ||--o{ DOCUMENTS : posee
    STUDENTS ||--o{ CERTIFICATES : recibe
~~~
