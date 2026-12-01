#!/usr/bin/env bash
#
# Descarga las dependencias de prueba con versiones fijas y verifica su
# integridad con SHA-256. Los archivos quedan en .test-libs/ (ignorado por git).
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
DESTINO="$RAIZ/.test-libs"
BASE="https://repo1.maven.org/maven2"

mkdir -p "$DESTINO"

descargar() {
    local archivo="$1"
    local url="$2"
    local suma="$3"
    if [[ ! -f "$DESTINO/$archivo" ]]; then
        echo "==> Descargando $archivo"
        curl -fsSL -o "$DESTINO/$archivo" "$url"
    fi
    echo "$suma  $DESTINO/$archivo" | sha256sum -c --status \
        || { echo "ERROR: checksum inválido para $archivo" >&2; exit 1; }
}

descargar "junit-platform-console-standalone-1.11.4.jar" \
    "$BASE/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar" \
    "b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc"
descargar "mockito-core-5.14.2.jar" \
    "$BASE/org/mockito/mockito-core/5.14.2/mockito-core-5.14.2.jar" \
    "2296141c1e1f2e1ae35c08d36a9ab4563ecd66e03533fe82630a764e7aa49182"
descargar "byte-buddy-1.15.10.jar" \
    "$BASE/net/bytebuddy/byte-buddy/1.15.10/byte-buddy-1.15.10.jar" \
    "d8390d20685a41a2bdca640f958942cd91bcbf21c42470494bdf5752d9a07b14"
descargar "byte-buddy-agent-1.15.10.jar" \
    "$BASE/net/bytebuddy/byte-buddy-agent/1.15.10/byte-buddy-agent-1.15.10.jar" \
    "dedd53e846898a4c494cb917de1a2816e2f39e05d86568501576343f2d924ba1"
descargar "objenesis-3.3.jar" \
    "$BASE/org/objenesis/objenesis/3.3/objenesis-3.3.jar" \
    "02dfd0b0439a5591e35b708ed2f5474eb0948f53abf74637e959b8e4ef69bfeb"
descargar "h2-2.3.232.jar" \
    "$BASE/com/h2database/h2/2.3.232/h2-2.3.232.jar" \
    "8dae62d22db8982c3dcb3826edb9c727c5d302063a67eef7d63d82de401f07d3"
descargar "org.jacoco.agent-0.8.12-runtime.jar" \
    "$BASE/org/jacoco/org.jacoco.agent/0.8.12/org.jacoco.agent-0.8.12-runtime.jar" \
    "115e8e6e6593ca3a9892dfef695df4d487c706e59e71e64dc0ab95716ee02622"
descargar "org.jacoco.cli-0.8.12-nodeps.jar" \
    "$BASE/org/jacoco/org.jacoco.cli/0.8.12/org.jacoco.cli-0.8.12-nodeps.jar" \
    "594c01125b84864a7fc5a9efab19b71b7de36b27346863f6d7cd0cd45400ceb0"

echo "==> Dependencias de prueba disponibles en $DESTINO"
