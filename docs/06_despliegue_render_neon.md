# Despliegue de demostración en Render y Neon

Este perfil publica el monolito Java existente sin convertirlo en una aplicación estática ni cambiar sus módulos. Render construye el `Dockerfile` y ejecuta Spring Boot. Neon administra PostgreSQL. La configuración no crea una base de datos de Render.

## Alcance y límites

- Los planes Free de Render y Neon no requieren tarjeta y tienen costo mensual de USD 0 mientras se respeten sus cuotas.
- Render duerme la aplicación tras 15 minutos sin tráfico. La primera solicitud posterior puede tardar cerca de un minuto. La cuota de Render también puede suspender servicios cuando se agota.
- Neon Free tiene límites por proyecto de 100 horas de cómputo al mes, 1 GB de almacenamiento y 5 GB de transferencia. El cómputo se suspende después de cinco minutos sin consultas y vuelve a activarse al recibir una.
- Ninguno de estos planes promete disponibilidad continua ni es apto para expedientes reales. Úsalo para mostrar el MVP con datos ficticios.

Fuentes oficiales: [Render Free](https://render.com/docs/free), [despliegues automáticos de Render](https://render.com/docs/deploys) y [planes de Neon](https://neon.com/docs/introduction/plans).

## Preparar Neon

1. Crea un proyecto PostgreSQL gratuito en Neon. Cuando sea posible, elige la región más cercana a la región `oregon` de Render.
2. En el panel de Neon, copia el host, nombre de base, usuario y contraseña de la conexión PostgreSQL. Usa una conexión con SSL.
3. La URL JDBC que se configura en Render debe tener este formato, sin incluir credenciales:

   ```text
   jdbc:postgresql://<host-neon>/<nombre-base>?sslmode=require
   ```

   Las credenciales se configuran por separado como `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.

## Crear el servicio de Render

1. Registra una cuenta gratuita en Render y conecta el repositorio de GitHub.
2. Crea un **Blueprint** desde `ferboada01/sistema_benjamin_carrion`, rama `demo/presentacion`. Render leerá `render.yaml` y propondrá un servicio web Docker gratuito.
3. Cuando Render solicite las variables marcadas `sync: false`, introduce la URL JDBC y las credenciales de Neon. Crea una contraseña temporal fuerte para `BOOTSTRAP_ADMIN_PASSWORD`; no la guardes en Git ni la compartas por chat.
4. Confirma que `SESSION_COOKIE_SECURE` quede en `true` y despliega el servicio.
5. Revisa el despliegue y el endpoint `/actuator/health`. Render proporciona la dirección HTTPS del servicio.

En el primer inicio, Flyway crea el esquema y el sistema registra el administrador inicial. Entra con la contraseña temporal, cámbiala cuando el sistema lo solicite y elimina `BOOTSTRAP_ADMIN_PASSWORD` de las variables del servicio tras verificar el cambio. La cuenta ya creada no se modifica ni se elimina al retirar esa variable.

## Actualizaciones

Render está vinculado a `demo/presentacion` y realiza un despliegue cuando llega un commit a esa rama. Revisa los logs y confirma el health check después de cada cambio. Antes de publicar una migración de esquema, exporta la base y revisa el plan de recuperación; no supongas que una migración es reversible.

## Datos y respaldos

La base está fuera del contenedor de Render, así que reiniciar o desplegar la aplicación no borra por sí mismo PostgreSQL. El plan gratuito de Neon incluye una ventana breve de restauración y una captura manual, pero no sustituye una política institucional de respaldos.

No cargues expedientes, identificaciones, teléfonos, direcciones ni datos reales de estudiantes. Antes de producción se necesitan responsables, exportaciones externas cifradas, restauración ensayada, retención aprobada y un hosting que cumpla los objetivos institucionales de disponibilidad y recuperación.
