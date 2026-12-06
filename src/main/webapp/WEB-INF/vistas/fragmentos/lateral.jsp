<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Menu lateral del panel del bibliotecario. Parametro: activa = prestamo | devolucion | libros | usuarios | multas | reportes --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<aside class="lateral">
  <a href="${ctx}/prestamos?vista=prestamo" class="${param.activa == 'prestamo' ? 'activo' : ''}">Registrar préstamo</a>
  <a href="${ctx}/prestamos?vista=devolucion" class="${param.activa == 'devolucion' ? 'activo' : ''}">Registrar devolución</a>
  <a href="${ctx}/gestion/libros" class="${param.activa == 'libros' ? 'activo' : ''}">Gestionar libros</a>
  <a href="${ctx}/gestion/usuarios" class="${param.activa == 'usuarios' ? 'activo' : ''}">Gestionar usuarios</a>
  <a href="${ctx}/prestamos?vista=multas" class="${param.activa == 'multas' ? 'activo' : ''}">Multas</a>
  <a href="${ctx}/gestion/reportes" class="${param.activa == 'reportes' ? 'activo' : ''}">Reportes</a>
</aside>
