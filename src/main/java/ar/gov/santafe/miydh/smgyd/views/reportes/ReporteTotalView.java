package ar.gov.santafe.miydh.smgyd.views.reportes;

import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.lowagie.text.Chunk;
import com.lowagie.text.Element;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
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
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
import ar.gov.santafe.miydh.smgyd.data.Salud;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.Vivienda;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.RedAfectivaService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("ReporteTotal")
@Route(value = "reporteTotal", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
public class ReporteTotalView extends Composite<VerticalLayout> {
    
    @Autowired
    private FichaService fichaService;
    private SaludService saludService;
    private ViviendaService viviendaService;
    private BeneficioService beneficioService;
    private EducacionService educacionService;
    private TrabajoService trabajoService;
    private RedAfectivaService redAfectivaService;
    private List<Beneficio> listaBeneficios;
    private List<RedAfectiva> listaRed;

    private Ficha selecciondOption;

    public ReporteTotalView(FichaService fichaService, SaludService saludService, ViviendaService viviendaService,
            BeneficioService beneficioService, EducacionService educacionService, TrabajoService trabajoService, RedAfectivaService redAfectivaService) {
        this.fichaService = fichaService;
        this.saludService = saludService;
        this.viviendaService = viviendaService;
        this.beneficioService = beneficioService;
        this.educacionService = educacionService;
        this.trabajoService = trabajoService;
        this.redAfectivaService = redAfectivaService;

        List<Ficha> fichasObtenidas = fichaService.buscarPorDNI("");
        if (fichasObtenidas.isEmpty()) {
            Notification.show("No se encontraron fichas.");
        } else {
            // Crear el ComboBox con nombre y apellido
            ComboBox<Ficha> fichaComboBox = new ComboBox<>("Seleccione una ficha");
            fichaComboBox.setItemLabelGenerator(ficha -> {
                if (ficha.getPersonaPersona() != null) {
                    String nombre = ficha.getPersonaPersona().getNombre() != null ? ficha.getPersonaPersona().getNombre() : "";
                    String apellido = ficha.getPersonaPersona().getApellido() != null ? ficha.getPersonaPersona().getApellido() : "";
                    return "Ficha nro " + ficha.getFichaId() + " - " + nombre + " " + apellido;
                } else {
                    return "Ficha nro " + ficha.getFichaId();
                }
            });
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
    // Define el método isEmptyOrWhitespace
    private boolean isEmptyOrWhitespace(String str) {
        return str == null || str.trim().isEmpty();
                                                    }

    private void exportToPDF() {
        if (selecciondOption == null) {
            Notification.show("Ocurrio un problema");
            return;
        }

        // Generar PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document(PageSize.A4);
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
            Paragraph datosPersonalesHeader = new Paragraph("- Datos personales - Ficha n° " + selecciondOption.getFichaId(), boldFont);
            datosPersonalesHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
            document.add(datosPersonalesHeader);
            document.add(new Paragraph("\n")); // Salto de línea

            if (selecciondOption.getPersonaPersona().getApellido() != null && !selecciondOption.getPersonaPersona().getApellido().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Apellido: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getApellido()));
                document.add(phrase);
            }

            if (selecciondOption.getPersonaPersona().getNombre() != null && !selecciondOption.getPersonaPersona().getNombre().isEmpty()) {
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

            if (selecciondOption.getPersonaPersona().getCuil() != null && !selecciondOption.getPersonaPersona().getCuil().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" CUIL: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCuil()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getGeneroNomencladora() != null &&
                selecciondOption.getPersonaPersona().getGeneroNomencladora().getDescripcion() != null &&
                !selecciondOption.getPersonaPersona().getGeneroNomencladora().getDescripcion().isEmpty()) {

                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Genero : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getGeneroNomencladora().getDescripcion()));
                document.add(phrase);
            }

            if (selecciondOption.getPersonaPersona().getMail() != null && !selecciondOption.getPersonaPersona().getMail().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Correo electronico: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getMail()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora() != null &&
                selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion() != null &&
                !selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion().isEmpty()) {

                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Orientación sexual : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion()));
                document.add(phrase);
            }

            if (selecciondOption.getPersonaPersona().getCambioRegistral() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" - Tiene cambio registral ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCambioRegistral() ? "Si" : "No"));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getEstadoCivil() != null && !selecciondOption.getPersonaPersona().getEstadoCivil().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Estado civil : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getEstadoCivil()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getLocalidadDni() != null && !selecciondOption.getPersonaPersona().getLocalidadDni().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Localidad documento : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getLocalidadDni()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getCalleLegal() != null && !selecciondOption.getPersonaPersona().getCalleLegal().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Domicilio documento: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCalleLegal())); // esta es la del documento ?
                if (selecciondOption.getPersonaPersona().getNroLegal() != null && selecciondOption.getPersonaPersona().getNroLegal() != 0) { // si tiene altura lo pone al lado de la calle
                    phrase.add(new Chunk(" " + selecciondOption.getPersonaPersona().getNroLegal())); // esta es la del documento ?
                }
                if (selecciondOption.getPersonaPersona().getDeptoInternoLegal() != null && !selecciondOption.getPersonaPersona().getDeptoInternoLegal().isEmpty()) {
                    phrase.add(new Chunk(" depto:  ",boldiFont)); 
                    phrase.add(new Chunk( selecciondOption.getPersonaPersona().getDeptoInternoLegal()));
                }
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            // Domicilio REAL
            if (selecciondOption.getPersonaPersona().getLocalidadReal() != null &&
                selecciondOption.getPersonaPersona().getLocalidadReal().getLocalidad() != null &&
                !selecciondOption.getPersonaPersona().getLocalidadReal().getLocalidad().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Localidad real : ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getLocalidadReal().getLocalidad()));
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            if (selecciondOption.getPersonaPersona().getCalleResidencia() != null && !selecciondOption.getPersonaPersona().getCalleResidencia().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Domicilio real: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCalleResidencia())); // esta es la del documento ?
                if (selecciondOption.getPersonaPersona().getNroResidencia() != null && selecciondOption.getPersonaPersona().getNroResidencia() != 0) { // si tiene altura lo pone al lado de la calle
                    phrase.add(new Chunk(" " + selecciondOption.getPersonaPersona().getNroResidencia())); // esta es la del documento ?
                }
                if (selecciondOption.getPersonaPersona().getDeptoInternoReal() != null && !selecciondOption.getPersonaPersona().getDeptoInternoReal().isEmpty()) {
                    phrase.add(new Chunk(" departamento:  " + selecciondOption.getPersonaPersona().getDeptoInternoReal()));
                }
                document.add(phrase);
                document.add(new Paragraph("\n")); // Salto de línea
            }

            // Telefonos
            if (selecciondOption.getPersonaPersona().getCodArea() != null && !selecciondOption.getPersonaPersona().getCodArea().isEmpty() &&
                selecciondOption.getPersonaPersona().getTelefono() != null && !selecciondOption.getPersonaPersona().getTelefono().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Teléfono: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCodArea()));
                phrase.add(new Chunk(" - ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getTelefono()));
                document.add(phrase);
            }

            if (selecciondOption.getPersonaPersona().getCodAreaOtro() != null && !selecciondOption.getPersonaPersona().getCodAreaOtro().isEmpty() &&
                selecciondOption.getPersonaPersona().getTelefonoOtro() != null && !selecciondOption.getPersonaPersona().getTelefonoOtro().isEmpty()) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Teléfono otro: ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getCodAreaOtro()));
                phrase.add(new Chunk(" - ", boldiFont));
                phrase.add(new Chunk(selecciondOption.getPersonaPersona().getTelefonoOtro()));
                document.add(phrase);
            }
            // Salud
            Salud salud = saludService.obtenerPorFicha(selecciondOption.getFichaId());
            Paragraph datosSaludHeader = new Paragraph("- Datos de Salud -  ", boldFont);
            datosSaludHeader.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph("\n"));
            document.add(datosSaludHeader);
            document.add(new Paragraph("\n")); // Salto de línea
            if (salud.getEfectorObrasocial() != null) {
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Obra Social: ", boldiFont));
                if(salud.getEfectorObrasocial() != null)
                phrase.add(new Chunk(salud.getEfectorObrasocial() ? "Si " : "No"));
                if(salud.getCual() != null && !salud.getCual().isEmpty()){ // si tiene obra social que muestre cual
                phrase.add(new Chunk("- "+salud.getCual()));                            }
                document.add(phrase);
                document.add(new Paragraph("\n"));
            }
            if(salud.getCualEfector() != null && !salud.getCualEfector().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk("Efector: ", boldiFont));
                phrase.add(new Chunk(salud.getCualEfector()));
                document.add(phrase);
            }
            if(salud.getCausaAsistencia() != null && !salud.getCausaAsistencia().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Casusa de Asistencia al Efector: ", boldiFont));
                phrase.add(new Chunk(salud.getCausaAsistencia()));
                document.add(phrase);
            }
            if(salud.getProfesionalReferencia() != null && !salud.getProfesionalReferencia().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Profesional de referencia: ", boldiFont));
                phrase.add(new Chunk(salud.getProfesionalReferencia()));
                document.add(phrase);
            }
            if(salud.getTratHormonizacionNomencladora() != null){
                if(!salud.getTratHormonizacionNomencladora().getDescripcion().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Cirugia de modificación corporal: ", boldiFont));
                phrase.add(new Chunk(salud.getTratHormonizacionNomencladora().getDescripcion()));
                document.add(phrase);}
            }
            if(salud.getControlMedico() != null){
                Phrase phrase = new Phrase();
                Boolean controlM = salud.getControlMedico();
                phrase.add(new Chunk(" Control Médico: ", boldiFont));
                if(controlM){
                    phrase.add(new Chunk(" si "));
                }
                else{
                    phrase.add(new Chunk(" no "));
                }
                document.add(phrase);
            }
            if(salud.getTratamientoSiNo() != null){
                Phrase phrase = new Phrase();
                Boolean controlM = salud.getTratamientoSiNo();
                phrase.add(new Chunk(" Tratamiento de hormonizacion: ", boldiFont));
                if(controlM){
                    phrase.add(new Chunk(" si "));
                    document.add(phrase);
                }
                else{
                    phrase.add(new Chunk(" no "));
                }
            }
            if(salud.getOtrosTrat() != null){ 
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Tratamiento de hormonizacion: ", boldiFont));
                Boolean otrosT = salud.getOtrosTrat();
                if(otrosT){
                    phrase.add(new Chunk(" si "));
                    if(salud.getTratCual() != null && !salud.getTratCual().isEmpty()){
                        phrase.add(new Chunk(salud.getTratCual()));
                    } 
                }
                else{
                    phrase.add(new Chunk(" no "));
                }
                document.add(phrase);
            }
            if(salud.getDiscapacitado() != null){
                Phrase phrase = new Phrase();
                if(salud.getDiscapacitado()){
                    phrase.add(new Chunk(" Persona con discapacidad: ", boldiFont));
                    phrase.add(new Chunk(" si "));
                    if(salud.getDiscapacidadCual() != null && !salud.getDiscapacidadCual().isEmpty()){
                        phrase.add(new Chunk("- "+salud.getDiscapacidadCual()+" -"));
                    }
                }
                document.add(phrase);
            }
            if(salud.getCertificadoCud() != null){
                Phrase phrase = new Phrase();
                if(salud.getCertificadoCud()){
                    phrase.add(new Chunk(" Certificado CUD: ", boldiFont));
                    phrase.add(new Chunk(" si "));
                    if(salud.getNroCud() != null && !salud.getNroCud().isEmpty()){
                    phrase.add(new Chunk(" N° CUD: ", boldiFont));
                    phrase.add(new Chunk(salud.getNroCud()));
                    }
                }
                document.add(phrase);
            }
            if(salud.getObsDiscapacidad() != null && !salud.getObsDiscapacidad().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Observaciones sobre discapacidad: ", boldiFont));
                    phrase.add(new Chunk(salud.getObsDiscapacidad()));
                    document.add(phrase);
            }
            if(salud.getAtencionSaludMental() != null && salud.getAtencionSaludMental()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Atención por salud mental: ", boldiFont));
                phrase.add(new Chunk(" si "));
                if(salud.getProfesionalSaludMental() != null && !salud.getProfesionalSaludMental().isEmpty()){
                    phrase.add(new Chunk(" Profesional: ", boldiFont));
                    phrase.add(new Chunk(salud.getProfesionalSaludMental()));
                }
                document.add(phrase);
            }
            if(salud.getConsumoSustancias() != null){
                Phrase phrase = new Phrase();
                if(salud.getConsumoSustancias()){
                phrase.add(new Chunk(" Consume sustancias: ", boldiFont));
                phrase.add(new Chunk(" si "));
                }
                document.add(phrase);
            }
            if(salud.getConsumoTratamiento() != null){
                Phrase phrase = new Phrase();
                if(salud.getConsumoTratamiento()){
                    phrase.add(new Chunk(" Tratamiento por consumo: ", boldiFont));
                    phrase.add(new Chunk(" si "));
                }
                document.add(phrase);
            }
            if(salud.getObsConsumo() != null && !salud.getObsConsumo().isEmpty()){
                Phrase phrase = new Phrase();
                document.add(new Paragraph("\n"));
                phrase.add(new Chunk(" Observaciones sobre el consumo: ", boldiFont));
                phrase.add(new Chunk(salud.getObsConsumo()));
                document.add(phrase);
            }
            if(salud.getObservaciones() != null && !salud.getObservaciones().isEmpty()){
                Phrase phrase = new Phrase();
                phrase.add(new Chunk(" Observaciones: ", boldiFont));
                phrase.add(new Chunk(salud.getObservaciones()));
                document.add(phrase);
            }

            // Verificación de campos vacíos o null
            Vivienda vivienda = new Vivienda(); //vivienda
            vivienda = viviendaService.obtenerPorFicha(selecciondOption.getFichaId());
            if (vivienda.getTipoViviendaNomencladora() != null) { // quiere
                document.add(new Paragraph("\n"));
                Paragraph datosViviendaHeader = new Paragraph("- Datos de Vivienda -", boldFont);
                datosViviendaHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
                document.add(datosViviendaHeader);
            Phrase phrase = new Phrase();
            phrase.add(new Chunk("Tipo de Vivienda: ", boldiFont));
            phrase.add(new Chunk(vivienda.getTipoViviendaNomencladora().getDescripcion()));
            document.add(phrase);
            document.add(new Paragraph("\n")); // Salto de línea
            if (vivienda
            .getCondicionViviendaNomencladora() != null) {
            Phrase phrase1 = new Phrase();
            phrase1.add(new Chunk("Condicion: ", boldiFont));
            phrase1.add(new Chunk(vivienda
            .getCondicionViviendaNomencladora().getDescripcion()));
            document.add(phrase1);
            document.add(new Paragraph("\n")); // Salto de línea
            }
            if ( vivienda.getZonaVivienda() != null
            || !" ".equals(
            vivienda.getCondicionViviendaNomencladora().toString())) {

            Phrase phrase2 = new Phrase();
            phrase2.add(new Chunk(" Zona: ", boldiFont));
            phrase2.add(new Chunk(vivienda.getZonaVivienda()));
            document.add(phrase2);
            document.add(new Paragraph("\n")); // Salto de línea
            }
            if (vivienda.getCondicionBaO() != null) {

            Phrase phrase3 = new Phrase();
            phrase3.add(new Chunk(" Condicion baño: ", boldiFont));
            phrase3.add(new Chunk(
            vivienda.getCondicionBaO()));
            document.add(phrase3);
            document.add(new Paragraph("\n")); // Salto de línea
            }
            if (vivienda.getAgua() != null) {

            Phrase phrase3 = new Phrase();
            phrase3.add(new Chunk(" Agua: ", boldiFont));
            phrase3.add(new Chunk(vivienda.getAgua()));
            document.add(phrase3);
            document.add(new Paragraph("\n")); // Salto de línea
            }
            if (vivienda.getGas() != null) {

            Phrase phrase3 = new Phrase();
            phrase3.add(new Chunk(" Gas: ", boldiFont));
            phrase3.add(new Chunk(vivienda.getGas()));
            document.add(phrase3);
            document.add(new Paragraph("\n")); // Salto de línea
            }
            if (vivienda.getLuz() != null) {

            Phrase phrase3 = new Phrase();
            phrase3.add(new Chunk(" Luz: ", boldiFont));
            phrase3.add(new Chunk(vivienda.getLuz()));
            document.add(phrase3);
            }
            } 

        Educacion educacion = educacionService.obtenerPorFicha(selecciondOption.getFichaId());
        // Crear párrafos con contenido horizontal
        if (educacion.getNivelEstudiosNomencladora() != null) {
            document.add(new Paragraph("\n"));
            Paragraph datosEducacionHeader = new Paragraph("- Datos de Educación -", boldFont);
            datosEducacionHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
            document.add(datosEducacionHeader);
            document.add(new Paragraph("\n")); // Salto de línea

            if (educacion.getNivelEstudiosNomencladora() != null ) {
                
                Paragraph nivelEducacion = new Paragraph();
                nivelEducacion.add(new Chunk("Nivel de educación: ", boldiFont));
                nivelEducacion.add(new Chunk(educacion.getNivelEstudiosNomencladora().getDescripcion()));
                document.add(nivelEducacion);
            }

            if (educacion.getTallerCual() != null && !educacion.getTallerCual().isEmpty()) {
                Paragraph taller = new Paragraph();
                taller.add(new Chunk("Taller: ", boldiFont));
                taller.add(new Chunk(educacion.getTallerCual()));
                document.add(taller);
            }

            if (educacion.getCursaActualmente()) {
                Paragraph cursaActualmente = new Paragraph();
                cursaActualmente.add(new Chunk("Cursa actualmente: ", boldiFont));
                cursaActualmente.add(new Chunk("Sí"));
                document.add(cursaActualmente);
            }

            if (educacion.getMaxNivelEstudiosNomencladora() != null 
                ) {
                
                Paragraph maxNivelEstudios = new Paragraph();
                maxNivelEstudios.add(new Chunk("Máximo nivel de estudio: ", boldiFont));
                maxNivelEstudios.add(new Chunk(educacion.getMaxNivelEstudiosNomencladora().getDescripcion()));
                document.add(maxNivelEstudios);
            }

            if (educacion.getSabeDelEempa()) {
                Paragraph sabeDelEempa = new Paragraph();
                sabeDelEempa.add(new Chunk("Sabe del EEMPA: ", boldiFont));
                sabeDelEempa.add(new Chunk("Sí"));
                document.add(sabeDelEempa);

                if (educacion.getObservacionesEempa() != null) {
                    Paragraph observacionesEempa = new Paragraph();
                    observacionesEempa.add(new Chunk("Observaciones del EEMPA: ", boldiFont));
                    observacionesEempa.add(new Chunk(educacion.getObservacionesEempa()));
                    document.add(observacionesEempa);
                }

                if (educacion.getObservaciones() != null) {
                    Paragraph observaciones = new Paragraph();
                    observaciones.add(new Chunk("Observaciones: ", boldiFont));
                    observaciones.add(new Chunk(educacion.getObservaciones()));
                    document.add(observaciones);
                }
            }
        } 
                            // obtengo el listado de beneficios o el beneficio
                            listaBeneficios = beneficioService.obtenerBeneficios(selecciondOption.getFichaId());
                            if (!listaBeneficios.isEmpty()) { // si la lista no es vacia, la tiene que recorrer
                                document.add(new Paragraph("\n"));
                                Paragraph datosBeneficiosHeader = new Paragraph("- Beneficios -", boldFont);
                                datosBeneficiosHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
                                document.add(datosBeneficiosHeader);
                                document.add(new Paragraph("\n")); // Salto de línea
                                for (Beneficio beneficio : listaBeneficios) {
                                    if (beneficio.getTipoBeneficioNomencladora() != null) {

                                        document.add(new Paragraph("\n"));
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Beneficio: ", boldiFont));
                                        phrase3.add(
                                                new Chunk(beneficio.getTipoBeneficioNomencladora().getDescripcion()));
                                        document.add(phrase3);
                                    }
                                    if (beneficio.getBeneficioSino() != null) {
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Estado: ", boldiFont));
                                        phrase3.add(new Chunk(beneficio.getBeneficioSino()));
                                        document.add(phrase3);

                                    }
                                    if (beneficio.getFechaInicioTramite() != null) {
                                        DateTimeFormatter dateFormatter2 = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                                        Phrase phrase3a = new Phrase();
                                        phrase3a.add(new Chunk(" Inicio de trámite: ", boldiFont));

                                        // Formatear la fecha de inicio de tramite
                                        LocalDate fechaInicioTramite = beneficio.getFechaInicioCobro();
                                        String fechaFormateada1 = fechaInicioTramite.format(dateFormatter2);

                                        phrase3a.add(new Chunk(fechaFormateada1));
                                        document.add(phrase3a);
                                    }
                                    if (beneficio.getFechaInicioCobro() != null) {
                                        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Inicio de cobro: ", boldiFont));

                                        // Formatear la fecha de inicio de cobro
                                        LocalDate fechaInicioCobro = beneficio.getFechaInicioCobro();
                                        String fechaFormateada = fechaInicioCobro.format(dateFormatter);

                                        phrase3.add(new Chunk(fechaFormateada));
                                        document.add(phrase3);
                                    }
                                    if (!beneficio.getNroExpte5110().isEmpty()) { // si no es vacio el nro expediente,
                                        // lo tiene
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" N° expediente: ", boldiFont));
                                        phrase3.add(new Chunk(beneficio.getNroExpte5110()));
                                        document.add(phrase3);
                                        
                                    }
                                    if (beneficio.getObservaciones() != null && !beneficio.getObservaciones().isEmpty()) {
                                    
                                        Phrase phrase3 = new Phrase();
                                        document.add(new Paragraph("\n"));
                                        phrase3.add(new Chunk(" Observaciones: ", boldiFont));
                                        phrase3.add(new Chunk(beneficio.getObservaciones()));
                                        document.add(phrase3);
                                        

                                    }
                                    if (beneficio.getFechaBaja() != null) {
                                        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Fecha fin cobro: ", boldiFont));

                                        // Formatear la fecha de inicio de cobro
                                        LocalDate fechaInicioCobro = beneficio.getFechaBaja();
                                        String fechaFormateada = fechaInicioCobro.format(dateFormatter);

                                        phrase3.add(new Chunk(fechaFormateada));
                                        document.add(phrase3);
                                    }
                                }
                            } 
                        
                            
                            Trabajo trabajo = new Trabajo();
                            trabajo = trabajoService.obtenerPorFicha(selecciondOption.getFichaId());
                        if(trabajo.getTipoIngresoNomencladora() != null){   
                            document.add(new Paragraph("\n"));
                            Paragraph datosTrabajoHeader = new Paragraph("- Datos de Trabajo -", boldFont);
                            datosTrabajoHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
                            document.add(datosTrabajoHeader);
                            document.add(new Paragraph("\n")); // Salto de línea 
                            if (trabajo.getTipoIngresoNomencladora().getDescripcion() != null) {
                                document.add(new Paragraph("\n"));
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Ingreso: ", boldiFont));
                                phrase3.add(new Chunk(trabajo
                                        .getTipoIngresoNomencladora().getDescripcion()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajo.getCualCooperativa() != null
                                    && trabajo.getCualCooperativa() != " " && !trabajo.getCualCooperativa().isEmpty()) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Cooperativa: ", boldiFont));
                                phrase3.add(new Chunk(
                                        trabajo.getCualCooperativa()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajo.getCupoLaboral() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Cupo laboral: ", boldiFont));
                                phrase3.add(
                                        new Chunk(trabajo.getCupoLaboral()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajo.getObservaciones() != ""
                                    && trabajo.getObservaciones() != null && !trabajo.getObservaciones().isEmpty()) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Observaciones: ", boldiFont));
                                phrase3.add(new Chunk(
                                        trabajo.getObservaciones()));
                                document.add(phrase3);
                            }
                        }
                        // obtengo el listado de red afectiva
                        listaRed = redAfectivaService.obtenerPorIdFicha(selecciondOption.getFichaId());
                            if (!listaRed.isEmpty()) { // si la lista no es vacia, la tiene que recorrer
                                document.add(new Paragraph("\n"));
                                Paragraph datosRedHeader = new Paragraph("- Red Afectiva -", boldFont);
                                datosRedHeader.setAlignment(Element.ALIGN_CENTER);  // Centrar el texto
                                document.add(datosRedHeader);
                                document.add(new Paragraph("\n")); // Salto de línea
                                for (RedAfectiva redAf : listaRed) {
                                    if (redAf.getTipoRed() != null) {

                                        document.add(new Paragraph("\n"));
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Tipo de afecto: ", boldiFont));
                                        phrase3.add(
                                                new Chunk(redAf.getTipoRed()));
                                        document.add(phrase3);
                                    }
                                    if (redAf.getRelacion() != null && !redAf.getRelacion().isEmpty()) {
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Relacion con la persona: ", boldiFont));
                                        phrase3.add(new Chunk(redAf.getRelacion()));
                                        document.add(phrase3);

                                    }
                                    if (redAf.getNombres() != null && !redAf.getNombres().isEmpty()) {
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Nombre y Apellido: ", boldiFont));
                                        phrase3.add(new Chunk(redAf.getNombres()));
                                        document.add(phrase3);
                                    }
                                    if (redAf.getDatosContacto() != null && !redAf.getDatosContacto().isEmpty()) {
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Datos de contacto: ", boldiFont));
                                        phrase3.add(new Chunk(redAf.getDatosContacto()));
                                        document.add(phrase3);
                                    }
                                    if (redAf.getObservaciones() != null && !redAf.getObservaciones().isEmpty()) {
                                        Phrase phrase3 = new Phrase();
                                        phrase3.add(new Chunk(" Observaciones: ", boldiFont));
                                        phrase3.add(new Chunk(redAf.getObservaciones()));
                                        document.add(phrase3);
                                    }
                                }
                            } 
                    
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
    }}

