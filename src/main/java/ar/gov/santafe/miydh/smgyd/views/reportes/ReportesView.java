package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfImage;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import org.springframework.beans.factory.annotation.Autowired;



@PageTitle("Reportes")
@Route(value = "reportes", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
public class ReportesView extends Composite<VerticalLayout> {

    @Autowired
    private FichaService fichaService;
    private SaludService saludService;
    private ViviendaService viviendaService;
    private BeneficioService beneficioService;
    private EducacionService educacionService;
    private TrabajoService trabajoService;

    private List<Checkbox> checkboxList = new ArrayList<>();
    private Button exportButton;
    private ComboBox<String> comboBoxOptions;
    private String selectedOption;
    private List<Beneficio> listaBeneficios;
    private MultiSelectComboBox<Ficha> fichaMultiComboBox = new MultiSelectComboBox<>();

    public ReportesView(FichaService fichaService, SaludService saludService, ViviendaService viviendaService,
            BeneficioService beneficioService, EducacionService educacionService, TrabajoService trabajoService) {
        this.fichaService = fichaService;
        this.saludService = saludService;
        this.viviendaService = viviendaService;
        this.beneficioService = beneficioService;
        this.educacionService = educacionService;
        this.trabajoService = trabajoService;
        // Title
        H1 title = new H1("Reporte de Fichas");
        H3 subT = new H3("Selecciona la/s ficha/s y una pestaña");
        
        // Content
        VerticalLayout content = new VerticalLayout();
        getContent().add(title, subT);

        HorizontalLayout horiLa = new HorizontalLayout();

        List<Ficha> fichasObtenidas = fichaService.buscarPorDNI("");
        if (fichasObtenidas.size() <= 0) {
            Notification.show("No se encontraron fichas.");
        } else {
            
        // Lista de fichas en un MultiSelectComboBox
        fichaMultiComboBox.setItems(fichasObtenidas);
        fichaMultiComboBox.setItemLabelGenerator(ficha -> {
            if (ficha.getPersonaPersona() != null) {
            return "Ficha nro " + ficha.getFichaId() + ": " + ficha.getPersonaPersona().getNombre() + " " + ficha.getPersonaPersona().getApellido();
        } else {
            return "Ficha nro " + ficha.getFichaId();
        }
        });
        fichaMultiComboBox.addValueChangeListener(e -> {
            Set<Ficha> selectedFichas = e.getValue();
            if (!selectedFichas.isEmpty()) {
                updateExportButtonState(); // Actualizar el estado del botón de exportación
            }
        });
        fichaMultiComboBox.setPlaceholder("Seleccion fichas");
        fichaMultiComboBox.setWidth("300px"); // Opción 1: Ajustar el ancho del ComboBox
        content.add(fichaMultiComboBox);

        // Botón para exportar a PDF
        exportButton = new Button("Exportar a PDF", e -> exportToPDF());
        exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportButton.setEnabled(false); // Inicialmente deshabilitado

        // ComboBox para seleccionar la opción de exportación
        comboBoxOptions = new ComboBox<>();
        comboBoxOptions.setPlaceholder("Seleccione una pestaña");
        comboBoxOptions.setWidth("230px"); // Opción 1: Ajustar el ancho del ComboBox
        comboBoxOptions.setItems("Datos personales", "Salud", "Vivienda", "Beneficios", "Educación", "Trabajo");
        comboBoxOptions.addValueChangeListener(e -> selectedOption = e.getValue());

        horiLa.add(fichaMultiComboBox,comboBoxOptions, exportButton);
    }

    // Add components to the view
    
    getContent().add(horiLa);
    }

    private void exportToPDF() {
        if (selectedOption == null) {
            Notification.show("Por favor, seleccione una opción antes de exportar.");
            return;
        }
    
        // Inicializa las listas donde almacenarás los IDs y las fichas seleccionadas
        List<Long> selectedFichaIds = new ArrayList<>();
        Map<Long, Ficha> selectedFichas = new HashMap<>();
    
        // StringBuilder para almacenar los IDs seleccionados
        StringBuilder selectedIdsBuilder = new StringBuilder();
    
        // Obtener las fichas seleccionadas desde el MultiSelectComboBox
        Set<Ficha> selectedFichasSet = fichaMultiComboBox.getValue();
    
        // Recorre las fichas seleccionadas para almacenar sus IDs y objetos Ficha
        for (Ficha ficha : selectedFichasSet) {
            Long fichaId = Long.valueOf(ficha.getFichaId());
            selectedFichaIds.add(fichaId);
            selectedFichas.put(fichaId, fichaService.obtenerPorId(ficha.getFichaId()));
    
            // Agrega el ID a selectedIdsBuilder, separado por comas
            if (selectedIdsBuilder.length() > 0) {
                selectedIdsBuilder.append(",");
            }
            selectedIdsBuilder.append(fichaId);
        }
    
        // Convertir StringBuilder a String
        String selectedIds = selectedIdsBuilder.toString();
    
        // Generar PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14); // Texto en negrita
            Font boldiFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); // Texto en negrita más pequeño
            Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10); // Texto en cursiva
    
            DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String creacionPdf = LocalDateTime.now().format(formatter1); // Fecha de creación del PDF
    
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
    
            switch (selectedOption) {
                case "Datos personales":
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
    
                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos personales - Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        document.add(new Paragraph("\n")); // Salto de línea
    
                        if (ficha.getPersonaPersona().getApellido() != null) {
                            String nombre = ficha.getPersonaPersona().getNombre();
                            String apellido = ficha.getPersonaPersona().getApellido();
                            String cuil = ficha.getPersonaPersona().getCuil();
    
                            if (nombre != null && !nombre.trim().isEmpty()) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Nombre: ", boldiFont));
                                phrase.add(new Chunk(nombre));
                                document.add(phrase);
                            }
                            if (apellido != null && !apellido.trim().isEmpty()) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Apellido: ", boldiFont));
                                phrase.add(new Chunk(apellido));
                                document.add(phrase);
                            }
    
                            if (ficha.getPersonaPersona().getFNac() != null) {
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                                String fechaNac = ficha.getPersonaPersona().getFNac().format(formatter);
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Fecha de nacimiento: ", boldiFont));
                                phrase.add(new Chunk(fechaNac));
                                document.add(phrase);
                            }
    
                            if (cuil != null && !cuil.trim().isEmpty()) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" CUIL: ", boldiFont));
                                phrase.add(new Chunk(cuil));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
    
                            if (ficha.getPersonaPersona().getMail() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Correo electrónico: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getMail()));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
    
                            if (ficha.getPersonaPersona().getGeneroNomencladora() != null 
                                    && ficha.getPersonaPersona().getGeneroNomencladora().getDescripcion() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Género: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getGeneroNomencladora().getDescripcion()));
                                document.add(phrase);
                            }
    
                            if (ficha.getPersonaPersona().getOrientacionSexualNomencladora() != null 
                                    && ficha.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Orientación sexual: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getOrientacionSexualNomencladora().getDescripcion()));
                                document.add(phrase);
                            }
    
                            if (ficha.getPersonaPersona().getCambioRegistral() != null) {
                                Phrase phrase = new Phrase();
                                if (ficha.getPersonaPersona().getCambioRegistral()) {
                                    phrase.add(new Chunk(" - Tiene cambio registral "));
                                } else {
                                    phrase.add(new Chunk(" - No tiene cambio registral "));
                                }
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
    
                            if (ficha.getPersonaPersona().getEstadoCivil() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Estado civil: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getEstadoCivil()));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
    
                            if (ficha.getPersonaPersona().getLocalidadDni() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Localidad documento : ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getLocalidadDni()));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (ficha.getPersonaPersona().getCalleLegal() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Domicilio documento: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getCalleLegal())); // esta es la del
                                                                                                  // documento ?
                                if (ficha.getPersonaPersona().getNroLegal() != null) { // si tiene altura lo pone al
                                                                                       // lado de la calle
                                    phrase.add(new Chunk(" " + ficha.getPersonaPersona().getNroLegal())); // esta es la
                                                                                                          // del
                                                                                                          // documento ?
                                }
                                if (ficha.getPersonaPersona().getDeptoInternoLegal() != null) {
                                    phrase.add(
                                            new Chunk(" depto:  " + ficha.getPersonaPersona().getDeptoInternoLegal()));
                                }
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }

                            // domicilio REAL
                            if (ficha.getPersonaPersona().getLocalidadReal() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Localidad real : ", boldiFont));
                                phrase.add(new Chunk((ficha.getPersonaPersona()).getLocalidadReal().getLocalidad()));
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (ficha.getPersonaPersona().getCalleResidencia() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Domicilio real: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getCalleResidencia())); // esta es la del
                                                                                                       // documento 
                                if (ficha.getPersonaPersona().getNroResidencia() != null) { // si tiene altura lo pone
                                                                                            // al lado de la calle
                                    phrase.add(new Chunk(" " + ficha.getPersonaPersona().getNroResidencia())); 
                                }
                                if (ficha.getPersonaPersona().getDeptoInternoReal() != null) {
                                    phrase.add(new Chunk(
                                            " departamento:  " + ficha.getPersonaPersona().getDeptoInternoReal()));
                                }
                                document.add(phrase);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            // Telefonos

                            if (ficha.getPersonaPersona().getCodArea() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Teléfono: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getCodArea()));
                                phrase.add(new Chunk(" - ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getTelefono()));
                            }
                            if (ficha.getPersonaPersona().getCodAreaOtro() != null) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Teléfono otro: ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getCodAreaOtro()));
                                phrase.add(new Chunk(" - ", boldiFont));
                                phrase.add(new Chunk(ficha.getPersonaPersona().getTelefonoOtro()));
                            }
                        } else {
                            document.add(new Paragraph("Sin Información sobre datos personales"));
                        }
                    }
                    break;
    

                case "Salud":
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);

                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos de Salud - Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        document.add(new Paragraph("\n")); // Salto de línea

                        if ((saludService.obtenerPorFicha(ficha.getFichaId())).getEfectorObrasocial() != null) {
                            Boolean tieneObs = saludService.obtenerPorFicha(ficha.getFichaId()).getEfectorObrasocial();
                            if (tieneObs) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Obra Social: ", boldiFont));
                                String tiene = "Si";
                                phrase.add(new Chunk(tiene));
                                document.add(phrase);
                                if(saludService.obtenerPorFicha(ficha.getFichaId()).getCual() != null ){
                                    phrase.add(new Chunk(" - ", boldiFont));
                                    phrase.add(
                                    new Chunk((saludService.obtenerPorFicha(ficha.getFichaId()).getCual())));
                                    document.add(phrase);
                                }

                            } else {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Obra Social: ", boldiFont));
                                String tiene = "No";
                                phrase.add(new Chunk(tiene));
                                document.add(phrase);
                            }
                            document.add(new Paragraph("\n"));
                        }
                        if (saludService.obtenerPorFicha(ficha.getFichaId()).getCausaAsistencia() != null) {
                            Phrase phrase = new Phrase();
                            phrase.add(new Chunk("Causa de asistencia al efector: ", boldiFont));
                            phrase.add(
                                    new Chunk((saludService.obtenerPorFicha(ficha.getFichaId()).getCausaAsistencia())));
                            document.add(phrase);
                            document.add(new Paragraph("\n"));
                        }
                        if (saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalReferencia() != null) {
                            Phrase phrase = new Phrase();
                            phrase.add(new Chunk("Profesional de referencia: ", boldiFont));
                            phrase.add(new Chunk(
                                    (saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalReferencia())));
                            document.add(phrase);
                            document.add(new Paragraph("\n"));
                        }
                        if (saludService.obtenerPorFicha(ficha.getFichaId())
                                .getTratHormonizacionNomencladora() != null) {
                            Phrase phrase = new Phrase();
                            phrase.add(new Chunk("Reasignación de sexo: ", boldiFont));
                            phrase.add(new Chunk((saludService.obtenerPorFicha(ficha.getFichaId())
                                    .getTratHormonizacionNomencladora().getDescripcion())));

                            document.add(phrase);
                            document.add(new Paragraph("\n"));
                        }
                        // Aquí puedes añadir el código específico para la información de salud
                        if (saludService.obtenerPorFicha(ficha.getFichaId()).getControlMedico() != null) {
                            Boolean tieneControlM = saludService.obtenerPorFicha(ficha.getFichaId()).getControlMedico();
                            if (tieneControlM) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Se hizo control médico: ", boldiFont));
                                phrase.add(new Chunk("si"));
                                document.add(phrase);

                            } else {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Se hizo control médico: ", boldiFont));
                                phrase.add(new Chunk("no"));
                                document.add(phrase);
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getTratamientoSiNo() != null){
                                Boolean tratamientoSN = saludService.obtenerPorFicha(ficha.getFichaId()).getTratamientoSiNo();
                                if(tratamientoSN){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Tratamiento de horminización: ", boldiFont));
                                phrase.add(new Chunk("si"));
                                document.add(phrase);}
                                else{
                                    Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Tratamiento de horminización: ", boldiFont));
                                phrase.add(new Chunk("no"));
                                document.add(phrase);
                                }
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getOtrosTrat() != null){
                                Boolean otrostratamiento = saludService.obtenerPorFicha(ficha.getFichaId()).getOtrosTrat();
                                if(otrostratamiento){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Tratamiento: ", boldiFont));
                                if(saludService.obtenerPorFicha(ficha.getFichaId()).getTratCual() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getTratCual().isEmpty()){
                                phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getTratCual()));
                                document.add(phrase);}}
                                else{
                                Phrase phrase = new Phrase();
                                document.add(phrase);
                                }
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getMedicoCabecera() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getMedicoCabecera().isEmpty()){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Médico de cabecera: ", boldiFont));
                                phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getMedicoCabecera()));
                                document.add(phrase);
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getDiscapacitado() != null){
                                Boolean discapacidad = saludService.obtenerPorFicha(ficha.getFichaId()).getDiscapacitado();
                                if(discapacidad){
                                    Phrase phrase = new Phrase();
                                    phrase.add(new Chunk(" - Es una persona con discapacidad - ",italicFont));
                                    if(saludService.obtenerPorFicha(ficha.getFichaId()).getDiscapacidadCual() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getDiscapacidadCual().isEmpty()){
                                        phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getDiscapacidadCual()));
                                    }
                                    document.add(phrase);
                                }
                                else{
                                    Phrase phrase = new Phrase();
                                    phrase.add(new Chunk(" - No es una persona con discapacidad - ",italicFont));
                                    document.add(phrase);
                                }
                                
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getCertificadoCud() != null){
                                Boolean tieneCUD=saludService.obtenerPorFicha(ficha.getFichaId()).getCertificadoCud();
                                Phrase phrase = new Phrase();
                                if(tieneCUD){
                                    phrase.add(new Chunk(" - Tiene CUD - ",italicFont));
                                    if(saludService.obtenerPorFicha(ficha.getFichaId()).getNroCud() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getNroCud().isEmpty() ){
                                        phrase.add(new Chunk(" Nro CUD: ",boldiFont));
                                        phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getNroCud()));
                                    }
                                }
                                document.add(phrase);
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getObsDiscapacidad() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getObsDiscapacidad().isEmpty()){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Observaciones discapacidad: ",boldiFont));
                                phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getObsDiscapacidad() ));
                                document.add(phrase);
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getAtencionSaludMental() != null){
                                Boolean atencionSM = saludService.obtenerPorFicha(ficha.getFichaId()).getAtencionSaludMental();
                                Phrase phrase = new Phrase();
                                if(atencionSM){
                                    
                                    phrase.add(new Chunk(" Tuvo asistencia por salud mental ",boldiFont));
                                }
                                if(saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalSaludMental() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalSaludMental().isEmpty()){
                                    phrase.add(new Chunk(" Profesional de salud mental: ",boldiFont));
                                    phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalSaludMental()));
                                }
                                document.add(phrase);
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getConsumoSustancias() != null){
                                Phrase phrase = new Phrase();
                                Boolean consumoSi = saludService.obtenerPorFicha(ficha.getFichaId()).getConsumoSustancias() ;
                                if(consumoSi){
                                    phrase.add(new Chunk(" Consumo de sustancias: ",boldiFont));
                                    phrase.add(new Chunk(" Si "));
                                }
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getConsumoTratamiento() != null){
                                Boolean tratamientoConsumo = saludService.obtenerPorFicha(ficha.getFichaId()).getConsumoTratamiento();
                                Phrase phrase = new Phrase();
                                if(tratamientoConsumo){
                                    phrase.add(new Chunk(" Tratamiento por consumo de sustancias: ",boldiFont));
                                    phrase.add(new Chunk(" Si "));
                                }
                                else{
                                    phrase.add(new Chunk(" Tratamiento por consumo de sustancias: ",boldiFont));
                                    phrase.add(new Chunk(" No "));
                                }
                                document.add(phrase);
                            }
                            //ACA deje 
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getObsConsumo() != null && !saludService.obtenerPorFicha(ficha.getFichaId()).getObsConsumo().isEmpty()){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Observaciones sobre el consumo: ",boldiFont));
                                phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getObsConsumo()));
                            }
                            if(saludService.obtenerPorFicha(ficha.getFichaId()).getObservaciones() !=null && !saludService.obtenerPorFicha(ficha.getFichaId()).getObservaciones().isEmpty()){
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk(" Observaciones : ",boldiFont));
                                phrase.add(new Chunk(saludService.obtenerPorFicha(ficha.getFichaId()).getObservaciones()));
                            }
                        } else {
                            document.add(new Paragraph("Sin Información acerca salud"));
                        }

                    }
                    break;

                case "Vivienda":

                    // Aquí puedes añadir el código específico para la información de vivienda
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos de Vivienda - Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        document.add(new Paragraph("\n")); // Salto de línea
                        if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getTipoViviendaNomencladora() != null) { // quiere
                                                                                                                         // vivienda
                            Phrase phrase = new Phrase();
                            phrase.add(new Chunk("Tipo de Vivienda: ", boldiFont));
                            phrase.add(new Chunk(viviendaService.obtenerPorFicha(ficha.getFichaId())
                                    .getTipoViviendaNomencladora().getDescripcion()));
                            document.add(phrase);
                            document.add(new Paragraph("\n")); // Salto de línea
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId())
                                    .getCondicionViviendaNomencladora() != null) {
                                
                                Phrase phrase1 = new Phrase();
                                phrase1.add(new Chunk("Condicion: ", boldiFont));
                                phrase1.add(new Chunk(viviendaService.obtenerPorFicha(ficha.getFichaId())
                                        .getCondicionViviendaNomencladora().getDescripcion()));
                                document.add(phrase1);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getZonaVivienda() != null
                                    || !" ".equals((viviendaService.obtenerPorFicha(ficha.getFichaId())
                                            .getCondicionViviendaNomencladora()).toString())) {
                                
                                Phrase phrase2 = new Phrase();
                                phrase2.add(new Chunk(" Zona: ", boldiFont));
                                phrase2.add(new Chunk(
                                        viviendaService.obtenerPorFicha(ficha.getFichaId()).getZonaVivienda()));
                                document.add(phrase2);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionBaO() != null) {
                            
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Condicion baño: ", boldiFont));
                                phrase3.add(new Chunk(
                                        viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionBaO()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getAgua() != null) {
                                
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Agua: ", boldiFont));
                                phrase3.add(new Chunk(viviendaService.obtenerPorFicha(ficha.getFichaId()).getAgua()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getGas() != null) {
                                
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Gas: ", boldiFont));
                                phrase3.add(new Chunk(viviendaService.obtenerPorFicha(ficha.getFichaId()).getGas()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (viviendaService.obtenerPorFicha(ficha.getFichaId()).getLuz() != null) {
                            
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Luz: ", boldiFont));
                                phrase3.add(new Chunk(viviendaService.obtenerPorFicha(ficha.getFichaId()).getLuz()));
                                document.add(phrase3);
                            }

                            // falta lo del archivo aca
                        } else {
                            document.add(new Paragraph("Sin Información de Vivienda"));
                        }
                    }
                    break;

                case "Educación":

                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos de Educacion- Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        document.add(new Paragraph("\n")); // Salto de línea
                        if (educacionService.obtenerPorFicha(ficha.getFichaId())
                                .getNivelEstudiosNomencladora() != null) { // quiere deci

                            if (educacionService.obtenerPorFicha(ficha.getFichaId()).getNivelEstudiosNomencladora()
                                    .getDescripcion() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Nivel de educación: ", boldiFont));
                                phrase3.add(new Chunk(educacionService.obtenerPorFicha(ficha.getFichaId())
                                        .getNivelEstudiosNomencladora().getDescripcion()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (educacionService.obtenerPorFicha(ficha.getFichaId()).getTallerCual() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Taller: ", boldiFont));
                                phrase3.add(new Chunk(
                                        educacionService.obtenerPorFicha(ficha.getFichaId()).getTallerCual()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (educacionService.obtenerPorFicha(ficha.getFichaId()).getCursaActualmente()) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk("Cursa actualmente: ", boldiFont));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (educacionService.obtenerPorFicha(ficha.getFichaId()).getMaxNivelEstudiosNomencladora()
                                    .getDescripcion() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Máximo nivel de estudio: ", boldiFont));
                                phrase3.add(new Chunk(educacionService.obtenerPorFicha(ficha.getFichaId())
                                        .getMaxNivelEstudiosNomencladora().getDescripcion()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n")); // Salto de línea
                            }
                            if (educacionService.obtenerPorFicha(ficha.getFichaId()).getSabeDelEempa()) {
                                Phrase phrase = new Phrase();
                                phrase.add(new Chunk("Sabe del EEMPA: ", boldiFont));
                                document.add(phrase);
                                if (educacionService.obtenerPorFicha(ficha.getFichaId())
                                        .getObservacionesEempa() != null) {
                                    Phrase phrase1 = new Phrase();
                                    document.add(new Paragraph("\n")); // Salto de línea
                                    phrase1.add(new Chunk(" Observaciones del EEMPA: ", boldiFont));
                                    phrase1.add(new Chunk(educacionService.obtenerPorFicha(ficha.getFichaId())
                                            .getObservacionesEempa()));
                                    document.add(phrase1);
                                    document.add(new Paragraph("\n")); // Salto de línea
                                }
                                if (educacionService.obtenerPorFicha(ficha.getFichaId()).getObservaciones() != null) {
                                    Phrase phrase4 = new Phrase();
                                    phrase4.add(new Chunk(" Observaciones: ", boldiFont));
                                    phrase4.add(new Chunk(
                                            educacionService.obtenerPorFicha(ficha.getFichaId()).getObservaciones()));
                                    document.add(phrase4);
                                }

                            }

                        } else {
                            Phrase phrase = new Phrase();
                            phrase.add(new Chunk(" No hay información de Educación "));
                            document.add(phrase);
                        }

                    }
                    break;

                case "Beneficios":
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos de Beneficios - Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        if (beneficioService.obtenerBeneficios(ficha.getFichaId()) != null) { // se fija
                            // obtengo el listado de beneficios o el beneficio
                            listaBeneficios = beneficioService.obtenerBeneficios(ficha.getFichaId());
                            if (!listaBeneficios.isEmpty()) { // si la lista no es vacia, la tiene que recorrer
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
                                        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                                        Phrase phrase3a = new Phrase();
                                        phrase3a.add(new Chunk(" Inicio de trámite: ", boldiFont));

                                        // Formatear la fecha de inicio de tramite
                                        LocalDate fechaInicioTramite = beneficio.getFechaInicioTramite();
                                        String fechaFormateada1 = fechaInicioTramite.format(dateFormatter);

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
                                        phrase3.add(new Chunk(" N° expedactualizarGridSituaciones()iente: ", boldiFont));
                                        phrase3.add(new Chunk(beneficio.getNroExpte5110()));
                                        document.add(phrase3);
                                        
                                    }
                                    if (beneficio.getObservaciones() != null
                                            || !beneficio.getObservaciones().isBlank()) {
                                    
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
                            } else {

                                document.add(new Paragraph("Sin Información de Beneficios"));

                            }
                        }
                    }
                    break;

                case "Trabajo":
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                        document.add(new Paragraph("\n"));
                        document.add(new Paragraph("Datos de Trabajo - Ficha n° " + fichaId + " - "
                                + ficha.getPersonaPersona().getApellido() + ", "
                                + ficha.getPersonaPersona().getNombre(), boldFont));
                        if (trabajoService.obtenerPorFicha(ficha.getFichaId()).getTipoIngresoNomencladora() != null) { // se
                                                                                                                       // fija
                            if (trabajoService.obtenerPorFicha(ficha.getFichaId()).getTipoIngresoNomencladora()
                                    .getDescripcion() != null) {
                                document.add(new Paragraph("\n"));
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Ingreso: ", boldiFont));
                                phrase3.add(new Chunk(trabajoService.obtenerPorFicha(ficha.getFichaId())
                                        .getTipoIngresoNomencladora().getDescripcion()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajoService.obtenerPorFicha(ficha.getFichaId()).getCualCooperativa() != null
                                    && trabajoService.obtenerPorFicha(ficha.getFichaId()).getCualCooperativa() != "") {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Cooperativa: ", boldiFont));
                                phrase3.add(new Chunk(
                                        trabajoService.obtenerPorFicha(ficha.getFichaId()).getCualCooperativa()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajoService.obtenerPorFicha(ficha.getFichaId()).getCupoLaboral() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Cupo laboral: ", boldiFont));
                                phrase3.add(
                                        new Chunk(trabajoService.obtenerPorFicha(ficha.getFichaId()).getCupoLaboral()));
                                document.add(phrase3);
                                document.add(new Paragraph("\n"));
                            }
                            if (trabajoService.obtenerPorFicha(ficha.getFichaId()).getObservaciones() != ""
                                    && trabajoService.obtenerPorFicha(ficha.getFichaId()).getObservaciones() != null) {
                                Phrase phrase3 = new Phrase();
                                phrase3.add(new Chunk(" Observaciones: ", boldiFont));
                                phrase3.add(new Chunk(
                                        trabajoService.obtenerPorFicha(ficha.getFichaId()).getObservaciones()));
                                document.add(phrase3);
                            }
                        } else {
                            document.add(new Paragraph("\n"));
                            document.add(new Paragraph("Sin Información de Trabajo"));
                        }

                    }
                    break;
            }

            document.close();

        } catch (DocumentException e) {
            e.printStackTrace();
            Notification.show("Error al generar el PDF.");
            return;
        }
        
        StreamResource resource = new StreamResource("fichas_seleccionadas.pdf",
                () -> new ByteArrayInputStream(baos.toByteArray()));

        StreamRegistration registration = VaadinSession.getCurrent().getResourceRegistry().registerResource(resource);
        String url = registration.getResourceUri().toString();

        String script = "var xhr=new XMLHttpRequest();xhr.open('GET','" + url
                + "',true);xhr.responseType='blob';xhr.onload=function(e){if(this.status==200){var blob=new Blob([this.response],{type:'application/pdf'}),url=window.URL.createObjectURL(blob);var a=document.createElement('a');a.href=url;a.download='fichas_seleccionadas.pdf';document.body.appendChild(a);a.click();a.remove();}};xhr.send();";
        UI.getCurrent().getPage().executeJs(script);

    }

    private void updateExportButtonState() {
        // Verifica si hay alguna ficha seleccionada en el MultiSelectComboBox
        boolean enableButton = !fichaMultiComboBox.getValue().isEmpty();
        exportButton.setEnabled(enableButton);
    }
}
