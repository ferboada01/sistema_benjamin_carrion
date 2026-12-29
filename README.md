# Sistema de Gestión Académica y Expedientes

Aplicación interna para la U.E. Dr. Manuel Benjamín Carrión Mora. El proyecto inicia como un monolito modular con Java 21, Spring Boot, Spring Modulith, PostgreSQL y Flyway. Los requisitos están en evolución y se validarán con usuarios institucionales antes de convertir supuestos en reglas implementadas.

## Estado actual

El repositorio contiene la visión, requisitos iniciales, arquitectura, modelo lógico y el primer incremento funcional del backend: ingreso de administrador y gestión básica de expedientes de estudiantes. Los expedientes pueden registrarse, buscarse, editarse, archivarse y restaurarse; las operaciones se registran en auditoría. El MVP aún no incluye representantes, matrículas, documentos ni certificados.

## Documentación

- [Visión, alcance y evolución](docs/01_vision_alcance.md)
- [Requisitos y capacidades](docs/02_requisitos.md)
- [Arquitectura y diseño técnico](docs/03_arquitectura_diseno.md)
- [Modelo de datos inicial](docs/04_modelo_datos.md)
- [Evaluación de la demo](docs/05_evaluacion_demo.md)

## Principios de implementación

- Construir casos de uso verticales completos, con validación, persistencia, autorización y pruebas pertinentes.
- Mantener módulos cohesionados y dependencias dirigidas hacia el dominio.
- Versionar todo cambio de esquema con Flyway y respaldar integridad con restricciones de PostgreSQL.
- No incorporar datos reales en producción hasta configurar HTTPS, respaldos, recuperación y permisos institucionales; el entorno local debe usar datos ficticios.
- Validar las preguntas funcionales pendientes con la institución y actualizar requisitos/modelo antes de codificar reglas que dependan de ellas.

## Entorno local

Requisitos: JDK 21, Maven y Docker Compose. Docker Compose define PostgreSQL 16 en el puerto local `5433`.

1. Copiar `.env.example` a `.env` y ajustar la contraseña local de PostgreSQL.
2. Definir `BOOTSTRAP_ADMIN_USERNAME` y una `BOOTSTRAP_ADMIN_PASSWORD` de 14 a 72 bytes UTF-8; no la subas a Git ni la compartas por chat.
3. Iniciar PostgreSQL con `docker compose up -d db`.
4. Ejecutar el backend con `mvn spring-boot:run`.
5. Consultar `http://localhost:8080/actuator/health` para ver el estado de la aplicación y su conexión a la base de datos.

En el primer arranque, Flyway crea el rol administrador y el sistema registra una cuenta con esas credenciales; después solicita cambiar la contraseña. Si ya existe una cuenta administradora, las variables de bootstrap no vuelven a modificarla. Elimina `BOOTSTRAP_ADMIN_PASSWORD` de `.env` después de crear la cuenta. `.env` permanece fuera de Git.

## Publicación para demostración

El repositorio incluye `Dockerfile` y `render.yaml` para publicar el backend MVC en Render Free y conectarlo a PostgreSQL administrado. Para evitar la expiración a 30 días de la base gratuita de Render, usa Neon Free como base externa. Define `SPRING_DATASOURCE_URL` en formato JDBC (`jdbc:postgresql://...?...sslmode=require`), el usuario y la contraseña de Neon y `BOOTSTRAP_ADMIN_PASSWORD` como secretos; Render preguntará los valores marcados `sync: false` al crear el Blueprint. `SESSION_COOKIE_SECURE=true` protege la cookie de sesión detrás de HTTPS.

Render Free duerme la aplicación tras 15 minutos sin solicitudes; la primera carga posterior puede tardar cerca de un minuto. Neon Free duerme el cómputo de la base tras 5 minutos sin actividad y limita cada proyecto a 1 GB, 100 horas de cómputo y 5 GB de transferencia mensual. Estos planes sirven para una demo con datos ficticios, no para expedientes reales ni operación escolar continua. Abre la URL unos minutos antes de la presentación y verifica que los datos sigan siendo ficticios.
