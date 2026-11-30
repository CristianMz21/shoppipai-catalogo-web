<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="titulo" value="Bitácora de peticiones HTTP" scope="request" />
<%@ include file="/WEB-INF/includes/cabecera.jspf" %>

<div class="encabezado-seccion">
    <div>
        <h1>Bitácora de peticiones HTTP</h1>
        <p class="subtitulo">
            Últimas 30 peticiones atendidas por el servlet, con el método HTTP, la ruta,
            los parámetros recibidos y el código de respuesta.
        </p>
    </div>
</div>

<c:choose>
    <c:when test="${empty applicationScope.bitacora}">
        <p class="vacio">Todavía no se han registrado peticiones.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-contenedor">
            <table>
                <thead>
                <tr>
                    <th>Hora</th>
                    <th>Método</th>
                    <th>Ruta</th>
                    <th>Parámetros</th>
                    <th class="columna-numero">Estado</th>
                    <th class="columna-numero">Duración</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="registro" items="${applicationScope.bitacora}">
                    <tr>
                        <td>${registro.hora}</td>
                        <td>
                            <span class="metodo metodo-${fn:toLowerCase(registro.metodo)}">
                                ${registro.metodo}
                            </span>
                        </td>
                        <td><code><c:out value="${registro.ruta}" /></code></td>
                        <td><code><c:out value="${registro.parametros}" /></code></td>
                        <td class="columna-numero">${registro.estado}</td>
                        <td class="columna-numero">${registro.milisegundos} ms</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/includes/pie.jspf" %>
