package pe.bibliotec.util;

import jakarta.persistence.EntityManager;

/** Programa de prueba manual que verifica la conexión con la base de datos. */
public class ProbarConexion {
    /** Punto de entrada de la prueba manual. */
    public static void main(String[] args) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            Object libros = em.createNativeQuery("SELECT COUNT(*) FROM libro")
                              .getSingleResult();
            System.out.println(">>> Conexión OK. Libros en la BD: " + libros);
        } finally {
            em.close();
            JpaUtil.cerrar();
        }
    }
}