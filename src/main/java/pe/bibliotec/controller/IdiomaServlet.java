package pe.bibliotec.controller;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cambia el idioma de la interfaz (i18n). Guarda la elección en la sesión y vuelve a la página anterior.
 * Uso: {@code /idioma?lang=es} o {@code /idioma?lang=en}.
 */
@WebServlet("/idioma")
public class IdiomaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Nombre del atributo de sesión que guarda el idioma elegido. */
    public static final String ATRIBUTO = "idioma";
    /** Idioma que se usa cuando la persona aún no eligió ninguno. */
    public static final String PREDETERMINADO = "es";
    private static final Set<String> SOPORTADOS = Set.of("es", "en");

    /** Indica si el idioma tiene su archivo de textos en {@code i18n/mensajes_XX.properties}. */
    public static boolean esSoportado(String idioma) {
        return idioma != null && SOPORTADOS.contains(idioma);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String lang = req.getParameter("lang");
        if (esSoportado(lang)) {
            req.getSession(true).setAttribute(ATRIBUTO, lang);
        }
        resp.sendRedirect(destino(req));
    }

    /** Vuelve a la página de origen solo si es de este mismo sitio; si no, al inicio. */
    private static String destino(HttpServletRequest req) {
        String inicio = req.getContextPath() + "/";
        String referer = req.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return inicio;
        }
        try {
            URI uri = URI.create(referer);
            boolean mismoSitio = req.getServerName().equalsIgnoreCase(uri.getHost());
            String ruta = uri.getRawPath();
            if (mismoSitio && ruta != null && ruta.startsWith(req.getContextPath() + "/")) {
                return uri.getRawQuery() == null ? ruta : ruta + "?" + uri.getRawQuery();
            }
        } catch (IllegalArgumentException e) {
            // Referer mal formado: se ignora
        }
        return inicio;
    }
}
