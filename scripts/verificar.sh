#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ "$#" -gt 1 ]; then
  echo "error: uso: scripts/verificar.sh [referencia]" >&2
  exit 2
fi
ORACULO="${1-salida-esperada-extension.txt}"
if [ ! -f "$ORACULO" ]; then
  echo "error: no existe o no es un archivo: '$ORACULO' (la ruta se toma desde la raíz)" >&2
  exit 2
fi
real="$(realpath -- "$ORACULO")"
if [ "$real" = "$(realpath -m -- salida-actual.txt)" ] \
  || [ "$ORACULO" -ef salida-actual.txt ] \
  || [ "${real#"$(pwd -P)/out/"}" != "$real" ]; then
  echo "error: la referencia no puede ser salida-actual.txt ni estar en out/: '$ORACULO'" >&2
  exit 2
fi
if [ -L out ]; then
  echo "error: out no puede ser un enlace simbolico" >&2
  exit 2
fi
if [ -L salida-actual.txt ]; then
  echo "error: salida-actual.txt no puede ser un enlace simbolico" >&2
  exit 2
fi
rm -rf out
mkdir -p out
javac --release 21 -Xlint:all -Werror -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main > salida-actual.txt
diff -u -- "$ORACULO" salida-actual.txt
echo "OK: la salida coincide con $ORACULO"
