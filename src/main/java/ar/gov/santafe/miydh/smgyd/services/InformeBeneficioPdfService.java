package ar.gov.santafe.miydh.smgyd.services;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InformeBeneficioPdfService {

    public byte[] generarInformeBeneficios(
            Long totalOtorgados,
            Long totalConBeneficio,
            List<IndicadorDTO> porTipo,
            List<IndicadorDTO> porGenero,
            List<IndicadorDTO> porOrientacion,
            List<IndicadorDTO> porEdad
    ) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            Font boldFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD,    14);
            Font boldiFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD,    11);
            Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE,  9);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA,          10);

            String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            // ── Título ────────────────────────────────────────────────────
            document.add(new Paragraph("Informe de Beneficios", boldFont));
            document.add(new Paragraph("Generado el " + fechaHoy, italicFont));
            document.add(new Paragraph("____________________________________________________________________________"));
            document.add(new Paragraph("\n"));

            // ── Totales ───────────────────────────────────────────────────
            Phrase p1 = new Phrase();
            p1.add(new Chunk("Personas con beneficio: ", boldiFont));
            p1.add(new Chunk(String.valueOf(totalConBeneficio), normalFont));
            document.add(p1);
            document.add(new Paragraph("\n"));

            Phrase p2 = new Phrase();
            p2.add(new Chunk("Total beneficios otorgados: ", boldiFont));
            p2.add(new Chunk(String.valueOf(totalOtorgados), normalFont));
            document.add(p2);
            document.add(new Paragraph("\n"));

            // ── Secciones ─────────────────────────────────────────────────
            agregarSeccion(document, "Desglose por Tipo de Beneficio",  porTipo,        boldiFont, normalFont);
            agregarSeccion(document, "Desglose por Género",             porGenero,      boldiFont, normalFont);
            agregarSeccion(document, "Desglose por Orientación Sexual", porOrientacion, boldiFont, normalFont);
            agregarSeccion(document, "Desglose por Rango Etario",       porEdad,        boldiFont, normalFont);

            document.close();

        } catch (DocumentException e) {
            throw new RuntimeException("Error generando PDF de beneficios", e);
        }

        return baos.toByteArray();
    }

    private void agregarSeccion(Document document,
                                String titulo,
                                List<IndicadorDTO> datos,
                                Font boldiFont,
                                Font normalFont) throws DocumentException {

        document.add(new Paragraph(titulo, boldiFont));
        document.add(new Paragraph("\n"));

        if (datos == null || datos.isEmpty()) {
            document.add(new Paragraph("Sin datos disponibles.", normalFont));
            document.add(new Paragraph("\n"));
            return;
        }

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(60);
        tabla.setWidths(new float[]{3f, 1f});
        tabla.setHorizontalAlignment(Element.ALIGN_LEFT);

        // Encabezados
        PdfPCell hDesc = new PdfPCell(new Phrase("Descripción", boldiFont));
        hDesc.setBorder(Rectangle.BOTTOM);
        hDesc.setPadding(5);

        PdfPCell hCant = new PdfPCell(new Phrase("Cantidad", boldiFont));
        hCant.setBorder(Rectangle.BOTTOM);
        hCant.setPadding(5);
        hCant.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(hDesc);
        tabla.addCell(hCant);

        // Filas de datos
        long total = 0;
        for (IndicadorDTO dto : datos) {
            String desc     = dto.getDescripcion() != null ? dto.getDescripcion() : "Sin especificar";
            long   cantidad = dto.getCantidad()    != null ? dto.getCantidad()    : 0;

            PdfPCell cDesc = new PdfPCell(new Phrase(desc, normalFont));
            cDesc.setBorder(Rectangle.NO_BORDER);
            cDesc.setPadding(4);

            PdfPCell cCant = new PdfPCell(new Phrase(String.valueOf(cantidad), normalFont));
            cCant.setBorder(Rectangle.NO_BORDER);
            cCant.setPadding(4);
            cCant.setHorizontalAlignment(Element.ALIGN_CENTER);

            tabla.addCell(cDesc);
            tabla.addCell(cCant);

            total += cantidad;
        }

        // Fila TOTAL
        PdfPCell tDesc = new PdfPCell(new Phrase("TOTAL", boldiFont));
        tDesc.setBorderWidthTop(0.5f);
        tDesc.setBorderWidthBottom(Rectangle.NO_BORDER);
        tDesc.setBorderWidthLeft(Rectangle.NO_BORDER);
        tDesc.setBorderWidthRight(Rectangle.NO_BORDER);
        tDesc.setPadding(5);

        PdfPCell tCant = new PdfPCell(new Phrase(String.valueOf(total), boldiFont));
        tCant.setBorderWidthTop(0.5f);
        tCant.setBorderWidthBottom(Rectangle.NO_BORDER);
        tCant.setBorderWidthLeft(Rectangle.NO_BORDER);
        tCant.setBorderWidthRight(Rectangle.NO_BORDER);
        tCant.setPadding(5);
        tCant.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(tDesc);
        tabla.addCell(tCant);

        document.add(tabla);
        document.add(new Paragraph("\n"));
    }
}