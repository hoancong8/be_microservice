#!/usr/bin/env bash
set -euo pipefail

# Sao lưu toàn bộ PostgreSQL (5 DB) và thư mục Keycloak/MinIO sang backups/ (đã chặn bởi .gitignore)
BACKUP_DIR="${1:-./backups}"
STAMP="$(date +%Y%m%d_%H%M%S)"
mkdir -p "$BACKUP_DIR"

set -a
[ -f .env ] && . ./.env
set +a

PG_CONTAINER="$(docker compose ps -q postgres)"
if [ -z "$PG_CONTAINER" ]; then
  echo "Postgres container chua chay" >&2
  exit 1
fi

docker exec -e PGPASSWORD="${POSTGRES_PASSWORD:-}" "$PG_CONTAINER" \
  pg_dumpall -U "${POSTGRES_USER:-postgres}" | gzip > "$BACKUP_DIR/postgres_${STAMP}.sql.gz"

# Giữ tối đa 7 bản backup gần nhất
ls -1t "$BACKUP_DIR"/postgres_*.sql.gz 2>/dev/null | tail -n +8 | xargs -r rm -f
echo "Backup hoan tat: $BACKUP_DIR/postgres_${STAMP}.sql.gz"
