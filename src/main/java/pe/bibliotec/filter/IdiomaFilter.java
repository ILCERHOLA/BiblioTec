package pe.bibliotec.filter;

import java.io.IOException;
import java.util.Locale;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.jstl.core.Config;

import pe.bibliotec.controller.IdiomaServlet;

/**
 * Aplica el idioma elegido a las vistas JSP (i18n): fija el locale que usa {@code fmt:message}
 * y expone el atributo {@code idiomaActual} para marcar el idioma activo en el selector.
 */
@WebFilter("/*")
public class IdiomaFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession ses = req.getSession(false);
        Object guardado = ses == null ? null : ses.getAttribute(IdiomaServlet.ATRIBUTO);
        String idioma = guardado instanceof String s && IdiomaServlet.esSoportado(s)
                ? s : IdiomaServlet.PREDETERMINADO;
        Config.set(req, Config.FMT_LOCALE, Locale.forLanguageTag(idioma));
        req.setAttribute("idiomaActual", idioma);
        chain.doFilter(request, response);
    }
}
