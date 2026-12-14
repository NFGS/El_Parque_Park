#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
ORACULO="${1:-salida-esperada-extension.txt}"
if [ ! -f "$ORACULO" ]; then
  echo "error: no es un archivo: '$ORACULO' (la ruta se toma desde la raíz)" >&2
  exit 2
fi
rm -rf out
mkdir -p out
javac --release 21 -Xlint:all -Werror -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main > salida-actual.txt
diff -u -- "$ORACULO" salida-actual.txt
echo "OK: la salida coincide con $ORACULO"
