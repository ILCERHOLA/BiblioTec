package pe.bibliotec.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * RN-12: cuándo corresponde avisar por correo.
 * Un préstamo se avisa cuando faltan 2 días (48 horas) o menos para su vencimiento;
 * una reserva, cuando faltan 6 horas o menos para que termine el plazo de recojo.
 * Son reglas puras (sin base de datos) para poder probarlas con facilidad.
 */
public final class ReglasNotificacion {

    /** Días de anticipación del aviso de vencimiento de un préstamo (48 horas). */
    public static final int DIAS_AVISO_PRESTAMO = 2;
    /** Horas de anticipación del recordatorio de recojo de una reserva. */
    public static final int HORAS_AVISO_RESERVA = 6;

    private ReglasNotificacion() {
    }

    /** Último día de vencimiento que ya debe avisarse hoy. */
    public static LocalDate limitePrestamos(LocalDate hoy) {
        return hoy.plusDays(DIAS_AVISO_PRESTAMO);
    }

    /** Última hora límite de recojo que ya debe avisarse ahora. */
    public static LocalDateTime limiteReservas(LocalDateTime ahora) {
        return ahora.plusHours(HORAS_AVISO_RESERVA);
    }

    /** True si el préstamo vence entre hoy y dentro de 2 días; uno ya vencido no se avisa. */
    public static boolean debeAvisarPrestamo(LocalDate vencimiento, LocalDate hoy) {
        return !vencimiento.isBefore(hoy) && !vencimiento.isAfter(limitePrestamos(hoy));
    }

    /** True si el plazo de recojo termina dentro de las próximas 6 horas; uno ya vencido no se avisa. */
    public static boolean debeAvisarReserva(LocalDateTime limiteRecojo, LocalDateTime ahora) {
        return limiteRecojo.isAfter(ahora) && !limiteRecojo.isAfter(limiteReservas(ahora));
    }
}
