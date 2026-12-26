# DOCUMENTO 02 — REQUISITOS Y CAPACIDADES DEL SISTEMA
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.1  
**Estado:** Línea base revisada para iniciar codificación  
**Predecesor:** 01 — Visión, Alcance y Planificación Evolutiva  
**Actualización:** Precisa identificación, autorización, organización de grupos académicos, documentos y trazabilidad de certificados.

## 1. Requisitos funcionales (P0 — Primera versión)

### 1.1 Usuarios, identidad y acceso
- **REQ-ID-001:** El sistema deberá autenticar a los usuarios antes de permitir el acceso a funciones y datos privados.
- **REQ-ID-002:** El sistema deberá aplicar control de acceso basado en roles y permisos (RBAC). Un usuario podrá tener uno o más roles; los permisos se asignarán a los roles.
- **REQ-ID-003:** El sistema deberá permitir activar y desactivar cuentas. Una cuenta desactivada no podrá iniciar sesión.
- **REQ-ID-004:** Las contraseñas se almacenarán mediante un algoritmo adaptativo de hash seguro y nunca en texto plano ni mediante cifrado reversible.
- **REQ-ID-005:** El nombre de usuario deberá ser único y normalizarse antes de comprobar duplicados.
- **REQ-ID-006:** La primera versión incluirá, como mínimo, los roles Administración y Secretaría. Los permisos concretos de cada rol deberán quedar definidos antes de habilitar el sistema en producción.

### 1.2 Expediente estudiantil y representantes
- **REQ-EST-001:** El sistema deberá registrar, consultar y actualizar los datos personales básicos del estudiante: tipo y número de identificación, nombres, apellidos, fecha de nacimiento y datos de contacto disponibles.
- **REQ-EST-002:** El sistema deberá admitir distintos tipos de identificación, al menos cédula ecuatoriana, pasaporte y otro documento autorizado por la institución. El tipo no deberá quedar limitado a una cédula ecuatoriana.
- **REQ-EST-003:** La combinación de tipo y número de identificación deberá ser única para cada estudiante. La validación del formato de cada tipo se realizará en la aplicación y la unicidad también se protegerá en PostgreSQL.
- **REQ-EST-004:** El sistema deberá permitir asociar uno o más representantes legales a cada estudiante y asociar un representante con varios estudiantes.
- **REQ-EST-005:** La relación estudiante-representante deberá registrar el parentesco o tipo de relación y si el representante es el principal.
- **REQ-EST-006:** Un estudiante no podrá tener más de un representante principal. Antes de completar su primera matrícula deberá existir un representante principal, salvo que la institución documente y autorice una excepción.
- **REQ-EST-007:** El sistema deberá evitar asociaciones duplicadas entre el mismo estudiante y representante.

### 1.3 Años lectivos, grupos y matrículas
- **REQ-MAT-001:** El sistema deberá administrar años lectivos con nombre, fechas de inicio y fin y estado.
- **REQ-MAT-002:** El sistema deberá administrar un catálogo de grados o niveles académicos, independiente de los paralelos.
- **REQ-MAT-003:** Cada grupo académico deberá pertenecer a un año lectivo y definir grado o nivel, paralelo y jornada. Por tanto, un paralelo de un año lectivo no será reutilizado como si fuera el mismo grupo de otro año.
- **REQ-MAT-004:** El sistema deberá registrar la matrícula de un estudiante en un grupo académico concreto.
- **REQ-MAT-005:** En la primera versión no deberá existir más de una matrícula por estudiante y año lectivo. La base de datos deberá proteger esta regla.
- **REQ-MAT-006:** El sistema deberá conservar matrículas de años anteriores sin sobrescribirlas ni eliminarlas al crear un nuevo año lectivo.
- **REQ-MAT-007:** Los cambios de grupo o traslados dentro de un año lectivo deberán quedar trazados mediante auditoría. Si posteriormente se requiere un historial académico detallado de cada traslado, se incorporará como evolución específica.

### 1.4 Documentación digitalizada
- **REQ-DOC-001:** El sistema deberá permitir subir, asociar, consultar y descargar documentos del expediente de un estudiante (por ejemplo, cédulas, partidas y actas).
- **REQ-DOC-002:** Los archivos deberán almacenarse en un repositorio privado, fuera de las rutas públicas de la aplicación. No se expondrán mediante enlaces públicos permanentes.
- **REQ-DOC-003:** Cada documento deberá registrar metadatos suficientes para identificarlo y verificarlo: tipo documental, nombre original, clave interna de almacenamiento, formato, tamaño, huella SHA-256, fecha y usuario que lo cargó.
- **REQ-DOC-004:** La descarga deberá pasar por el backend, comprobar autenticación y permisos sobre el expediente y registrar la operación de auditoría.
- **REQ-DOC-005:** El sistema deberá validar extensión, tipo real de contenido y tamaño máximo permitido. Los límites y formatos admitidos deberán configurarse según la política de la institución; no se confiará únicamente en el nombre ni en el encabezado enviado por el navegador.

### 1.5 Emisión de certificados
- **REQ-CER-001:** El sistema deberá generar certificados (por ejemplo, matrícula y promoción) a partir de información académica vigente y autorizada.
- **REQ-CER-002:** Cada certificado deberá registrar un identificador o número único, tipo, fecha de emisión y usuario responsable.
- **REQ-CER-003:** El sistema deberá conservar una copia inmutable del documento emitido y una instantánea de los datos relevantes utilizados para generarlo.
- **REQ-CER-004:** Un certificado emitido no se editará ni se eliminará para corregir datos. De ser necesario, se anulará con motivo y se emitirá uno nuevo, conservando la trazabilidad del anterior.
- **REQ-CER-005:** Los archivos de certificados estarán sujetos a los mismos controles de almacenamiento y descarga privada que los documentos del expediente.

### 1.6 Auditoría
- **REQ-AUD-001:** El sistema deberá registrar las operaciones críticas: creación y modificación de expedientes, asociaciones de representantes, matrículas y traslados, carga y descarga de documentos, emisión y anulación de certificados y cambios relevantes de acceso.
- **REQ-AUD-002:** Cada evento deberá identificar, cuando corresponda, al usuario responsable, acción, entidad afectada, identificador de la entidad y fecha/hora.
- **REQ-AUD-003:** Los registros de auditoría no deberán ser modificables desde las funciones ordinarias de la aplicación.

## 2. Requisitos no funcionales

- **REQ-SEC-001 (Seguridad):** El backend deberá verificar permisos en cada operación protegida; ocultar un botón en la interfaz no será una medida de autorización suficiente.
- **REQ-SEC-002 (Protección de datos):** Los datos personales y archivos de estudiantes, especialmente de menores de edad, no deberán publicarse ni incluirse en el repositorio Git, registros técnicos o ambientes de demostración.
- **REQ-SEC-003 (Credenciales):** Los secretos y credenciales de conexión se suministrarán mediante variables de entorno o mecanismos equivalentes. No se versionará el archivo local `.env`.
- **REQ-INT-001 (Integridad):** Las relaciones y reglas críticas —unicidad de identificaciones, matrículas, asociaciones y representantes principales— deberán protegerse con restricciones de PostgreSQL además de validaciones de aplicación.
- **REQ-MNT-001 (Mantenibilidad):** El sistema deberá mantener límites claros entre módulos para que los cambios queden localizados.
- **REQ-BKP-001 (Respaldo):** La base de datos y los archivos privados deberán poder respaldarse y restaurarse de forma reproducible. La restauración deberá probarse antes de producción.
- **REQ-OBS-001 (Trazabilidad):** Las operaciones sensibles deberán poder relacionarse con el usuario y el momento en que ocurrieron sin registrar contraseñas, tokens ni contenido sensible innecesario.

## 3. Reglas de negocio y restricciones iniciales

1. Un estudiante tendrá como máximo una matrícula por año lectivo en la primera versión.
2. Cada grupo académico pertenecerá a un único año lectivo.
3. Un estudiante podrá tener varios representantes, pero como máximo uno marcado como principal.
4. El número de identificación se interpretará junto con su tipo; no se asumirá que todos los estudiantes tienen cédula ecuatoriana.
5. Los documentos y certificados serán privados. La posesión de una URL o de una clave de almacenamiento no otorgará acceso.
6. Los registros académicos e históricos no se eliminarán físicamente mediante operaciones ordinarias.
7. Los cambios de grupo, documentos, certificados y permisos relevantes deberán dejar trazabilidad.

## 4. Aspectos que deben concretarse con la institución antes de producción

- Matriz exacta de permisos para Administración, Secretaría y cualquier rol adicional.
- Catálogo oficial de grados/niveles, jornadas y tipos de documento.
- Formatos y tamaño máximo de archivos permitidos.
- Política de conservación, rectificación y eliminación de datos y documentos.
- Plantillas oficiales y reglas de numeración de certificados.
- Procedimiento institucional para estudiantes sin documento de identificación disponible y para excepciones a la regla de representante principal.
