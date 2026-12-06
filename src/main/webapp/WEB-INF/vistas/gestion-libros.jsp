<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · Gestionar libros</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <jsp:include page="/WEB-INF/vistas/fragmentos/cabecera.jsp"><jsp:param name="activo" value="panel"/></jsp:include>
  <div class="panel">
    <jsp:include page="/WEB-INF/vistas/fragmentos/lateral.jsp"><jsp:param name="activa" value="libros"/></jsp:include>

    <main class="panel-contenido">
      <c:if test="${not empty mensaje}"><div class="aviso aviso-ok"><c:out value="${mensaje}"/></div></c:if>
      <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

      <c:choose>
        <%-- ===== Formulario de libro (nuevo / editar) ===== --%>
        <c:when test="${modo == 'form'}">
          <h1 class="titulo">${empty libro ? 'Nuevo libro' : 'Editar libro'}</h1>
          <p class="subtitulo">Los autores se escriben separados por coma; si no existen, se crean.</p>
          <form class="formulario" method="post" action="${ctx}/gestion/libros">
            <input type="hidden" name="accion" value="guardarLibro">
            <c:if test="${not empty libro}"><input type="hidden" name="id" value="${libro.id}"></c:if>
            <div class="fila-campos">
              <div>
                <label for="isbn">ISBN</label>
                <input type="text" id="isbn" name="isbn" maxlength="17" required value="<c:out value='${libro.isbn}'/>">
              </div>
              <div>
                <label for="categoria">Categoría</label>
                <select id="categoria" name="categoria" required>
                  <option value="">Seleccione…</option>
                  <c:forEach var="cat" items="${categorias}">
                    <option value="${cat.id}" ${cat.id == libro.categoria.id ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
                  </c:forEach>
                </select>
              </div>
            </div>
            <div class="campo">
              <label for="titulo">Título</label>
              <input type="text" id="titulo" name="titulo" maxlength="150" required value="<c:out value='${libro.titulo}'/>">
            </div>
            <div class="campo">
              <label for="autores">Autores</label>
              <input type="text" id="autores" name="autores" required value="<c:out value='${autoresTexto}'/>" placeholder="Ian Sommerville, Otro Autor">
            </div>
            <div class="fila-campos">
              <div>
                <label for="editorial">Editorial</label>
                <input type="text" id="editorial" name="editorial" maxlength="80" value="<c:out value='${libro.editorial}'/>">
              </div>
              <div>
                <label for="anio">Año de publicación</label>
                <input type="text" id="anio" name="anio" maxlength="4" value="<c:out value='${libro.anioPublicacion}'/>">
              </div>
            </div>
            <div class="botones">
              <button type="submit" class="btn btn-verde">Guardar</button>
              <a class="btn btn-claro" href="${ctx}/gestion/libros">Cancelar</a>
            </div>
          </form>
        </c:when>

        <%-- ===== Ejemplares de un libro ===== --%>
        <c:when test="${modo == 'ejemplares'}">
          <a class="volver" href="${ctx}/gestion/libros">&#8249; Volver a libros</a>
          <h1 class="titulo">Ejemplares</h1>
          <p class="subtitulo"><c:out value="${libro.titulo}"/> · ISBN <c:out value="${libro.isbn}"/></p>
          <table class="tabla">
            <thead>
              <tr><th>Código de barras</th><th>Ubicación</th><th>Estado</th><th class="der">Acción</th></tr>
            </thead>
            <tbody>
              <c:forEach var="e" items="${ejemplares}">
                <tr>
                  <td><c:out value="${e.codigoBarras}"/></td>
                  <td><c:out value="${e.ubicacion}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${e.estado.valor == 'disponible'}"><span class="est-vigente">Disponible</span></c:when>
                      <c:when test="${e.estado.valor == 'baja'}"><span class="est-baja">Baja</span></c:when>
                      <c:otherwise><span class="est-prestado"><c:out value="${e.estado.valor}"/></span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="der">
                    <c:if test="${e.estado.valor == 'disponible'}">
                      <form method="post" action="${ctx}/gestion/libros">
                        <input type="hidden" name="accion" value="bajaEjemplar">
                        <input type="hidden" name="id" value="${e.id}">
                        <input type="hidden" name="idLibro" value="${libro.id}">
                        <button type="submit" class="btn btn-claro btn-chico">Dar de baja</button>
                      </form>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty ejemplares}">
                <tr><td colspan="4" style="text-align:center;color:#6b7488;padding:24px">Este libro aún no tiene ejemplares.</td></tr>
              </c:if>
            </tbody>
          </table>
          <div class="bloque">
            <h2>Agregar ejemplar</h2>
            <form method="post" action="${ctx}/gestion/libros" class="fila-inline">
              <input type="hidden" name="accion" value="agregarEjemplar">
              <input type="hidden" name="id" value="${libro.id}">
              <div><label for="codigoBarras">Código de barras</label><input type="text" id="codigoBarras" name="codigoBarras" maxlength="20" required placeholder="LIB-000701"></div>
              <div><label for="ubicacion">Ubicación</label><input type="text" id="ubicacion" name="ubicacion" maxlength="40" placeholder="Estante B-12"></div>
              <button type="submit" class="btn btn-verde">Agregar</button>
            </form>
          </div>
        </c:when>

        <%-- ===== Lista de libros ===== --%>
        <c:otherwise>
          <div class="barra-titulo">
            <div>
              <h1 class="titulo">Gestionar libros</h1>
              <p class="subtitulo">Crea, edita y administra los ejemplares del catálogo.</p>
            </div>
            <a class="btn btn-verde" href="${ctx}/gestion/libros?modo=form">Nuevo libro</a>
          </div>
          <table class="tabla">
            <thead>
              <tr><th>Título</th><th>Autores</th><th>Categoría</th><th>Ejemplares</th><th class="der">Acción</th></tr>
            </thead>
            <tbody>
              <c:forEach var="l" items="${libros}">
                <tr>
                  <td><c:out value="${l.titulo}"/><br><span style="color:#6b7488;font-size:11px">ISBN <c:out value="${l.isbn}"/></span></td>
                  <td><c:out value="${l.autores}"/></td>
                  <td><c:out value="${l.categoria}"/></td>
                  <td>${l.disponibles} de ${l.ejemplares}</td>
                  <td class="der">
                    <div class="acciones-fila">
                      <a class="btn btn-chico" href="${ctx}/gestion/libros?modo=ejemplares&id=${l.id}">Ejemplares</a>
                      <a class="btn btn-claro btn-chico" href="${ctx}/gestion/libros?modo=form&id=${l.id}">Editar</a>
                      <c:if test="${l.registrados == 0}">
                        <form method="post" action="${ctx}/gestion/libros">
                          <input type="hidden" name="accion" value="eliminarLibro">
                          <input type="hidden" name="id" value="${l.id}">
                          <button type="submit" class="btn btn-naranja btn-chico">Eliminar</button>
                        </form>
                      </c:if>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
          <div class="bloque">
            <h2>Nueva categoría</h2>
            <form method="post" action="${ctx}/gestion/libros" class="fila-inline">
              <input type="hidden" name="accion" value="crearCategoria">
              <div><label for="nombre">Nombre</label><input type="text" id="nombre" name="nombre" maxlength="60" required></div>
              <div><label for="descripcion">Descripción (opcional)</label><input type="text" id="descripcion" name="descripcion" maxlength="200"></div>
              <button type="submit" class="btn btn-verde">Crear</button>
            </form>
          </div>
        </c:otherwise>
      </c:choose>
    </main>
  </div>
</body>
</html>
