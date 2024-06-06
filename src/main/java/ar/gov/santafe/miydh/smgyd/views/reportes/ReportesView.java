package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Reportes")
@Route(value = "reportes", layout = MainLayout.class)
@RolesAllowed("USER")
public class ReportesView extends Composite<VerticalLayout> {

    @Autowired
    private FichaService fichaService;
    private SaludService saludService;
    private ViviendaService viviendaService;

    private List<Checkbox> checkboxList = new ArrayList<>();
    private Button exportButton;
    private ComboBox<String> comboBoxOptions;
    private String selectedOption;

    public ReportesView(FichaService fichaService,SaludService saludService,ViviendaService viviendaService) {
        this.fichaService = fichaService;
        this.saludService = saludService;
        this.viviendaService = viviendaService;

        // Title
        H1 title = new H1("Reportes de personas");
        H3 subT = new H3("Selecciona las fichas que desea exportar");
        // Content
        VerticalLayout content = new VerticalLayout();
        getContent().add(title, subT);

        HorizontalLayout horiLa = new HorizontalLayout();

        List<Ficha> fichasObtenidas = fichaService.buscarPorDNI("");
        if (fichasObtenidas.size() <= 0) {
            Notification.show("No se encontraron fichas.");
        } else {
            // Lista de fichas con checkboxes
            for (Ficha ficha : fichasObtenidas) {
                Integer fichaId = ficha.getFichaId();
                String nombreApellido = ficha.getPersonaPersona().getNombre() + " " + ficha.getPersonaPersona().getApellido();
                String cuil = ficha.getPersonaPersona().getCuil();

                Checkbox checkbox = new Checkbox("Ficha nro " + fichaId);
                checkbox.addValueChangeListener(e -> updateExportButtonState());
                checkboxList.add(checkbox);
                content.add(new HorizontalLayout(checkbox));
            }

            // Botón para exportar a PDF
            exportButton = new Button("Exportar a PDF", e -> exportToPDF());
            exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            exportButton.setEnabled(false); // Inicialmente deshabilitado

            // ComboBox para seleccionar la opción de exportación
            comboBoxOptions = new ComboBox<>();
            comboBoxOptions.setItems("Datos personales", "Salud", "Vivienda");
            comboBoxOptions.addValueChangeListener(e -> selectedOption = e.getValue());

            horiLa.add(comboBoxOptions, exportButton);
        }

        // Add components to the view
        getContent().add(content);
        getContent().add(horiLa);
    }

    private void exportToPDF() {
        if (selectedOption == null) {
            Notification.show("Por favor, seleccione una opción antes de exportar.");
            return;
        }

        List<Long> selectedFichaIds = new ArrayList<>();
        Map<Long, Ficha> selectedFichas = new HashMap<>();
        for (Checkbox checkbox : checkboxList) {
            if (checkbox.getValue()) {
                String fichaText = checkbox.getLabel();
                Long fichaId = Long.parseLong(fichaText.replace("Ficha nro ", ""));
                selectedFichaIds.add(fichaId);
                selectedFichas.put(fichaId, fichaService.obtenerPorId(fichaId.intValue()));
            }
        }

        // Generar PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();
             Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14); //conf de texto en negrita
             Font boldiFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); //conf de texto en negrita mas chica subt


            switch (selectedOption) {
                case "Datos personales":
                            document.add(new Paragraph("Datos personales",boldFont));
                            document.add(new Paragraph("\n"));  // Salto de línea
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                        if (ficha != null) {
                            
                            String nombre = ficha.getPersonaPersona().getNombre();
                            String apellido = ficha.getPersonaPersona().getApellido();
                            String cuil = ficha.getPersonaPersona().getCuil();
                            String details = String.format("Ficha nro %d", fichaId);
                            if (nombre != null && !nombre.trim().isEmpty()) {
                                details += ", Nombre: " + nombre;
                            }
                            if (apellido != null && !apellido.trim().isEmpty()) {
                                details += ", Apellido: " + apellido;
                            }
                            if (cuil != null && !cuil.trim().isEmpty()) {
                                details += ", CUIL: " + cuil;
                            }
                            
                            if (ficha.getPersonaPersona().getFNac() != null) {
                                details += ", Fecha de nacimiento: " + ficha.getPersonaPersona().getFNac();
                            }
                            if(ficha.getPersonaPersona().getMail() != null){
                                details += ", Correo electronico: " + ficha.getPersonaPersona().getMail();
                            } 
                            
                            document.add(new Paragraph(details));
                        }
                    }
                    break;

                case "Salud":
                for (Long fichaId : selectedFichaIds) {
                    Ficha ficha = selectedFichas.get(fichaId);
                document.add(new Paragraph("\n"));        
                document.add(new Paragraph("Datos de Salud de "+fichaId,boldFont));
                document.add(new Paragraph("\n"));  // Salto de línea
                    
                    if((saludService.obtenerPorFicha(ficha.getFichaId())).getEfectorObrasocial() != null ){
                    Boolean tieneObs = saludService.obtenerPorFicha(ficha.getFichaId()).getEfectorObrasocial();
                        if(tieneObs){
                            String tiene="Si";
                            document.add(new Paragraph(tiene+" Obra Social"));

                        }
                        else{
                            String tiene="No";
                            document.add(new Paragraph(tiene+" Obra Social"));
                        }
                        
                }
                    if(saludService.obtenerPorFicha(ficha.getFichaId()).getCausaAsistencia() != null){
                        document.add(new Paragraph(saludService.obtenerPorFicha(ficha.getFichaId()).getCausaAsistencia()));
                    }
                    if(saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalReferencia() != null){
                        document.add(new Paragraph(saludService.obtenerPorFicha(ficha.getFichaId()).getProfesionalReferencia()));
                                                                                                            }
                    if(saludService.obtenerPorFicha(ficha.getFichaId()).getTratHormonizacionNomencladora() != null){
                        document.add(new Paragraph((saludService.obtenerPorFicha(ficha.getFichaId()).getTratHormonizacionNomencladora()).toString()));
                                                                                                                    }
                    // Aquí puedes añadir el código específico para la información de salud
                                                        }
                    break;

                case "Vivienda":
                    
                    // Aquí puedes añadir el código específico para la información de vivienda
                    for (Long fichaId : selectedFichaIds) {
                        Ficha ficha = selectedFichas.get(fichaId);
                    document.add(new Paragraph("\n"));        
                    document.add(new Paragraph("Datos de Vivienda de "+fichaId,boldFont));
                    document.add(new Paragraph("\n"));  // Salto de línea
                    if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getTipoViviendaNomencladora() != null){ //quiere decir que tiene cargada una vivienda
                        document.add(new Paragraph("Tipo de Vivienda: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getTipoViviendaNomencladora().getDescripcion()));
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionViviendaNomencladora() != null ){
                            document.add(new Paragraph("Condicion: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionViviendaNomencladora().getDescripcion()));
                        }
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getZonaVivienda() != null ){
                            document.add(new Paragraph("Zona: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getZonaVivienda()));
                        }
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionBaO() != null){
                            document.add(new Paragraph("Condicion baño: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getCondicionBaO()));
                        }
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getAgua() != null){
                            document.add(new Paragraph("Agua "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getAgua()));
                        }
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getGas() != null){
                            document.add(new Paragraph("Gas: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getGas()));
                        }
                        if(viviendaService.obtenerPorFicha(ficha.getFichaId()).getLuz() != null){
                            document.add(new Paragraph("Luz: "+viviendaService.obtenerPorFicha(ficha.getFichaId()).getLuz()));
                        }

                        //falta lo del archivo aca
                    }
                    else{
                        document.add(new Paragraph("Sin Información de Vivienda"));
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

        String script = "var xhr=new XMLHttpRequest();xhr.open('GET','" + url + "',true);xhr.responseType='blob';xhr.onload=function(e){if(this.status==200){var blob=new Blob([this.response],{type:'application/pdf'}),url=window.URL.createObjectURL(blob);var a=document.createElement('a');a.href=url;a.download='fichas_seleccionadas.pdf';document.body.appendChild(a);a.click();a.remove();}};xhr.send();";
        UI.getCurrent().getPage().executeJs(script);
    }

    private void updateExportButtonState() {
        boolean hasSelected = checkboxList.stream().anyMatch(Checkbox::getValue);
        exportButton.setEnabled(hasSelected);
    }
}
