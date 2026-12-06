package pe.bibliotec.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.bibliotec.model.EstadoUsuario;
import pe.bibliotec.model.Rol;
import pe.bibliotec.model.Usuario;
import pe.bibliotec.service.GestionUsuarioService;
import pe.bibliotec.service.ReglaNegocioException;

/** RF-11: gestion de usuarios y roles (solo bibliotecario y administrador). */
@WebServlet("/gestion/usuarios")
public class GestionUsuariosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/vistas/gestion-usuarios.jsp";
    private static final String BASE = "/gestion/usuarios";

    private final GestionUsuarioService gestion = new GestionUsuarioService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario actor = Flash.usuario(req);
        if (!Flash.esPersonal(actor)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Flash.pasar(req);
        req.setAttribute("actorId", actor.getId());
        req.setAttribute("rolesPermitidos", gestion.rolesGestionables(actor));

        if ("form".equals(req.getParameter("modo"))) {
            Integer id = CatalogoServlet.enteroONulo(req.getParameter("id"));
            if (id != null) {
                Usuario u = gestion.porId(id);
                if (u == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                if (!gestion.rolesGestionables(actor).contains(u.getRol())) {
                    Flash.error(req, "Solo un administrador puede modificar una cuenta de "
                            + u.getRol().getValor() + ".");
                    resp.sendRedirect(req.getContextPath() + BASE);
                    return;
                }
                req.setAttribute("editado", u);
            }
            req.setAttribute("modo", "form");
        } else {
            String q = req.getParameter("q");
            Rol rol = rolONulo(req.getParameter("rol"));
            req.setAttribute("modo", "lista");
            req.setAttribute("usuarios", gestion.listar(q, rol));
            req.setAttribute("q", q);
            req.setAttribute("rolFiltro", rol);
            req.setAttribute("roles", Rol.values());
        }
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario actor = Flash.usuario(req);
        if (!Flash.esPersonal(actor)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        Integer id = CatalogoServlet.enteroONulo(req.getParameter("id"));
        String destino = BASE;
        try {
            if ("guardarUsuario".equals(accion)) {
                destino = BASE + "?modo=form" + (id == null ? "" : "&id=" + id);
                Rol rol = rolONulo(req.getParameter("rol"));
                if (id == null) {
                    gestion.crear(actor, req.getParameter("codigo"), req.getParameter("nombres"),
                            req.getParameter("apellidos"), req.getParameter("correo"), rol,
                            req.getParameter("clave"));
                    Flash.mensaje(req, "Usuario creado.");
                } else {
                    gestion.actualizar(actor, id, req.getParameter("nombres"),
                            req.getParameter("apellidos"), req.getParameter("correo"), rol);
                    Flash.mensaje(req, "Usuario actualizado.");
                }
                destino = BASE;
            } else if ("cambiarEstado".equals(accion)) {
                boolean suspender = "suspender".equals(req.getParameter("nuevo"));
                gestion.cambiarEstado(actor, id,
                        suspender ? EstadoUsuario.SUSPENDIDO : EstadoUsuario.ACTIVO);
                Flash.mensaje(req, suspender ? "Usuario suspendido." : "Usuario reactivado.");
            } else if ("restablecerClave".equals(accion)) {
                destino = BASE + "?modo=form&id=" + id;
                gestion.restablecerClave(actor, id, req.getParameter("clave"));
                Flash.mensaje(req, "Contraseña restablecida.");
            } else {
                Flash.error(req, "Acción no reconocida.");
            }
        } catch (ReglaNegocioException e) {
            Flash.error(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destino);
    }

    private static Rol rolONulo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Rol.desdeValor(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
