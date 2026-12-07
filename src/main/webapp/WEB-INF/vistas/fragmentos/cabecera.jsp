<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Barra superior comun a P2 a P5. Parametro: activo = catalogo | prestamos | panel --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<header class="barra">
  <a class="marca" href="${ctx}/${usuario.rol == 'BIBLIOTECARIO' or usuario.rol == 'ADMIN' ? 'prestamos' : 'catalogo'}">
    <svg viewBox="0 0 24 24" fill="none" stroke="#f0a030" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 19.5V5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2"/><path d="M4 19.5A2.5 2.5 0 0 0 6.5 22H19"/></svg>
    BiblioTec
    <c:if test="${usuario.rol == 'BIBLIOTECARIO' or usuario.rol == 'ADMIN'}">
      <span class="insignia"><fmt:message key="${usuario.rol == 'ADMIN' ? 'rol.admin' : 'rol.bibliotecario'}"/></span>
    </c:if>
  </a>
  <nav class="barra-links">
    <c:choose>
      <c:when test="${usuario.rol == 'BIBLIOTECARIO' or usuario.rol == 'ADMIN'}">
        <a href="${ctx}/prestamos" class="${param.activo == 'panel' ? 'activo' : ''}"><fmt:message key="nav.panel"/></a>
        <a href="${ctx}/catalogo" class="${param.activo == 'catalogo' ? 'activo' : ''}"><fmt:message key="nav.verCatalogo"/></a>
      </c:when>
      <c:otherwise>
        <a href="${ctx}/catalogo" class="${param.activo == 'catalogo' ? 'activo' : ''}"><fmt:message key="nav.catalogo"/></a>
        <a href="${ctx}/mis-prestamos" class="${param.activo == 'prestamos' ? 'activo' : ''}"><fmt:message key="nav.misPrestamos"/></a>
      </c:otherwise>
    </c:choose>
    <span class="idiomas">
      <a href="${ctx}/idioma?lang=es" class="${idiomaActual == 'es' ? 'activo' : ''}">ES</a>
      <a href="${ctx}/idioma?lang=en" class="${idiomaActual == 'en' ? 'activo' : ''}">EN</a>
    </span>
    <form method="post" action="${ctx}/logout"><button type="submit"><fmt:message key="nav.salir"/></button></form>
  </nav>
</header>
