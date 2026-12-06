package pe.bibliotec.service;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import pe.bibliotec.model.Autor;
import pe.bibliotec.model.Categoria;
import pe.bibliotec.model.Ejemplar;
import pe.bibliotec.model.EstadoEjemplar;
import pe.bibliotec.model.Libro;
import pe.bibliotec.util.JpaUtil;

/**
 * RF-10: el bibliotecario crea, edita y da de baja libros, autores, categorias y ejemplares.
 * RN-13: un ejemplar no se elimina; se da de baja para conservar el historial.
 */
public class GestionCatalogoService {

    /** Crea un libro (id nulo) o actualiza uno existente. Los autores llegan separados por coma. */
    public Libro guardarLibro(Integer id, String isbn, String titulo, String anio, String editorial,
                              Integer idCategoria, String autores) {
        String isbnLimpio = texto(isbn);
        String tituloLimpio = texto(titulo);
        String editorialLimpia = texto(editorial);
        if (isbnLimpio.isEmpty() || isbnLimpio.length() > 17) {
            throw new ReglaNegocioException("El ISBN es obligatorio y tiene como máximo 17 caracteres.");
        }
        if (tituloLimpio.isEmpty() || tituloLimpio.length() > 150) {
            throw new ReglaNegocioException("El título es obligatorio y tiene como máximo 150 caracteres.");
        }
        if (editorialLimpia.length() > 80) {
            throw new ReglaNegocioException("La editorial tiene como máximo 80 caracteres.");
        }
        Integer anioNumero = null;
        if (!texto(anio).isEmpty()) {
            try {
                anioNumero = Integer.valueOf(texto(anio));
            } catch (NumberFormatException e) {
                throw new ReglaNegocioException("El año de publicación debe ser un número.");
            }
            if (anioNumero < 1000 || anioNumero > LocalDate.now().getYear()) {
                throw new ReglaNegocioException("El año de publicación no es válido.");
            }
        }
        if (idCategoria == null) {
            throw new ReglaNegocioException("Seleccione una categoría.");
        }
        List<String> nombres = java.util.Arrays.stream(texto(autores).split(","))
                .map(String::trim)
                .filter(n -> !n.isEmpty())
                .distinct()
                .toList();
        if (nombres.isEmpty()) {
            throw new ReglaNegocioException("Ingrese al menos un autor (separados por coma).");
        }
        Integer anioFinal = anioNumero;

        return enTransaccion(em -> {
            Long repetido = id == null
                    ? em.createQuery("select count(l) from Libro l where l.isbn = :isbn", Long.class)
                        .setParameter("isbn", isbnLimpio)
                        .getSingleResult()
                    : em.createQuery("select count(l) from Libro l where l.isbn = :isbn and l.id <> :id", Long.class)
                        .setParameter("isbn", isbnLimpio)
                        .setParameter("id", id)
                        .getSingleResult();
            if (repetido > 0) {
                throw new ReglaNegocioException("Ya existe un libro con ese ISBN.");
            }
            Categoria categoria = em.find(Categoria.class, idCategoria);
            if (categoria == null) {
                throw new ReglaNegocioException("La categoría no existe.");
            }
            Libro libro = id == null ? new Libro() : em.find(Libro.class, id);
            if (libro == null) {
                throw new ReglaNegocioException("El libro no existe.");
            }
            libro.setIsbn(isbnLimpio);
            libro.setTitulo(tituloLimpio);
            libro.setAnioPublicacion(anioFinal);
            libro.setEditorial(editorialLimpia.isEmpty() ? null : editorialLimpia);
            libro.setCategoria(categoria);
            libro.getAutores().clear();
            for (String nombre : nombres) {
                libro.getAutores().add(autorPorNombre(em, nombre));
            }
            if (id == null) {
                em.persist(libro);
            }
            return libro;
        });
    }

    /** Solo se elimina un libro sin ejemplares registrados (RN-13). */
    public void eliminarLibro(Integer idLibro) {
        enTransaccion(em -> {
            Libro libro = em.find(Libro.class, idLibro);
            if (libro == null) {
                throw new ReglaNegocioException("El libro no existe.");
            }
            Long ejemplares = em.createQuery(
                    "select count(e) from Ejemplar e where e.libro.id = :id", Long.class)
                    .setParameter("id", idLibro)
                    .getSingleResult();
            if (ejemplares > 0) {
                throw new ReglaNegocioException(
                        "El libro tiene ejemplares registrados; dé de baja sus ejemplares en lugar de eliminarlo.");
            }
            libro.getAutores().clear();
            em.remove(libro);
            return null;
        });
    }

    /** Crea una categoría; el nombre es obligatorio y no puede repetirse. */
    public Categoria crearCategoria(String nombre, String descripcion) {
        String nombreLimpio = texto(nombre);
        if (nombreLimpio.isEmpty() || nombreLimpio.length() > 60) {
            throw new ReglaNegocioException("El nombre de la categoría es obligatorio (máximo 60 caracteres).");
        }
        return enTransaccion(em -> {
            Long repetida = em.createQuery(
                    "select count(c) from Categoria c where lower(c.nombre) = :n", Long.class)
                    .setParameter("n", nombreLimpio.toLowerCase())
                    .getSingleResult();
            if (repetida > 0) {
                throw new ReglaNegocioException("Ya existe una categoría con ese nombre.");
            }
            Categoria categoria = new Categoria();
            categoria.setNombre(nombreLimpio);
            String desc = texto(descripcion);
            categoria.setDescripcion(desc.isEmpty() ? null : desc);
            em.persist(categoria);
            return categoria;
        });
    }

    /** Agrega un ejemplar disponible a un libro; el código de barras no puede repetirse. */
    public Ejemplar agregarEjemplar(Integer idLibro, String codigoBarras, String ubicacion) {
        String codigo = texto(codigoBarras);
        String ubic = texto(ubicacion);
        if (codigo.isEmpty() || codigo.length() > 20) {
            throw new ReglaNegocioException("El código de barras es obligatorio (máximo 20 caracteres).");
        }
        if (ubic.length() > 40) {
            throw new ReglaNegocioException("La ubicación tiene como máximo 40 caracteres.");
        }
        return enTransaccion(em -> {
            Libro libro = em.find(Libro.class, idLibro);
            if (libro == null) {
                throw new ReglaNegocioException("El libro no existe.");
            }
            Long repetido = em.createQuery(
                    "select count(e) from Ejemplar e where e.codigoBarras = :c", Long.class)
                    .setParameter("c", codigo)
                    .getSingleResult();
            if (repetido > 0) {
                throw new ReglaNegocioException("Ya existe un ejemplar con ese código de barras.");
            }
            Ejemplar ejemplar = new Ejemplar();
            ejemplar.setLibro(libro);
            ejemplar.setCodigoBarras(codigo);
            ejemplar.setUbicacion(ubic.isEmpty() ? null : ubic);
            ejemplar.setEstado(EstadoEjemplar.DISPONIBLE);
            em.persist(ejemplar);
            return ejemplar;
        });
    }

    /** RN-13: baja logica. Solo un ejemplar disponible puede darse de baja. */
    public Integer darBajaEjemplar(Integer idEjemplar) {
        return enTransaccion(em -> {
            Ejemplar ejemplar = em.find(Ejemplar.class, idEjemplar);
            if (ejemplar == null) {
                throw new ReglaNegocioException("El ejemplar no existe.");
            }
            if (ejemplar.getEstado() != EstadoEjemplar.DISPONIBLE) {
                throw new ReglaNegocioException(
                        "Solo se puede dar de baja un ejemplar disponible (estado actual: "
                        + ejemplar.getEstado().getValor() + ").");
            }
            ejemplar.setEstado(EstadoEjemplar.BAJA);
            return ejemplar.getLibro().getId();
        });
    }

    /** Lista todos los ejemplares de un libro, incluidos los dados de baja. */
    public List<Ejemplar> ejemplaresDeLibro(Integer idLibro) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            return em.createQuery(
                    "select e from Ejemplar e where e.libro.id = :id order by e.id", Ejemplar.class)
                    .setParameter("id", idLibro)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** RF-03: ejemplares de un libro que siguen en circulacion (sin los dados de baja). */
    public List<Ejemplar> ejemplaresEnCirculacion(Integer idLibro) {
        return ejemplaresDeLibro(idLibro).stream()
                .filter(e -> e.getEstado() != EstadoEjemplar.BAJA)
                .toList();
    }

    private static Autor autorPorNombre(EntityManager em, String nombre) {
        return em.createQuery(
                "select a from Autor a where lower(a.nombreCompleto) = :n", Autor.class)
                .setParameter("n", nombre.toLowerCase())
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElseGet(() -> {
                    Autor nuevo = new Autor();
                    nuevo.setNombreCompleto(nombre.length() > 100 ? nombre.substring(0, 100) : nombre);
                    em.persist(nuevo);
                    return nuevo;
                });
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private <T> T enTransaccion(Function<EntityManager, T> trabajo) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            em.getTransaction().begin();
            T resultado = trabajo.apply(em);
            em.getTransaction().commit();
            return resultado;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
