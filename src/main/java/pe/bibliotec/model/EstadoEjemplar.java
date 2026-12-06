package pe.bibliotec.model;

/** Estados posibles de un ejemplar: disponible, prestado, reservado o de baja (RN-13). */
public enum EstadoEjemplar {
    DISPONIBLE("disponible"),
    PRESTADO("prestado"),
    RESERVADO("reservado"),
    BAJA("baja");

    private final String valor;

    EstadoEjemplar(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static EstadoEjemplar desdeValor(String valor) {
        for (EstadoEjemplar e : values()) {
            if (e.valor.equals(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de ejemplar desconocido: " + valor);
    }
}