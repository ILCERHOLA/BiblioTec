package pe.bibliotec.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** RN-12: ventanas de aviso de préstamos y reservas. */
class ReglasNotificacionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 6);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 6, 10, 0);

    @Test
    void prestamoSeAvisaDosDiasAntesYElMismoDia() {
        assertTrue(ReglasNotificacion.debeAvisarPrestamo(HOY.plusDays(2), HOY));
        assertTrue(ReglasNotificacion.debeAvisarPrestamo(HOY.plusDays(1), HOY));
        assertTrue(ReglasNotificacion.debeAvisarPrestamo(HOY, HOY));
    }

    @Test
    void prestamoLejanoOYaVencidoNoSeAvisa() {
        assertFalse(ReglasNotificacion.debeAvisarPrestamo(HOY.plusDays(3), HOY));
        assertFalse(ReglasNotificacion.debeAvisarPrestamo(HOY.minusDays(1), HOY));
    }

    @Test
    void reservaSeAvisaEnLasUltimasSeisHoras() {
        assertTrue(ReglasNotificacion.debeAvisarReserva(AHORA.plusHours(6), AHORA));
        assertTrue(ReglasNotificacion.debeAvisarReserva(AHORA.plusHours(1), AHORA));
    }

    @Test
    void reservaConMasDeSeisHorasOYaVencidaNoSeAvisa() {
        assertFalse(ReglasNotificacion.debeAvisarReserva(AHORA.plusHours(6).plusMinutes(1), AHORA));
        assertFalse(ReglasNotificacion.debeAvisarReserva(AHORA, AHORA));
        assertFalse(ReglasNotificacion.debeAvisarReserva(AHORA.minusMinutes(5), AHORA));
    }
}
