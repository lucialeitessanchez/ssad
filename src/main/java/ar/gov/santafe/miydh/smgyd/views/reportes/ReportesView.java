package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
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
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Reportes")
@Route(value = "reportes", layout = MainLayout.class)
@RolesAllowed("USER")
public class ReportesView extends Composite<VerticalLayout> {

    @Autowired
    private FichaService fichaService;

    private List<Checkbox> checkboxList = new ArrayList<>();
    private Button exportButton;

    public ReportesView(FichaService fichaService) {
        this.fichaService = fichaService;

        // Title
        H1 title = new H1("Reportes de personas");
        H3 subT = new H3("Selecciona las fichas que desea exportar");
        // Content
        VerticalLayout content = new VerticalLayout();
        getContent().add(title,subT);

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

            // Botón para exportar a PDF Button  buttonPrimary = new Button("Actualizar Datos");
        
            exportButton = new Button("Exportar a PDF", e -> exportToPDF());
            exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            exportButton.setEnabled(false); // Inicialmente deshabilitado
            content.add(exportButton);
        }

        // Add components to the view
        getContent().add(content);
    }

    private void exportToPDF() {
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

            document.add(new Paragraph("Datos personales"));
            for (Long fichaId : selectedFichaIds) {
                Ficha ficha = selectedFichas.get(fichaId);
                if (ficha != null) {
                    String nombre = ficha.getPersonaPersona().getNombre();
                    String apellido = ficha.getPersonaPersona().getApellido();
                    String cuil = ficha.getPersonaPersona().getCuil();
                    String details = String.format("Ficha nro %d", fichaId);
                    if (nombre != null) {
                        details += ", Nombre: " + nombre;
                    }
                    if (apellido != null) {
                        details += ", Apellido: " + apellido;
                    }
                    if (cuil != null) {
                        details += ", CUIL: " + cuil;
                    }
                    document.add(new Paragraph(details));
                }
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

        String script = "var xhr=new XMLHttpRequest();xhr.open('GET','" + url + "',true);xhr.responseType='blob';xhr.onload=function(e){if(this.status==200){var blob=new Blob([this.response],{type:'application/pdf'}),url=window.URL.createObjectURL(blob),a=document.createElement('a');document.body.appendChild(a),a.href=url,a.target='_blank',a.click()}};xhr.send();";
        UI.getCurrent().getPage().executeJs(script);
    }

    private void updateExportButtonState() {
        boolean hasSelected = checkboxList.stream().anyMatch(Checkbox::getValue);
        exportButton.setEnabled(hasSelected);
    }
}
