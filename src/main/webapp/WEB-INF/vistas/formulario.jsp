<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="esCreacion" value="${modo eq 'crear'}" />
<c:set var="titulo" value="${esCreacion ? 'Nuevo producto' : 'Editar producto'}" scope="request" />
<%@ include file="/WEB-INF/includes/cabecera.jspf" %>

<div class="encabezado-seccion">
    <div>
        <h1>${esCreacion ? 'Nuevo producto' : 'Editar producto'}</h1>
        <p class="subtitulo">
            ${esCreacion
                ? 'Registre un producto nuevo en el catálogo de Shoppipai.'
                : 'Modifique los datos del producto seleccionado.'}
        </p>
    </div>
</div>

<c:if test="${not empty errores}">
    <div class="errores" role="alert">
        <p class="errores-titulo">Revise la información ingresada:</p>
        <ul>
            <c:forEach var="error" items="${errores}">
                <li><c:out value="${error}" /></li>
            </c:forEach>
        </ul>
    </div>
</c:if>

<section class="tarjeta formulario-tarjeta">
    <form method="post" action="${pageContext.request.contextPath}/productos" class="formulario">
        <input type="hidden" name="accion" value="${esCreacion ? 'crear' : 'actualizar'}" />
        <c:if test="${not esCreacion}">
            <input type="hidden" name="id" value="${producto.id}" />
        </c:if>

        <div class="campo">
            <label for="modelo">Modelo</label>
            <input type="text" id="modelo" name="modelo" maxlength="60" required
                   placeholder="Ej. Runner Lite 24"
                   value="<c:out value='${producto.modelo}' />" />
            <p class="ayuda">Nombre comercial con el que se identifica el producto.</p>
        </div>

        <div class="campo">
            <label for="marca">Marca</label>
            <input type="text" id="marca" name="marca" maxlength="40" required
                   placeholder="Ej. Shoppipai"
                   value="<c:out value='${producto.marca}' />" />
        </div>

        <div class="fila-campos">
            <div class="campo">
                <label for="precio">Precio unitario (COP)</label>
                <input type="number" id="precio" name="precio" min="0.01" step="0.01" required
                       placeholder="189900"
                       value="${producto.precio}" />
            </div>
            <div class="campo">
                <label for="stock">Stock</label>
                <input type="number" id="stock" name="stock" min="0" step="1" required
                       placeholder="40"
                       value="${producto.stock}" />
            </div>
        </div>

        <div class="acciones-formulario">
            <button type="submit" class="boton boton-primario">
                ${esCreacion ? 'Guardar producto' : 'Actualizar producto'}
            </button>
            <a class="boton boton-secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/includes/pie.jspf" %>
