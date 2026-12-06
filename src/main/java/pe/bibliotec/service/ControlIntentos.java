package pe.bibliotec.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * RN-11: tras 5 intentos fallidos seguidos de iniciar sesion con un mismo codigo,
 * el ingreso queda bloqueado durante 15 minutos. Un ingreso correcto reinicia el conteo.
 * El registro vive en memoria: se reinicia si se reinicia el servidor.
 */
public class ControlIntentos {

    public static final int MAX_INTENTOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(15);
    private static final int LIMITE_REGISTROS = 10_000;

    private static final class Registro {
        int fallos;
        Instant bloqueadoHasta;
    }

    private final Clock reloj;
    private final Map<String, Registro> registros = new HashMap<>();

    /** Crea el control con el reloj del sistema. */
    public ControlIntentos() {
        this(Clock.systemUTC());
    }

    /** Crea el control con un reloj dado; sirve para probar el bloqueo sin esperar. */
    public ControlIntentos(Clock reloj) {
        this.reloj = reloj;
    }

    /** Tiempo que falta para poder intentar de nuevo, o vacio si el codigo no esta bloqueado. */
    public synchronized Optional<Duration> bloqueoRestante(String codigo) {
        Registro r = registros.get(clave(codigo));
        if (r == null || r.bloqueadoHasta == null) {
            return Optional.empty();
        }
        Instant ahora = reloj.instant();
        if (!ahora.isBefore(r.bloqueadoHasta)) {
            registros.remove(clave(codigo)); // el bloqueo ya termino
            return Optional.empty();
        }
        return Optional.of(Duration.between(ahora, r.bloqueadoHasta));
    }

    /** Registra un intento fallido. Devuelve true si con este fallo el codigo queda bloqueado. */
    public synchronized boolean registrarFallo(String codigo) {
        if (registros.size() >= LIMITE_REGISTROS) {
            depurar();
        }
        String clave = clave(codigo);
        Registro r = registros.get(clave);
        if (r == null) {
            r = new Registro();
            registros.put(clave, r);
        }
        r.fallos++;
        if (r.fallos >= MAX_INTENTOS) {
            r.bloqueadoHasta = reloj.instant().plus(BLOQUEO);
            return true;
        }
        return false;
    }
    
    /** Un ingreso correcto borra los fallos acumulados. */
    public synchronized void registrarExito(String codigo) {
        registros.remove(clave(codigo));
    }

    private void depurar() {
        Instant ahora = reloj.instant();
        registros.values().removeIf(r -> r.bloqueadoHasta != null && !ahora.isBefore(r.bloqueadoHasta));
    }

    private static String clave(String codigo) {
        return codigo == null ? "" : codigo.trim().toLowerCase();
    }
}
