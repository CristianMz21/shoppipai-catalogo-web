<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="titulo" value="Catálogo de productos" scope="request" />
<%@ include file="/WEB-INF/includes/cabecera.jspf" %>

<div class="encabezado-seccion">
    <div>
        <h1>Catálogo de productos</h1>
        <p class="subtitulo">Registros almacenados en la tabla <code>producto</code> de la base de datos <code>shoppipai</code>.</p>
    </div>
    <a class="boton boton-primario" href="${pageContext.request.contextPath}/productos?accion=nuevo">Nuevo producto</a>
</div>

<c:if test="${not empty param.aviso}">
    <div class="aviso" role="status">
        <c:choose>
            <c:when test="${param.aviso eq 'creado'}">El producto se registró correctamente en la base de datos.</c:when>
            <c:when test="${param.aviso eq 'actualizado'}">El producto se actualizó correctamente.</c:when>
            <c:when test="${param.aviso eq 'eliminado'}">El producto se eliminó correctamente.</c:when>
            <c:when test="${param.aviso eq 'no_encontrado'}">No se encontró el producto solicitado.</c:when>
            <c:otherwise>Operación completada.</c:otherwise>
        </c:choose>
    </div>
</c:if>

<c:choose>
    <c:when test="${empty productos}">
        <p class="vacio">No hay productos registrados. Use el botón «Nuevo producto» para crear el primero.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-contenedor">
            <table>
                <thead>
                <tr>
                    <th class="columna-id">ID</th>
                    <th>Modelo</th>
                    <th>Marca</th>
                    <th class="columna-numero">Precio</th>
                    <th class="columna-numero">Stock</th>
                    <th class="columna-acciones">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="producto" items="${productos}">
                    <tr>
                        <td class="columna-id">${producto.id}</td>
                        <td><strong><c:out value="${producto.modelo}" /></strong></td>
                        <td><c:out value="${producto.marca}" /></td>
                        <td class="columna-numero">
                            <fmt:formatNumber value="${producto.precio}" type="currency"
                                              currencySymbol="$" maxFractionDigits="0" />
                        </td>
                        <td class="columna-numero">${producto.stock}</td>
                        <td class="columna-acciones">
                            <a class="boton boton-secundario boton-pequeno"
                               href="${pageContext.request.contextPath}/productos?accion=editar&id=${producto.id}">Editar</a>
                            <form class="en-linea" method="post"
                                  action="${pageContext.request.contextPath}/productos"
                                  onsubmit="return confirm('¿Eliminar el producto seleccionado?');">
                                <input type="hidden" name="accion" value="eliminar" />
                                <input type="hidden" name="id" value="${producto.id}" />
                                <button type="submit" class="boton boton-peligro boton-pequeno">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="conteo">Total de productos: <strong>${fn:length(productos)}</strong></p>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/includes/pie.jspf" %>
