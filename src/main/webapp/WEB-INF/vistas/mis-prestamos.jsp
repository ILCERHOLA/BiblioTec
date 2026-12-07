<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${idiomaActual}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · <fmt:message key="mp.h1"/></title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="prestamos"/></jsp:include>
  <main class="contenedor">
    <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

    <h1 class="titulo"><fmt:message key="mp.h1"/></h1>
    <p class="subtitulo">
      <c:out value="${usuario.nombreCompleto}"/> · <fmt:message key="rol.${usuario.rol == 'DOCENTE' ? 'docente' : 'estudiante'}"/> ·
      <fmt:message key="mp.limite"><fmt:param>${limite}</fmt:param></fmt:message>
    </p>

    <table class="tabla">
      <thead>
        <tr><th><fmt:message key="mp.th.titulo"/></th><th><fmt:message key="mp.th.prestado"/></th><th><fmt:message key="mp.th.vence"/></th><th><fmt:message key="mp.th.estado"/></th><th class="der"><fmt:message key="mp.th.accion"/></th></tr>
      </thead>
      <tbody>
        <c:forEach var="p" items="${prestamos}">
          <tr>
            <td><c:out value="${p.ejemplar.libro.titulo}"/></td>
            <td>${p.fechaPrestamoTexto}</td>
            <td>${p.fechaVencimientoTexto}</td>
            <td>
              <c:choose>
                <c:when test="${p.vencido}"><span class="est-vencido"><fmt:message key="mp.est.vencido"/></span></c:when>
                <c:otherwise><span class="est-vigente"><fmt:message key="mp.est.vigente"/></span></c:otherwise>
              </c:choose>
            </td>
            <td class="der">
              <c:choose>
                <c:when test="${p.vencido}">
                  <a class="btn btn-naranja btn-chico" href="#multas"><fmt:message key="mp.verMulta"/></a>
                </c:when>
                <c:when test="${p.renovaciones == 0}">
                  <form method="post" action="${ctx}/mis-prestamos">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit" class="btn btn-chico"><fmt:message key="mp.renovar"/></button>
                  </form>
                </c:when>
                <c:otherwise><span class="subtitulo" style="margin:0"><fmt:message key="mp.yaRenovado"/></span></c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty prestamos}">
          <tr><td colspan="5" style="text-align:center;color:#6b7488;padding:24px"><fmt:message key="mp.sinPrestamos"/></td></tr>
        </c:if>
      </tbody>
    </table>

    <c:if test="${not empty reservas}">
      <h2 class="subseccion"><fmt:message key="mp.reservas"/></h2>
      <table class="tabla">
        <thead>
          <tr><th><fmt:message key="mp.th.titulo"/></th><th><fmt:message key="mp.th.ejemplar"/></th><th><fmt:message key="mp.th.recoger"/></th><th class="der"><fmt:message key="mp.th.accion"/></th></tr>
        </thead>
        <tbody>
          <c:forEach var="r" items="${reservas}">
            <tr>
              <td><c:out value="${r.ejemplar.libro.titulo}"/></td>
              <td><c:out value="${r.ejemplar.codigoBarras}"/></td>
              <td>${r.limiteTexto}</td>
              <td class="der">
                <form method="post" action="${ctx}/mis-prestamos">
                  <input type="hidden" name="accion" value="cancelarReserva">
                  <input type="hidden" name="id" value="${r.id}">
                  <button type="submit" class="btn btn-claro btn-chico"><fmt:message key="mp.cancelar"/></button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:if>

    <h2 class="subseccion"><fmt:message key="mp.historial"/></h2>
    <table class="tabla">
      <thead>
        <tr><th><fmt:message key="mp.th.titulo"/></th><th><fmt:message key="mp.th.prestado"/></th><th><fmt:message key="mp.th.vencia"/></th><th><fmt:message key="mp.th.devuelto"/></th><th class="der"><fmt:message key="mp.th.resultado"/></th></tr>
      </thead>
      <tbody>
        <c:forEach var="h" items="${historial}">
          <tr>
            <td><c:out value="${h.ejemplar.libro.titulo}"/></td>
            <td>${h.fechaPrestamoTexto}</td>
            <td>${h.fechaVencimientoTexto}</td>
            <td>${h.fechaDevolucionTexto}</td>
            <td class="der">
              <c:choose>
                <c:when test="${h.devueltoConRetraso}"><span class="est-vencido"><fmt:message key="mp.conRetraso"><fmt:param>${h.diasRetrasoDevolucion}</fmt:param></fmt:message></span></c:when>
                <c:otherwise><span class="est-vigente"><fmt:message key="mp.aTiempo"/></span></c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty historial}">
          <tr><td colspan="5" style="text-align:center;color:#6b7488;padding:24px"><fmt:message key="mp.sinHistorial"/></td></tr>
        </c:if>
      </tbody>
    </table>

    <c:if test="${not empty multas}">
      <section class="multas" id="multas">
        <h2><fmt:message key="mp.multas"/></h2>
        <div class="resumen">
          <fmt:message key="${multas.size() == 1 ? 'mp.multas.resumen.una' : 'mp.multas.resumen.varias'}"><fmt:param>${multas.size()}</fmt:param><fmt:param>${multasDias}</fmt:param></fmt:message> ·
          <strong><fmt:message key="mp.multas.total"><fmt:param>${multasTotal}</fmt:param></fmt:message></strong>
        </div>
        <div class="detalle-multa"><fmt:message key="mp.multas.detalle"/></div>
      </section>
    </c:if>

    <div class="pie-acciones"><a class="btn" href="${ctx}/catalogo"><fmt:message key="mp.irCatalogo"/></a></div>
  </main>
</body>
</html>
