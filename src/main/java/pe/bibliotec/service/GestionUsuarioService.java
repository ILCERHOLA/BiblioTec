package pe.bibliotec.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

import org.mindrot.jbcrypt.BCrypt;

import jakarta.persistence.EntityManager;
import pe.bibliotec.model.EstadoUsuario;
import pe.bibliotec.model.Rol;
import pe.bibliotec.model.Usuario;
import pe.bibliotec.util.JpaUtil;

/**
 * RF-11: el personal registra usuarios, cambia su rol y los suspende o reactiva.
 * RN-10: el administrador asigna cualquier rol; el bibliotecario solo gestiona
 * estudiantes y docentes. RN-11: las claves se guardan con BCrypt.
 */
public class GestionUsuarioService {

	private static final Pattern CODIGO = Pattern.compile("[A-Za-z0-9-]{3,15}");
    private static final Pattern CORREO = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final int CLAVE_MINIMA = 8;

    /** Roles que el actor puede asignar o administrar. */
    public Set<Rol> rolesGestionables(Usuario actor) {
        return actor.getRol() == Rol.ADMIN
                ? EnumSet.allOf(Rol.class)
                : EnumSet.of(Rol.ESTUDIANTE, Rol.DOCENTE);
    }

    /** Lista usuarios filtrando por texto (codigo, nombre o correo) y rol; ambos opcionales. */
    public List<Usuario> listar(String texto, Rol rol) {
        String t = texto(texto).toLowerCase();
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("select u from Usuario u where 1 = 1");
            if (!t.isEmpty()) {
                jpql.append(" and (lower(u.codigo) like :t or lower(u.nombres) like :t"
                        + " or lower(u.apellidos) like :t or lower(u.correo) like :t)");
            }
            if (rol != null) {
                jpql.append(" and u.rol = :rol");
            }
            jpql.append(" order by u.apellidos, u.nombres");
            var consulta = em.createQuery(jpql.toString(), Usuario.class);
            if (!t.isEmpty()) {
                consulta.setParameter("t", "%" + t + "%");
            }
            if (rol != null) {
                consulta.setParameter("rol", rol);
            }
            return consulta.getResultList();
        } finally {
            em.close();
        }
    }

    /** Busca un usuario por su identificador, o devuelve nulo si no existe. */
    public Usuario porId(Integer id) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            return em.find(Usuario.class, id);
        } finally {
            em.close();
        }
    }

    /** Registra un usuario nuevo con su contraseña guardada con BCrypt (RN-10, RN-11). */
    public Usuario crear(Usuario actor, String codigo, String nombres, String apellidos,
                         String correo, Rol rol, String clave) {
        String cod = texto(codigo);
        validarDatos(nombres, apellidos, correo);
        if (!CODIGO.matcher(cod).matches()) {
            throw new ReglaNegocioException("El código debe tener de 3 a 15 letras, números o guiones, sin espacios.");
        }
        validarRol(actor, rol);
        validarClave(clave);
        return enTransaccion(em -> {
            if (existe(em, "codigo", cod, null)) {
                throw new ReglaNegocioException("Ya existe un usuario con el código " + cod + ".");
            }
            if (existe(em, "correo", texto(correo).toLowerCase(), null)) {
                throw new ReglaNegocioException("Ya existe un usuario con ese correo.");
            }
            Usuario u = new Usuario();
            u.setCodigo(cod);
            u.setNombres(texto(nombres));
            u.setApellidos(texto(apellidos));
            u.setCorreo(texto(correo).toLowerCase());
            u.setRol(rol);
            u.setEstado(EstadoUsuario.ACTIVO);
            u.setClaveHash(BCrypt.hashpw(clave, BCrypt.gensalt()));
            em.persist(u);
            return u;
        });
    }

    /** Actualiza los datos y el rol de un usuario respetando los permisos del actor (RN-10). */
    public Usuario actualizar(Usuario actor, Integer id, String nombres, String apellidos,
                              String correo, Rol rol) {
        validarDatos(nombres, apellidos, correo);
        validarRol(actor, rol);
        return enTransaccion(em -> {
            Usuario u = existente(em, id);
            validarPuedeAdministrar(actor, u);
            if (u.getId().equals(actor.getId()) && u.getRol() != rol) {
                throw new ReglaNegocioException("No puedes cambiar tu propio rol.");
            }
            String correoLimpio = texto(correo).toLowerCase();
            if (existe(em, "correo", correoLimpio, id)) {
                throw new ReglaNegocioException("Ya existe otro usuario con ese correo.");
            }
            u.setNombres(texto(nombres));
            u.setApellidos(texto(apellidos));
            u.setCorreo(correoLimpio);
            u.setRol(rol);
            return u;
        });
    }

    /** Suspende o reactiva una cuenta; nadie puede suspender la suya propia. */
    public Usuario cambiarEstado(Usuario actor, Integer id, EstadoUsuario nuevo) {
        return enTransaccion(em -> {
            Usuario u = existente(em, id);
            validarPuedeAdministrar(actor, u);
            if (u.getId().equals(actor.getId())) {
                throw new ReglaNegocioException("No puedes suspender tu propia cuenta.");
            }
            u.setEstado(nuevo);
            return u;
        });
    }

    /** Asigna una contraseña nueva a un usuario, guardada con BCrypt. */
    public void restablecerClave(Usuario actor, Integer id, String clave) {
        validarClave(clave);
        enTransaccion(em -> {
            Usuario u = existente(em, id);
            validarPuedeAdministrar(actor, u);
            u.setClaveHash(BCrypt.hashpw(clave, BCrypt.gensalt()));
            return u;
        });
    }

    /* ---------- validaciones ---------- */

    private void validarDatos(String nombres, String apellidos, String correo) {
        String n = texto(nombres);
        String a = texto(apellidos);
        String c = texto(correo);
        if (n.isEmpty() || n.length() > 60) {
            throw new ReglaNegocioException("Los nombres son obligatorios (máximo 60 caracteres).");
        }
        if (a.isEmpty() || a.length() > 60) {
            throw new ReglaNegocioException("Los apellidos son obligatorios (máximo 60 caracteres).");
        }
        if (c.length() > 100 || !CORREO.matcher(c).matches()) {
            throw new ReglaNegocioException("Ingrese un correo válido (máximo 100 caracteres).");
        }
    }

    private void validarRol(Usuario actor, Rol rol) {
        if (rol == null) {
            throw new ReglaNegocioException("Seleccione un rol.");
        }
        if (!rolesGestionables(actor).contains(rol)) {
            throw new ReglaNegocioException("Solo un administrador puede asignar el rol " + rol.getValor() + ".");
        }
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < CLAVE_MINIMA) {
            throw new ReglaNegocioException("La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.");
        }
    }

    private void validarPuedeAdministrar(Usuario actor, Usuario objetivo) {
        if (!rolesGestionables(actor).contains(objetivo.getRol())) {
            throw new ReglaNegocioException("Solo un administrador puede modificar una cuenta de "
                    + objetivo.getRol().getValor() + ".");
        }
    }

    /* ---------- utilidades ---------- */

    private static Usuario existente(EntityManager em, Integer id) {
        Usuario u = id == null ? null : em.find(Usuario.class, id);
        if (u == null) {
            throw new ReglaNegocioException("El usuario no existe.");
        }
        return u;
    }

    /** Indica si ya hay otro usuario con ese valor en la columna (codigo o correo). */
    private static boolean existe(EntityManager em, String campo, String valor, Integer excluirId) {
        String jpql = "select count(u) from Usuario u where lower(u." + campo + ") = :v"
                + (excluirId == null ? "" : " and u.id <> :id");
        var q = em.createQuery(jpql, Long.class).setParameter("v", valor.toLowerCase());
        if (excluirId != null) {
            q.setParameter("id", excluirId);
        }
        return q.getSingleResult() > 0;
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
