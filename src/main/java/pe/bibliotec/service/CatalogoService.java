package pe.bibliotec.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import pe.bibliotec.dao.LibroDAO;
import pe.bibliotec.model.Autor;
import pe.bibliotec.model.Categoria;
import pe.bibliotec.model.Libro;
import pe.bibliotec.model.LibroCatalogo;
import pe.bibliotec.model.LibroDetalle;

/** Casos de uso de consulta del catálogo: búsqueda, filtro por categoría y detalle de un libro (RF-02, RF-03). */
public class CatalogoService {

    private final LibroDAO libroDAO = new LibroDAO();
    private final ReservaService reservas = new ReservaService();

    /** Busca por titulo, autor o ISBN y filtra por categoria (null = todas). */
    public List<LibroCatalogo> listar(String texto, Integer idCategoria) {
        reservas.expirarVencidas(); // RN-09: libera ejemplares de reservas vencidas
        List<LibroCatalogo> filas = new ArrayList<>();
        for (Libro l : libroDAO.buscar(texto, idCategoria)) {
            filas.add(new LibroCatalogo(
                    l.getId(),
                    l.getTitulo(),
                    autoresCorto(l),
                    l.getCategoria().getNombre(),
                    libroDAO.contarEjemplares(l.getId()),
                    libroDAO.contarDisponibles(l.getId())));
        }
        return filas;
    }

    /** Todos los libros con sus datos completos (panel de gestion). */
    public List<LibroDetalle> todosDetalle() {
        reservas.expirarVencidas();
        List<LibroDetalle> filas = new ArrayList<>();
        for (Libro l : libroDAO.buscar("", null)) {
            filas.add(new LibroDetalle(
                    l.getId(), l.getTitulo(), autores(l), l.getCategoria().getNombre(),
                    l.getEditorial(), l.getAnioPublicacion(), l.getIsbn(),
                    libroDAO.ubicacion(l.getId()),
                    libroDAO.contarEjemplares(l.getId()),
                    libroDAO.contarDisponibles(l.getId()),
                    libroDAO.contarRegistrados(l.getId())));
        }
        return filas;
    }

    /** Devuelve las categorías para el filtro del catálogo. */
    public List<Categoria> categorias() {
        return libroDAO.categorias();
    }

    /** Devuelve el detalle de un libro con su disponibilidad, o vacío si no existe. */
    public Optional<LibroDetalle> detalle(Integer idLibro) {
        reservas.expirarVencidas();
        return libroDAO.porId(idLibro).map(l -> new LibroDetalle(
                l.getId(),
                l.getTitulo(),
                autores(l),
                l.getCategoria().getNombre(),
                l.getEditorial(),
                l.getAnioPublicacion(),
                l.getIsbn(),
                libroDAO.ubicacion(l.getId()),
                libroDAO.contarEjemplares(l.getId()),
                libroDAO.contarDisponibles(l.getId())));
    }

    private static String autores(Libro l) {
        return l.getAutores().stream()
                .map(Autor::getNombreCompleto)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    /** Para las tarjetas: el primer autor y "y otros" si hay mas. */
    private static String autoresCorto(Libro l) {
        List<String> nombres = l.getAutores().stream()
                .map(Autor::getNombreCompleto)
                .sorted()
                .toList();
        if (nombres.isEmpty()) {
            return "";
        }
        return nombres.size() > 1 ? nombres.get(0) + " y otros" : nombres.get(0);
    }
}
