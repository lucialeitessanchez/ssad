package ar.gov.santafe.miydh.smgyd.views.equipo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.antlr.v4.runtime.misc.EqualityComparator;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("Equipo")
@Route(value = "equipo", layout = MainLayout.class)
@RolesAllowed("USER")
public class EquipoView extends Composite<VerticalLayout> {

    private final EquipoService equipoService;
    private final IntegranteEquipoService integranteEquipoService;
    private final FichaService fichaService;
    private final LocalidadService localidadService;
    private final UserService userService;

    private Dialog dialogVisualizacion;
    private Dialog dialogIntegranteEdit;
    private List<Equipo> listaEquipos;
    private Grid<Equipo> grid;
    private List<IntegranteEquipo> listaIntegrantes;
    private Grid<IntegranteEquipo> integrantesGrid;
    private Button equipoNuevoB;
    private Div hint;
    private TextField nombreEquipo;
    private TextField mailEquipo;
    private ComboBox<Localidad> comboBoxLocalidad;
    private ComboBox<Equipo> comboBoxEquipo;
    private ComboBox<Equipo> comboBoxEquipoOLD;
    private Equipo equipoView;
    private ComboBox<User> userComboBox;
    private Button retryButton;
    private Button closeButton;
    private Notification notificationAlerta;

    public EquipoView(UserService userS, EquipoService equipoServiceS, IntegranteEquipoService integranteEquipoS,
            FichaService fichaServiceS, LocalidadService localidadServiceS) {
        this.equipoService = equipoServiceS;
        this.integranteEquipoService = integranteEquipoS;
        this.fichaService = fichaServiceS;
        this.localidadService = localidadServiceS;
        this.userService = userS;

        inicializarComponentes();
    }

    private void inicializarComponentes() {

        equipoNuevoB = new Button("Agregar nuevo Equipo");
        hint = new Div();
        hint.setText("No se han agregado Equipo");
        hint.getStyle().set("padding", "var(--lumo-size-l)")
                .set("text-align", "center").set("font-style", "italic")
                .set("color", "var(--lumo-contrast-70pct)");
        hint.setVisible(true);

        equipoNuevoB.addClickListener(e -> abrirDialogoCrear());

        configurarGrid();
        getContent().add(equipoNuevoB, grid, hint);
        refrescarGrid();
    }

    private void abrirDialogoCrear() {
        Equipo nEquipo = new Equipo();
        Dialog dialogo = new Dialog();
        dialogo.setCloseOnOutsideClick(false);
        dialogo.setCloseOnEsc(false);
        dialogo.setWidth("400px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        H3 titulo = new H3("Equipo nuevo");
        titulo.setWidthFull();

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setWidthFull();

        mailEquipo = new TextField("Mail del Equipo");
        mailEquipo.setWidthFull();

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
        comboBoxLocalidad.setWidthFull();

        dialogLayout.add(titulo, nombreEquipo, mailEquipo, comboBoxLocalidad);

        Button saveButton = new Button("Guardar", event -> {
            nEquipo.setNombreEquipo(nombreEquipo.getValue());
            nEquipo.setMailEquipo(mailEquipo.getValue());
            nEquipo.setLocalidadLocalidad(comboBoxLocalidad.getValue());

            equipoService.crearEquipo(nEquipo);
            refrescarGrid();

            dialogo.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancelar", event -> dialogo.close());

        HorizontalLayout buttonsLayout = new HorizontalLayout(saveButton, cancelButton); // Layout para botones

        dialogLayout.add(buttonsLayout);

        dialogo.add(dialogLayout);
        dialogo.open();
    }

    private void openEditDialog(Equipo nEquipo) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);
        dialog.setWidth("400px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Editar Equipo");
        titulo.setWidthFull();

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setValue(nEquipo.getNombreEquipo());
        nombreEquipo.setWidthFull();

        mailEquipo = new TextField("Mail del Equipo");
        mailEquipo.setValue(nEquipo.getMailEquipo());
        mailEquipo.setWidthFull();

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
        comboBoxLocalidad.setValue(nEquipo.getLocalidad());
        comboBoxLocalidad.setWidthFull();

        dialogLayout.add(titulo, nombreEquipo, mailEquipo, comboBoxLocalidad);

        Button saveButton = new Button("Guardar", event -> {
            equipoView = nEquipo;
            equipoView.setNombreEquipo(nombreEquipo.getValue());
            equipoView.setMailEquipo(mailEquipo.getValue());
            equipoView.setLocalidadLocalidad(comboBoxLocalidad.getValue());

            equipoService.crearEquipo(equipoView);
            refrescarGrid();

            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancelar", event -> dialog.close());

        HorizontalLayout buttonsLayout = new HorizontalLayout(saveButton, cancelButton); // Layout para botones

        dialogLayout.add(buttonsLayout);

        dialog.add(dialogLayout);
        dialog.open();
    }

    private void openDeleteDialog(Equipo nEquipo) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);
        dialog.setWidth("500px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Dar baja Equipo");
        titulo.setWidthFull();

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setValue(nEquipo.getNombreEquipo());
        nombreEquipo.setEnabled(false); // los desabilito para que no puedan cambiar solo la fecha de baja
        nombreEquipo.setWidthFull();

        mailEquipo = new TextField("Mail del Equipo");
        mailEquipo.setValue(nEquipo.getMailEquipo());
        mailEquipo.setEnabled(false);
        mailEquipo.setWidthFull();

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
        comboBoxLocalidad.setValue(nEquipo.getLocalidad());
        comboBoxLocalidad.setEnabled(false);
        comboBoxLocalidad.setWidthFull();

        DatePicker fechaBajaPicker = new DatePicker("Fecha baja de Equipo");
        fechaBajaPicker.setValue(LocalDate.now());

        dialogLayout.add(titulo, nombreEquipo, mailEquipo, comboBoxLocalidad, fechaBajaPicker);

        Button saveButton = new Button("Guardar", event -> {
            equipoView = nEquipo;
            equipoView.setNombreEquipo(nombreEquipo.getValue());
            equipoView.setMailEquipo(mailEquipo.getValue());
            equipoView.setLocalidadLocalidad(comboBoxLocalidad.getValue());

            LocalDate fechaBaja = fechaBajaPicker.getValue();
            equipoView.setFechaBaja(fechaBaja != null ? fechaBaja.atStartOfDay() : null);

            equipoService.crearEquipo(equipoView);
            refrescarGrid();

            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancelar", event -> dialog.close());

        HorizontalLayout buttonsLayout = new HorizontalLayout(saveButton, cancelButton); // Layout para botones

        dialogLayout.add(buttonsLayout);

        dialog.add(dialogLayout);
        dialog.open();
    }

    private void abrirDialogoAgregarIntegrante(Equipo equipo) {
        Dialog dialogo = new Dialog();
        dialogo.setCloseOnOutsideClick(false);
        dialogo.setCloseOnEsc(false);
        dialogo.setWidth("500px");
        IntegranteEquipo nuevoIntegrante = new IntegranteEquipo();

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        H3 titulo = new H3("Agregar Integrante a " + equipo.getNombreEquipo());
        titulo.setWidthFull();

        TextField nombreIntegrante = new TextField("Nombre y Apellido del Integrante");
        nombreIntegrante.setWidthFull();

        DatePicker fechaAltaPicker = new DatePicker("Fecha Alta de Integrante");
        fechaAltaPicker.setValue(LocalDate.now());

        List<User> listUsers;
        listUsers = userService.traerTodos();
        userComboBox = new ComboBox<User>("Asociar Usuario"); // usuario del sistema
        userComboBox.setItems(listUsers);
        userComboBox.setItemLabelGenerator(User::getName);
        userComboBox.setWidthFull();

        Button saveButton = new Button("Guardar", event -> {

            nuevoIntegrante.setNombres(nombreIntegrante.getValue());
            nuevoIntegrante.setEquipoEquipo(equipo);
            nuevoIntegrante.setIntegranteEquipoIntegranteEquipoUsuarios(userComboBox.getValue());

            LocalDate fechaAlta = fechaAltaPicker.getValue();
            nuevoIntegrante.setFechaAlta(fechaAlta != null ? fechaAlta.atStartOfDay() : null); // se agrega esto porque
                                                                                               // la fecha es datetime
            integranteEquipoService.crearIntegranteEquipo(nuevoIntegrante);
            // refrescarGrid();

            dialogo.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancelar", event -> dialogo.close());

        HorizontalLayout buttonsLayout = new HorizontalLayout(saveButton, cancelButton);
        buttonsLayout.setWidth("100%");
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);

        dialogLayout.add(titulo, nombreIntegrante, fechaAltaPicker, userComboBox, buttonsLayout);

        dialogo.add(dialogLayout);
        dialogo.open();
    }

    private void openViewDialog(Equipo equipo) { // visualizar integrantes
        dialogVisualizacion = new Dialog();
        dialogVisualizacion.setCloseOnOutsideClick(false);
        dialogVisualizacion.setCloseOnEsc(false);
        dialogVisualizacion.setWidth("700px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Visualizar Equipo e integrantes");

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setValue(equipo.getNombreEquipo());
        nombreEquipo.setReadOnly(true);
        nombreEquipo.setWidthFull();

        dialogLayout.add(titulo, nombreEquipo);

        // Añadir la grilla de integrantes del equipo
        // Grid<IntegranteEquipo> integrantesGrid = new Grid<>(IntegranteEquipo.class,
        // false);
        integrantesGrid = new Grid<>(IntegranteEquipo.class, false);
        integrantesGrid.addColumn(integrante -> integrante.getNombres()).setHeader("Integrantes");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        integrantesGrid.addColumn(
                integrante -> integrante.getFechaBaja() != null ? integrante.getFechaBaja().format(formatter) : "")
                .setHeader("Fecha baja");

        integrantesGrid.addComponentColumn(item -> {
            HorizontalLayout buttonsLayout = new HorizontalLayout();
            Button editIntegrante = new Button(new Icon(VaadinIcon.PENCIL));
            editIntegrante.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SMALL);
            editIntegrante.getElement().setAttribute("title", "Editar integrante");
            editIntegrante.addClickListener(e -> dialogEditarIntegrante(item));

            Button deleteIntegrante = new Button(new Icon(VaadinIcon.TRASH));
            deleteIntegrante.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SMALL);
            deleteIntegrante.getElement().setAttribute("title", "Dar Baja integrante");

            // guardo el equipo ante de borrar el integrante para poder actualizar la grilla
            listaEquipos = equipoService.traerTodos();
            comboBoxEquipoOLD = new ComboBox<>("Equipo");

            comboBoxEquipoOLD.setItems(listaEquipos);
            comboBoxEquipoOLD.setItemLabelGenerator(Equipo::getNombreEquipo);
            comboBoxEquipoOLD.setValue(item.getEquipoEquipo());

            deleteIntegrante.addClickListener(e -> {
                notificationAlerta = new Notification("Se dara de baja", 0, Position.TOP_CENTER);
                notificationAlerta.addThemeVariants(NotificationVariant.LUMO_WARNING);

                // this is the default, 0 or negative means the Notificaiton
                // is not closed automatically
                // notificationAlerta.setDuration(0);

                // Now we can compose the content from components
                // retryButton = new Button("Si");
                //closeButton = new Button("No");
                retryButton = new RetryButton(item, equipo);
                 closeButton = new CloseButton();
             
                var layout = new HorizontalLayout(new Text("Se dará de baja el INTEGRANTE. Continuar?"), retryButton,
                        closeButton);
                notificationAlerta.add(layout);

                notificationAlerta.open();

                // integranteEquipoService.borrar(item);
                // refrescarIntegrantesGrid(equipo);
            }); // que le abra y le pida la

            buttonsLayout.add(editIntegrante, deleteIntegrante);
            return buttonsLayout;
        }).setHeader("Acciones");

        integrantesGrid.setItems(integranteEquipoService.traerPorEquipo(equipo));
        integrantesGrid.setHeight("230px");
        integrantesGrid.setWidth("650px");
        dialogLayout.add(integrantesGrid);

        HorizontalLayout renglon8 = new HorizontalLayout();
        Button closeButton = new Button("Cerrar", event -> dialogVisualizacion.close());
        closeButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

        // Button actualizarGridButton = new Button("act", event ->
        // refrescarIntegrantesGrid(equipo));
        // Button actualizarGridButton = new Button(new Icon(VaadinIcon.ARROWS_CROSS),
        // event -> refrescarIntegrantesGrid(equipo));
        // actualizarGridButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

        renglon8.setWidth("100%");
        renglon8.setJustifyContentMode(JustifyContentMode.END);
        renglon8.add(closeButton);

        dialogLayout.add(renglon8);

        dialogVisualizacion.add(dialogLayout);
        dialogVisualizacion.open();
    }

    private void refrescarGrid() {
        listaEquipos = equipoService.traerTodos();
        if (listaEquipos.isEmpty()) {
            grid.setVisible(false);
            hint.setVisible(true);
        } else {
            grid.setVisible(true);
            hint.setVisible(false);
            grid.setItems(listaEquipos);
        }
    }

    private void configurarGrid() {
        grid = new Grid<>(Equipo.class, false);
        grid.addColumn(Equipo::getNombreEquipo).setHeader("Nombre Equipo");
        grid.addColumn(Equipo::getMailEquipo).setHeader("Mail Equipo");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        grid.addColumn(equipo -> equipo.getFechaBaja() != null ? equipo.getFechaBaja().format(formatter) : "")
                .setHeader("Fecha baja Equipo");

        grid.addComponentColumn(item -> {
            HorizontalLayout buttonsLayout = new HorizontalLayout();
            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            editButton.getElement().setAttribute("title", "Editar equipo");
            editButton.addClickListener(e -> openEditDialog(item));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.getElement().setAttribute("title", "Baja de Equipo");// cartelito de ayuda
            deleteButton.addClickListener(e -> openDeleteDialog(item)); // que le abra y le pida la fecha de baja

            Button addIntegranteButton = new Button(new Icon(VaadinIcon.USER));
            addIntegranteButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            addIntegranteButton.getElement().setAttribute("title", "Agregar Integrante");
            addIntegranteButton.addClickListener(e -> abrirDialogoAgregarIntegrante(item));

            Button viewButton = new Button(new Icon(VaadinIcon.EYE));
            viewButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            viewButton.getElement().setAttribute("title", "Ver integrantes del Equipo");
            viewButton.addClickListener(event -> openViewDialog(item));
            viewButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

            buttonsLayout.add(editButton, deleteButton, addIntegranteButton, viewButton);
            if (item.getFechaBaja() != null) {
                editButton.setEnabled(false);
                deleteButton.setEnabled(false);
                addIntegranteButton.setEnabled(false);
                viewButton.setEnabled(false);
            }
            return buttonsLayout;
        }).setHeader("Acciones");

        refrescarGrid();
    }

    private void dialogEditarIntegrante(IntegranteEquipo integrante) {
        dialogIntegranteEdit = new Dialog();
        dialogIntegranteEdit.setCloseOnOutsideClick(false);
        dialogIntegranteEdit.setCloseOnEsc(false);
        dialogIntegranteEdit.setWidth("400px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Editar Integrante Equipo");
        titulo.setWidthFull();

        listaEquipos = equipoService.traerTodos();
        comboBoxEquipo = new ComboBox<>("Equipo");
        comboBoxEquipo.setItems(listaEquipos);
        comboBoxEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboBoxEquipo.setValue(integrante.getEquipoEquipo());
        comboBoxEquipo.setWidthFull();

        comboBoxEquipoOLD = new ComboBox<>("Equipo");
        comboBoxEquipoOLD.setItems(listaEquipos);
        comboBoxEquipoOLD.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboBoxEquipoOLD.setValue(integrante.getEquipoEquipo());

        TextField nombreIntegrante = new TextField("Nombre y Apellido del Integrante");
        nombreIntegrante.setWidthFull();
        nombreIntegrante.setValue(integrante.getNombres());
        dialogLayout.add(titulo, comboBoxEquipo, nombreIntegrante);

        Button saveButton = new Button("Guardar", event -> {

            integrante.setNombres(nombreIntegrante.getValue());
            integrante.setEquipoEquipo(comboBoxEquipo.getValue());

            integranteEquipoService.crearIntegranteEquipo(integrante);
            refrescarIntegrantesGrid(comboBoxEquipoOLD.getValue());
            dialogIntegranteEdit.close();

        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancelar", event -> dialogIntegranteEdit.close());

        HorizontalLayout buttonsLayout = new HorizontalLayout(saveButton, cancelButton); // Layout para botones
        buttonsLayout.setWidth("100%");
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        dialogLayout.add(buttonsLayout);

        dialogIntegranteEdit.add(dialogLayout);
        dialogIntegranteEdit.open();
    }

    private void refrescarIntegrantesGrid(Equipo oldEquipo) {
        // integrantesGrid = new Grid<>(IntegranteEquipo.class, false);
        listaIntegrantes = integranteEquipoService.traerPorEquipo(oldEquipo);

        if (listaIntegrantes.isEmpty()) {
            integrantesGrid.setVisible(false);
            hint.setVisible(true);
        } else {
            integrantesGrid.setItems(listaIntegrantes);
        }

    }

    public class RetryButton extends Button {
        public RetryButton(IntegranteEquipo item, Equipo equipo) {
            super("SI");
            addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            getElement().getStyle().set("margin-left",
                    "var(--lumo-space-xl)");
            addClickListener(e -> {
                integranteEquipoService.borrar(item);
                refrescarIntegrantesGrid(equipo);
                findAncestor(Notification.class).close();
            });
        }
    }
    public class CloseButton extends Button {
        public CloseButton() {
            super("NO");
            addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            setAriaLabel("No");
            addClickListener(e -> findAncestor(Notification.class).close());
        }
    }
}
