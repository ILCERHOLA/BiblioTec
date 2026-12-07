<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${idiomaActual}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BiblioTec · <fmt:message key="login.h1"/></title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
  <link href="${ctx}/assets/css/bibliotec.css" rel="stylesheet">
</head>
<body>
  <div class="login">
    <section class="login-izq">
      <div class="logo">
        <svg viewBox="0 0 24 24" fill="none" stroke="#f0a030" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 19.5V5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2"/><path d="M4 19.5A2.5 2.5 0 0 0 6.5 22H19"/></svg>
        BiblioTec
      </div>
      <p><fmt:message key="login.lema"/></p>
      <ul>
        <li><fmt:message key="login.item1"/></li>
        <li><fmt:message key="login.item2"/></li>
        <li><fmt:message key="login.item3"/></li>
      </ul>
    </section>
    <section class="login-der">
      <form class="login-tarjeta" method="post" action="${ctx}/login">
        <div class="idiomas idiomas-login">
          <a href="${ctx}/idioma?lang=es" class="${idiomaActual == 'es' ? 'activo' : ''}">ES</a>
          <a href="${ctx}/idioma?lang=en" class="${idiomaActual == 'en' ? 'activo' : ''}">EN</a>
        </div>
        <h1><fmt:message key="login.h1"/></h1>
        <p class="sub"><fmt:message key="login.sub"/></p>

        <c:if test="${not empty error}">
          <div class="aviso aviso-error" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <div class="campo">
          <label for="codigo"><fmt:message key="login.codigo"/></label>
          <input type="text" id="codigo" name="codigo" value="<c:out value='${codigo}'/>"
                 placeholder="2024001234" required autofocus>
        </div>
        <div class="campo">
          <label for="clave"><fmt:message key="login.clave"/></label>
          <input type="password" id="clave" name="clave" placeholder="••••••••••••" required>
        </div>
        <button type="submit" name="perfil" value="estudiante" class="btn btn-ancho"><fmt:message key="login.btnEstudiante"/></button>
        <button type="submit" name="perfil" value="bibliotecario" class="btn btn-claro btn-ancho"><fmt:message key="login.btnBibliotecario"/></button>
      </form>
    </section>
  </div>
</body>
</html>
