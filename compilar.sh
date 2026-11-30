#!/usr/bin/env bash
#
# Compila las clases Java y ensambla el WAR de la aplicación.
# Requiere JDK 21 y Tomcat 9 (para servlet-api.jar y jsp-api.jar).
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
TOMCAT_HOME="${TOMCAT_HOME:-/opt/tomcat}"
SERVLET_API="$TOMCAT_HOME/lib/servlet-api.jar"
JSP_API="$TOMCAT_HOME/lib/jsp-api.jar"
DRIVER="$RAIZ/lib/mysql-connector-j-8.4.0.jar"
DESTINO="$RAIZ/dist/shoppipai-catalogo-web"

if [[ ! -f "$SERVLET_API" ]]; then
    echo "ERROR: no se encontró $SERVLET_API" >&2
    echo "Defina TOMCAT_HOME con la ruta de Tomcat 9 e intente de nuevo." >&2
    exit 1
fi
if [[ ! -f "$DRIVER" ]]; then
    echo "ERROR: no se encontró el driver JDBC en $DRIVER" >&2
    exit 1
fi

echo "==> Limpiando artefactos anteriores"
rm -rf "$RAIZ/build" "$RAIZ/dist"
mkdir -p "$RAIZ/build/classes" "$DESTINO/WEB-INF/classes" "$DESTINO/WEB-INF/lib"

echo "==> Compilando fuentes Java"
mapfile -t FUENTES < <(find "$RAIZ/src/main/java" -name '*.java' | sort)
javac -encoding UTF-8 -Xlint:all \
    -cp "$SERVLET_API:$JSP_API:$DRIVER" \
    -d "$RAIZ/build/classes" \
    "${FUENTES[@]}"

echo "==> Copiando recursos web"
cp -R "$RAIZ/src/main/webapp/." "$DESTINO/"
cp -R "$RAIZ/build/classes/." "$DESTINO/WEB-INF/classes/"
cp "$RAIZ"/lib/*.jar "$DESTINO/WEB-INF/lib/"

echo "==> Empaquetando WAR"
(
    cd "$DESTINO"
    jar --create --file "$RAIZ/dist/shoppipai-catalogo-web.war" .
)

echo "==> Listo: $RAIZ/dist/shoppipai-catalogo-web.war"
