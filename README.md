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
- No incorporar datos reales hasta que el colegio autorice el tratamiento y exista una rutina de respaldo cifrado con restauración comprobada; el entorno local debe usar datos ficticios.
- Validar las preguntas funcionales pendientes con la institución y actualizar requisitos/modelo antes de codificar reglas que dependan de ellas.

## Entorno local

Requisitos: JDK 21, Maven y Docker Compose. Docker Compose define PostgreSQL 16 en el puerto local `5433`.

1. Copiar `.env.example` a `.env` y ajustar la contraseña local de PostgreSQL.
2. Definir `BOOTSTRAP_ADMIN_USERNAME` y una `BOOTSTRAP_ADMIN_PASSWORD` de 14 a 72 bytes UTF-8; no la subas a Git ni la compartas por chat.
3. Iniciar PostgreSQL con `docker compose up -d db`.
4. Ejecutar el backend con `mvn spring-boot:run`.
5. Consultar `http://localhost:8080/actuator/health` para ver el estado de la aplicación y su conexión a la base de datos.

En el primer arranque, Flyway crea el rol administrador y el sistema registra una cuenta con esas credenciales; después solicita cambiar la contraseña. Si ya existe una cuenta administradora, las variables de bootstrap no vuelven a modificarla. Elimina `BOOTSTRAP_ADMIN_PASSWORD` de `.env` después de crear la cuenta. `.env` permanece fuera de Git.

## Alojamiento gratuito para uso diario

La opción de costo cero conserva la aplicación Spring Boot, usa Render Free para ejecutarla y Supabase Free para PostgreSQL. Sigue [la guía de despliegue](docs/06_despliegue_render_supabase.md). Puede servir para el trabajo escolar diario, pero Render duerme el servicio tras la inactividad y Supabase Free no incluye respaldos automáticos ni una promesa de disponibilidad. El primer acceso después de una pausa puede demorar.

Render vuelve a desplegar la rama `demo/presentacion` al recibir nuevos commits. La base queda fuera del contenedor, así que desplegar la aplicación no reemplaza los datos. Antes de registrar estudiantes reales, el colegio debe designar responsable de datos y respaldos, guardar copias cifradas fuera de Supabase y comprobar que puede restaurarlas.
