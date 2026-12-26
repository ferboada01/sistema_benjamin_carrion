# DOCUMENTO 03 — ARQUITECTURA Y DISEÑO TÉCNICO
## Sistema de Gestión Académica y Expedientes — U.E. Dr. Manuel Benjamín Carrión Mora

**Versión:** 1.1  
**Estado:** Línea base revisada para iniciar codificación  
**Predecesores:** 01 — Visión y Alcance; 02 — Requisitos  
**Actualización:** Precisa límites modulares, autorización, almacenamiento privado y secuencia del primer desarrollo.

## 1. Decisiones arquitectónicas

- **Estilo:** Monolito modular: una aplicación desplegable con módulos internos delimitados y dependencias explícitas.
- **Backend:** Java 21 + Spring Boot + Spring Modulith.
- **Persistencia:** PostgreSQL 16, administrado localmente mediante Docker Compose durante el desarrollo.
- **Migraciones:** Flyway. El esquema se modificará mediante migraciones versionadas; no se dependerá de creación automática de tablas en producción.
- **Organización interna:** Cada módulo será responsable de su dominio y reglas. Se evitarán accesos directos a repositorios o tablas de otros módulos; la comunicación se realizará mediante interfaces de aplicación y, cuando corresponda, eventos internos.
- **Capas por módulo:** `api/` para contratos de entrada; `application/` para casos de uso; `domain/` para reglas y modelo; `infrastructure/` para persistencia e integraciones. No se crearán capas vacías si un módulo aún no las necesita.

## 2. Módulos iniciales y responsabilidades

- **identity:** usuarios, autenticación, roles, permisos y cuentas activas/desactivadas.
- **students:** expediente estudiantil, tipos de identificación, representantes y relaciones estudiante-representante.
- **academic:** años lectivos, catálogo de grados/niveles, grupos académicos y matrículas.
- **documents:** metadatos, validación, almacenamiento privado, consulta y descarga de archivos.
- **certificates:** generación, instantánea de datos, almacenamiento, emisión y anulación de certificados.
- **audit:** registro de operaciones relevantes realizadas por usuarios o procesos internos.

### 2.1 Límites y dependencias

- `identity` no dependerá de los módulos funcionales.
- `students` será responsable de estudiantes y representantes; no administrará matrículas.
- `academic` consultará la identidad del estudiante mediante contratos del módulo `students`, sin modificar sus tablas.
- `documents` gestionará archivos y sus metadatos; la autorización sobre un expediente se verificará mediante los contratos correspondientes.
- `certificates` consumirá información autorizada de `students` y `academic`, y conservará la instantánea usada en cada emisión.
- `audit` recibirá los eventos definidos por los módulos. No será un mecanismo para permitir que un módulo consulte o modifique las tablas internas de otro.
- Las dependencias entre módulos deberán ser verificables mediante Spring Modulith y pruebas de arquitectura.

## 3. Seguridad y control de acceso

- Se utilizará Spring Security para autenticación y autorización.
- El control de acceso seguirá RBAC: usuarios, roles, permisos y sus relaciones. La autorización se verificará en el backend en cada caso de uso protegido.
- Las contraseñas se almacenarán con un `PasswordEncoder` adaptativo de Spring Security (por ejemplo, BCrypt o Argon2id), nunca con cifrado reversible ni texto plano.
- La configuración de credenciales, claves y secretos se obtendrá del entorno; los secretos no se incluirán en Git.
- La configuración de producción deberá utilizar HTTPS y controles adecuados de sesión/token. El mecanismo concreto de sesión y la integración con el frontend se fijarán antes de implementar el flujo completo de interfaz.
- Los datos reales de estudiantes y representantes no se utilizarán en pruebas automatizadas ni demostraciones. Se usarán datos ficticios.

## 4. Persistencia e integridad

- PostgreSQL será la fuente de verdad para datos académicos y documentales.
- Las reglas críticas se implementarán en dos niveles: validación de casos de uso y restricciones de base de datos (PK, FK, UNIQUE, CHECK e índices únicos parciales cuando corresponda).
- Las matrículas referenciarán grupos académicos vinculados a un año lectivo; no se guardarán grado, paralelo y jornada como datos sueltos dentro de la matrícula.
- Las migraciones Flyway serán la única vía normal de evolución del esquema.
- Se preferirán claves UUID y fechas/horas con zona temporal en UTC para eventos del sistema.

## 5. Almacenamiento privado de archivos

- La base de datos conservará metadatos y una clave interna opaca de almacenamiento; no guardará rutas absolutas del equipo ni enlaces públicos.
- En el primer despliegue, los archivos se guardarán en un directorio privado fuera de los recursos estáticos y del directorio público del servidor. El directorio deberá excluirse de Git.
- Se definirá una interfaz de almacenamiento en el módulo `documents`, con un adaptador local inicial. Esto permitirá incorporar almacenamiento compatible con S3 en el futuro sin trasladar esa responsabilidad al dominio.
- Las descargas pasarán por el backend: autenticación, autorización sobre el expediente, registro de auditoría y entrega del archivo.
- Se validarán el tamaño, la extensión permitida y la firma/tipo real del contenido. Los nombres físicos serán generados por el sistema; el nombre original se conservará solo como metadato.
- La base de datos y el almacenamiento privado deberán incluirse en una estrategia común de respaldo y restauración.

## 6. Certificados y conservación histórica

- Cada emisión generará un archivo final privado y una instantánea de los datos relevantes usados para construirlo.
- El certificado emitido será inmutable desde las operaciones ordinarias del sistema.
- Las correcciones se representarán mediante anulación justificada y nueva emisión, nunca sobrescribiendo el archivo o la instantánea originales.

## 7. Infraestructura local y configuración

- Docker Compose levantará PostgreSQL 16 en el puerto local 5433, mapeado al puerto 5432 del contenedor.
- Las credenciales se cargarán desde `.env`, que permanecerá fuera del control de versiones. Se deberá mantener un `.env.example` con nombres de variables y valores ficticios, nunca secretos.
- Los perfiles de configuración separarán el entorno local, pruebas y producción.
- No se incorporarán microservicios, colas, caché distribuida ni Kubernetes en esta etapa; no son necesarios para el alcance inicial.

## 8. Diagrama lógico de módulos

~~~mermaid
flowchart TD
    UI[Interfaz web pendiente de concretar] --> API[API / Spring Boot]
    API --> ID[identity]
    API --> ST[students]
    API --> AC[academic]
    API --> DOC[documents]
    API --> CER[certificates]
    ST --> ID
    AC --> ST
    DOC --> ST
    CER --> ST
    CER --> AC
    ID --> AUD[audit]
    ST --> AUD
    AC --> AUD
    DOC --> AUD
    CER --> AUD
    ID --> DB[(PostgreSQL)]
    ST --> DB
    AC --> DB
    DOC --> DB
    CER --> DB
    AUD --> DB
    DOC --> FS[(Almacenamiento privado)]
    CER --> FS
~~~

## 9. Primeros incrementos de codificación

1. **Fundación:** estructura Spring Boot/Modulith, configuración externa, conexión PostgreSQL, Flyway, manejo uniforme de errores, pruebas y health check.
2. **identity:** usuarios, roles, permisos, hash de contraseñas, autenticación y autorización verificable.
3. **students:** estudiantes, tipos de identificación, representantes, asociaciones y restricciones de integridad.
4. **academic:** años lectivos, grados/niveles, grupos académicos y matrículas.
5. **documents y audit:** carga privada, validación, descarga autorizada y registro de operaciones.
6. **certificates:** plantilla inicial, instantánea, archivo emitido, anulación y auditoría.

Cada incremento deberá cerrar con pruebas automatizadas y una demostración funcional antes de comenzar el siguiente.

## 10. Decisión pendiente antes de la interfaz

La línea base actual define el backend, pero todavía no establece la tecnología de interfaz web (por ejemplo, una SPA independiente o vistas renderizadas por servidor). Esta decisión deberá tomarse antes de construir las pantallas, considerando el equipo disponible, la facilidad de mantenimiento y las necesidades reales del personal del colegio. No se presupone ni se añade un framework de frontend en esta revisión.
