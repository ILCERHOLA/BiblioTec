#!/usr/bin/env bash
# BiblioTec - Respaldo de la base de datos (RNF-06) para Linux o macOS.
# Uso: ./scripts/respaldo.sh   (programar a diario con cron, ver LEEME-respaldo.md)
# Requiere scripts/respaldo.cnf con usuario y contrasena (ver respaldo.cnf.ejemplo).
set -euo pipefail

BASE="bd_bibliotec"
DIAS_A_CONSERVAR=7
AQUI="$(cd "$(dirname "$0")" && pwd)"
DESTINO="$AQUI/../respaldos"
CONFIG="$AQUI/respaldo.cnf"

[ -f "$CONFIG" ] || { echo "[ERROR] Falta $CONFIG (copie respaldo.cnf.ejemplo)"; exit 1; }
mkdir -p "$DESTINO"

ARCHIVO="$DESTINO/${BASE}_$(date +%Y-%m-%d_%H%M).sql"
if ! mysqldump --defaults-extra-file="$CONFIG" --single-transaction --routines --triggers \
     --default-character-set=utf8mb4 --result-file="$ARCHIVO" "$BASE"; then
  rm -f "$ARCHIVO"
  echo "[ERROR] El respaldo fallo"
  exit 1
fi
echo "[OK] Respaldo creado: $ARCHIVO"

# Borra los respaldos con mas de N dias
find "$DESTINO" -name "${BASE}_*.sql" -mtime +"$DIAS_A_CONSERVAR" -delete
