package pe.bibliotec.service;

import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

import pe.bibliotec.dao.UsuarioDAO;
import pe.bibliotec.model.Usuario;

/** Autenticación de usuarios con contraseñas BCrypt y control de intentos fallidos (RN-11). */
public class AuthService {

    /** Compartido entre peticiones: el bloqueo debe valer para todas las sesiones. */
    private static final ControlIntentos CONTROL = new ControlIntentos();

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /** Mensaje de bloqueo (RN-11), con los minutos que faltan redondeados hacia arriba. */
    private static String mensajeBloqueo(java.time.Duration restante) {
        long minutos = Math.max(1, (restante.getSeconds() + 59) / 60);
        return "Cuenta bloqueada por demasiados intentos fallidos. Intenta de nuevo en "
                + minutos + (minutos == 1 ? " minuto." : " minutos.");
    }

    /**
     * Devuelve el usuario si el código y la clave son correctos (RN-11: BCrypt).
     * Si el código no existe o la clave es incorrecta, devuelve vacío en ambos casos,
     * para no revelar cuál de los dos falló. Tras 5 fallos seguidos lanza ReglaNegocioException (RN-11).
     */
    public Optional<Usuario> autenticar(String codigo, String clave) {
        if (codigo == null || codigo.isBlank() || clave == null || clave.isEmpty()) {
            return Optional.empty();
        }
        // RN-11: con el codigo bloqueado ni siquiera se revisa la clave.
        var restante = CONTROL.bloqueoRestante(codigo);
        if (restante.isPresent()) {
            throw new ReglaNegocioException(mensajeBloqueo(restante.get()));
        }
        Optional<Usuario> usuario = usuarioDAO.buscarPorCodigo(codigo.trim())
                .filter(u -> BCrypt.checkpw(clave, u.getClaveHash()));
        if (usuario.isPresent()) {
            CONTROL.registrarExito(codigo);
            return usuario;
        }
        // Se cuenta tambien para codigos que no existen, para no revelar cuales existen.
        if (CONTROL.registrarFallo(codigo)) {
            throw new ReglaNegocioException(mensajeBloqueo(ControlIntentos.BLOQUEO));
        }
        return Optional.empty();
    }
}
