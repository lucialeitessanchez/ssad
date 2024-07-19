package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.Line;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.lowagie.text.Chapter;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ScrollOptions.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Reportes")
@Route(value = "reporteSituacion", layout = MainLayout.class)
@RolesAllowed("USER")
public class ReporteSituacionView extends Composite<VerticalLayout> {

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

    private TextField nroFicha;
    private DatePicker fechaDesde;
    private DatePicker fechaHasta;

    public ReporteSituacionView(FichaService fichaService, SaludService saludService, ViviendaService viviendaService,
            BeneficioService beneficioService, EducacionService educacionService, TrabajoService trabajoService) {
        this.fichaService = fichaService;
        this.saludService = saludService;
        this.viviendaService = viviendaService;
        this.beneficioService = beneficioService;
        this.educacionService = educacionService;
        this.trabajoService = trabajoService;
        // Title
        H1 title = new H1("Reporte de situaciones");

        H5 subT = new H5("Criterios de búsqueda");
       
        // Content
        VerticalLayout contenedor = new VerticalLayout();
        HorizontalLayout r1 = new HorizontalLayout();
        HorizontalLayout r2 = new HorizontalLayout();
        contenedor.setWidth("40%");
        contenedor.setJustifyContentMode(JustifyContentMode.CENTER);

        r1.setMargin(true);
        r2.setMargin(true);

        // contenedor.getStyle().set("border", "1px solid #d5dbdb");

        // r1.setJustifyContentMode(JustifyContentMode.CENTER);
        // r2.setJustifyContentMode(JustifyContentMode.CENTER);
        // content.add("Fecha desde");
        nroFicha = new TextField("Nro de Ficha");
        fechaDesde = new DatePicker("Fecha desde");
        fechaHasta = new DatePicker("Fecha hasta");

        HorizontalLayout layoutButton = new HorizontalLayout();
        Button buttonPrimary = new Button();
        layoutButton.addClassName(Gap.MEDIUM);
        layoutButton.setWidth("30%");
        layoutButton.setJustifyContentMode(JustifyContentMode.END);
        // buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setText("Consultar");
        layoutButton.add(buttonPrimary);

        r1.add(nroFicha);
        r2.add(fechaDesde, fechaHasta);
        contenedor.add(r1, r2);
        getContent().add(title, subT, contenedor, layoutButton);
        // Add components to the view

        buttonPrimary.addClickListener(e -> {
            if (nroFicha.getValue() != "" || fechaDesde.getValue() != null && fechaHasta.getValue() != null) {
                Notification.show("buscar datos y mostrar resultado en la pantalla");

            } else {
                Notification.show("debe ingresar al menos un paramétro de búsqueda");

            }

            // this.actualizarPersona();
        });

    }

}
