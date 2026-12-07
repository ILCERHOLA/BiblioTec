<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${idiomaActual}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · <fmt:message key="catalogo.h1"/></title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="catalogo"/></jsp:include>
  <main class="contenedor">
    <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>
    <c:if test="${not usuario.activo}">
      <div class="aviso aviso-info">
        <fmt:message key="catalogo.suspendida"/>
      </div>
    </c:if>

    <h1 class="titulo"><fmt:message key="catalogo.h1"/></h1>
    <p class="subtitulo"><fmt:message key="catalogo.sub"/></p>

    <div class="filtros">
      <form method="get" action="${ctx}/catalogo">
        <div>
          <label for="q"><fmt:message key="catalogo.buscar"/></label>
          <fmt:message key="catalogo.placeholder" var="ph"/>
          <input type="search" id="q" name="q" placeholder="<c:out value='${ph}'/>" value="<c:out value='${q}'/>">
        </div>
        <div>
          <label for="categoria"><fmt:message key="catalogo.categoria"/></label>
          <select id="categoria" name="categoria" onchange="this.form.submit()">
            <option value=""><fmt:message key="catalogo.todas"/></option>
            <c:forEach var="cat" items="${categorias}">
              <option value="${cat.id}" ${cat.id == categoriaSel ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
            </c:forEach>
          </select>
        </div>
      </form>
    </div>

    <div class="rejilla">
      <c:forEach var="l" items="${libros}">
        <a class="tarjeta-libro" href="${ctx}/libro?id=${l.id}">
          <span class="portada ${l.claseCubierta}"><c:out value="${l.titulo}"/></span>
          <span class="cuerpo">
            <span class="nombre"><c:out value="${l.titulo}"/></span>
            <span class="autor"><c:out value="${l.autores}"/></span>
            <c:choose>
              <c:when test="${l.disponibles > 0}">
                <span class="disp disp-si"><fmt:message key="${l.disponibles == 1 ? 'catalogo.disp.uno' : 'catalogo.disp.varios'}"><fmt:param>${l.disponibles}</fmt:param></fmt:message></span>
              </c:when>
              <c:otherwise>
                <span class="disp disp-no"><fmt:message key="catalogo.sinDisp"/></span>
              </c:otherwise>
            </c:choose>
          </span>
        </a>
      </c:forEach>
      <c:if test="${empty libros}">
        <p class="vacio"><fmt:message key="catalogo.vacio"/></p>
      </c:if>
    </div>
  </main>
</body>
</html>
