# 03 — Arquitectura y diseño técnico

**Versión:** 1.2  
**Estado:** Arquitectura del MVP inicial en implementación  
**Predecesores:** `01_vision_alcance.md`, `02_requisitos.md`

## 1. Decisiones vigentes

| Tema | Decisión | Motivo / límite |
|---|---|---|
| Estilo | Monolito modular | Un despliegue sencillo para el alcance actual, con límites internos explícitos. No se justifican microservicios todavía. |
| Lenguaje | Java 21 | Plataforma objetivo definida para el proyecto. |
| Framework | Spring Boot 4.2.0 y Spring Modulith 2.2.0 | Versiones estables fijadas al iniciar el proyecto; ambas líneas son compatibles con Java 21. |
| Persistencia | PostgreSQL 16 | Base relacional transaccional con claves, restricciones e índices. |
| Esquema | Flyway | Historial reproducible de cambios. Las migraciones desplegadas no se editan; se agrega una nueva. |
| Construcción | Maven | `pom.xml` fija Java 21 y gestiona dependencias por el parent de Spring Boot. La incorporación del Maven Wrapper queda pendiente del entorno de desarrollo. |
| Interfaz inicial | Aplicación web interna renderizada por servidor | Spring MVC + Thymeleaf y sesión de Spring Security. Permite entregar el flujo administrativo con un solo despliegue; las mutaciones de navegador conservan CSRF habilitado. |

## 2. Estructura modular

Los paquetes de primer nivel representan módulos de negocio. Cada módulo expone una API interna pequeña; otros módulos no acceden a sus repositorios ni tablas mediante clases internas.

- **identity:** cuentas, credenciales, roles y autorización.
- **students:** expediente, identificación y representantes.
- **academic:** años lectivos, oferta académica y matrículas.
- **documents:** metadatos y casos de uso para guardar/recuperar documentos.
- **certificates:** emisión, registro e historial de certificados.
- **audit:** registro y consulta autorizada de eventos críticos.

No se crean módulos vacíos por anticipado. Los módulos se incorporan cuando el primer caso de uso los necesita.

## 3. Capas y dependencias

Dentro de un módulo se usarán paquetes según necesidad, por ejemplo `api` (o adaptador de entrada), `application`, `domain` e `infrastructure`:

- **api:** controladores, DTO de entrada/salida, validación de formato y traducción de errores HTTP. No contiene reglas centrales de negocio.
- **application:** casos de uso, coordinación de transacciones y puertos que necesita el dominio/aplicación.
- **domain:** entidades/agregados, objetos de valor, políticas y reglas de negocio. No depende de Spring, HTTP ni PostgreSQL.
- **infrastructure:** adaptadores de persistencia, seguridad, almacenamiento de archivos y servicios externos.

Dirección de dependencias: `api -> application -> domain`; `infrastructure -> puertos de application/domain`. El dominio no conoce infraestructura. La ubicación exacta puede ser más simple en casos pequeños, pero no se deben mezclar responsabilidades solo por seguir una plantilla.

## 4. Reglas de diseño orientado a objetos

- Modelar invariantes cerca de los objetos que las protegen; evitar modelos anémicos con reglas críticas solo en controladores.
- Usar agregados y límites transaccionales pequeños. No cargar grafos completos de entidades para resolver consultas.
- Preferir tipos explícitos y objetos de valor para conceptos con formato/reglas propios (por ejemplo, identificación), cuando el requisito esté confirmado.
- Mantener entidades persistentes fuera de los contratos HTTP; usar DTO y mapeo explícito.
- Usar interfaces/puertos donde haya una frontera real, no crear abstracciones especulativas para cada clase.
- No usar lógica duplicada para restricciones que también pueden garantizarse en PostgreSQL.

## 5. Límites de módulos y transacciones

Las escrituras de un caso de uso deben ser transaccionales y validar relaciones entre módulos mediante sus APIs públicas o claves/consultas controladas. No se habilitarán escrituras distribuidas ni se compartirán objetos internos. Los eventos de dominio podrán desacoplar efectos posteriores cuando exista una necesidad concreta; inicialmente no se introduce mensajería externa.

Spring Modulith verificará dependencias permitidas y puede documentar el mapa de módulos. Las pruebas de límites acompañarán la estructura conforme se implementen los módulos.

## 6. Datos, archivos y seguridad

- PostgreSQL es la fuente de verdad para entidades de negocio y metadatos.
- La aplicación autentica con formulario y sesión; las contraseñas se procesan con un `PasswordEncoder` adaptativo y no se registran en logs. CSRF se conserva para formularios.
- El primer administrador se crea una sola vez a partir de `BOOTSTRAP_ADMIN_USERNAME` y `BOOTSTRAP_ADMIN_PASSWORD` del entorno. Si no existe administrador y falta la configuración, el arranque falla. La cuenta debe cambiar la contraseña inicial.
- El rol `ADMINISTRADOR` recibe el catálogo de permisos vigente. Los controladores verifican permisos de acción para que luego se agreguen perfiles restringidos.
- Los archivos se guardan fuera de la base de datos, en almacenamiento privado. En la base se guarda una clave opaca, metadatos y huella cuando el flujo lo requiera. La aplicación autoriza cada descarga.
- No se aceptan rutas de archivo del cliente como destino de almacenamiento. Se validan tipo real, tamaño y nombre; nombres originales no se usan como clave.
- Contraseñas se guardan con hash adaptativo (por ejemplo, Argon2id o bcrypt configurado adecuadamente); no se cifran para poder recuperarlas.
- Secretos y credenciales se suministran por entorno/gestor de secretos, nunca se versionan. `.env` local debe permanecer ignorado.
- Fechas de eventos se almacenan como instante con zona (PostgreSQL `timestamptz`) y se presentan en la zona institucional configurada.
- Logs y auditoría no deben registrar contraseñas, tokens ni contenido de documentos.

## 7. Pruebas y calidad

- **Unitarias:** reglas de dominio y casos de uso, rápidas y sin infraestructura.
- **Integración:** persistencia, migraciones y restricciones usando PostgreSQL (preferentemente la misma versión mayor que desarrollo/producción).
- **Arquitectura:** límites de módulos y ausencia de dependencias prohibidas.
- **API:** autorización, validación y contratos de endpoints relevantes.

Las pruebas se agregan con cada caso de uso y priorizan reglas de negocio e integridad. No se usa H2 para afirmar compatibilidad de SQL PostgreSQL.

## 8. Operación local inicial

Docker Compose ejecuta PostgreSQL para desarrollo local. La aplicación debe tener configuración por perfiles, comprobación de conexión y migraciones al arrancar en desarrollo. Compose debe declarar persistencia, healthcheck y credenciales solo por variables de entorno. El puerto externo local `5433` evita colisión con una instalación PostgreSQL local.

## 9. Primer incremento vertical propuesto

La base ya cubre proyecto Spring Boot, configuración, health endpoint, PostgreSQL, healthcheck, migraciones, autenticación inicial y un flujo CRUD de estudiantes con archivo/restauración y auditoría.

1. Agregar representantes y su asociación con expedientes.
2. Validar con la institución oferta académica, matrículas y reglas de traslados; implementar el historial por año lectivo.
3. Añadir documentos y certificados cuando se aprueben sus formatos y almacenamiento.
4. Añadir pruebas unitarias/de integración y verificación de límites al habilitar la fase de verificación.

La autenticación real y permisos deben quedar listos antes de manejar datos reales; un usuario/contraseña de demostración local no constituye seguridad de producción.

## 10. Criterios de hosting

- El entorno debe ejecutar el backend Java 21, permitir una conexión a PostgreSQL 16 con persistencia durable, terminar HTTPS y mantener secretos fuera del repositorio y de los logs. Para costo cero, Render + Supabase es el perfil operativo inicial; su disponibilidad y respaldos tienen límites de plan gratuito.
- La aplicación no guardará estado de negocio ni archivos subidos en el sistema de archivos efímero del contenedor. PostgreSQL conserva los datos; cuando se implemente la carga de documentos, se usará almacenamiento privado con respaldo y autorización propios.
- El despliegue debe tener comprobación de salud, logs sin datos sensibles, procedimiento reproducible de actualización y un respaldo restaurable de la base. La aplicación y la base deben poder actualizarse sin perder datos.
- El uso diario puede mantener activo el proyecto gratuito de Supabase, pero Render puede suspender temporalmente la aplicación por inactividad y Supabase Free no ofrece respaldos automáticos. Antes de datos reales, la institución debe aceptar el tiempo de arranque, asignar un responsable, aprobar el uso y validar exportación cifrada y restauración. El perfil gratuito no garantiza disponibilidad continua.
- No se migrará este monolito a una arquitectura de frontend estático para adaptarlo a Netlify. Esa opción reemplazaría Spring MVC, las sesiones de Spring Security y parte del backend; solo se considerará con un requisito aceptado y un diseño revisado, no como cambio incidental de hosting.

## 11. Decisiones pendientes

- Recuperación de contraseña, límites ante intentos fallidos y matriz de permisos para perfiles distintos del administrador.
- Estrategia de almacenamiento privado, respaldo y recuperación fuera del proveedor principal.
- Política de borrado/corrección de datos, retención de auditoría y certificados.
- HTTPS, estrategia de despliegue, observabilidad y objetivos de disponibilidad.

Las decisiones se registrarán aquí cuando haya información suficiente, junto con fecha, razón y consecuencias relevantes.
