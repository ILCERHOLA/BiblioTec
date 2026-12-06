package pe.bibliotec.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Envío de correos (RF-12).
 *
 * Si hay un servidor SMTP configurado se envía el correo de verdad; si no, el correo se
 * escribe en el registro del servidor ("modo simulado"), lo que permite demostrar y probar
 * los avisos sin una cuenta de correo.
 *
 * La configuración se toma de variables de entorno o, si no existen, de config.properties:
 * MAIL_HOST (mail.host), MAIL_PORT (mail.port, por defecto 587), MAIL_USER (mail.user),
 * MAIL_PASSWORD (mail.password) y MAIL_FROM (mail.from, por defecto el usuario).
 */
public class CorreoService {

    /** Valor de modo cuando el correo salió por SMTP. */
    public static final String MODO_SMTP = "smtp";
    /** Valor de modo cuando el correo solo se escribió en el registro. */
    public static final String MODO_SIMULADO = "simulado";

    private static final Logger LOG = Logger.getLogger("bibliotec.correo");
    private static final Properties ARCHIVO = cargarArchivo();

    /** Indica cómo se enviarán los correos: smtp o simulado. */
    public String modo() {
        String host = valor("MAIL_HOST", "mail.host", null);
        return (host == null || host.isBlank()) ? MODO_SIMULADO : MODO_SMTP;
    }

    /**
     * Envía un correo de texto. Devuelve el modo usado (smtp o simulado).
     * Lanza IllegalStateException si el servidor SMTP rechaza o no puede enviar el mensaje.
     */
    public String enviar(String para, String asunto, String texto) {
        if (MODO_SIMULADO.equals(modo())) {
            LOG.info("[CORREO SIMULADO] Para: " + para + " | Asunto: " + asunto + "\n" + texto);
            return MODO_SIMULADO;
        }
        String host = valor("MAIL_HOST", "mail.host", null);
        String puerto = valor("MAIL_PORT", "mail.port", "587");
        String usuario = valor("MAIL_USER", "mail.user", null);
        String clave = valor("MAIL_PASSWORD", "mail.password", null);
        String de = valor("MAIL_FROM", "mail.from", usuario);

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", puerto);
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");
        if ("465".equals(puerto)) {
            props.put("mail.smtp.ssl.enable", "true");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
        }
        boolean conAutenticacion = usuario != null && !usuario.isBlank();
        props.put("mail.smtp.auth", String.valueOf(conAutenticacion));

        Session sesion = conAutenticacion
                ? Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(usuario, clave);
                    }
                })
                : Session.getInstance(props);
        try {
            MimeMessage mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(de));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(para, false));
            mensaje.setSubject(asunto, "UTF-8");
            mensaje.setText(texto, "UTF-8");
            Transport.send(mensaje);
            return MODO_SMTP;
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo enviar el correo a " + para + ": " + e.getMessage(), e);
        }
    }

    private static String valor(String variableEntorno, String clave, String porDefecto) {
        String v = System.getenv(variableEntorno);
        if (v != null && !v.isBlank()) {
            return v;
        }
        String f = ARCHIVO.getProperty(clave);
        return (f != null && !f.isBlank()) ? f : porDefecto;
    }

    private static Properties cargarArchivo() {
        Properties p = new Properties();
        try (InputStream in = CorreoService.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            LOG.warning("No se pudo leer config.properties para el correo: " + e.getMessage());
        }
        return p;
    }
}
