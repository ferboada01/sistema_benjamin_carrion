# DOCUMENTO 02 — REQUISITOS Y CAPACIDADES DEL SISTEMA
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.0  
**Estado:** Línea base de requisitos  
**Predecesor:** 01 — Visión, Alcance y Planificación Evolutiva  

## 1. Requisitos funcionales (P0 — Primera versión)

### 1.1 Usuarios, identidad y acceso
- **REQ-ID-001:** El sistema deberá autenticar usuarios de forma segura antes de permitir el acceso a cualquier recurso.
- **REQ-ID-002:** El sistema deberá controlar permisos por rol (ej. Administración, Secretaría).
- **REQ-ID-003:** Las contraseñas deberán almacenarse cifradas (hash seguro), nunca en texto plano.

### 1.2 Expediente estudiantil y representantes
- **REQ-EST-001:** El sistema deberá registrar, consultar y actualizar los datos básicos del estudiante (cédula, nombres, fecha de nacimiento, contacto).
- **REQ-EST-002:** El sistema deberá asociar uno o más representantes legales a cada estudiante.
- **REQ-EST-003:** El sistema no deberá permitir duplicar un estudiante con el mismo número de identificación.

### 1.3 Años lectivos y matrículas
- **REQ-MAT-001:** El sistema deberá administrar años lectivos, cursos y paralelos.
- **REQ-MAT-002:** El sistema deberá registrar la matrícula de un estudiante en un curso, paralelo y año lectivo específico.
- **REQ-MAT-003:** El sistema deberá conservar el historial de matrículas de años anteriores sin sobrescribirlo.

### 1.4 Documentación digitalizada
- **REQ-DOC-001:** El sistema deberá permitir subir, asociar y descargar documentos del expediente de un estudiante (ej. cédula, partida, actas).
- **REQ-DOC-002:** El acceso a los documentos deberá estar restringido únicamente a usuarios autenticados y autorizados.

### 1.5 Emisión de certificados
- **REQ-CER-001:** El sistema deberá generar certificados (ej. matrícula, promoción) a partir de los datos vigentes del expediente.
- **REQ-CER-002:** Cada certificado emitido deberá registrar fecha, tipo y usuario que lo generó.

### 1.6 Auditoría
- **REQ-AUD-001:** El sistema deberá registrar quién realizó operaciones críticas (creación/edición de expedientes, matrículas, carga de documentos y emisión de certificados).

## 2. Requisitos no funcionales
- **REQ-SEC-001 (Seguridad):** Protección contra accesos no autorizados y resguardo de datos personales.
- **REQ-INT-001 (Integridad):** Ninguna matrícula ni documento podrá existir sin estar asociado a un estudiante válido.
- **REQ-MNT-001 (Mantenibilidad):** Separación clara en módulos para que los cambios queden localizados.
- **REQ-BKP-001 (Respaldo):** La base de datos y los archivos deberán poder respaldarse y restaurarse de forma reproducible.
