<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · Gestionar usuarios</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="panel"/></jsp:include>
  <div class="panel">
    <jsp:include page="/WEB-INF/vistas/fragmentos/lateral.jsp"><jsp:param name="activa" value="usuarios"/></jsp:include>

    <main class="panel-contenido">
      <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
      <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

      <c:choose>
        <%-- ===== Formulario de usuario (nuevo / editar) ===== --%>
        <c:when test="${modo == 'form'}">
          <a class="volver" href="${ctx}/gestion/usuarios">&#8249; Volver a usuarios</a>
          <h1 class="titulo">${empty editado ? 'Nuevo usuario' : 'Editar usuario'}</h1>
          <p class="subtitulo">El administrador puede asignar cualquier rol; el bibliotecario, solo estudiante o docente.</p>
          <form class="formulario" method="post" action="${ctx}/gestion/usuarios">
            <input type="hidden" name="accion" value="guardarUsuario">
            <c:if test="${not empty editado}"><input type="hidden" name="id" value="${editado.id}"></c:if>
            <div class="fila-campos">
              <div>
                <label for="codigo">Código</label>
                <c:choose>
                  <c:when test="${empty editado}">
                    <input type="text" id="codigo" name="codigo" maxlength="15" required>
                  </c:when>
                  <c:otherwise>
                    <input type="text" id="codigo" value="<c:out value='${editado.codigo}'/>" disabled>
                  </c:otherwise>
                </c:choose>
              </div>
              <div>
                <label for="rol">Rol</label>
                <select id="rol" name="rol" required>
                  <option value="">Seleccione…</option>
                  <c:forEach var="r" items="${rolesPermitidos}">
                    <option value="${r.valor}" ${editado.rol == r ? 'selected' : ''}>${r.valor}</option>
                  </c:forEach>
                </select>
              </div>
            </div>
            <div class="fila-campos">
              <div>
                <label for="nombres">Nombres</label>
                <input type="text" id="nombres" name="nombres" maxlength="60" required value="<c:out value='${editado.nombres}'/>">
              </div>
              <div>
                <label for="apellidos">Apellidos</label>
                <input type="text" id="apellidos" name="apellidos" maxlength="60" required value="<c:out value='${editado.apellidos}'/>">
              </div>
            </div>
            <div class="campo">
              <label for="correo">Correo</label>
              <input type="text" id="correo" name="correo" maxlength="100" required value="<c:out value='${editado.correo}'/>">
            </div>
            <c:if test="${empty editado}">
              <div class="campo">
                <label for="clave">Contraseña inicial</label>
                <input type="password" id="clave" name="clave" required placeholder="Mínimo 8 caracteres" autocomplete="new-password">
              </div>
            </c:if>
            <div class="botones">
              <button type="submit" class="btn btn-verde">Guardar</button>
              <a class="btn btn-claro" href="${ctx}/gestion/usuarios">Cancelar</a>
            </div>
          </form>

          <c:if test="${not empty editado}">
            <div class="bloque">
              <h2>Restablecer contraseña</h2>
              <form method="post" action="${ctx}/gestion/usuarios" class="fila-inline">
                <input type="hidden" name="accion" value="restablecerClave">
                <input type="hidden" name="id" value="${editado.id}">
                <div><label for="nuevaClave">Nueva contraseña</label><input type="password" id="nuevaClave" name="clave" required placeholder="Mínimo 8 caracteres" autocomplete="new-password"></div>
                <button type="submit" class="btn btn-naranja">Restablecer</button>
              </form>
            </div>
          </c:if>
        </c:when>

        <%-- ===== Lista de usuarios ===== --%>
        <c:otherwise>
          <div class="barra-titulo">
            <div>
              <h1 class="titulo">Gestionar usuarios</h1>
              <p class="subtitulo">Registra usuarios, asigna roles y suspende o reactiva cuentas.</p>
            </div>
            <a class="btn btn-verde" href="${ctx}/gestion/usuarios?modo=form">Nuevo usuario</a>
          </div>
          <form method="get" action="${ctx}/gestion/usuarios" class="fila-inline" style="margin-bottom:14px">
            <div><label for="q">Buscar</label><input type="text" id="q" name="q" placeholder="Código, nombre o correo" value="<c:out value='${q}'/>"></div>
            <div>
              <label for="filtroRol">Rol</label>
              <select id="filtroRol" name="rol">
                <option value="">Todos</option>
                <c:forEach var="r" items="${roles}">
                  <option value="${r.valor}" ${rolFiltro == r ? 'selected' : ''}>${r.valor}</option>
                </c:forEach>
              </select>
            </div>
            <button type="submit" class="btn">Filtrar</button>
          </form>
          <table class="tabla">
            <thead>
              <tr><th>Código</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th class="der">Acción</th></tr>
            </thead>
            <tbody>
              <c:forEach var="u" items="${usuarios}">
                <tr>
                  <td><c:out value="${u.codigo}"/></td>
                  <td><c:out value="${u.nombreCompleto}"/></td>
                  <td><c:out value="${u.correo}"/></td>
                  <td><c:out value="${u.rolEtiqueta}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${u.activo}"><span class="est-vigente">Activo</span></c:when>
                      <c:otherwise><span class="est-prestado">Suspendido</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="der">
                    <div class="acciones-fila">
                      <c:if test="${rolesPermitidos.contains(u.rol)}">
                      <a class="btn btn-claro btn-chico" href="${ctx}/gestion/usuarios?modo=form&id=${u.id}">Editar</a>
                      <c:if test="${u.id != actorId}">
                        <form method="post" action="${ctx}/gestion/usuarios">
                          <input type="hidden" name="accion" value="cambiarEstado">
                          <input type="hidden" name="id" value="${u.id}">
                          <input type="hidden" name="nuevo" value="${u.activo ? 'suspender' : 'activar'}">
                          <button type="submit" class="btn ${u.activo ? 'btn-naranja' : 'btn-verde'} btn-chico">${u.activo ? 'Suspender' : 'Reactivar'}</button>
                        </form>
                      </c:if>
                      </c:if>
                    </div>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty usuarios}">
                <tr><td colspan="6" style="text-align:center;color:#6b7488;padding:24px">No hay usuarios con ese criterio.</td></tr>
              </c:if>
            </tbody>
          </table>
        </c:otherwise>
      </c:choose>
    </main>
  </div>
</body>
</html>
