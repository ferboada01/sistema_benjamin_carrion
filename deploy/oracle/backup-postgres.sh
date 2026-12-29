#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
if [[ ! -f "${SCRIPT_DIR}/.env" ]]; then
  echo "No existe ${SCRIPT_DIR}/.env; copia .env.example y configura sus valores." >&2
  exit 1
fi

# .env debe contener valores simples generados con openssl rand -hex 32.
# shellcheck disable=SC1091
source "${SCRIPT_DIR}/.env"

BACKUP_DIR="${BACKUP_DIR:-${SCRIPT_DIR}/backups}"
TIMESTAMP="$(date -u '+%Y%m%dT%H%M%SZ')"
BACKUP_FILE="${BACKUP_DIR}/postgres-${TIMESTAMP}.dump"

mkdir -p "${BACKUP_DIR}"
chmod 700 "${BACKUP_DIR}"
docker compose --env-file "${SCRIPT_DIR}/.env" -f "${SCRIPT_DIR}/compose.yaml" \
  exec -T db pg_dump --username="${POSTGRES_USER}" --dbname="${POSTGRES_DB}" --format=custom \
  > "${BACKUP_FILE}"
chmod 600 "${BACKUP_FILE}"

echo "Respaldo creado en ${BACKUP_FILE}. Copia este archivo fuera de la VM."
