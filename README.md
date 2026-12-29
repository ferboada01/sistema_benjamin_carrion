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

## Publicación gratuita en Oracle Cloud

El despliegue de referencia usa Oracle Cloud Always Free con Docker Compose: Caddy entrega HTTPS, Spring Boot ejecuta la aplicación y PostgreSQL guarda los datos en un volumen persistente de la VM. Sigue [la guía de despliegue](docs/06_despliegue_oracle_cloud.md). El plan gratuito no ofrece garantía de disponibilidad; Oracle puede recuperar instancias que cumplan sus criterios de inactividad. Mantén respaldos fuera de la VM antes de cargar información importante.

La primera versión publicada debe usar datos ficticios. Antes de manejar expedientes reales, el colegio debe asignar responsables para actualizar el servidor, revisar accesos y validar respaldos y recuperación.
