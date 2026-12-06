package pe.bibliotec.controller;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.bibliotec.dao.LibroDAO;
import pe.bibliotec.model.Autor;
import pe.bibliotec.model.Libro;
import pe.bibliotec.service.CatalogoService;
import pe.bibliotec.service.GestionCatalogoService;
import pe.bibliotec.service.ReglaNegocioException;

/** RF-10: gestion de libros, categorias y ejemplares (solo bibliotecario y administrador). */
@WebServlet("/gestion/libros")
public class GestionLibrosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/vistas/gestion-libros.jsp";

    private final CatalogoService catalogo = new CatalogoService();
    private final GestionCatalogoService gestion = new GestionCatalogoService();
    private final LibroDAO libroDAO = new LibroDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!Flash.esPersonal(Flash.usuario(req))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Flash.pasar(req);
        String modo = req.getParameter("modo");
        Integer id = CatalogoServlet.enteroONulo(req.getParameter("id"));

        if ("form".equals(modo)) {
            req.setAttribute("modo", "form");
            req.setAttribute("categorias", catalogo.categorias());
            if (id != null) {
                Optional<Libro> libro = libroDAO.porId(id);
                if (libro.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("libro", libro.get());
                req.setAttribute("autoresTexto", libro.get().getAutores().stream()
                        .map(Autor::getNombreCompleto).collect(Collectors.joining(", ")));
            }
        } else if ("ejemplares".equals(modo) && id != null) {
            Optional<Libro> libro = libroDAO.porId(id);
            if (libro.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("modo", "ejemplares");
            req.setAttribute("libro", libro.get());
            req.setAttribute("ejemplares", gestion.ejemplaresDeLibro(id));
        } else {
            req.setAttribute("modo", "lista");
            req.setAttribute("libros", catalogo.todosDetalle());
            req.setAttribute("categorias", catalogo.categorias());
        }
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!Flash.esPersonal(Flash.usuario(req))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        Integer id = CatalogoServlet.enteroONulo(req.getParameter("id"));
        String destino = "/gestion/libros";
        try {
            if ("guardarLibro".equals(accion)) {
                destino = "/gestion/libros?modo=form" + (id == null ? "" : "&id=" + id);
                gestion.guardarLibro(id, req.getParameter("isbn"), req.getParameter("titulo"),
                        req.getParameter("anio"), req.getParameter("editorial"),
                        CatalogoServlet.enteroONulo(req.getParameter("categoria")),
                        req.getParameter("autores"));
                destino = "/gestion/libros";
                Flash.mensaje(req, id == null ? "Libro creado." : "Libro actualizado.");
            } else if ("eliminarLibro".equals(accion)) {
                gestion.eliminarLibro(id);
                Flash.mensaje(req, "Libro eliminado.");
            } else if ("crearCategoria".equals(accion)) {
                gestion.crearCategoria(req.getParameter("nombre"), req.getParameter("descripcion"));
                Flash.mensaje(req, "Categoría creada.");
            } else if ("agregarEjemplar".equals(accion)) {
                destino = "/gestion/libros?modo=ejemplares&id=" + id;
                gestion.agregarEjemplar(id, req.getParameter("codigoBarras"), req.getParameter("ubicacion"));
                Flash.mensaje(req, "Ejemplar agregado.");
            } else if ("bajaEjemplar".equals(accion)) {
                Integer idLibro = CatalogoServlet.enteroONulo(req.getParameter("idLibro"));
                destino = "/gestion/libros?modo=ejemplares&id=" + idLibro;
                gestion.darBajaEjemplar(id);
                Flash.mensaje(req, "Ejemplar dado de baja.");
            } else {
                Flash.error(req, "Acción no reconocida.");
            }
        } catch (ReglaNegocioException e) {
            Flash.error(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destino);
    }
}
