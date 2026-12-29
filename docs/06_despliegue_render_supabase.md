# Alojamiento gratuito diario en Render y Supabase

Este perfil mantiene el monolito Java existente: Render construye el `Dockerfile` y ejecuta Spring Boot; Supabase administra PostgreSQL. No requiere una computadora del colegio como servidor ni cambia el sistema a una aplicación estática.

## Qué esperar del plan gratuito

- Render puede dormir la aplicación después de 15 minutos sin solicitudes. La primera solicitud posterior puede tardar cerca de un minuto; durante el uso activo, las solicitudes mantienen despierto el servicio. Render documenta el plan gratuito para pruebas y proyectos pequeños, sin disponibilidad garantizada.
- Supabase Free tiene 500 MB de base de datos y no incluye respaldos diarios automáticos. Puede pausar un proyecto si recibe muy poca actividad durante una semana; la documentación indica que unas pocas consultas al día suelen evitar la pausa. En vacaciones, la institución deberá revisar el panel y reactivar el proyecto si se pausa.
- Los dos servicios no tienen SLA en estos planes. Este perfil es el camino de costo cero para uso diario con esas limitaciones; no ofrece servicio ininterrumpido.

Fuentes: [Render Free](https://render.com/docs/free), [preguntas frecuentes de Render](https://render.com/docs/faq), [planes de Supabase](https://supabase.com/pricing), [pausa de proyectos Supabase Free](https://supabase.com/docs/guides/platform/free-project-pausing), [respaldos Supabase](https://supabase.com/kb/faqs/platform/free-plan-backups).

## Crear la base de datos

1. En Supabase, crea un proyecto **separado** para el sistema escolar; no reutilices la base de otra aplicación.
2. Desde **Connect**, selecciona el **Session pooler** y copia sus datos de conexión. Este modo es compatible con redes IPv4 y conserva las funciones de sesión que usa una aplicación Java persistente.
3. En Render configura la URL JDBC así, reemplazando el host exacto que Supabase muestra:

   ```text
   jdbc:postgresql://<host-session-pooler>:5432/postgres?sslmode=require
   ```

4. Configura por separado `SPRING_DATASOURCE_USERNAME` con el usuario indicado por Supabase (normalmente `postgres.<project-ref>`) y `SPRING_DATASOURCE_PASSWORD` con la contraseña de la base. No incluyas la contraseña en la URL ni en Git.

## Crear el servicio web

1. En Render, crea una cuenta gratuita y conecta el repositorio GitHub.
2. Crea un **Blueprint** desde `ferboada01/sistema_benjamin_carrion`, rama `demo/presentacion`. Render leerá `render.yaml` y propondrá el servicio Docker gratuito.
3. Cuando Render solicite las variables `sync: false`, configura la URL JDBC, las credenciales de Supabase y una contraseña temporal fuerte para `BOOTSTRAP_ADMIN_PASSWORD`.
4. Confirma `SESSION_COOKIE_SECURE=true` y despliega. Comprueba `/actuator/health` y abre la URL HTTPS que Render entrega.
5. Inicia sesión con el administrador inicial, cambia la contraseña cuando el sistema lo solicite y después elimina `BOOTSTRAP_ADMIN_PASSWORD` de las variables del servicio. No compartas credenciales por chat ni las guardes en Git.

Render despliega automáticamente los commits que lleguen a la rama conectada. Mantén migraciones Flyway hacia adelante y respalda la base antes de una migración importante.

## Respaldo y uso de datos reales

Supabase Free no genera respaldos automáticos. Antes de registrar estudiantes, el colegio debe:

1. Designar a una persona responsable de las cuentas, accesos y respaldos.
2. Establecer exportaciones regulares de PostgreSQL con Supabase CLI o `pg_dump`; cifrar cada archivo antes de guardarlo en un medio bajo control del colegio y separado de Supabase.
3. Probar una restauración en una base vacía y documentar los pasos. No guardar respaldos, identificaciones ni expedientes en GitHub.
4. Aprobar qué datos se registran, quién puede verlos y el aviso/consentimiento aplicable a estudiantes y representantes.

Si no hay una persona que mantenga las copias cifradas y pueda restaurarlas, usa datos ficticios hasta asignar esa responsabilidad. No guardes documentos adjuntos en el disco del contenedor; Render lo recrea al desplegar o reiniciar. El alcance actual del sistema es gestión básica de estudiantes; matrícula, cursos, documentos y certificados requieren completar sus requisitos antes de depender del sistema para esos procesos.
