package pe.bibliotec.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

/** RN-11: bloqueo tras 5 intentos fallidos. */
class ControlIntentosTest {

    /** Reloj que se puede adelantar a voluntad. */
    private static final class RelojManual extends Clock {
        private Instant ahora = Instant.parse("2026-12-03T10:00:00Z");

        void avanzar(Duration d) {
            ahora = ahora.plus(d);
        }

        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return ahora; }
    }

    @Test
    void cuatroFallosNoBloquean() {
        ControlIntentos control = new ControlIntentos(new RelojManual());
        for (int i = 0; i < 4; i++) {
            assertFalse(control.registrarFallo("2024001234"));
        }
        assertTrue(control.bloqueoRestante("2024001234").isEmpty());
    }

    @Test
    void elQuintoFalloBloqueaQuinceMinutos() {
        ControlIntentos control = new ControlIntentos(new RelojManual());
        for (int i = 0; i < 4; i++) {
            control.registrarFallo("2024001234");
        }
        assertTrue(control.registrarFallo("2024001234"));
        assertTrue(control.bloqueoRestante("2024001234").isPresent());
        assertTrue(control.bloqueoRestante("2024001234").get().compareTo(Duration.ofMinutes(15)) <= 0);
    }

    @Test
    void elBloqueoTerminaPasadosQuinceMinutos() {
        RelojManual reloj = new RelojManual();
        ControlIntentos control = new ControlIntentos(reloj);
        for (int i = 0; i < 5; i++) {
            control.registrarFallo("D-0001");
        }
        reloj.avanzar(Duration.ofMinutes(14));
        assertTrue(control.bloqueoRestante("D-0001").isPresent());
        reloj.avanzar(Duration.ofMinutes(1));
        assertTrue(control.bloqueoRestante("D-0001").isEmpty());
    }

    @Test
    void unIngresoCorrectoReiniciaElConteo() {
        ControlIntentos control = new ControlIntentos(new RelojManual());
        for (int i = 0; i < 4; i++) {
            control.registrarFallo("B-0001");
        }
        control.registrarExito("B-0001");
        assertFalse(control.registrarFallo("B-0001"));
    }

    @Test
    void elBloqueoEsPorCodigoYNoDistingueMayusculas() {
        ControlIntentos control = new ControlIntentos(new RelojManual());
        for (int i = 0; i < 5; i++) {
            control.registrarFallo("D-0001");
        }
        assertTrue(control.bloqueoRestante("d-0001").isPresent());
        assertTrue(control.bloqueoRestante("B-0001").isEmpty());
    }
}
