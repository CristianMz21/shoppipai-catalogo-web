#!/usr/bin/env bash
#
# Compila las clases Java y ensambla el WAR de la aplicación.
# Requiere JDK 21+ y Tomcat 10.1 (Jakarta EE 10). Las APIs se buscan en
# $TOMCAT_HOME/lib o en el sistema (Fedora: /usr/share/java).
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
TOMCAT_HOME="${TOMCAT_HOME:-/usr/share/tomcat}"
DRIVER="$RAIZ/lib/mysql-connector-j-8.4.0.jar"
DESTINO="$RAIZ/dist/shoppipai-catalogo-web"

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

if [[ -z "$SERVLET_API" ]]; then
    echo "ERROR: no se encontró la API de servlets de Tomcat 10.1." >&2
    echo "Instale tomcat-servlet-6.0-api o defina TOMCAT_HOME con la ruta de Tomcat 10.1." >&2
    exit 1
fi
if [[ -z "$JSP_API" ]]; then
    echo "ERROR: no se encontró la API de JSP de Tomcat 10.1." >&2
    echo "Instale tomcat-jsp-3.1-api." >&2
    exit 1
fi
if [[ ! -f "$DRIVER" ]]; then
    echo "ERROR: no se encontró el driver JDBC en $DRIVER" >&2
    exit 1
fi

echo "==> API de servlets : $SERVLET_API"
echo "==> API de JSP      : $JSP_API"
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
