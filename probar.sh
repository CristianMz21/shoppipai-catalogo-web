#!/usr/bin/env bash
#
# Compila y ejecuta las pruebas unitarias con JUnit 5, mide la cobertura con
# JaCoCo y deja los reportes en build/jacoco/ y build/test-results/.
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
TOMCAT_HOME="${TOMCAT_HOME:-/usr/share/tomcat}"
LIBS_PRUEBA="$RAIZ/.test-libs"

buscar_api() {
    local patron="$1"
    local candidato
    for candidato in "$TOMCAT_HOME/lib/$patron" /usr/share/java/$patron; do
        if [[ -f "$candidato" ]]; then
            echo "$candidato"
            return 0
        fi
    done
    return 1
}

SERVLET_API="$(buscar_api 'tomcat-servlet-6.0-api.jar' || true)"
[[ -z "$SERVLET_API" ]] && SERVLET_API="$(buscar_api 'servlet-api.jar' || true)"
JSP_API="$(buscar_api 'tomcat-jsp-3.1-api.jar' || true)"
[[ -z "$JSP_API" ]] && JSP_API="$(buscar_api 'jsp-api.jar' || true)"

if [[ -z "$SERVLET_API" || -z "$JSP_API" ]]; then
    echo "ERROR: no se encontraron las APIs de Tomcat 10.1." >&2
    exit 1
fi

if [[ ! -d "$LIBS_PRUEBA" || -z "$(ls -A "$LIBS_PRUEBA" 2>/dev/null)" ]]; then
    "$RAIZ/descargar-pruebas.sh"
fi

echo "==> Compilando la aplicación"
"$RAIZ/compilar.sh"

echo "==> Compilando las pruebas"
mkdir -p "$RAIZ/build/test-classes" "$RAIZ/build/jacoco" "$RAIZ/build/test-results"
CLASE_PRUEBA="$RAIZ/build/classes:$RAIZ/build/test-classes:$RAIZ/lib/*:$LIBS_PRUEBA/*:$SERVLET_API:$JSP_API"
mapfile -t FUENTES_PRUEBA < <(find "$RAIZ/src/test/java" -name '*.java' | sort)
javac -encoding UTF-8 -Xlint:all \
    -cp "$CLASE_PRUEBA" \
    -d "$RAIZ/build/test-classes" \
    "${FUENTES_PRUEBA[@]}"

echo "==> Ejecutando pruebas con cobertura"
set +e
java -javaagent:"$LIBS_PRUEBA/org.jacoco.agent-0.8.12-runtime.jar"=destfile="$RAIZ/build/jacoco/jacoco.exec",includes=co.edu.sena.shoppipai.* \
    -cp "$CLASE_PRUEBA" \
    org.junit.platform.console.ConsoleLauncher \
    --scan-class-path \
    --reports-dir="$RAIZ/build/test-results" \
    --details=summary
ESTADO=$?
set -e

echo "==> Generando reporte JaCoCo"
java -jar "$LIBS_PRUEBA/org.jacoco.cli-0.8.12-nodeps.jar" report \
    "$RAIZ/build/jacoco/jacoco.exec" \
    --classfiles "$RAIZ/build/classes" \
    --sourcefiles "$RAIZ/src/main/java" \
    --xml "$RAIZ/build/jacoco/jacoco.xml" \
    --html "$RAIZ/build/jacoco/html" \
    --csv "$RAIZ/build/jacoco/jacoco.csv" >/dev/null

python3 - "$RAIZ/build/jacoco/jacoco.csv" <<'PY'
import csv
import sys
from pathlib import Path

archivo = Path(sys.argv[1])
if not archivo.exists():
    raise SystemExit("No se generó el reporte de cobertura")

cubiertas = 0
perdidas = 0
with archivo.open(encoding="utf-8") as handle:
    for fila in csv.DictReader(handle):
        cubiertas += int(fila["LINE_COVERED"])
        perdidas += int(fila["LINE_MISSED"])
total = cubiertas + perdidas
porcentaje = (cubiertas * 100 / total) if total else 0.0
print(f"Cobertura de líneas: {cubiertas}/{total} ({porcentaje:.1f} %)")
PY

exit "$ESTADO"
