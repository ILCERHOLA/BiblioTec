<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${idiomaActual}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · <fmt:message key="libro.titulo"/></title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="catalogo"/></jsp:include>
  <main class="contenedor">
    <a class="volver" href="${ctx}/catalogo">&#8249; <fmt:message key="libro.volver"/></a>

    <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

    <article class="detalle">
      <div class="portada ${libro.claseCubierta}"><c:out value="${libro.titulo}"/></div>
      <div class="info">
        <div class="categoria"><c:out value="${libro.categoria}"/></div>
        <h1><c:out value="${libro.titulo}"/></h1>
        <div class="autores"><c:out value="${libro.autores}"/></div>

        <div class="datos">
          <div><span class="dato-et"><fmt:message key="libro.editorial"/></span><span class="dato-val"><c:out value="${libro.editorial}"/></span></div>
          <div><span class="dato-et"><fmt:message key="libro.anio"/></span><span class="dato-val"><c:out value="${libro.anio}"/></span></div>
          <div><span class="dato-et">ISBN</span><span class="dato-val"><c:out value="${libro.isbn}"/></span></div>
          <div><span class="dato-et"><fmt:message key="libro.ubicacion"/></span><span class="dato-val"><c:out value="${libro.ubicacion}"/></span></div>
        </div>

        <div class="estado-libro ${libro.disponibles > 0 ? '' : 'sin'}">
          <c:choose>
            <c:when test="${libro.disponibles > 0}">
              <strong><fmt:message key="libro.disp"><fmt:param>${libro.disponibles}</fmt:param><fmt:param>${libro.ejemplares}</fmt:param></fmt:message></strong>
            </c:when>
            <c:otherwise>
              <strong><fmt:message key="libro.sinDisp"><fmt:param>${libro.ejemplares}</fmt:param></fmt:message></strong>
            </c:otherwise>
          </c:choose>
          <div><fmt:message key="libro.plazo"><fmt:param>${plazoDias}</fmt:param></fmt:message></div>
        </div>

        <c:if test="${usuario.rol == 'ESTUDIANTE' or usuario.rol == 'DOCENTE'}">
          <div class="acciones">
            <form method="post" action="${ctx}/libro">
              <input type="hidden" name="id" value="${libro.id}">
              <button type="submit" name="accion" value="prestamo" class="btn btn-verde"
                      ${libro.disponibles > 0 and usuario.activo ? '' : 'disabled'}><fmt:message key="libro.btnPrestamo"/></button>
              <button type="submit" name="accion" value="reserva" class="btn btn-claro"
                      ${libro.disponibles > 0 and usuario.activo ? '' : 'disabled'}><fmt:message key="libro.btnReserva"/></button>
            </form>
          </div>
          <p class="nota"><fmt:message key="libro.nota"/></p>
        </c:if>
      </div>
    </article>

    <h2 class="subseccion"><fmt:message key="libro.ejemplares"/></h2>
    <table class="tabla">
      <thead>
        <tr><th><fmt:message key="libro.th.codigo"/></th><th><fmt:message key="libro.ubicacion"/></th><th class="der"><fmt:message key="libro.th.estado"/></th></tr>
      </thead>
      <tbody>
        <c:forEach var="e" items="${ejemplares}">
          <tr>
            <td><c:out value="${e.codigoBarras}"/></td>
            <td><c:out value="${e.ubicacion}"/></td>
            <td class="der">
              <c:choose>
                <c:when test="${e.estado.valor == 'disponible'}"><span class="est-vigente"><fmt:message key="libro.est.disponible"/></span></c:when>
                <c:when test="${e.estado.valor == 'prestado'}"><span class="est-prestado"><fmt:message key="libro.est.prestado"/></span></c:when>
                <c:otherwise><span class="est-prestado"><fmt:message key="libro.est.reservado"/></span></c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty ejemplares}">
          <tr><td colspan="3" style="text-align:center;color:#6b7488;padding:24px"><fmt:message key="libro.sinCirculacion"/></td></tr>
        </c:if>
      </tbody>
    </table>
  </main>
</body>
</html>
