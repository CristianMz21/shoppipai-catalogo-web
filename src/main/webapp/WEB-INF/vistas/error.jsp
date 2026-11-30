<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Error en la aplicación" scope="request" />
<%@ include file="/WEB-INF/includes/cabecera.jspf" %>

<section class="tarjeta tarjeta-error">
    <h1>No fue posible completar la operación</h1>
    <p class="codigo-error">
        Código HTTP:
        <strong>${requestScope['javax.servlet.error.status_code']}</strong>
    </p>
    <p><c:out value="${requestScope['javax.servlet.error.message']}" /></p>
    <a class="boton boton-primario" href="${pageContext.request.contextPath}/productos">Volver al catálogo</a>
</section>

<%@ include file="/WEB-INF/includes/pie.jspf" %>
