#!/usr/bin/env bash
#
# Compila, despliega el WAR en Tomcat y reinicia el servidor.
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
TOMCAT_HOME="${TOMCAT_HOME:-/opt/tomcat}"
APLICACION="shoppipai-catalogo-web"

"$RAIZ/compilar.sh"

echo "==> Deteniendo Tomcat"
"$TOMCAT_HOME/bin/shutdown.sh" 2>/dev/null || true
sleep 2

echo "==> Desplegando $APLICACION"
rm -rf "$TOMCAT_HOME/webapps/$APLICACION" "$TOMCAT_HOME/webapps/$APLICACION.war"
cp "$RAIZ/dist/$APLICACION.war" "$TOMCAT_HOME/webapps/"

echo "==> Iniciando Tomcat"
"$TOMCAT_HOME/bin/startup.sh"

echo "==> Aplicación disponible en http://localhost:8080/$APLICACION/"
