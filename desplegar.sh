#!/usr/bin/env bash
#
# Compila, despliega el WAR en Apache Tomcat 10.1 y comprueba que responda.
#
# Usa como CATALINA_BASE un directorio propio del usuario (por defecto
# ./tomcat-base) y las bibliotecas del Tomcat instalado en TOMCAT_HOME
# (/usr/share/tomcat). Así se puede desplegar sin permisos de root.
#
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")" && pwd)"
CATALINA_HOME="${CATALINA_HOME:-/usr/share/tomcat}"
CATALINA_BASE="${CATALINA_BASE:-$RAIZ/../tomcat-base}"
APLICACION="shoppipai-catalogo-web"
PUERTO="${PUERTO:-8080}"
URL="http://127.0.0.1:$PUERTO/$APLICACION/"

if [[ ! -f "$CATALINA_HOME/bin/bootstrap.jar" ]]; then
    echo "ERROR: no se encontró Tomcat 10.1 en $CATALINA_HOME" >&2
    exit 1
fi

"$RAIZ/compilar.sh"

echo "==> Preparando CATALINA_BASE en $CATALINA_BASE"
mkdir -p "$CATALINA_BASE"/{conf,logs,temp,webapps,work}
for archivo in server.xml web.xml context.xml catalina.properties logging.properties catalina.policy jaspic-providers.xml; do
    if [[ ! -f "$CATALINA_BASE/conf/$archivo" && -f "$CATALINA_HOME/conf/$archivo" ]]; then
        cp "$CATALINA_HOME/conf/$archivo" "$CATALINA_BASE/conf/$archivo"
    fi
done
if [[ ! -f "$CATALINA_BASE/conf/tomcat-users.xml" ]]; then
    printf '%s\n' '<?xml version="1.0" encoding="UTF-8"?>' '<tomcat-users/>' \
        > "$CATALINA_BASE/conf/tomcat-users.xml"
fi

detener() {
    local pid_file="$CATALINA_BASE/tomcat.pid"
    if [[ -f "$pid_file" ]]; then
        local pid
        pid="$(cat "$pid_file")"
        if kill -0 "$pid" 2>/dev/null; then
            echo "==> Deteniendo Tomcat (PID $pid)"
            kill "$pid" 2>/dev/null || true
            for _ in 1 2 3 4 5 6 7 8 9 10; do
                kill -0 "$pid" 2>/dev/null || break
                sleep 1
            done
        fi
        rm -f "$pid_file"
    fi
}

detener

echo "==> Desplegando $APLICACION.war"
rm -rf "$CATALINA_BASE/webapps/$APLICACION" "$CATALINA_BASE/webapps/$APLICACION.war"
cp "$RAIZ/dist/$APLICACION.war" "$CATALINA_BASE/webapps/"

if (exec 3<>/dev/tcp/127.0.0.1/"$PUERTO") 2>/dev/null; then
    echo "ERROR: el puerto $PUERTO ya está ocupado por otro proceso." >&2
    echo "Deténgalo o ejecute: PUERTO=8081 ./desplegar.sh" >&2
    exit 1
fi

echo "==> Iniciando Tomcat 10.1 ($CATALINA_HOME)"
setsid nohup java \
    -Dcatalina.base="$CATALINA_BASE" \
    -Dcatalina.home="$CATALINA_HOME" \
    -Djava.io.tmpdir="$CATALINA_BASE/temp" \
    -Djava.util.logging.config.file="$CATALINA_BASE/conf/logging.properties" \
    -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager \
    -cp "$CATALINA_HOME/bin/bootstrap.jar:$CATALINA_HOME/bin/tomcat-juli.jar" \
    org.apache.catalina.startup.Bootstrap start \
    > "$CATALINA_BASE/logs/consola.log" 2>&1 &
echo $! > "$CATALINA_BASE/tomcat.pid"

echo "==> Esperando la aplicación en $URL"
for intento in $(seq 1 40); do
    if curl -fsS -o /dev/null "$URL"; then
        echo "==> Aplicación disponible en $URL (intento $intento)"
        exit 0
    fi
    sleep 1
done

echo "ERROR: la aplicación no respondió. Revise $CATALINA_BASE/logs/consola.log" >&2
tail -n 30 "$CATALINA_BASE/logs/consola.log" >&2
exit 1
