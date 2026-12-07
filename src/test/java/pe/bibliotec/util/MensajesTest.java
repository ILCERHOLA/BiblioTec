package pe.bibliotec.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.ResourceBundle;

import org.junit.jupiter.api.Test;

import pe.bibliotec.controller.IdiomaServlet;

/** Comprueba que los textos en español e inglés (i18n) están completos y que el idioma se valida. */
class MensajesTest {

    private static ResourceBundle bundle(String idioma) {
        return ResourceBundle.getBundle("i18n.mensajes", Locale.forLanguageTag(idioma),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    @Test
    void inglesYEspanolTienenLasMismasClaves() {
        assertEquals(bundle("es").keySet(), bundle("en").keySet());
    }

    @Test
    void ningunTextoEstaVacio() {
        for (String idioma : new String[] {"es", "en"}) {
            ResourceBundle b = bundle(idioma);
            for (String clave : b.keySet()) {
                assertFalse(b.getString(clave).isBlank(), idioma + " · " + clave);
            }
        }
    }

    @Test
    void lasTraduccionesSonDistintas() {
        assertNotEquals(bundle("es").getString("login.h1"), bundle("en").getString("login.h1"));
        assertEquals("Iniciar sesión", bundle("es").getString("login.h1"));
        assertEquals("Log in", bundle("en").getString("login.h1"));
    }

    @Test
    void soloSeAceptanLosIdiomasConTextos() {
        assertTrue(IdiomaServlet.esSoportado("es"));
        assertTrue(IdiomaServlet.esSoportado("en"));
        assertFalse(IdiomaServlet.esSoportado("fr"));
        assertFalse(IdiomaServlet.esSoportado(null));
    }
}
