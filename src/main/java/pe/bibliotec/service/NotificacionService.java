package pe.bibliotec.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.persistence.EntityManager;
import pe.bibliotec.model.EstadoReserva;
import pe.bibliotec.model.Notificacion;
import pe.bibliotec.model.Prestamo;
import pe.bibliotec.model.Reserva;
import pe.bibliotec.model.Usuario;
import pe.bibliotec.util.JpaUtil;

/**
 * RF-12 / RN-12: avisa por correo 48 horas antes del vencimiento de un préstamo y 6 horas
 * antes de que termine el plazo de recojo de una reserva. Cada aviso se registra en la
 * tabla notificacion para no enviarlo dos veces. Lo ejecuta una tarea programada
 * (NotificacionScheduler) y también se puede lanzar a mano desde la pantalla de reportes.
 */
public class NotificacionService {

    private static final Logger LOG = Logger.getLogger("bibliotec.notificaciones");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");
    /** Evita que la tarea programada y un envío manual corran a la vez. */
    private static final Object CERROJO = new Object();

    private final CorreoService correo = new CorreoService();

    /** Modo de envío vigente: smtp o simulado. */
    public String modo() {
        return correo.modo();
    }

    /** Envía los avisos pendientes de préstamos y reservas. Devuelve cuántos se enviaron. */
    public int enviarAvisos() {
        synchronized (CERROJO) {
            LocalDate hoy = PrestamoService.hoy();
            LocalDateTime ahora = ReservaService.ahora();
            EntityManager em = JpaUtil.crearEntityManager();
            try {
                int enviados = 0;
                for (Prestamo p : prestamosPendientes(em, hoy)) {
                    if (!ReglasNotificacion.debeAvisarPrestamo(p.getFechaVencimiento(), hoy)) {
                        continue;
                    }
                    String asunto = "BiblioTec: tu préstamo vence el " + FECHA.format(p.getFechaVencimiento());
                    String texto = "Hola " + p.getUsuario().getNombres() + ",\n\n"
                            + "Te recordamos que el préstamo de «" + p.getEjemplar().getLibro().getTitulo()
                            + "» (ejemplar " + p.getEjemplar().getCodigoBarras() + ") vence el "
                            + FECHA.format(p.getFechaVencimiento()) + ".\n"
                            + "Puedes devolverlo en la biblioteca o renovarlo desde «Mis préstamos» si aún tienes "
                            + "una renovación disponible. Si lo devuelves después de esa fecha se genera una multa "
                            + "por cada día de retraso.\n\nBiblioTec";
                    if (avisar(em, Notificacion.VENCIMIENTO_PRESTAMO, p.getId(), p.getUsuario(), asunto, texto, ahora)) {
                        enviados++;
                    }
                }
                for (Reserva r : reservasPendientes(em, ahora)) {
                    if (!ReglasNotificacion.debeAvisarReserva(r.getFechaLimiteRecojo(), ahora)) {
                        continue;
                    }
                    String limite = FECHA_HORA.format(r.getFechaLimiteRecojo());
                    String asunto = "BiblioTec: tu reserva vence el " + limite;
                    String texto = "Hola " + r.getUsuario().getNombres() + ",\n\n"
                            + "El ejemplar " + r.getEjemplar().getCodigoBarras() + " de «"
                            + r.getEjemplar().getLibro().getTitulo() + "», que reservaste, te espera hasta el "
                            + limite + ".\n"
                            + "Pasado ese plazo la reserva expira y el ejemplar se libera para otros usuarios.\n\nBiblioTec";
                    if (avisar(em, Notificacion.RECOJO_RESERVA, r.getId(), r.getUsuario(), asunto, texto, ahora)) {
                        enviados++;
                    }
                }
                LOG.info("Avisos enviados: " + enviados + " (modo " + correo.modo() + ")");
                return enviados;
            } finally {
                em.close();
            }
        }
    }

    /** Préstamos sin devolver que vencen pronto y todavía no se avisaron. */
    private static List<Prestamo> prestamosPendientes(EntityManager em, LocalDate hoy) {
        return em.createQuery(
                "select p from Prestamo p "
              + "join fetch p.usuario "
              + "join fetch p.ejemplar e join fetch e.libro "
              + "where p.fechaDevolucion is null "
              + "and p.fechaVencimiento between :hoy and :limite "
              + "and not exists (select 1 from Notificacion n "
              + "                where n.tipo = :tipo and n.idReferencia = p.id) "
              + "order by p.fechaVencimiento, p.id", Prestamo.class)
                .setParameter("hoy", hoy)
                .setParameter("limite", ReglasNotificacion.limitePrestamos(hoy))
                .setParameter("tipo", Notificacion.VENCIMIENTO_PRESTAMO)
                .getResultList();
    }

    /** Reservas activas que están por terminar su plazo de recojo y todavía no se avisaron. */
    private static List<Reserva> reservasPendientes(EntityManager em, LocalDateTime ahora) {
        return em.createQuery(
                "select r from Reserva r "
              + "join fetch r.usuario "
              + "join fetch r.ejemplar e join fetch e.libro "
              + "where r.estado = :activa "
              + "and r.fechaLimiteRecojo > :ahora and r.fechaLimiteRecojo <= :limite "
              + "and not exists (select 1 from Notificacion n "
              + "                where n.tipo = :tipo and n.idReferencia = r.id) "
              + "order by r.fechaLimiteRecojo, r.id", Reserva.class)
                .setParameter("activa", EstadoReserva.ACTIVA)
                .setParameter("ahora", ahora)
                .setParameter("limite", ReglasNotificacion.limiteReservas(ahora))
                .setParameter("tipo", Notificacion.RECOJO_RESERVA)
                .getResultList();
    }

    /**
     * Envía un correo y, solo si salió bien, lo registra. Si falla se reintenta en la
     * siguiente ejecución; un error con un usuario no detiene los demás avisos.
     */
    private boolean avisar(EntityManager em, String tipo, Integer idReferencia,
                           Usuario usuario, String asunto, String texto,
                           LocalDateTime ahora) {
        String modo;
        try {
            modo = correo.enviar(usuario.getCorreo(), asunto, texto);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "No se pudo avisar a " + usuario.getCodigo() + " (" + tipo + " "
                    + idReferencia + "): " + e.getMessage());
            return false;
        }
        try {
            em.getTransaction().begin();
            Notificacion n = new Notificacion();
            n.setTipo(tipo);
            n.setIdReferencia(idReferencia);
            n.setUsuario(usuario);
            n.setFechaEnvio(ahora);
            n.setModo(modo);
            em.persist(n);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOG.log(Level.WARNING, "El aviso se envió pero no se pudo registrar (" + tipo + " "
                    + idReferencia + "): " + e.getMessage());
            return false;
        }
    }
}
