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

mapfile -d '' -t rutas < <(find test -name 'Prueba*.java' -print0 | LC_ALL=C sort -z)
if [ "${#rutas[@]}" -eq 0 ]; then
  echo "ERROR: no hay clases Prueba*.java en test/" >&2
  exit 1
fi

nombre_clase() {
  local clase="${1#test/}"
  clase="${clase%.java}"
  printf '%s\n' "${clase//\//.}"
}

# Un caso definido y no llamado nunca se ejecuta y pasaría en verde sin probar nada.
sin_llamar=()
for ruta in "${rutas[@]}"; do
  while IFS= read -r definicion; do
    nombre="${definicion#private static void }"
    nombre="${nombre%"()"}"
    if ! grep -qE "^[[:space:]]*${nombre}\(\);" "$ruta"; then
      sin_llamar+=("$ruta: $nombre")
    fi
  done < <(grep -oE 'private static void [A-Za-z0-9_]+\(\)' "$ruta" || true)
done
for entrada in "${sin_llamar[@]}"; do
  echo "ERROR: caso definido y no llamado: $entrada" >&2
done

# Se ejecutan todas las clases aunque una falle: así se ven todos los fallos en una corrida.
fallidas=()
for ruta in "${rutas[@]}"; do
  clase="$(nombre_clase "$ruta")"
  registro="out/$clase.log"
  if java -cp out "$clase" | tee "$registro" && grep -q '^OK: ' "$registro"; then
    continue
  fi
  if ! grep -q '^OK: ' "$registro"; then
    echo "ERROR: $clase no imprimió ningún caso OK" >&2
  fi
  fallidas+=("$clase")
done

if [ "${#sin_llamar[@]}" -eq 0 ] && [ "${#fallidas[@]}" -eq 0 ]; then
  echo "OK: todas las pruebas pasan"
  exit 0
fi

afectadas=("${fallidas[@]}")
for entrada in "${sin_llamar[@]}"; do
  clase="$(nombre_clase "${entrada%%: *}")"
  [[ " ${afectadas[*]} " == *" $clase "* ]] || afectadas+=("$clase")
done
echo "ERROR: clases con fallos: ${afectadas[*]}" >&2
exit 1
