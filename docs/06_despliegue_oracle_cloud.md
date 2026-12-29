# Despliegue en Oracle Cloud Always Free

Esta guía despliega la aplicación y PostgreSQL en una VM Linux ARM de Oracle Cloud. Caddy termina HTTPS y reenvía las solicitudes a Spring Boot. PostgreSQL no publica su puerto a Internet.

## Límites del plan gratuito

Oracle anuncia recursos Always Free sin vencimiento mientras la cuenta siga activa. La capacidad gratuita Ampere A1 equivale a hasta 2 OCPU y 12 GB de memoria en la región principal de la cuenta. Oracle también puede recuperar una VM Always Free si durante un período de siete días cumple sus criterios de inactividad. La disponibilidad de capacidad A1 puede variar por región. La mayoría de usuarios debe verificar la cuenta con teléfono y tarjeta; Oracle indica que no cobra la tarjeta salvo que se cambie a una cuenta pagada.

Por estos límites, la configuración es adecuada para presentar y explorar la aplicación, pero no equivale a un SLA ni garantiza continuidad permanente. Mantén al menos un respaldo fuera de la VM. Usa datos ficticios hasta que el colegio haya aprobado responsable, privacidad, respaldo y recuperación.

Fuentes oficiales: [Always Free Resources](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm) y [Oracle Cloud Infrastructure Free Tier](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm).

## Requisitos

- Cuenta OCI verificada y capacidad para crear una instancia Ampere A1 en su región principal.
- Una VM Ubuntu 24.04 ARM64 con IP pública. Asigna recursos dentro del límite Always Free; 2 OCPU y 8 GB de memoria son un punto de partida para la aplicación y PostgreSQL juntos.
- Clave SSH para administrar la VM. En OCI y en el firewall Linux permite SSH solo desde las IP administrativas, además de TCP 80 y 443 desde Internet.
- Un dominio o subdominio cuyo registro DNS `A` apunte a la IP pública de la VM. Si existe un registro `AAAA`, debe apuntar a esta VM o quitarse. Caddy necesita que 80/443 sean accesibles para obtener y renovar el certificado HTTPS.
- Docker Engine y el complemento Docker Compose instalados en Ubuntu.

Oracle no siempre tiene capacidad libre para crear una VM A1. Si la consola muestra falta de capacidad, no elijas una forma que pueda salirse del límite gratuito.

## Configuración

1. Clona la rama `demo/presentacion` en la VM y entra al repositorio:

   ```bash
   git clone --branch demo/presentacion https://github.com/ferboada01/sistema_benjamin_carrion.git
   cd sistema_benjamin_carrion/deploy/oracle
   ```

2. Crea el archivo privado de entorno:

   ```bash
   cp .env.example .env
   chmod 600 .env
   openssl rand -hex 32
   ```

   Genera dos secretos separados con `openssl rand -hex 32`; copia uno en `POSTGRES_PASSWORD` y otro en `BOOTSTRAP_ADMIN_PASSWORD`. Sustituye `DOMAIN_NAME` por el dominio que apunta a la VM. Mantén `.env` fuera de Git y no lo pegues en chats ni issues.

3. En `deploy/oracle`, crea y arranca la aplicación:

   ```bash
   docker compose --env-file .env -f compose.yaml up -d --build
   docker compose --env-file .env -f compose.yaml ps
   ```

   En la primera ejecución Flyway prepara el esquema y la aplicación crea el usuario administrador. Abre `https://<DOMAIN_NAME>/login`, entra con el usuario y la contraseña de bootstrap y cambia la contraseña cuando el sistema lo solicite. Después de comprobar que ya existe el administrador, borra el valor de `BOOTSTRAP_ADMIN_PASSWORD` del `.env` y recrea la aplicación:

   ```bash
   docker compose --env-file .env -f compose.yaml up -d --force-recreate app
   ```

4. Confirma el estado desde la VM, sustituyendo el dominio por el valor que configuraste en `.env`:

   ```bash
   curl --fail "https://sistema.ejemplo.edu/actuator/health"
   ```

## Actualizar la aplicación

Desde `deploy/oracle`, descarga el commit aprobado y reconstruye solo el servicio web:

```bash
git -C ../.. pull --ff-only origin demo/presentacion
docker compose --env-file .env -f compose.yaml up -d --build app
docker compose --env-file .env -f compose.yaml logs --tail=100 app
```

Cada cambio debe estar revisado y subido a la rama antes de actualizar la VM. Las migraciones Flyway se aplican al iniciar la nueva versión; crea y verifica un respaldo antes de desplegar cambios de esquema.

## Respaldos y datos

El volumen `postgres_data` persiste al reiniciar o actualizar los contenedores. No protege frente a la pérdida o recuperación de la VM. No ejecutes `docker compose down -v`: `-v` elimina los volúmenes y con ellos la base de datos.

El script `backup-postgres.sh` crea un dump PostgreSQL dentro de `deploy/oracle/backups` y restringe sus permisos en Linux. Ejecuta `chmod +x backup-postgres.sh` una vez y úsalo para generar un respaldo. Copia cada dump a almacenamiento institucional fuera de esta VM y practica su restauración antes de guardar datos reales. Un respaldo que solo está en la misma VM no es suficiente.

## Puesta fuera de servicio

Para detener contenedores sin borrar la base:

```bash
docker compose --env-file .env -f compose.yaml down
```

Para eliminar de forma permanente la base y los datos, requiere una decisión explícita y un respaldo comprobado. `docker compose down -v` borra los volúmenes nombrados.
