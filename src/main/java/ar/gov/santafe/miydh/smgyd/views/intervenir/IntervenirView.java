package ar.gov.santafe.miydh.smgyd.views.intervenir;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Institucion;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Label;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Intervenir")
@Route(value = "intervenir", layout = MainLayout.class)
@RolesAllowed("USER")

public class IntervenirView extends Composite<VerticalLayout> implements BeforeEnterObserver {

    private final NomencladoraService nomencladoraService;
    private final FichaService fichaService;
    private final EquipoService equipoService;
    private final IntegranteEquipoService integranteEquipoService;

    private List<Intervencion> intervencionesList;
    private Intervencion intervenirView;
    private ComboBox<Equipo> comboEquipo;
    private ComboBox<IntegranteEquipo> comboIntegEquipo;
    private TextField fichaIdField;
    private TextField fichaIdText;
    private Grid<Intervencion> intervencionesGrid;
    H5 listIntervencionTittle;
    private Label errorMessage;

    private Integer fichaId;
    private Boolean fichaEditable;

    VerticalLayout layoutColIntervencion = new VerticalLayout();
    VerticalLayout layoutColListado = new VerticalLayout();
    HorizontalLayout layoutRowContenedor = new HorizontalLayout();
    HorizontalLayout layoutRowButton = new HorizontalLayout();

    // DERIVACION
    private ComboBox<Equipo> equipoOrigenComboBox;
    private ComboBox<Equipo> equipoDestinoComboBox;
    private ComboBox<Institucion> institucionDestinoComboBox;

    DatePicker fechaDerivacionDatePicker;
    TextField motivoTextField; // motivo de la derivacion
    TextField observacionesTextArea; //

    public IntervenirView(NomencladoraService nomencladoraS, FichaService fichaS, EquipoService equipoS,
            IntegranteEquipoService integranteES) {
        nomencladoraService = nomencladoraS;
        fichaService = fichaS;
        equipoService = equipoS;
        integranteEquipoService = integranteES;
        intervencionesList = new ArrayList<Intervencion>();

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            Span ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        // componentes ficha numero
        HorizontalLayout layoutRow = new HorizontalLayout();
        layoutRow.setWidth("100%");
        HorizontalLayout layoutRowReferencia = new HorizontalLayout();
        layoutRowReferencia.setWidth("60%");
        
        H5 h5referencia = new H5();
        H5 h5 = new H5();
        h5referencia.setText("ACA QUIERO QUE SALGA LA REFERENCIA DE LA SITUACION");
        layoutRowReferencia.setAlignSelf(FlexComponent.Alignment.START, h5referencia);
        layoutRowReferencia.setJustifyContentMode(JustifyContentMode.START);

        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        // field.setEnabled(false);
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

        layoutRowReferencia.add(h5referencia);
        layoutRow.add(h5referencia, h5);
        layoutRow.add(field);

        getContent().add(layoutRow);

        // VerticalLayout mainLayout = new VerticalLayout();
        // HorizontalLayout layoutRowIntervencion = new HorizontalLayout();
        // intervenciones de esa situacion

        initializeView();

        layoutRowContenedor.setWidthFull();

        getContent().add(layoutRowContenedor);
        layoutRowContenedor.add(layoutColIntervencion, layoutColListado);

    }

    private void initializeView() {
        listIntervencionTittle = new H5("Otras intervenciones");

        intervencionesGrid = new Grid<Intervencion>(Intervencion.class);
        intervencionesGrid.removeAllColumns();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        intervencionesGrid.addColumn(intervencion->intervencion.getFechaIntervencion().format(formatter)).setHeader("Fecha intervencion")
                .setWidth("30%");
        intervencionesGrid.addColumn(Intervencion::getAccionesASeguir).setHeader("Acciones a seguir").setWidth("80%");
        /*
         * intervencionesGrid.addComponentColumn(item -> {
         * Button selectButton = new Button("");
         * selectButton.setIcon(VaadinIcon.SEARCH_PLUS.create());
         * 
         * });
         */
        intervencionesGrid.setWidth("700px");
        intervencionesGrid.setHeight("300px");

        HorizontalLayout layoutRowButton = new HorizontalLayout();
        HorizontalLayout layoutRow1 = new HorizontalLayout();
        HorizontalLayout layoutRow2 = new HorizontalLayout();
        HorizontalLayout layoutRow3 = new HorizontalLayout();
        HorizontalLayout layoutRow4 = new HorizontalLayout();

        Button regresarButton = new Button("Regresar", e -> UI.getCurrent().navigate(FichasView.class));
        Button derivacionButton = new Button("Derivar");
        Button actualizarButton = new Button("Actualizar Datos");
        actualizarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        derivacionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        derivacionButton.addClickListener(e -> openDerivarDialog());

        DatePicker fechaIntervencionDatePicker = new DatePicker("Fecha de intervención");
        fechaIntervencionDatePicker.setWidth("20VW");
        TextArea accionaseguirTextArea = new TextArea("Acciones a Seguir");
        accionaseguirTextArea.setWidth("100%");

        TextArea observacionesTextArea = new TextArea("Observaciones");
        observacionesTextArea.setWidth("100%");

        List<Equipo> listEquipos;
        listEquipos = equipoService.traerTodos();
        comboEquipo = new ComboBox<Equipo>("Equipo");
        comboEquipo.setItems(listEquipos);
        comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboEquipo.setWidth("50%");

        List<IntegranteEquipo> listIntegrantes;
        listIntegrantes = integranteEquipoService.traerTodos();
        comboIntegEquipo = new ComboBox<IntegranteEquipo>("Integrante equipo");
        comboIntegEquipo.setItems(listIntegrantes);
        comboIntegEquipo.setWidth("50%");

        layoutRow1.add(fechaIntervencionDatePicker);
        layoutRow2.add(comboEquipo, comboIntegEquipo);
        layoutRow3.add(accionaseguirTextArea);
        layoutRow4.add(observacionesTextArea);

        layoutRow2.setWidth("95%");
        layoutRow3.setWidth("95%");
        layoutRow4.setWidth("95%");
        layoutRowButton.setWidth("100%");

        layoutRowButton.setJustifyContentMode(JustifyContentMode.END);
        layoutRowButton.add(actualizarButton, derivacionButton, regresarButton);
        layoutColListado.add(listIntervencionTittle, intervencionesGrid);

        layoutColIntervencion.add(layoutRow1, layoutRow2, layoutRow3, layoutRow4, layoutRowButton);
        errorMessage = new Label();
        errorMessage.setVisible(false);
        errorMessage.getStyle().set("color", "red");

    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        RouteParameters parameters = event.getRouteParameters();
        Optional<String> fichaIdOpt = parameters.get("fichaId");

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            Span ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(confirmEvent -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.END);
        // field.setEnabled(false);
        field.setReadOnly(true);
        field.setLabel("Ficha número");
        field.setValue(String.valueOf(fichaId));
    }

    private void cargarIntervenciones(int fichaId) {
        intervencionesList.clear();
        // Aquí deberías llamar al servicio para obtener las intervenciones por ID de
        // ficha
        // intervencionesList = intervencionService.findByFichaId(fichaId);
        intervencionesGrid.setItems(intervencionesList);
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }

    private void openDerivarDialog() {

        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);
        dialog.setWidth("900px");
        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        Button cancelButton = new Button("Cerrar", event -> dialog.close());
        HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout layoutDerivacion = new VerticalLayout();
        // HorizontalLayout layoutListadoDerivaciones = new HorizontalLayout();
        // derivacionesList = new ArrayList<Derivacion>();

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

        layoutDerivacion.add(layoutRow1, layoutRow2, layoutRow3, layoutRow4, layoutRow5);
        dialog.add(dialogLayout, layoutDerivacion, buttonLayout);
        dialog.open();
    }
}
