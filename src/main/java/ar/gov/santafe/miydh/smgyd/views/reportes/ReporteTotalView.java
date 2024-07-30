package ar.gov.santafe.miydh.smgyd.views.reportes;

import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("ReporteTotal")
@Route(value = "reporteTotal", layout = MainLayout.class)
@RolesAllowed("USER")
public class ReporteTotalView extends Composite<VerticalLayout> {
    
    @Autowired
    private FichaService fichaService;
    private SaludService saludService;
    private ViviendaService viviendaService;
    private BeneficioService beneficioService;
    private EducacionService educacionService;
    private TrabajoService trabajoService;

    private Ficha selecciondOption;

    public ReporteTotalView(FichaService fichaService, SaludService saludService, ViviendaService viviendaService,
            BeneficioService beneficioService, EducacionService educacionService, TrabajoService trabajoService) {
        this.fichaService = fichaService;
        this.saludService = saludService;
        this.viviendaService = viviendaService;
        this.beneficioService = beneficioService;
        this.educacionService = educacionService;
        this.trabajoService = trabajoService;

        List<Ficha> fichasObtenidas = fichaService.buscarPorDNI("");
        if (fichasObtenidas.isEmpty()) {
            Notification.show("No se encontraron fichas.");
        } else {
            // Crear el ComboBox
            ComboBox<Ficha> fichaComboBox = new ComboBox<>("Seleccione una ficha");
            fichaComboBox.setItemLabelGenerator(ficha -> "Ficha nro " + ficha.getFichaId() + " - " + 
                                                ficha.getPersonaPersona().getNombre() + " " + 
                                                ficha.getPersonaPersona().getApellido());
            fichaComboBox.setWidth("400px"); // Establece el ancho
            fichaComboBox.setHeight("50px"); // Establece la altura (opcional)

            // Llenar el ComboBox
            fichaComboBox.setItems(fichasObtenidas);

            // Crear el botón de exportación
            Button exportToPDF = new Button("Exportar a PDF");
            exportToPDF.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            exportToPDF.setEnabled(false); // Inicialmente deshabilitado

            // Manejar la selección del usuario
            fichaComboBox.addValueChangeListener(event -> {
                selecciondOption = event.getValue();
                exportToPDF.setEnabled(selecciondOption != null);
            });

            // Añadir el manejador del botón de exportación
            exportToPDF.addClickListener(e -> exportToPDF());

            // Añadir el ComboBox y el botón al layout
            getContent().add(fichaComboBox, exportToPDF);
        }
    }

    private void exportToPDF() {
        if (selecciondOption == null) {
            Notification.show("Por favor, seleccione una opción antes de exportar.");
            return;
        }

        // Generar PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14); // conf de texto en negrita
            Font boldiFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); // conf de texto en negrita mas chica
            Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10);

            DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String creacionPdf = LocalDateTime.now().format(formatter1); // subt
            
            // Crear una tabla con una fila
            PdfPTable table = new PdfPTable(2); // Dos columnas

            // Añadir la imagen a la primera celda
            try {
                InputStream imagenStream = getClass().getResourceAsStream("/static/imagenes/logo.png");
                if (imagenStream != null) {
                    byte[] imageBytes = imagenStream.readAllBytes();
                    Image logo = Image.getInstance(imageBytes);

                    // Escalar la imagen
                    float maxWidth = 200; // Ancho máximo en puntos
                    float maxHeight = 80; // Alto máximo en puntos
                    logo.scaleToFit(maxWidth, maxHeight);

                    PdfPCell imageCell = new PdfPCell();
                    imageCell.setBorder(Rectangle.NO_BORDER); // Sin borde
                    imageCell.addElement(logo);
        
                    table.addCell(imageCell);
                } else {
                    // Si la imagen no está disponible, se pone el texto
                    table.addCell(new PdfPCell(new Phrase("Secretaria de Mujeres, Género y Diversidad ")));
                }
            } catch (IOException e) {
                e.printStackTrace();
                // Añadir una celda si ocurre un problema con la imagen
                table.addCell(new PdfPCell(new Phrase("Secretaria de Mujeres, Género y Diversidad ")));
            }

            // Añadir el texto a la segunda celda usando una tabla interna para alineación
            PdfPCell textCell = new PdfPCell();
            textCell.setBorder(Rectangle.NO_BORDER); // Sin borde
            PdfPTable innerTable = new PdfPTable(1);
            PdfPCell innerCell = new PdfPCell(new Phrase("Reporte creado el " + creacionPdf, italicFont));
            innerCell.setBorder(Rectangle.NO_BORDER); // Sin borde
            innerCell.setPaddingRight(10); // Ajustar padding derecho para alineación
            innerCell.setPaddingTop(20); // Ajustar padding superior para mover el texto hacia abajo
            innerTable.addCell(innerCell);
            textCell.addElement(innerTable);
            table.addCell(textCell);

            // Añadir la tabla al documento
            document.add(table);
            document.add(new Paragraph("____________________________________________________________________________"));
            //los datos apartir de aca
            document.add(new Paragraph("Datos personales - Ficha n° "+ selecciondOption.getFichaId(),boldFont));
            if(selecciondOption.getPersonaPersona().getApellido() != null){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Apellido: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getApellido()));
                document.add(phrase);
                
            }
            if(selecciondOption.getPersonaPersona().getNombre() != null){
                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Nombre: ", boldiFont));
                                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getNombre()));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getFNac() != null) {
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                                String fechaNac = selecciondOption.getPersonaPersona().getFNac().format(formatter);
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Fecha de nacimiento: ", boldiFont));
                                phrase.add(new Chunk(fechaNac));
                                document.add(phrase);
                            }
            if (selecciondOption.getPersonaPersona().getCuil() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" CUIL: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCuil()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getGeneroNomencladora().getDescripcion() != null) {

                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Genero : ", boldiFont));
                phrase.add(
                        new Chunk(selecciondOption.getPersonaPersona().getGeneroNomencladora().getDescripcion()));
                document.add(phrase);
            }
            if (selecciondOption.getPersonaPersona().getMail() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Correo electronico: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getMail()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Orientación sexual : ", boldiFont));
                phrase.add(new Chunk(
                    selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion()));
                document.add(phrase);
            }
            if (selecciondOption.getPersonaPersona().getCambioRegistral() != null) {
                // se fija si existe y como es un booleano verifica si es verdadero o falso
                Phrase phrase = new Phrase();
                if (selecciondOption.getPersonaPersona().getCambioRegistral()) {
                    phrase.add(new Chunk(" - Tiene cambio registral "));
                } else {
                    phrase.add(new Chunk(" - No tiene cambio registral "));
                }
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getEstadoCivil() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Estado civil : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getEstadoCivil()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getLocalidadDni() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Localidad documento : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getLocalidadDni()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getCalleLegal() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Domicilio documento: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCalleLegal())); // esta es la del
                                                                                  // documento ?
                if (selecciondOption.getPersonaPersona().getNroLegal() != null) { // si tiene altura lo pone al
                                                                       // lado de la calle
                    phrase.add(new Chunk(" " + selecciondOption.getPersonaPersona().getNroLegal())); // esta es la
                                                                                          // del
                                                                                          // documento ?
                }
                if (selecciondOption.getPersonaPersona().getDeptoInternoLegal() != null) {
                    phrase.add(
                            new Chunk(" depto:  " + selecciondOption.getPersonaPersona().getDeptoInternoLegal()));
                }
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            // domicilio REAL
            if (selecciondOption.getPersonaPersona().getLocalidadReal() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Localidad real : ", boldiFont));
                phrase.add(new Chunk((selecciondOption.getPersonaPersona()).getLocalidadReal().getLocalidad()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            if (selecciondOption.getPersonaPersona().getCalleResidencia() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Domicilio real: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCalleResidencia())); // esta es la del
                                                                                       // documento ?
                if (selecciondOption.getPersonaPersona().getNroResidencia() != null) { // si tiene altura lo pone
                                                                            // al lado de la calle
                    phrase.add(new Chunk(" " + selecciondOption.getPersonaPersona().getNroResidencia())); // esta
                                                                                               // es la
                                                                                               // del
                                                                                               // documento
                                                                                               // ?
                }
                if (selecciondOption.getPersonaPersona().getDeptoInternoReal() != null) {
                    phrase.add(new Chunk(
                            " departamento:  " + selecciondOption.getPersonaPersona().getDeptoInternoReal()));
                }
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }
            // Telefonos
            if (selecciondOption.getPersonaPersona().getCodArea() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Teléfono: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCodArea()));
                phrase.add(new Chunk(" - ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getTelefono()));
            }
            if (selecciondOption.getPersonaPersona().getCodAreaOtro() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Teléfono otro: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCodAreaOtro()));
                phrase.add(new Chunk(" - ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getTelefonoOtro()));
            }
            document.add(new Paragraph("\n"));
                        document.add(new Paragraph("- Datos de Salud -  ", boldFont));
            


            document.close();
        } catch (DocumentException e) {
            e.printStackTrace();
            Notification.show("Error al generar el PDF.");
            return;
        }

        StreamResource resource = new StreamResource("ficha_" + selecciondOption.getFichaId() + ".pdf",
                () -> new ByteArrayInputStream(baos.toByteArray()));

        StreamRegistration registration = VaadinSession.getCurrent().getResourceRegistry().registerResource(resource);
        String url = registration.getResourceUri().toString();

        String script = "var xhr=new XMLHttpRequest();xhr.open('GET','" + url
                + "',true);xhr.responseType='blob';xhr.onload=function(e){if(this.status==200){var blob=new Blob([this.response],{type:'application/pdf'}),url=window.URL.createObjectURL(blob);var a=document.createElement('a');a.href=url;a.download='ficha_.pdf';document.body.appendChild(a);a.click();a.remove();}};xhr.send();";
        UI.getCurrent().getPage().executeJs(script);
    }
}
