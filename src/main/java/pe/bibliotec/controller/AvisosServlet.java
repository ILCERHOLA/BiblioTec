package pe.bibliotec.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.bibliotec.service.NotificacionService;

/** RF-12: lanza a mano la revisión de avisos por correo (bibliotecario y administrador). */
@WebServlet("/gestion/avisos")
public class AvisosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final NotificacionService notificaciones = new NotificacionService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!Flash.esPersonal(Flash.usuario(req))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            int enviados = notificaciones.enviarAvisos();
            Flash.mensaje(req, enviados == 0
                    ? "No hay avisos pendientes por enviar."
                    : "Avisos enviados: " + enviados + " (modo " + notificaciones.modo() + ").");
        } catch (RuntimeException e) {
            Flash.error(req, "No se pudieron enviar los avisos: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/gestion/reportes");
    }
}
