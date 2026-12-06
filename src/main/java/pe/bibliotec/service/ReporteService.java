package pe.bibliotec.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import pe.bibliotec.model.LibroMasPrestado;
import pe.bibliotec.model.Prestamo;
import pe.bibliotec.model.ReportePrestamos;
import pe.bibliotec.util.JpaUtil;

/** RF-13: reportes de prestamos por periodo y de libros mas prestados. */
public class ReporteService {

    /** Cantidad de libros que muestra el ranking. */
    public static final int TOP = 10;

    /** Genera el reporte de los prestamos hechos entre dos fechas, ambas incluidas. */
    public ReportePrestamos generar(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new ReglaNegocioException("Indica la fecha de inicio y la fecha de fin del periodo.");
        }
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            List<Prestamo> prestamos = em.createQuery(
                    "select p from Prestamo p "
                  + "join fetch p.usuario "
                  + "join fetch p.ejemplar e join fetch e.libro "
                  + "where p.fechaPrestamo between :desde and :hasta "
                  + "order by p.fechaPrestamo desc, p.id desc", Prestamo.class)
                    .setParameter("desde", desde)
                    .setParameter("hasta", hasta)
                    .getResultList();

            List<Object[]> filas = em.createQuery(
                    "select l.titulo, count(p) from Prestamo p "
                  + "join p.ejemplar e join e.libro l "
                  + "where p.fechaPrestamo between :desde and :hasta "
                  + "group by l.id, l.titulo "
                  + "order by count(p) desc, l.titulo", Object[].class)
                    .setParameter("desde", desde)
                    .setParameter("hasta", hasta)
                    .setMaxResults(TOP)
                    .getResultList();
            List<LibroMasPrestado> ranking = new ArrayList<>();
            for (Object[] fila : filas) {
                ranking.add(new LibroMasPrestado((String) fila[0], ((Number) fila[1]).longValue()));
            }
            return new ReportePrestamos(desde, hasta, prestamos, ranking);
        } finally {
            em.close();
        }
    }
}
