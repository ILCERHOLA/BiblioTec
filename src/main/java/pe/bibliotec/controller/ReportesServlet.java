package pe.bibliotec.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.bibliotec.model.Prestamo;
import pe.bibliotec.model.ReportePrestamos;
import pe.bibliotec.service.ReglaNegocioException;
import pe.bibliotec.service.ReporteService;

/** RF-13: reportes de prestamos por periodo y libros mas prestados (bibliotecario y administrador). */
@WebServlet("/gestion/reportes")
public class ReportesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/vistas/reportes.jsp";
    private static final int DIAS_POR_DEFECTO = 30;

    private final ReporteService reportes = new ReporteService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!Flash.esPersonal(Flash.usuario(req))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Flash.pasar(req); // mensaje de los avisos por correo
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        LocalDate desde = fechaONula(req.getParameter("desde"));
        LocalDate hasta = fechaONula(req.getParameter("hasta"));
        boolean fechasInvalidas = (esperada(req, "desde") && desde == null)
                || (esperada(req, "hasta") && hasta == null);
        if (desde == null) {
            desde = hoy.minusDays(DIAS_POR_DEFECTO);
        }
        if (hasta == null) {
            hasta = hoy;
        }
        req.setAttribute("desde", desde);
        req.setAttribute("hasta", hasta);

        if (fechasInvalidas) {
            req.setAttribute("error", "Las fechas no son válidas.");
        } else {
            try {
                ReportePrestamos reporte = reportes.generar(desde, hasta);
                if ("csv".equals(req.getParameter("formato"))) {
                    exportarCsv(resp, reporte);
                    return;
                }
                req.setAttribute("reporte", reporte);
            } catch (ReglaNegocioException e) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    /** Indica si el usuario escribio algo en ese parametro (aunque no sea una fecha valida). */
    private static boolean esperada(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor != null && !valor.isBlank();
    }

    private static LocalDate fechaONula(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Prestamos del periodo en CSV (se abre en Excel; lleva BOM para respetar las tildes). */
    private static void exportarCsv(HttpServletResponse resp, ReportePrestamos reporte) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"prestamos_" + reporte.getDesde() + "_" + reporte.getHasta() + ".csv\"");
        PrintWriter out = resp.getWriter();
        out.write('﻿');
        out.print("Prestamo;Usuario;Nombre;Libro;Ejemplar;Fecha de prestamo;Vencimiento;Devolucion;Estado\r\n");
        for (Prestamo p : reporte.getPrestamos()) {
            String estado = p.getFechaDevolucion() != null ? "Devuelto" : (p.isVencido() ? "Vencido" : "Vigente");
            out.print(String.join(";",
                    String.valueOf(p.getId()),
                    celda(p.getUsuario().getCodigo()),
                    celda(p.getUsuario().getNombreCompleto()),
                    celda(p.getEjemplar().getLibro().getTitulo()),
                    celda(p.getEjemplar().getCodigoBarras()),
                    p.getFechaPrestamoTexto(),
                    p.getFechaVencimientoTexto(),
                    p.getFechaDevolucionTexto(),
                    estado));
            out.print("\r\n");
        }
        out.flush();
    }

    /** Evita que un texto con ; o comillas rompa la fila del CSV. */
    private static String celda(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
