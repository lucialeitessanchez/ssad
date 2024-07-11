package ar.gov.santafe.miydh.smgyd.views.derivar;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.Institucion;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
//import ar.gov.santafe.miydh.smgyd.services.IntervencionService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.DerivacionService;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.MimeType;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Derivacion")
@Route(value = "Derivacion", layout = MainLayout.class)
@RolesAllowed("USER")

public class DerivacionView extends Composite<VerticalLayout> {

    private final FichaService fichaService;
    private final NomencladoraService nomencladoraService; // inyeccion de dependencia
    // private final IntervencionService intervencionService;
    private final DerivacionService derivacionService;
    private final EquipoService equipoService;
    private final ArchivoAdjuntoService aas;
    private Span ventana;
    private Derivacion derivacionView;
    private ComboBox<Equipo> equipoOrigenComboBox;
    private ComboBox<Equipo> equipoDestinoComboBox;
    private ComboBox<Institucion> institucionDestinoComboBox;

    DatePicker fechaDerivacionDatePicker;
    TextField motivoTextField; // motivo de la derivacion
    TextField observacionesTextArea; //

    VerticalLayout layoutColSituacion = new VerticalLayout();
    VerticalLayout layoutColListado = new VerticalLayout();
    HorizontalLayout layoutRowContenedor = new HorizontalLayout();

    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    // atributos de sesión
    private Integer fichaId;
    private Integer intervencionId;
    private Boolean fichaEditable;

    @Autowired
    public DerivacionView(FichaService fichaS, DerivacionService derivacionS, ArchivoAdjuntoService aaService,
            NomencladoraService nomencladoraS, EquipoService equipoS) {
        nomencladoraService = nomencladoraS;
        // intervencionService = intervencionS;
        fichaService = fichaS;
        derivacionService = derivacionS;
        equipoService = equipoS;
        aas = aaService;
        // fin de inyección de dependencias

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");

            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");

        } catch (Exception e) {
            // fichaId = 0;
            fichaId = 0;
            fichaEditable = false;
            ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText(
                    "Asegúrate de elegir una en la pestaña de ''Fichas''");
            RouterLink link = new RouterLink("Ir a Fichas", FichasView.class); // se crea el link a fichas

            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        // componentes ficha numero
        HorizontalLayout layoutRow = new HorizontalLayout();
        layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        // field.setEnalayoutColSituacionbled(false);
        field.setReadOnly(true);
        field.setLabel("Ficha número");
        field.setValue(Integer.toString(fichaId));
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel("");
        field.setWidth("min-content");
        field.getStyle().setBackgroundColor("#d2b4de"); // layoutColListado.setWidth("75%");
        field.getStyle().setFontSize("18px");

        layoutRow.add(h5);
        layoutRow.add(field);
        getContent().add(layoutRow);

        inicializarComponentes();

        layoutRowContenedor.setWidthFull();

        getContent().add(layoutRowContenedor);
        layoutRowContenedor.add(layoutColSituacion, layoutColListado);

    }

    private void inicializarComponentes() {
        HorizontalLayout layoutRow1 = new HorizontalLayout();
        HorizontalLayout layoutRow2 = new HorizontalLayout();
        HorizontalLayout layoutRow3 = new HorizontalLayout();
        HorizontalLayout layoutRow4 = new HorizontalLayout();
        HorizontalLayout layoutRow5 = new HorizontalLayout();

        DatePicker fechaDerivacionDatePicker = new DatePicker("Fecha de derivación");
        fechaDerivacionDatePicker.setWidth("20VW");

        List<Equipo> listEquiposO;
        listEquiposO = equipoService.traerTodos();
        equipoOrigenComboBox = new ComboBox<Equipo>("Equipo Origen");
        equipoOrigenComboBox.setItems(listEquiposO);
        equipoOrigenComboBox.setItemLabelGenerator(Equipo::getNombreEquipo);
        equipoOrigenComboBox.setWidth("20VW");

        List<Equipo> listEquiposD;
        listEquiposD = equipoService.traerTodos();
        equipoDestinoComboBox = new ComboBox<Equipo>("Equipo Destino");
        equipoDestinoComboBox.setItems(listEquiposD);
        equipoDestinoComboBox.setItemLabelGenerator(Equipo::getNombreEquipo);
        equipoDestinoComboBox.setWidth("20VW");

        motivoTextField = new TextField("Motivo derivación");
        motivoTextField.setWidth("41VW");
        TextArea observacionesTextArea = new TextArea("Observaciones");
        observacionesTextArea.setWidth("41VW");
        Button buttonPrimary = new Button("Actualizar Datos");

        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        layoutRow5.setWidth("90%");
        layoutRow5.setJustifyContentMode(JustifyContentMode.END);

        layoutRow1.add(fechaDerivacionDatePicker);
        layoutRow2.add(equipoOrigenComboBox, equipoDestinoComboBox);
        layoutRow3.add(motivoTextField);
        layoutRow4.add(observacionesTextArea);
        layoutRow5.add(buttonPrimary);

        layoutColSituacion.add(layoutRow1, layoutRow2,layoutRow3,layoutRow4,layoutRow5);

    }

    private void poblarCamposDerivacion() {

    }

    private void actualizarListaSituaciones() {
        // situacionesList = situacionService.obtenerSituacions(fichaId);
        // gridSituacion.setItems(situacionesList);
    }
}
