package ar.gov.santafe.miydh.smgyd.views.equipo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.vaadin.flow.component.Composite;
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
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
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

    private List<Equipo> listaEquipos;
    private Grid<Equipo> grid;
    private Button equipoNuevoB;
    private Div hint;
    private TextField nombreEquipo;
    private TextField mailEquipo;
    private ComboBox<Localidad> comboBoxLocalidad;
    private Equipo equipoView;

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
        hint.setText("No se han agregado beneficios");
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

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        

        H3 titulo = new H3("Equipo nuevo");

        nombreEquipo = new TextField("Nombre del Equipo");
        mailEquipo = new TextField("Mail del Equipo");

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);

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

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Editar Equipo");

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setValue(nEquipo.getNombreEquipo());

        mailEquipo = new TextField("Mail del Equipo");
        mailEquipo.setValue(nEquipo.getMailEquipo());

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
        comboBoxLocalidad.setValue(nEquipo.getLocalidad());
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

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialogLayout.setWidthFull(); // Ajustar el layout al ancho completo

        H3 titulo = new H3("Dar baja Equipo");

        nombreEquipo = new TextField("Nombre del Equipo");
        nombreEquipo.setValue(nEquipo.getNombreEquipo());
        nombreEquipo.setEnabled(false); // los desabilito para que no puedan cambiar solo la fecha de baja

        mailEquipo = new TextField("Mail del Equipo");
        mailEquipo.setValue(nEquipo.getMailEquipo());
        mailEquipo.setEnabled(false);

        List<Localidad> listLocalidades = localidadService.traerTodas();
        comboBoxLocalidad = new ComboBox<>("Localidad del Equipo");
        comboBoxLocalidad.setItems(listLocalidades);
        comboBoxLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
        comboBoxLocalidad.setValue(nEquipo.getLocalidad());
        comboBoxLocalidad.setEnabled(false);
        
        DatePicker fechaBajaPicker = new DatePicker("Fecha baja de Equipo");
        fechaBajaPicker.setValue(LocalDate.now());
        
        dialogLayout.add(titulo, nombreEquipo, mailEquipo, comboBoxLocalidad,fechaBajaPicker);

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

            buttonsLayout.add(editButton,deleteButton);
            if (item.getFechaBaja() != null) {
                editButton.setEnabled(false);
                deleteButton.setEnabled(false);
            }
            return buttonsLayout;
        }).setHeader("Acciones");

        refrescarGrid();
    }
}
