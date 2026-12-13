#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
[ -d test ] || { echo "ERROR: no existe el directorio test/" >&2; exit 1; }
rm -rf out
mkdir -p out
listado="out/.listado.txt"
find src test -name '*.java' -print0 | LC_ALL=C sort -z > "$listado"
mapfile -d '' -t fuentes < "$listado"
javac --release 21 -Xlint:all -Werror -d out "${fuentes[@]}"
(cd test && find . -name 'Prueba*.java' -print0 | LC_ALL=C sort -z) > "$listado"
mapfile -d '' -t rutas < "$listado"
if [ "${#rutas[@]}" -eq 0 ]; then
  echo "ERROR: no hay clases Prueba*.java en test/" >&2
  exit 1
fi
for ruta in "${rutas[@]}"; do
  clase="${ruta#./}"
  clase="${clase%.java}"
  clase="${clase//\//.}"
  registro="out/$clase.log"
  java -cp out "$clase" | tee "$registro"
  if ! grep -q '^OK: ' "$registro"; then
    echo "ERROR: $clase no imprimió ningún caso OK" >&2
    exit 1
  fi
done
echo "OK: todas las pruebas pasan"
