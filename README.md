# Shoppipai · Catálogo web

Aplicación web del catálogo de productos de **Shoppipai**, desarrollada como evidencia
**GA7-220501096-AA2-EV02** del programa *Análisis y Desarrollo de Software* del SENA
(ficha 3336101).

La aplicación implementa un CRUD completo sobre MySQL con formularios HTML, servlets,
JSP, JSTL y JDBC, y mantiene el código versionado con Git.

## Cumplimiento del instrumento

| Indicador | Implementación |
| --- | --- |
| El código contiene formularios HTML con servlets | Formularios de creación y edición en `formulario.jsp`, procesados por `ProductoServlet` |
| Utiliza los métodos GET y POST para uso de parámetros | GET para consultar y editar; POST para crear, actualizar y eliminar; bitácora HTTP visible en la aplicación |
| Implementa elementos de JSP | Directivas `page`, `taglib` e `include`; acciones `jsp:forward`; expresiones EL; JSTL `c:forEach`, `c:if`, `c:choose`, `fmt:formatNumber` |
| Utiliza herramientas para versionamiento del código | Repositorio Git con commits convencionales y remoto en GitHub |

## Arquitectura

```
shoppipai-catalogo-web/
├── src/main/java/co/edu/sena/shoppipai/
│   ├── modelo/Producto.java          Objeto de transferencia del producto
│   ├── datos/GestorConexion.java     Conexión JDBC centralizada
│   ├── datos/ProductoDAO.java        CRUD con PreparedStatement
│   └── web/
│       ├── ProductoServlet.java      Controlador GET/POST
│       ├── FiltroCodificacion.java   UTF-8 en peticiones y respuestas
│       ├── FiltroBitacora.java       Registro de peticiones HTTP
│       └── RegistroPeticion.java     Entrada de la bitácora
├── src/main/webapp/
│   ├── index.jsp                     Redirección al catálogo
│   ├── css/estilos.css               Presentación
│   └── WEB-INF/
│       ├── web.xml                   Configuración de servlet, filtros y errores
│       ├── includes/                 Cabecera y pie reutilizables
│       └── vistas/                   lista.jsp, formulario.jsp, bitacora.jsp, error.jsp
├── src/test/java/                    Pruebas unitarias con JUnit 5 y Mockito
├── db/esquema.sql                    Base de datos y datos iniciales
├── lib/                              Driver JDBC de MySQL y JSTL
├── compilar.sh                       Compilación y empaquetado del WAR
├── desplegar.sh                      Despliegue en Tomcat
├── descargar-pruebas.sh              Dependencias de prueba con checksum
└── probar.sh                         Pruebas, cobertura y reporte JaCoCo
```

La aplicación sigue una separación en capas: **modelo** (datos), **datos** (persistencia),
**web** (controladores y filtros) y **vistas** (JSP). El servlet no contiene SQL y el DAO
no conoce peticiones HTTP.

## Tecnologías

- Java 21 (Temurin)
- Apache Tomcat 10.1.61 (Jakarta EE 10)
- MySQL 8.0
- JDBC con MySQL Connector/J 8.4.0
- Jakarta Servlet 6.0, Jakarta Server Pages 3.1, JSTL 3.0, EL 5.0
- Git y GitHub

## Puesta en marcha

### 1. Base de datos

```bash
docker run --name shoppipai-jdbc -p 3307:3306 \
  -e MYSQL_DATABASE=shoppipai \
  -e MYSQL_USER=shoppipai \
  -e MYSQL_PASSWORD=shoppipai2026 \
  -e MYSQL_ROOT_PASSWORD=shoppipai_root \
  -d mysql:8.0

mysql -h 127.0.0.1 -P 3307 -u shoppipai -pshoppipai2026 shoppipai < db/esquema.sql
```

La conexión se puede ajustar con las variables de entorno `SHOPPIPAI_DB_URL`,
`SHOPPIPAI_DB_USER` y `SHOPPIPAI_DB_PASSWORD`.

### 2. Compilación

```bash
./compilar.sh
```

El script detecta las APIs de Tomcat 10.1 (Fedora: `tomcat-servlet-6.0-api` y
`tomcat-jsp-3.1-api` en `/usr/share/tomcat/lib` o `/usr/share/java`), compila las
clases, copia los recursos web y genera `dist/shoppipai-catalogo-web.war`.
Si Tomcat está en otra ruta: `export TOMCAT_HOME=/ruta/a/apache-tomcat-10.1`.

### 3. Despliegue

```bash
./desplegar.sh
```

El script crea un `CATALINA_BASE` propio del usuario en `../tomcat-base` (con las
bibliotecas y la configuración del Tomcat instalado), despliega el WAR, inicia el
servidor y espera a que responda. La aplicación queda disponible en
<http://localhost:8080/shoppipai-catalogo-web/>. Se puede cambiar el puerto con
`PUERTO=8081 ./desplegar.sh` y la ruta base con `CATALINA_BASE=/ruta/base`.

## Rutas

| Método | Ruta | Acción |
| --- | --- | --- |
| GET | `/productos` | Lista los productos |
| GET | `/productos?accion=nuevo` | Muestra el formulario de creación |
| GET | `/productos?accion=editar&id=4` | Muestra el formulario de edición |
| GET | `/productos?accion=bitacora` | Muestra las últimas peticiones HTTP |
| POST | `/productos` con `accion=crear` | Inserta un producto |
| POST | `/productos` con `accion=actualizar` | Actualiza un producto |
| POST | `/productos` con `accion=eliminar` | Elimina un producto |

Después de cada POST exitoso se aplica el patrón **Post/Redirect/Get** para evitar
envíos duplicados.

## Elementos de JSP utilizados

| Elemento | Dónde se usa |
| --- | --- |
| Directiva `page` | Todas las vistas, con `contentType` y `pageEncoding` UTF-8 |
| Directiva `taglib` | `c`, `fmt` y `fn` en las vistas |
| Directiva `include` | Cabecera y pie comunes en `WEB-INF/includes` |
| Acción `jsp:forward` | `index.jsp` redirige al catálogo |
| Expresiones EL | `${producto.modelo}`, `${pageContext.request.contextPath}` |
| JSTL `c:forEach` | Recorrido de productos y de la bitácora |
| JSTL `c:if`, `c:choose` | Avisos, errores y estados vacíos |
| JSTL `fmt:formatNumber` | Precio en formato de moneda |
| Objetos implícitos | `pageContext`, `applicationScope`, `param` |

## Capturas

![Catálogo de productos](docs/capturas/fig1_lista_creado.png)

![Formulario de creación](docs/capturas/fig2_formulario_nuevo.png)

![Bitácora de peticiones HTTP](docs/capturas/fig7_bitacora.png)

## Versionamiento

El proyecto se construyó con commits convencionales (`feat`, `fix`, `docs`, `build`,
`chore`). El historial completo se consulta con:

```bash
git log --oneline --graph --decorate
```

Repositorio remoto: <https://github.com/CristianMz21/shoppipai-catalogo-web>

## Calidad del código

Las pruebas unitarias se ejecutan con JUnit 5 y Mockito, y la cobertura se mide con
JaCoCo. `probar.sh` descarga las dependencias de prueba (versiones fijas y SHA-256),
compila, ejecuta los 45 casos y genera los reportes en `build/jacoco/` y
`build/test-results/`:

```bash
./probar.sh
```

El proyecto se analiza con SonarQube (`sonar-project.properties`). El token no se
versiona; se pasa por variable de entorno:

```bash
./probar.sh
export SONAR_TOKEN=<token>
sonar-scanner
```

El análisis importa la cobertura de JaCoCo y los resultados de JUnit. Estado actual:
0 bugs, 0 vulnerabilidades, 0 code smells, cobertura de líneas del 93,5 % y
Quality Gate en OK.

## Autor

Cristian Zaid Arellano Muñoz  
Tecnología en Análisis y Desarrollo de Software — SENA  
Ficha 3336101
