package pe.bibliotec.listener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pe.bibliotec.service.NotificacionService;

/**
 * Tarea programada de avisos por correo (RN-12). Arranca con la aplicación y revisa cada hora
 * qué préstamos y reservas deben avisarse. Se revisa cada hora, y no una sola vez al día,
 * para que el recordatorio de 6 horas de las reservas salga a tiempo; cada aviso se envía una
 * única vez. Se desactiva con la variable de entorno AVISOS_AUTOMATICOS=false.
 */
@WebListener
public class NotificacionScheduler implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger("bibliotec.notificaciones");
    private static final long PERIODO_MINUTOS = 60;
    private static final long ESPERA_INICIAL_MINUTOS = 2;

    private ScheduledExecutorService ejecutor;

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        if ("false".equalsIgnoreCase(System.getenv("AVISOS_AUTOMATICOS"))) {
            LOG.info("Avisos automáticos desactivados (AVISOS_AUTOMATICOS=false).");
            return;
        }
        NotificacionService servicio = new NotificacionService();
        ejecutor = Executors.newSingleThreadScheduledExecutor(tarea -> {
            Thread hilo = new Thread(tarea, "bibliotec-avisos");
            hilo.setDaemon(true);
            return hilo;
        });
        ejecutor.scheduleAtFixedRate(() -> {
            try {
                servicio.enviarAvisos();
            } catch (Throwable e) { // una falla no debe cancelar las ejecuciones siguientes
                LOG.log(Level.WARNING, "Falló la revisión de avisos: " + e.getMessage(), e);
            }
        }, ESPERA_INICIAL_MINUTOS, PERIODO_MINUTOS, TimeUnit.MINUTES);
        LOG.info("Tarea de avisos programada: cada " + PERIODO_MINUTOS + " minutos (modo " + servicio.modo() + ").");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        if (ejecutor != null) {
            ejecutor.shutdownNow();
        }
    }
}
