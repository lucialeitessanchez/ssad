package ar.gov.santafe.miydh.smgyd.views.reportes;


import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HeaderFooterPageEvent extends PdfPageEventHelper{
    private final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, Font.ITALIC);
    private final String creacionPdf;

    public HeaderFooterPageEvent() {
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        this.creacionPdf = LocalDateTime.now().format(formatter1);
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfPTable table = new PdfPTable(2);
        table.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
        table.setWidths(new int[]{1, 3});

        // Añadir la imagen a la primera celda
        try {
            InputStream imagenStream = getClass().getResourceAsStream("/static/imagenes/logo.png");
            if (imagenStream != null) {
                byte[] imageBytes = imagenStream.readAllBytes();
                Image logo = Image.getInstance(imageBytes);

                // Escalar la imagen
                float maxWidth = 200;
                float maxHeight = 80;
                logo.scaleToFit(maxWidth, maxHeight);

                PdfPCell imageCell = new PdfPCell();
                imageCell.setBorder(Rectangle.NO_BORDER);
                imageCell.addElement(logo);

                table.addCell(imageCell);
            } else {
                table.addCell(new PdfPCell(new Phrase("Secretaria de Mujeres, Género y Diversidad ")));
            }
        } catch (IOException e) {
            e.printStackTrace();
            table.addCell(new PdfPCell(new Phrase("Secretaria de Mujeres, Género y Diversidad ")));
        }

        // Añadir el texto a la segunda celda usando una tabla interna para alineación
        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        PdfPTable innerTable = new PdfPTable(1);
        PdfPCell innerCell = new PdfPCell(new Phrase("Reporte creado el " + creacionPdf, headerFont));
        innerCell.setBorder(Rectangle.NO_BORDER);
        innerCell.setPaddingRight(10);
        innerCell.setPaddingTop(20);
        innerTable.addCell(innerCell);
        textCell.addElement(innerTable);
        table.addCell(textCell);

        table.writeSelectedRows(0, -1, document.leftMargin(), document.getPageSize().getTop() - 20, writer.getDirectContent());
    }
}