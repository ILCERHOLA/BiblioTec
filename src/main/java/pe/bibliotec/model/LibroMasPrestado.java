package pe.bibliotec.model;

/** Fila del ranking de libros mas prestados (RF-13). */
public class LibroMasPrestado {

    private final String titulo;
    private final long prestamos;

    public LibroMasPrestado(String titulo, long prestamos) {
        this.titulo = titulo;
        this.prestamos = prestamos;
    }

    public String getTitulo() { return titulo; }
    public long getPrestamos() { return prestamos; }
}
