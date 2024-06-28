package ar.gov.santafe.miydh.smgyd.views.situacion;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

@PageTitle("Situacion")
@Route(value = "situacion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)

public class SituacionView extends Composite<VerticalLayout> {

    private final FichaService fichaService;
    private final SituacionService situacionService;
    private List<Situacion> situacionesList;
    private Situacion situacionView;

    VerticalLayout layoutColSituacion = new VerticalLayout();
    VerticalLayout layoutColListado = new VerticalLayout();

    HorizontalLayout layoutRowContenedor = new HorizontalLayout();

    private ComboBox<String> comboEquipo;
    private ComboBox<String> comboIntegEquipo;
    private ComboBox<String> comboMotivo;
    private ComboBox<String> comboTipoContacto;
    DatePicker fechaContactoDatePicker;
    TextArea descripcionSituacionTextArea; // descripcion situacion
    TextField referenciaTextField; // referencia
    TextArea observacionesTextArea; // observaciones

    Button nuevaSituacion, cancelarNuevaSituacion;
    H5 situacionTittle;
    HorizontalLayout intervencionDerivacHorizontalLayout;
    Button intervencionButton, derivacionButton;
    Button crearButton, actualizarButton;

    // componentes listSituacion
    H5 listSituacionTittle;
    Grid<Situacion> gridSituacion;

    private Integer fichaId;
    private Boolean fichaEditable;

    public SituacionView(FichaService fichaS, SituacionService situacionS) {

        fichaService = fichaS;
        situacionService = situacionS;
        situacionesList = new ArrayList<Situacion>();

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
        layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
        H5 h5 = new H5();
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
        field.getStyle().setBackgroundColor("#d2b4de");
        field.getStyle().setFontSize("18px");

        layoutRow.add(h5);
        layoutRow.add(field);
        getContent().add(layoutRow);

        inicializarComponentes();

        layoutRowContenedor.setWidthFull();

        getContent().add(layoutRowContenedor);
        layoutRowContenedor.add(layoutColSituacion, layoutColListado);
    }

    private void poblarCamposSituacion() {
        // fechaContactoDatePicker.setValue(situacionView.getFechaContacto());
        // referenciaTextField.setValue(situacionView.getReferencia());
        // descripcionSituacionTextArea.setValue(situacionView.getDescripcionSituacion());
        // observacionesTextArea.setValue(situacionView.getObservaciones());
        situacionTittle.setText("Situación: \"" + situacionView.getReferencia() + "\" del día: "
                + situacionView.getFechaContacto().toString());

    }

    private void inicializarComponentes() {
        nuevaSituacion = new Button("Crear una nueva situación");
        cancelarNuevaSituacion = new Button("Cancelar");
        cancelarNuevaSituacion.setVisible(false);

        actualizarButton = new Button("Actualizar Situación");
        crearButton = new Button("Crear Situación");
        actualizarButton.setVisible(false);
        crearButton.setVisible(false);

        situacionTittle = new H5("Seleccione una situación o cree una nueva");
        HorizontalLayout layoutRow1 = new HorizontalLayout();
        HorizontalLayout layoutRow2 = new HorizontalLayout();
        intervencionButton = new Button("Intervenciones");
        derivacionButton = new Button("Derivaciones");
        DatePicker fechaContactoDatePicker = new DatePicker("Fecha de contacto");
        fechaContactoDatePicker.setWidth("20VW");
        comboTipoContacto = new ComboBox<String>("Tipo de contacto");
        // comboTipoContacto.setWidth("60VW");
        referenciaTextField = new TextField("Referencia");
        comboEquipo = new ComboBox<String>("Equipo");
        comboIntegEquipo = new ComboBox<String>("Integrande de Equipo");
        comboMotivo = new ComboBox<String>("Motivo de Contacto");
        TextArea descripcionSituacionTextArea = new TextArea("Descripción de la situación");
        TextField observacionesTextArea = new TextField("Observaciones");
        Button buttonPrimary = new Button("Actualizar Datos");

        intervencionDerivacHorizontalLayout = new HorizontalLayout(intervencionButton, derivacionButton);
        intervencionDerivacHorizontalLayout.setVisible(false);
        referenciaTextField.setVisible(false);
        fechaContactoDatePicker.setVisible(false);
        comboTipoContacto.setVisible(false);
        comboEquipo.setVisible(false);
        comboIntegEquipo.setVisible(false);
        comboMotivo.setVisible(false);
        descripcionSituacionTextArea.setVisible(false);
        observacionesTextArea.setVisible(false);
        buttonPrimary.setVisible(false);

        layoutRow1.addClassName(Gap.MEDIUM);
        layoutRow1.setWidth("95%");
        layoutRow1.getStyle().set("flex-grow", "1");
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("95%");
        layoutRow2.getStyle().set("flex-grow", "1");
        layoutRow1.add(nuevaSituacion, situacionTittle);
        layoutRow2.add(situacionTittle);

        HorizontalLayout layoutButtonNvaSituacion = new HorizontalLayout();
        layoutButtonNvaSituacion.addClassName(Gap.MEDIUM);
        layoutButtonNvaSituacion.setJustifyContentMode(JustifyContentMode.END);
        layoutButtonNvaSituacion.setWidth("90%");
        layoutButtonNvaSituacion.getStyle().set("flex-grow", "1");
        layoutButtonNvaSituacion.add(crearButton, cancelarNuevaSituacion);

        HorizontalLayout layoutRowReferencia = new HorizontalLayout();
        layoutRowReferencia.addClassName(Gap.MEDIUM);
        layoutRowReferencia.setWidthFull();
        referenciaTextField.setWidth("90%");
        layoutRowReferencia.getStyle().set("flex-grow", "1");
        layoutRowReferencia.add(referenciaTextField);

        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("100%");
        layoutRow3.getStyle().set("flex-grow", "1");
        layoutRow3.add(fechaContactoDatePicker);
        comboTipoContacto.setWidth("300px");
        comboTipoContacto.setItems(List.of("Tipo1", "Tipo2", "Tipo3", "Tipo4"));
        // setComboBoxSampleData(comboTipoContacto);
        layoutRow3.add(comboTipoContacto);
        comboEquipo.setWidth("300px");
        comboEquipo.setItems(List.of("Tipo1", "Tipo2", "Tipo3", "Tipo4"));
        // setComboBoxSampleData(comboEquipo);
        comboIntegEquipo.setWidth("300px");
        comboIntegEquipo.setItems(List.of("Tipo1", "Tipo2", "Tipo3", "Tipo4"));
        // setComboBoxSampleData(comboIntegEquipo);
        comboMotivo.setWidth("300px");
        comboMotivo.setItems(List.of("Tipo1", "Tipo2", "Tipo3", "Tipo4"));
        // setComboBoxSampleData(comboMotivo);

        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.addClassName(Gap.MEDIUM);
        layoutRow4.getStyle().set("flex-grow", "1");
        layoutRow4.add(comboEquipo);
        layoutRow4.add(comboIntegEquipo);

        descripcionSituacionTextArea.setWidth("480px");
        descripcionSituacionTextArea.setHeight("150px");
        descripcionSituacionTextArea.setMaxLength(255);
        descripcionSituacionTextArea.setValueChangeMode(ValueChangeMode.EAGER);
        descripcionSituacionTextArea.addValueChangeListener(e -> {
            e.getSource()
                    .setHelperText(e.getValue().length() + "/" + 255);
        });
        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.addClassName(Gap.MEDIUM);
        layoutRow5.getStyle().set("flex-grow", "1");
        layoutRow5.add(comboMotivo);
        layoutRow5.add(descripcionSituacionTextArea);

        observacionesTextArea.setWidth("800px");
        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.addClassName(Gap.MEDIUM);
        layoutRow6.setWidth("95%");
        layoutRow6.getStyle().set("flex-grow", "1");
        layoutRow6.add(observacionesTextArea);

        HorizontalLayout layoutRow7 = new HorizontalLayout();
        layoutRow7.addClassName(Gap.MEDIUM);
        layoutRow7.setWidth("95%");
        layoutRow7.getStyle().set("flex-grow", "1");
        
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        layoutRow7.setJustifyContentMode(JustifyContentMode.END);
        layoutRow7.add(buttonPrimary);
        layoutRow7.setVisible(true);
        layoutColSituacion.add(layoutRow1, layoutRow2, layoutRowReferencia, layoutRow3, layoutRow4, layoutRow5,
                layoutRow6, layoutRow7, layoutButtonNvaSituacion);

        listSituacionTittle = new H5("Histórico de situaciones");
        gridSituacion = new Grid<Situacion>(Situacion.class);
        gridSituacion.removeAllColumns();
        gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia");
        gridSituacion.addColumn(Situacion::getFechaContacto).setHeader("Fecha");
        gridSituacion.addComponentColumn(item -> {
            Button selectButton = new Button("");
            selectButton.setIcon(VaadinIcon.SEARCH_PLUS.create());
            selectButton.addClickListener(e -> {
                situacionView = item;
                intervencionDerivacHorizontalLayout.setVisible(true);
                nuevaSituacion.setVisible(true);
                crearButton.setVisible(false);
                cancelarNuevaSituacion.setVisible(false);
                actualizarButton.setVisible(true);

                referenciaTextField.setVisible(true);
                fechaContactoDatePicker.setVisible(true);
                comboTipoContacto.setVisible(true);
                comboEquipo.setVisible(true);
                comboIntegEquipo.setVisible(true);
                comboMotivo.setVisible(true);
                descripcionSituacionTextArea.setVisible(true);
                observacionesTextArea.setVisible(true);
                buttonPrimary.setVisible(true);
                layoutRow7.setVisible(true);
                situacionView = item;
                poblarCamposSituacion();

            });
            HorizontalLayout buttonLayout = new HorizontalLayout(selectButton);
            return buttonLayout;
        });
        nuevaSituacion.addClickListener(e -> {
            nuevaSituacion.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(true);
            layoutRow7.setVisible(false);
            crearButton.setVisible(true);

            situacionTittle.setText("Nueva situación: ");

            fechaContactoDatePicker.setValue(LocalDate.now());
            comboTipoContacto.setVisible(true);
            comboEquipo.setVisible(true);
            comboIntegEquipo.setVisible(true);
            comboMotivo.setVisible(true);
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(true);
            fechaContactoDatePicker.setVisible(true);
            descripcionSituacionTextArea.setVisible(true);
            observacionesTextArea.setVisible(true);

            intervencionDerivacHorizontalLayout.setVisible(false);
        });
        cancelarNuevaSituacion.addClickListener(e -> {
            nuevaSituacion.setVisible(true);
            crearButton.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(false);
            //layoutRow7.setVisible(true);
            situacionTittle.setText("Seleccione una situación o cree una nueva");

            fechaContactoDatePicker.setValue(LocalDate.now());
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(false);
            fechaContactoDatePicker.setVisible(false);
            comboTipoContacto.setVisible(false);
            comboMotivo.setVisible(false);
            comboEquipo.setVisible(false);
            comboIntegEquipo.setVisible(false);
            descripcionSituacionTextArea.setVisible(false);
            observacionesTextArea.setVisible(false);
            intervencionDerivacHorizontalLayout.setVisible(false);

        });
        crearButton.addClickListener(e -> {
            Ficha aFicha = fichaService.obtenerPorId(fichaId);
            // aqui agregar lógica de control de campos vacios
            situacionService.crearSituacion(aFicha, fechaContactoDatePicker.getValue(), referenciaTextField.getValue(),
                    descripcionSituacionTextArea.getValue(), observacionesTextArea.getValue());
            actualizarListaSituaciones();
        });

        layoutColListado = new VerticalLayout();
        layoutColListado.setWidth("28VW");
        layoutColListado.add(listSituacionTittle, gridSituacion);
        layoutColListado.setWidth("60VW");

        actualizarListaSituaciones();
    }

    private void actualizarListaSituaciones() {
        situacionesList = situacionService.obtenerSituacions(fichaId);
        gridSituacion.setItems(situacionesList);
    }

}
