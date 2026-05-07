package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InformeBeneficioPdfService {

    // ── Colores ───────────────────────────────────────────────────────────
    private static final Color COLOR_HEADER    = new Color(52,  73,  94);
    private static final Color COLOR_FILA_PAR  = new Color(240, 244, 248);
    private static final Color COLOR_GRIS      = new Color(180, 180, 180);
    private static final Color COLOR_BLANCO    = Color.WHITE;

    // ── Fuentes ───────────────────────────────────────────────────────────
    private static Font fontTitulo() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(60, 60, 60));
    }
    private static Font fontSubtitulo() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(60, 60, 60));
    }
    private static Font fontTotal() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(60, 60, 60));
    }
    private static Font fontHeader() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    }
    private static Font fontCelda() {
        return FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(60, 60, 60));
    }
    private static Font fontFecha() {
        return FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, new Color(120, 120, 120));
    }
    static Font fontPie() {
        return FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(120, 120, 120));
    }

    // ── Método principal ──────────────────────────────────────────────────
    public byte[] generarInformeBeneficios(
            Long totalOtorgados,
            Long totalConBeneficio,
            List<IndicadorDTO> porTipo,
            List<IndicadorDTO> porGenero,
            List<IndicadorDTO> porOrientacion,
            List<IndicadorDTO> porEdad
    ) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 60, 40);
            PdfWriter writer = PdfWriter.getInstance(document, baos);

            writer.setPageEvent(new HeaderFooterPageEvent());

            document.open();

            // Título
            Paragraph titulo = new Paragraph("Informe de Beneficios", fontTitulo());
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(4);
            document.add(titulo);

            // Fecha
            String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paragraph fechaPar = new Paragraph("Generado el " + fecha, fontFecha());
            fechaPar.setAlignment(Element.ALIGN_CENTER);
            fechaPar.setSpacingAfter(16);
            document.add(fechaPar);

            // Totales generales
            PdfPTable tablaTotales = new PdfPTable(2);
            tablaTotales.setWidthPercentage(100);
            tablaTotales.setWidths(new float[]{1f, 1f});
            tablaTotales.setSpacingAfter(20);
            agregarCeldaTotal(tablaTotales, "Personas con beneficio",     String.valueOf(totalConBeneficio));
            agregarCeldaTotal(tablaTotales, "Total beneficios otorgados", String.valueOf(totalOtorgados));
            document.add(tablaTotales);

            // Secciones
            agregarSeccion(document, "Desglose por Tipo de Beneficio",  porTipo);
            agregarSeccion(document, "Desglose por Género",             porGenero);
            agregarSeccion(document, "Desglose por Orientación Sexual", porOrientacion);
            agregarSeccion(document, "Desglose por Rango Etario",       porEdad);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF de beneficios", e);
        }
    }

    // ── Sección ───────────────────────────────────────────────────────────
    private void agregarSeccion(Document document, String titulo, List<IndicadorDTO> datos)
            throws DocumentException {

        Paragraph subtitulo = new Paragraph(titulo, fontSubtitulo());
        subtitulo.setSpacingBefore(16);
        subtitulo.setSpacingAfter(6);
        document.add(subtitulo);

        if (datos == null || datos.isEmpty()) {
            document.add(new Paragraph("Sin datos disponibles.", fontCelda()));
            return;
        }

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{3f, 1f});
        tabla.setKeepTogether(true);

        agregarCeldaHeader(tabla, "Descripción");
        agregarCeldaHeader(tabla, "Cantidad");

        long total = 0;
        int fila = 0;
        for (IndicadorDTO dto : datos) {
            Color fondo = (fila % 2 == 0) ? COLOR_BLANCO : COLOR_FILA_PAR;
            String desc     = dto.getDescripcion() != null ? dto.getDescripcion() : "Sin especificar";
            long   cantidad = dto.getCantidad()    != null ? dto.getCantidad()    : 0;

            agregarCeldaFila(tabla, desc,                     fondo, Element.ALIGN_LEFT);
            agregarCeldaFila(tabla, String.valueOf(cantidad),  fondo, Element.ALIGN_CENTER);

            total += cantidad;
            fila++;
        }

        // Fila TOTAL
        PdfPCell cl = new PdfPCell(new Phrase("TOTAL", fontTotal()));
        cl.setBackgroundColor(COLOR_FILA_PAR);
        cl.setPadding(6);
        cl.setHorizontalAlignment(Element.ALIGN_LEFT);

        PdfPCell cv = new PdfPCell(new Phrase(String.valueOf(total), fontTotal()));
        cv.setBackgroundColor(COLOR_FILA_PAR);
        cv.setPadding(6);
        cv.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(cl);
        tabla.addCell(cv);

        document.add(tabla);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private void agregarCeldaHeader(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fontHeader()));
        celda.setBackgroundColor(COLOR_HEADER);
        celda.setPadding(8);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.addCell(celda);
    }

    private void agregarCeldaFila(PdfPTable tabla, String texto, Color fondo, int align) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fontCelda()));
        celda.setBackgroundColor(fondo);
        celda.setPadding(6);
        celda.setHorizontalAlignment(align);
        tabla.addCell(celda);
    }

    private void agregarCeldaTotal(PdfPTable tabla, String label, String valor) {
        PdfPCell cl = new PdfPCell(new Phrase(label, fontCelda()));
        cl.setPadding(10);
        cl.setBackgroundColor(COLOR_FILA_PAR);

        PdfPCell cv = new PdfPCell(new Phrase(valor, fontTotal()));
        cv.setPadding(10);
        cv.setBackgroundColor(COLOR_FILA_PAR);
        cv.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(cl);
        tabla.addCell(cv);
    }

    // ── Pie de página ─────────────────────────────────────────────────────
    static class HeaderFooterPageEvent extends PdfPageEventHelper {

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Rectangle page = document.getPageSize();

            // Línea separadora
            cb.setLineWidth(0.5f);
            cb.setColorStroke(new GrayColor(0.75f));
            cb.moveTo(document.leftMargin(), document.bottomMargin() - 5);
            cb.lineTo(page.width() - document.rightMargin(), document.bottomMargin() - 5);
            cb.stroke();

            // Texto izquierdo
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                new Phrase("Ministerio de Igualdad y Desarrollo Humano - Santa Fe", fontPie()),
                document.leftMargin(), document.bottomMargin() - 18, 0);

            // Número de página
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                new Phrase("Página " + writer.getPageNumber(), fontPie()),
                page.width() - document.rightMargin(), document.bottomMargin() - 18, 0);
        }
    }
}