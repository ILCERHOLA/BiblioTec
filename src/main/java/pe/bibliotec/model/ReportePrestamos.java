package pe.bibliotec.model;

import java.time.LocalDate;
import java.util.List;

/** Resultado del reporte de prestamos de un periodo (RF-13). */
public class ReportePrestamos {

    private final LocalDate desde;
    private final LocalDate hasta;
    private final List<Prestamo> prestamos;
    private final List<LibroMasPrestado> masPrestados;
    private final long devueltos;
    private final long vigentes;
    private final long vencidos;

    public ReportePrestamos(LocalDate desde, LocalDate hasta, List<Prestamo> prestamos,
                            List<LibroMasPrestado> masPrestados) {
        this.desde = desde;
        this.hasta = hasta;
        this.prestamos = prestamos;
        this.masPrestados = masPrestados;
        this.devueltos = prestamos.stream().filter(p -> p.getFechaDevolucion() != null).count();
        this.vencidos = prestamos.stream().filter(Prestamo::isVencido).count();
        this.vigentes = prestamos.size() - devueltos - vencidos;
    }

    public LocalDate getDesde() { return desde; }
    public LocalDate getHasta() { return hasta; }
    public List<Prestamo> getPrestamos() { return prestamos; }
    public List<LibroMasPrestado> getMasPrestados() { return masPrestados; }
    public int getTotal() { return prestamos.size(); }
    public long getDevueltos() { return devueltos; }
    public long getVigentes() { return vigentes; }
    public long getVencidos() { return vencidos; }
}
