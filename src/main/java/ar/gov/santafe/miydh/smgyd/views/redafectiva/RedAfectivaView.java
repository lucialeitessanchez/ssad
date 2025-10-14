package ar.gov.santafe.miydh.smgyd.views.redafectiva;

import ar.gov.santafe.miydh.smgyd.data.RedAfectiva;
import ar.gov.santafe.miydh.smgyd.services.RedAfectivaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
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
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Red Afectiva")
@Route(value = "red_afectiva", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
public class RedAfectivaView extends Composite<VerticalLayout> {
    private final RedAfectivaService ras;

    private List<RedAfectiva> listRA;

    // componentes
    private Span ventana;
    private Grid<RedAfectiva> raGrid;

    private HorizontalLayout tituloRedAfectivaHorizontal;
    private H3 tituloRedAfectivaH3;
    private Button newRedAfectivaButton;

    private Dialog newRedAfectivaDialog;
    private VerticalLayout dialogVerticalLayout;
    private TextField nombresRedAfectivaTextField, datosContactoRedAfectivaTextField, observacionRedAfectivaTextField;
    private ComboBox<String> tipoRedAfectivaComboBox, relacionRedAfectivo;
    private Button agregarRedAfectivaButton;
    private Button cancelarAgregarRedAfectivaButton;

    // atributos de sesión
    private Integer fichaId;
    private LocalDate fechafallecido;
    // private Boolean fichaEditable;

    public RedAfectivaView(RedAfectivaService redAfectivaService) {
        this.ras = redAfectivaService;
        listRA = new ArrayList<RedAfectiva>();

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            // fichaEditable = (boolean)
            // VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            // fichaEditable=false;
            ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText(
                    "Asegúrate de elegir una en la pestaña de ''Fichas''");

            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        HorizontalLayout horiz1 = new HorizontalLayout();
        H5 fichaH5 = new H5("Ficha número: ");
        TextField fichaTextField = new TextField();
        fichaTextField.getStyle().setBackgroundColor("#d2b4de"); // color
        fichaTextField.setReadOnly(true); // reborde
        horiz1.add(fichaH5, fichaTextField);
        horiz1.setWidthFull();
        fichaTextField.setValue(String.valueOf(fichaId));
        getContent().setFlexGrow(1.0, horiz1);
        horiz1.addClassName(Gap.MEDIUM);

// layout contenedor (vertical) para poner debajo el msj
        VerticalLayout contFicha = new VerticalLayout();
        contFicha.setPadding(false);
        contFicha.setSpacing(false);
        contFicha.setWidthFull();
        contFicha.add(horiz1);
        horiz1.setAlignItems(Alignment.CENTER);
        horiz1.setJustifyContentMode(JustifyContentMode.END);
 
            if (fechafallecido != null) {
                Span fallecidaSpan = new Span("*Persona fallecida");
                fallecidaSpan.getStyle().set("color", "red");
                contFicha.setHorizontalComponentAlignment(FlexComponent.Alignment.END, fallecidaSpan);
                contFicha.add(fallecidaSpan);
            }

            getContent().add(contFicha);
            getContent().setFlexGrow(1.0, contFicha);

        inicializarComponentes();
        getContent().add(tituloRedAfectivaHorizontal, raGrid);
        // agregar componentes
        actualizarGridRA();
    }

    private void blankComponents() {
        tipoRedAfectivaComboBox.setValue("Persona");
        relacionRedAfectivo.setValue("");
        nombresRedAfectivaTextField.setValue("");
        datosContactoRedAfectivaTextField.setValue("");
        observacionRedAfectivaTextField.setValue("");

    }

    private void inicializarComponentes() {
        tituloRedAfectivaHorizontal = new HorizontalLayout();
        tituloRedAfectivaH3 = new H3("Agregar a la Red afectiva ");
        newRedAfectivaButton = new Button("");
        newRedAfectivaButton.setIcon(VaadinIcon.PLUS.create());

        tituloRedAfectivaHorizontal.add(tituloRedAfectivaH3, newRedAfectivaButton);

        newRedAfectivaDialog = new Dialog("Agregar a la Red Afectiva");
        newRedAfectivaDialog.setWidth("26%");

        tipoRedAfectivaComboBox = new ComboBox<String>("Tipo de afecto");
        tipoRedAfectivaComboBox.setItems(List.of("Persona", "Institución"));
        tipoRedAfectivaComboBox.setAllowCustomValue(true);
        tipoRedAfectivaComboBox.setWidthFull();

        relacionRedAfectivo = new ComboBox<String>("Relación con la persona");
        relacionRedAfectivo.setItems(List.of("Amiga/o/ue", "Familiar", "Vecina/o/e","Pareja"));
        relacionRedAfectivo.setAllowCustomValue(true);
        relacionRedAfectivo.setWidthFull();

        nombresRedAfectivaTextField = new TextField("Nombres y Apellidos de la persona");
        nombresRedAfectivaTextField.setWidthFull();
        datosContactoRedAfectivaTextField = new TextField("Datos de contacto");
        datosContactoRedAfectivaTextField.setWidthFull();
        observacionRedAfectivaTextField = new TextField("Observaciones");
        observacionRedAfectivaTextField.setWidthFull();

        blankComponents();

        agregarRedAfectivaButton = new Button("Agregar");
        cancelarAgregarRedAfectivaButton = new Button("Cancelar");
        cancelarAgregarRedAfectivaButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        newRedAfectivaButton.addClickListener(e -> {
            blankComponents();
            dialogVerticalLayout = new VerticalLayout(tipoRedAfectivaComboBox, relacionRedAfectivo,
                    nombresRedAfectivaTextField, datosContactoRedAfectivaTextField, observacionRedAfectivaTextField);
            newRedAfectivaDialog.removeAll();
            newRedAfectivaDialog.add(dialogVerticalLayout);
            newRedAfectivaDialog.getFooter().add(cancelarAgregarRedAfectivaButton, agregarRedAfectivaButton);
            newRedAfectivaDialog.open();
        });
        agregarRedAfectivaButton.addClickListener(e -> {
            if (tipoRedAfectivaComboBox.getValue().isBlank() ||
                    relacionRedAfectivo.getValue().isBlank() ||
                    nombresRedAfectivaTextField.getValue().isBlank()) {
                Notification.show("Por favor complete todos los campos");
            } else {
                ras.crearReadAfectiva(fichaId,
                        tipoRedAfectivaComboBox.getValue(),
                        relacionRedAfectivo.getValue(),
                        nombresRedAfectivaTextField.getValue(),
                        datosContactoRedAfectivaTextField.getValue(),
                        observacionRedAfectivaTextField.getValue());
                this.actualizarGridRA();

                newRedAfectivaDialog.close();
            }

        });
        cancelarAgregarRedAfectivaButton.addClickListener(e -> {
            newRedAfectivaDialog.close();
        });
        tipoRedAfectivaComboBox.addValueChangeListener(e -> {
            if (tipoRedAfectivaComboBox.getValue().equals("Persona")) {
                relacionRedAfectivo.setVisible(true);
                nombresRedAfectivaTextField.setLabel("Nombres y Apellidos de la persona");
            } else {
                relacionRedAfectivo.setVisible(false);
                relacionRedAfectivo.setValue("- - - -");
                nombresRedAfectivaTextField.setLabel("Nombre de la institución");
            }
        });

        // grid
        raGrid = new Grid<RedAfectiva>(RedAfectiva.class);
        raGrid.removeAllColumns();
        raGrid.addColumn(RedAfectiva::getTipoRed).setHeader("Tipo de relación").setWidth("8px");
        raGrid.addColumn(RedAfectiva::getRelacion).setHeader("Relación");
        raGrid.addColumn(RedAfectiva::getNombres).setHeader("Nombre");
        raGrid.addColumn(RedAfectiva::getDatosContacto).setHeader("Datos de contacto");
        raGrid.addColumn(RedAfectiva::getObservaciones).setHeader("Observaciones");

        raGrid.addComponentColumn(item -> {
            Button buttonEdit = new Button("");
            buttonEdit.setIcon(VaadinIcon.PENCIL.create());
            buttonEdit.addClickListener(e -> {
                showEditRADialog(item);
            });
            Button removeConviviente = new Button("Desasociar");
            removeConviviente.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
            removeConviviente.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            removeConviviente.addClickListener(c -> {
                ras.borrar(item);
                actualizarGridRA();
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(buttonEdit, removeConviviente);
            return buttonLayout;
        });

    }

    private void showEditRADialog(RedAfectiva aRA) {
        blankComponents();
        Dialog editRedAfectivaDialog = new Dialog("Actualizar datos Red Afectiva");
        VerticalLayout editDialogVerticalLayout;
        nombresRedAfectivaTextField.setValue(aRA.getNombres());
        datosContactoRedAfectivaTextField.setValue(aRA.getDatosContacto());
        observacionRedAfectivaTextField.setValue(aRA.getObservaciones());
        tipoRedAfectivaComboBox.setValue(aRA.getTipoRed());
        relacionRedAfectivo.setValue(aRA.getRelacion());

        Button editRedAfectivaButton = new Button("Actualizar");
        Button cancelarEditRedAfectivaButton = new Button("Cancelar");
        editRedAfectivaButton.addClickListener(e -> {
            aRA.setTipoRed(tipoRedAfectivaComboBox.getValue());
            aRA.setRelacion(relacionRedAfectivo.getValue());
            aRA.setNombres(nombresRedAfectivaTextField.getValue());
            aRA.setDatosContacto(datosContactoRedAfectivaTextField.getValue());
            aRA.setObservaciones(observacionRedAfectivaTextField.getValue());
            if (tipoRedAfectivaComboBox.getValue().equals("Institución")) {
                aRA.setRelacion("- - - -");
            }
            ras.actualizarRA(aRA);
            editRedAfectivaDialog.close();
            actualizarGridRA();
        });
        cancelarEditRedAfectivaButton.addClickListener(e -> {
            editRedAfectivaDialog.close();
        });
        editRedAfectivaDialog.setWidth("26%");
        editDialogVerticalLayout = new VerticalLayout(tipoRedAfectivaComboBox, relacionRedAfectivo,
                nombresRedAfectivaTextField, datosContactoRedAfectivaTextField, observacionRedAfectivaTextField);
        editRedAfectivaDialog.add(editDialogVerticalLayout);
        editRedAfectivaDialog.getFooter().add(cancelarEditRedAfectivaButton, editRedAfectivaButton);
        editRedAfectivaDialog.open();
    }

    private void actualizarGridRA() {
        this.listRA = ras.obtenerPorIdFicha(fichaId);
        raGrid.setItems(listRA);
    }
}
