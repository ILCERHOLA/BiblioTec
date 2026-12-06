<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · Reportes</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="panel"/></jsp:include>
  <div class="panel">
    <jsp:include page="/WEB-INF/vistas/fragmentos/lateral.jsp"><jsp:param name="activa" value="reportes"/></jsp:include>

    <main class="panel-contenido">
      <h1 class="titulo">Reportes</h1>
      <p class="subtitulo">Préstamos de un periodo y libros más prestados.</p>

      <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
      <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

      <form method="get" action="${ctx}/gestion/reportes" class="fila-inline">
        <div><label for="desde">Desde</label><input type="text" id="desde" name="desde" placeholder="AAAA-MM-DD" maxlength="10" value="${desde}"></div>
        <div><label for="hasta">Hasta</label><input type="text" id="hasta" name="hasta" placeholder="AAAA-MM-DD" maxlength="10" value="${hasta}"></div>
        <button type="submit" class="btn btn-verde">Generar</button>
        <c:if test="${not empty reporte}">
          <a class="btn btn-claro" href="${ctx}/gestion/reportes?desde=${desde}&hasta=${hasta}&formato=csv">Exportar CSV</a>
        </c:if>
      </form>

      <div class="bloque">
        <h2>Avisos por correo</h2>
        <p class="subtitulo" style="margin-bottom:10px">Se envían solos cada hora: 48 horas antes del vencimiento de un préstamo y 6 horas antes de que termine el recojo de una reserva. También puedes revisarlos ahora.</p>
        <form method="post" action="${ctx}/gestion/avisos">
          <button type="submit" class="btn btn-naranja">Enviar avisos ahora</button>
        </form>
      </div>

      <c:if test="${not empty reporte}">
        <div class="resumen">
          <div><strong>${reporte.total}</strong><span>Préstamos en el periodo</span></div>
          <div><strong>${reporte.devueltos}</strong><span>Devueltos</span></div>
          <div><strong>${reporte.vigentes}</strong><span>Vigentes</span></div>
          <div><strong>${reporte.vencidos}</strong><span>Vencidos sin devolver</span></div>
        </div>

        <h2 class="subseccion-rep">Libros más prestados</h2>
        <table class="tabla">
          <thead><tr><th>#</th><th>Título</th><th class="der">Préstamos</th></tr></thead>
          <tbody>
            <c:forEach var="l" items="${reporte.masPrestados}" varStatus="fila">
              <tr>
                <td>${fila.index + 1}</td>
                <td><c:out value="${l.titulo}"/></td>
                <td class="der">${l.prestamos}</td>
              </tr>
            </c:forEach>
            <c:if test="${empty reporte.masPrestados}">
              <tr><td colspan="3" style="text-align:center;color:#6b7488;padding:24px">No hay préstamos en este periodo.</td></tr>
            </c:if>
          </tbody>
        </table>

        <h2 class="subseccion-rep">Préstamos del periodo</h2>
        <table class="tabla">
          <thead>
            <tr><th>Usuario</th><th>Libro</th><th>Ejemplar</th><th>Prestado</th><th>Vence</th><th>Devuelto</th><th>Estado</th></tr>
          </thead>
          <tbody>
            <c:forEach var="p" items="${reporte.prestamos}">
              <tr>
                <td><c:out value="${p.usuario.codigo}"/></td>
                <td><c:out value="${p.ejemplar.libro.titulo}"/></td>
                <td><c:out value="${p.ejemplar.codigoBarras}"/></td>
                <td>${p.fechaPrestamoTexto}</td>
                <td>${p.fechaVencimientoTexto}</td>
                <td>${p.fechaDevolucionTexto}</td>
                <td>
                  <c:choose>
                    <c:when test="${not empty p.fechaDevolucion}"><span class="est-vigente">Devuelto</span></c:when>
                    <c:when test="${p.vencido}"><span class="est-prestado">Vencido</span></c:when>
                    <c:otherwise>Vigente</c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty reporte.prestamos}">
              <tr><td colspan="7" style="text-align:center;color:#6b7488;padding:24px">No hay préstamos en este periodo.</td></tr>
            </c:if>
          </tbody>
        </table>
      </c:if>
    </main>
  </div>
</body>
</html>
