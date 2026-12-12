#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
ORACULO="${1:-salida-esperada-extension.txt}"
rm -rf out
mkdir -p out
javac --release 21 -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main > salida-actual.txt
diff -u "$ORACULO" salida-actual.txt
echo "OK: la salida coincide con $ORACULO"
