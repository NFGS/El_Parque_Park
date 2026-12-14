#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ "$#" -gt 0 ]; then
  echo "error: uso: scripts/pruebas.sh (sin argumentos)" >&2
  exit 2
fi
[ -d test ] || { echo "error: no existe el directorio test/" >&2; exit 1; }
rm -rf out
mkdir -p out
listado="out/.listado.txt"
find src test -name '*.java' -print0 | LC_ALL=C sort -z > "$listado"
mapfile -d '' -t fuentes < "$listado"
javac --release 21 -Xlint:all -Werror -d out "${fuentes[@]}"

mapfile -d '' -t rutas < <(find test -name 'Prueba*.java' -print0 | LC_ALL=C sort -z)
if [ "${#rutas[@]}" -eq 0 ]; then
  echo "error: no hay clases Prueba*.java en test/" >&2
  exit 1
fi

nombre_clase() {
  local clase="${1#test/}"
  clase="${clase%.java}"
  printf '%s\n' "${clase//\//.}"
}

# Quita primero los bloques /* */ y después los comentarios //. Así una llamada dentro de un
# comentario no cuenta como llamada, y un bloque Javadoc alrededor de un caso no lo oculta.
sin_comentarios() {
  sed -z 's#/\*\([^*]\|\*\+[^*/]\)*\*\+/##g' "$1" | sed 's#//.*$##'
}

# Un caso es un método estático sin parámetros, con cualquier visibilidad. El nombre admite
# letras no ASCII y $.
patron_caso='(?:private |public |protected )?static void \K[\p{L}\p{Nd}_$]+(?=\(\))'

# Un caso definido y no llamado nunca se ejecuta y pasaría en verde sin probar nada.
# LC_ALL=C.UTF-8 hace que \p{L} reconozca letras no ASCII, sea cual sea el locale del usuario.
sin_llamar=()
for ruta in "${rutas[@]}"; do
  texto="$(sin_comentarios "$ruta")"
  while IFS= read -r nombre; do
    # Cuenta como llamada nombre() seguido de ; , o ). El ) cubre la lambda
    # Afirmar.capturar(() -> nombre()). No cuenta si el nombre forma parte de otro identificador
    # o es miembro de otro objeto (obj.nombre()).
    patron_llamada='(?<![\p{L}\p{Nd}_$.])\Q'"$nombre"'\E\(\)\s*[;),]'
    if ! LC_ALL=C.UTF-8 grep -qP "$patron_llamada" <<< "$texto"; then
      sin_llamar+=("$ruta: $nombre")
    fi
  done < <(LC_ALL=C.UTF-8 grep -oP "$patron_caso" <<< "$texto" || true)
done

# Se ejecutan todas las clases aunque una falle: así se ven todos los fallos en una corrida.
# El registro guarda la salida de la clase y su código de salida.
fallidas=()
for ruta in "${rutas[@]}"; do
  clase="$(nombre_clase "$ruta")"
  registro="out/$clase.log"
  codigo=0
  java -cp out "$clase" | tee "$registro" || codigo=$?
  printf 'codigo de salida: %s\n' "$codigo" >> "$registro"
  if [ "$codigo" -ne 0 ]; then
    echo "error: $clase terminó con fallo" >&2
    fallidas+=("$clase")
  elif ! grep -q '^OK: ' "$registro"; then
    echo "error: $clase no imprimió ningún caso OK" >&2
    fallidas+=("$clase")
  fi
done

for entrada in "${sin_llamar[@]}"; do
  echo "error: casos definidos y no llamados: $entrada" >&2
done
if [ "${#fallidas[@]}" -gt 0 ]; then
  echo "error: clases con fallos: ${fallidas[*]}" >&2
fi
if [ "${#sin_llamar[@]}" -eq 0 ] && [ "${#fallidas[@]}" -eq 0 ]; then
  echo "OK: todas las pruebas pasan"
  exit 0
fi
exit 1
