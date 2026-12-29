# 02 — Requisitos y capacidades del sistema

**Versión:** 1.2  
**Estado:** MVP inicial acotado; requisitos de matrícula, documentos y certificados pendientes de validación funcional  
**Predecesor:** `01_vision_alcance.md`

## 1. Convenciones

Los requisitos describen resultados del sistema, no decisiones de implementación. `P0` indica necesario para la primera versión funcional; `P1` indica posterior. Todo requisito nuevo debe tener identificador estable, prioridad, estado, criterio de aceptación y dependencias conocidas. Los criterios que aún no se conocen se registran como preguntas abiertas, no se inventan.

Estados sugeridos: `Propuesto`, `Por validar`, `Aprobado`, `Implementado`, `Retirado`.

## 2. Requisitos funcionales iniciales

### 2.1 Identidad y acceso

- **REQ-ID-001 (P0):** El sistema deberá autenticar a los usuarios antes de permitir acceso a funciones protegidas.
- **REQ-ID-002 (P0):** El sistema deberá autorizar operaciones según roles y permisos configurados.
- **REQ-ID-003 (P0):** Las contraseñas se almacenarán mediante un algoritmo de hash adaptativo seguro; nunca en texto plano ni mediante cifrado reversible.
- **REQ-ID-004 (P0):** Un usuario inactivo no podrá iniciar sesión ni ejecutar operaciones protegidas.
- **REQ-ID-005 (P0):** En el primer arranque sin administrador, el sistema creará una cuenta `ADMINISTRADOR` solo si se suministran usuario y contraseña mediante configuración secreta; no existirán credenciales por defecto ni se registrará la contraseña en logs.
- **REQ-ID-006 (P0):** El rol `ADMINISTRADOR` tendrá todos los permisos de las funcionalidades habilitadas en la versión desplegada. La autorización se expresará por permisos para poder crear roles más limitados después.
- **REQ-ID-007 (P0):** El sistema permitirá iniciar y cerrar sesión y protegerá las operaciones de escritura contra solicitudes falsificadas desde navegador.
- **REQ-ID-008 (P0):** La cuenta creada con credenciales de bootstrap deberá cambiar esa contraseña antes de usar las funciones administrativas.
- **Pendiente:** definir alta, recuperación/cambio de contraseña, bloqueo por intentos, sesiones y matriz de permisos con la institución.

### 2.2 Estudiantes y representantes

- **REQ-EST-001 (P0):** Usuarios autorizados podrán registrar, consultar y actualizar datos básicos del estudiante.
- **REQ-EST-002 (P0):** Un estudiante podrá asociarse con uno o más representantes, registrando el tipo de relación y si es contacto principal cuando corresponda.
- **REQ-EST-003 (P0):** El sistema impedirá duplicar una identificación de estudiante dentro del tipo/país de identificación aplicable.
- **REQ-EST-004 (P0):** La consulta y modificación de datos personales requerirá autorización.
- **REQ-EST-005 (P0):** El administrador podrá archivar y restaurar expedientes. Archivar los excluirá de listados activos, pero conservará referencias académicas y auditoría.
- **REQ-EST-006 (P0):** El sistema permitirá buscar expedientes por identificación o nombre y distinguir registros activos de archivados.
- **Pendiente:** campos obligatorios, tipos de identificación aceptados, reglas de normalización, tratamiento de estudiantes sin identificación y política de corrección/baja.

### 2.3 Periodos y matrículas

- **REQ-MAT-001 (P0):** Usuarios autorizados podrán administrar años lectivos y la oferta de cursos, paralelos y turnos correspondiente.
- **REQ-MAT-002 (P0):** El sistema registrará una matrícula vinculando estudiante, año lectivo y una oferta académica vigente.
- **REQ-MAT-003 (P0):** El sistema conservará las matrículas de años anteriores y no las sobrescribirá al crear una matrícula nueva.
- **REQ-MAT-004 (P0):** El sistema evitará más de una matrícula vigente para el mismo estudiante y año lectivo.
- **Pendiente:** estados permitidos, traslados, anulaciones, repetición, cupos, fechas y reglas para años lectivos simultáneamente activos.

### 2.4 Documentos

- **REQ-DOC-001 (P1):** Usuarios autorizados podrán asociar, consultar y descargar documentos del expediente estudiantil.
- **REQ-DOC-002 (P1):** El acceso a cada archivo requerirá autenticación y autorización; no se expondrán rutas públicas de almacenamiento.
- **REQ-DOC-003 (P1):** El sistema registrará metadatos mínimos, fecha de carga y usuario responsable.
- **Pendiente:** tipos y formatos permitidos, tamaño máximo, retención, reemplazo/versionado, antivirus y almacenamiento de producción.

### 2.5 Certificados

- **REQ-CER-001 (P1):** Usuarios autorizados podrán generar los tipos de certificados aprobados por la institución usando datos del sistema.
- **REQ-CER-002 (P1):** Cada emisión registrará tipo, fecha/hora, usuario emisor y la referencia al estudiante.
- **Pendiente:** plantillas oficiales, contenido, firma/sello, numeración, validez, reimpresión y conservación del artefacto emitido.

### 2.6 Auditoría

- **REQ-AUD-001 (P0):** El sistema registrará actor, acción, entidad afectada y fecha/hora para operaciones críticas sobre expedientes, matrículas, documentos y certificados.
- **REQ-AUD-002 (P0):** Los usuarios normales no podrán alterar ni eliminar eventos de auditoría mediante las funciones de negocio.
- **REQ-AUD-003 (P0):** Las operaciones del administrador que creen, modifiquen, archiven o restauren estudiantes y matrículas registrarán actor, acción, entidad y fecha/hora.
- **Pendiente:** retención, consulta autorizada, detalle antes/después y mecanismo de protección/archivo.

## 3. Requisitos no funcionales

- **REQ-SEC-001 (P0):** Aplicar mínimo privilegio y proteger datos personales y documentos en tránsito, en reposo y en copias de respaldo según el entorno.
- **REQ-INT-001 (P0):** Las relaciones y reglas de unicidad críticas se respaldarán con claves foráneas, restricciones y transacciones en PostgreSQL.
- **REQ-MNT-001 (P0):** El código se organizará por módulos de negocio con dependencias explícitas y responsabilidades separadas.
- **REQ-DB-001 (P0):** Todo cambio de esquema se realizará con migraciones Flyway versionadas; no se usarán cambios automáticos de esquema en producción.
- **REQ-BKP-001 (P0):** Se documentará un procedimiento reproducible de respaldo y restauración de base de datos y archivos.
- **REQ-OBS-001 (P0):** La aplicación registrará errores y eventos operativos sin incluir contraseñas, tokens ni contenido sensible innecesario.
- **REQ-TEST-001 (P0):** Las reglas críticas tendrán pruebas unitarias y de integración; las restricciones de persistencia se verificarán contra PostgreSQL.
- **Pendiente:** metas cuantificables de disponibilidad, rendimiento, recuperación, retención y concurrencia requieren definición institucional.

## 4. Preguntas antes de producción

1. ¿Qué roles y acciones concretas necesita cada perfil?
2. ¿Qué datos del estudiante son obligatorios y qué identificaciones se admiten?
3. ¿Qué estados y excepciones existen en matrícula y año lectivo?
4. ¿Qué formatos de documentos y certificados son oficiales?
5. ¿Quién puede consultar auditoría y cuánto tiempo debe conservarse?
6. ¿Qué infraestructura, política de respaldo y objetivos de recuperación tendrá producción?

## 5. Entrega por versiones

- **MVP:** cuenta inicial de administrador, autenticación, gestión de estudiantes, búsqueda, archivo/restauración y auditoría básica.
- **Siguiente incremento:** representantes, años lectivos, secciones y matrículas con historial.
- **Incrementos posteriores:** documentos y certificados, una vez validados almacenamiento, formatos, permisos y conservación.
