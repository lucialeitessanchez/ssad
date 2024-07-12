package ar.gov.santafe.miydh.smgyd.views.equipo;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
//import ar.gov.santafe.miydh.smgyd.data.Usuario;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.RedAfectivaService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("Equipo")
@Route(value = "equipo", layout = MainLayout.class)
@RolesAllowed("USER")

public class EquipoView extends Composite<VerticalLayout> {

    private final FichaService fichaService;
    private final EquipoService equipoService;
    private final IntegranteEquipoService integranteEquipoService;
    private final LocalidadService localidadService;
    private final UserService userService;
    private List<Equipo> listEquipos;
    private List<User> listUsers;
    // componentes
    private Span ventana;
    private Grid<Equipo> eGrid;

    private HorizontalLayout tituloEquipoHorizontal;
    private H3 tituloEquipoH3;
    private Button newEquipoButton;
    private Dialog newEquipoDialog;
    private Dialog newIntegranteEquipoDialog;
    private VerticalLayout dialogVerticalLayout;

    private ComboBox<Localidad> equipoLocalidadComboBox;
    private ComboBox<User> userComboBox;
    TextField nombreEquipoTextField; // Nombre Equipo
    TextField nombreIntegranteTextField; // Nombre Integrante
    EmailField mailEquipoTextField;

    TextArea observacionesTextArea; //

    private Button agregarEquipoButton;
    private Button cancelarAgregarEquipoButton;
    private Button agregarIntegranteButton;
    private Button cancelButton;

    private Integer fichaId;
    private Boolean fichaEditable;
    // private Equipo equipoView;

    public EquipoView(UserService userS, EquipoService equipoServiceS, IntegranteEquipoService integranteEquipoS,
            FichaService fichaServiceS,
            LocalidadService localidadServiceS) {
        equipoService = equipoServiceS;
        integranteEquipoService = integranteEquipoS;
        fichaService = fichaServiceS;
        localidadService = localidadServiceS;
        userService = userS;
        listEquipos = new ArrayList<Equipo>();

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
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

        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();

        field.setReadOnly(true);
        field.setValue(String.valueOf(fichaId));
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel("");
        field.setWidth("min-content");
        // field.setHeight("30px");
        field.getStyle().setBackgroundColor("#d2b4de");
        field.getStyle().setFontSize("18px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        inicializarComponentes();
        getContent().add(tituloEquipoHorizontal, eGrid);
        // agregar componentes
        actualizarGridEQ();

    }

    private void inicializarComponentes() {
        tituloEquipoHorizontal = new HorizontalLayout();
        tituloEquipoH3 = new H3("Agregar Equipo ");
        newEquipoButton = new Button("");
        newEquipoButton.setIcon(VaadinIcon.PLUS.create());

        tituloEquipoHorizontal.add(tituloEquipoH3, newEquipoButton);

        newEquipoDialog = new Dialog("Agregar Equipo");
        newEquipoDialog.setWidth("26%");

        List<Localidad> listLocalidades;
        listLocalidades = localidadService.traerTodas();
        equipoLocalidadComboBox = new ComboBox<Localidad>("Localidad"); // es el de residencia
        equipoLocalidadComboBox.setItems(listLocalidades);
        equipoLocalidadComboBox.setItemLabelGenerator(Localidad::getLocalidad);

        nombreEquipoTextField = new TextField("Nombre Equipo");
        nombreEquipoTextField.setWidthFull();
        mailEquipoTextField = new EmailField("E-Mail Equipo");
        mailEquipoTextField.setWidthFull();

        blankComponents();

        agregarEquipoButton = new Button("Agregar");
        cancelarAgregarEquipoButton = new Button("Cancelar");
        cancelarAgregarEquipoButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        newEquipoButton.addClickListener(e -> {
            blankComponents();
            dialogVerticalLayout = new VerticalLayout(nombreEquipoTextField, mailEquipoTextField,
                    equipoLocalidadComboBox);
            newEquipoDialog.removeAll();
            newEquipoDialog.add(dialogVerticalLayout);
            newEquipoDialog.getFooter().add(cancelarAgregarEquipoButton, agregarEquipoButton);
            newEquipoDialog.open();
        });
        agregarEquipoButton.addClickListener(e -> {
            if (nombreEquipoTextField.getValue().isBlank() ||
                    mailEquipoTextField.getValue().isBlank()
             //equipoLocalidadComboBox.getValue().isBlank())
            ) {

                Notification notification = new Notification("Por favor complete todos los campos", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
                notification.open();

            } else {
                equipoService.crearEquipo(nombreEquipoTextField.getValue(),
                        mailEquipoTextField.getValue(),
                        equipoLocalidadComboBox.getValue());

                this.actualizarGridEQ();

                newEquipoDialog.close();
            }

        });
        cancelarAgregarEquipoButton.addClickListener(e -> {
            newEquipoDialog.close();
        });

        // grid
        eGrid = new Grid<Equipo>(Equipo.class);
        eGrid.removeAllColumns();
        eGrid.addColumn(Equipo::getNombreEquipo).setHeader("Nombre Equipo").setWidth("25%");
        eGrid.addColumn(Equipo::getMailEquipo).setHeader("Mail Equipo").setWidth("20%");
        eGrid.addColumn(equipo -> equipo.getLocalidad().getLocalidad()).setHeader("Localidad");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // if (Equipo::getFechaBaja != null ) {
        // eGrid.addColumn(equipo ->
        // equipo.getFechaBaja().format(formatter)).setHeader("Fecha Baja");
        // }
        // grid.addColumn(beneficio ->
        // beneficio.getFechaInicioCobro().format(formatter)).setHeader("Fecha inicio
        // cobro");
        eGrid.addColumn(equipo -> equipo.getFechaBaja()).setHeader("Fecha Baja");
        eGrid.addComponentColumn(item -> {
            Button buttonEdit = new Button(new Icon(VaadinIcon.EDIT));
            buttonEdit.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            buttonEdit.addClickListener(e -> {
                showEditEQDialog(item);

            });
            Button removeEquipo = new Button(new Icon(VaadinIcon.TRASH));
            // removeEquipo.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
            removeEquipo.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            removeEquipo.getElement().setAttribute("title", "Baja de Equipo");// cartelito de ayuda
            if (item.getFechaBaja() != null) {
                removeEquipo.setEnabled(false);
            }
            removeEquipo.addClickListener(c -> {
                equipoService.borrar(item);
                actualizarGridEQ();
            });
            Button agregarIntButton = new Button(new Icon(VaadinIcon.PLUS));
            agregarIntButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            agregarIntButton.getElement().setAttribute("title", "Agregar Integrante");// cartelito de ayuda
            agregarIntButton.addClickListener(e -> {
                openAgregarIntegranteDialog(item);
            });
            if (item.getFechaBaja() != null) {
                buttonEdit.setEnabled(false);
                removeEquipo.setEnabled(false);
                agregarIntButton.setEnabled(false);
            }

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(buttonEdit, removeEquipo, agregarIntButton);
            return buttonLayout;
            // });
        });

    }

    private void blankComponents() {
        nombreEquipoTextField.setValue("");
        mailEquipoTextField.setValue("");
        // equipoLocalidadComboBox.setValue(null);

    }

    private void actualizarGridEQ() {
        this.listEquipos = equipoService.traerTodos();
        eGrid.setItems(listEquipos);
    }

    private void showEditEQDialog(Equipo EQ) {
        blankComponents();
        Dialog editEquipoDialog = new Dialog("Actualizar datos Equipo");
        VerticalLayout editDialogVerticalLayout;
        nombreEquipoTextField.setValue(EQ.getNombreEquipo());
        mailEquipoTextField.setValue(EQ.getMailEquipo());
        equipoLocalidadComboBox.setValue(EQ.getLocalidad());

        Button editEquipoButton = new Button("Actualizar");
        Button cancelarEditEquipoButton = new Button("Cancelar");
        editEquipoButton.addClickListener(e -> {
            EQ.setNombreEquipo(nombreEquipoTextField.getValue());
            EQ.setMailEquipo(mailEquipoTextField.getValue());
            EQ.setLocalidadLocalidad(equipoLocalidadComboBox.getValue());

            equipoService.actualizarEQ(EQ);
            editEquipoDialog.close();
            actualizarGridEQ();
        });
        cancelarEditEquipoButton.addClickListener(e -> {
            editEquipoDialog.close();
        });
        editEquipoDialog.setWidth("26%");
        editDialogVerticalLayout = new VerticalLayout(nombreEquipoTextField, mailEquipoTextField,
                equipoLocalidadComboBox);
        editEquipoDialog.add(editDialogVerticalLayout);
        editEquipoDialog.getFooter().add(cancelarEditEquipoButton, editEquipoButton);
        editEquipoDialog.open();
    }

    private void openAgregarIntegranteDialog(Equipo equipo) {
        newIntegranteEquipoDialog = new Dialog("Agregar integrante a Equipo");
        newIntegranteEquipoDialog.open();
        newIntegranteEquipoDialog.setCloseOnOutsideClick(false);
        newIntegranteEquipoDialog.setCloseOnEsc(false);
        newIntegranteEquipoDialog.setWidth("700px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        List<Equipo> listEquipos;
        listEquipos = equipoService.traerTodos();
        ComboBox<Equipo> equiposComboBox = new ComboBox<>("Equipo");
        equiposComboBox.setItems(listEquipos);
        equiposComboBox.setItemLabelGenerator(Equipo::getNombreEquipo);
        equiposComboBox.setValue(equipo);
        equiposComboBox.setWidth("100%");
        equiposComboBox.setEnabled(false);

        nombreIntegranteTextField = new TextField("Apellido y Nombre integrante");
        nombreIntegranteTextField.setWidth("100%");

        List<User> listUsers;
        listUsers = userService.traerTodos();
        userComboBox = new ComboBox<User>("Asociar Usuario"); // usuario del sistema
        userComboBox.setItems(listUsers);
        userComboBox.setItemLabelGenerator(User::getName);

        dialogLayout.add(equiposComboBox, nombreIntegranteTextField, userComboBox);

        agregarIntegranteButton = new Button("Agregar");
        agregarIntegranteButton.addClickListener(e -> {
            if (nombreIntegranteTextField.getValue().isBlank()) {
                Notification notification = new Notification("Por favor complete datos del integrante.", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
                notification.open();

            } else {

                integranteEquipoService.crearIntegranteEquipo(nombreIntegranteTextField.getValue(),
                        equiposComboBox.getValue(),
                        userComboBox.getValue());

                // this.actualizarGridEQ();
                newIntegranteEquipoDialog.close();

            }

        });
        // Botón de cancelar
        Button cancelButton = new Button("Cerrar", event -> newIntegranteEquipoDialog.close());
        // Agregar el botón a un diseño horizontal
        HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton, agregarIntegranteButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        newIntegranteEquipoDialog.add(dialogLayout, buttonLayout);

    }
}