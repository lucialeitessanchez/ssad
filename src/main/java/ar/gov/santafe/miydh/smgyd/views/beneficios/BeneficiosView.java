package ar.gov.santafe.miydh.smgyd.views.beneficios;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Beneficios")
@Route(value = "beneficios", layout = MainLayout.class)
@RolesAllowed("USER")
public class BeneficiosView extends Composite<VerticalLayout> {

    private final NomencladoraService nomencladoraService;
    private final BeneficioService beneficioService;
    private final FichaService fichaService;

    private Integer fichaId;
    private Boolean fichaEditable;

    private Span ventana;
    private ComboBox<Nomencladora> comboBoxTipoBeneficio = new ComboBox<>("Tipo Beneficio");
    private ComboBox<String> comboBoxBeneficio = new ComboBox<>("Beneficio");
    private DatePicker fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
    private TextField obsSantaFeMas;
    private NumberField nroExpte5110;
    private TextField observaciones;
    private Button actualizarButton = new Button("Agregar beneficio");
    private Div hint;
    private Beneficio beneficiosView;

    private List<Beneficio> listaBeneficios = new ArrayList<>();
    private Grid<Beneficio> grid;

    @Autowired
    public BeneficiosView(BeneficioService beneficioS, FichaService fichaS, NomencladoraService nomencladoraS) {
        beneficioService = beneficioS;
        fichaService = fichaS;
        nomencladoraService = nomencladoraS;
        
        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
    
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            ventana = new Span();
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            RouterLink link = new RouterLink("Ir a Fichas", FichasView.class);
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> UI.getCurrent().navigate(FichasView.class));
            dialog.open();
        }
        
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    
        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        field.setEnabled(false);
        field.setValue(String.valueOf(fichaId));
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel(".");
        field.setWidth("min-content");
        field.setHeight("30px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);
    
        obsSantaFeMas = new TextField("Observaciones SantaFeMas");
        nroExpte5110 = new NumberField("Número de Expediente 5110");
        fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
        observaciones = new TextField("Observaciones");
        comboBoxTipoBeneficio.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        comboBoxTipoBeneficio.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxBeneficio.setItems("SI", "NO", "EN TRAMITE");
        actualizarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        FormLayout formLayout = new FormLayout();


        formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, fechaInicioCobro,observaciones);

        comboBoxTipoBeneficio.addValueChangeListener(event -> {
            Nomencladora tipoIngresoSeleccionado = event.getValue();
            formLayout.removeAll(); // Limpiar el formulario antes de agregar campos
            // Mostrar los campos comunes a todos los tipos de beneficio
            formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, observaciones);

             // Mostrar campos específicos según el tipo de beneficio seleccionado
                if (tipoIngresoSeleccionado != null) {
                    String descripcion = tipoIngresoSeleccionado.getDescripcion();
                    switch (descripcion) {
                        case "SANTA FE+":
                            formLayout.add(obsSantaFeMas, fechaInicioCobro);
                            comboBoxBeneficio.addValueChangeListener(event2 -> {
                                String seleccion = event2.getValue();
                                formLayout.removeAll();
                                if (seleccion.equals("SI") || seleccion.equals("EN TRAMITE")) {
                                    formLayout.add(comboBoxTipoBeneficio, obsSantaFeMas,comboBoxBeneficio, fechaInicioCobro, observaciones);
                                } else {
                                    formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, observaciones);
                                }
                            });
                            break;
                        case "LEY 5110":
                            formLayout.add(nroExpte5110, fechaInicioCobro);
                            comboBoxBeneficio.addValueChangeListener(event2 -> {
                                String seleccion = event2.getValue();
                                formLayout.removeAll();
                                if (seleccion.equals("SI") || seleccion.equals("EN TRAMITE")) {
                                    formLayout.add(comboBoxTipoBeneficio,comboBoxBeneficio,nroExpte5110, fechaInicioCobro, observaciones);
                                } else {
                                    formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, observaciones);
                                }
                            });
                            break;

                        default:
                        comboBoxBeneficio.addValueChangeListener(event2 -> {
                            String seleccion = event2.getValue();
                            formLayout.removeAll();
                            if (seleccion.equals("SI") || seleccion.equals("EN TRAMITE")) {
                                formLayout.add(comboBoxTipoBeneficio,comboBoxBeneficio, fechaInicioCobro, observaciones);
                            } else {
                                formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, observaciones);
                            }
                        });
                            break;
                    }
                }
            });



        actualizarButton.addClickListener(e -> actualizarBeneficio());
        getContent().add(formLayout,actualizarButton);

        setupGrid(); // Llamada al método setupGrid() durante la inicialización
        refreshGrid();
    }
    


    
        
        private void setupGrid() {
            grid = new Grid<>(Beneficio.class, false);
            grid.setAllRowsVisible(true);
            //rellenar la grid si hay elementos 
            grid.addColumn(beneficio -> beneficio.getTipoBeneficioNomencladora().getDescripcion())
                .setHeader("Tipo Beneficio");
            grid.addColumn(Beneficio::getBeneficioSino).setHeader("Beneficio");
            grid.addColumn(Beneficio::getFechaInicioCobro).setHeader("Fecha Inicio Cobro");
            


            grid.addColumn(new ComponentRenderer<>(item -> {
                HorizontalLayout buttonsLayout = new HorizontalLayout();
                Button editButton = new Button(new Icon(VaadinIcon.EDIT));
                editButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
                editButton.getElement().setAttribute("title", "Editar beneficio");//cartelito de ayuda

                Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
                deleteButton.getElement().setAttribute("title", "Baja de beneficio");//cartelito de ayuda

                editButton.addClickListener(e -> openEditDialog(item));
                deleteButton.addClickListener(e -> openDeleteDialog(item)); //que le abra y le pida la fecha de baja
                    //listaBeneficios.remove(item);
                    buttonsLayout.add(editButton, deleteButton);
                //si tiene fecha de baja el beneficio que desactive el boton de editar
                if(item.getFechaBaja() != null){
                    editButton.setEnabled(false);
                }
                return buttonsLayout;
            })).setHeader("Acciones");
        
            hint = new Div();
            hint.setText("No se han agregado beneficios");
            hint.getStyle().set("padding", "var(--lumo-size-l)")
                    .set("text-align", "center").set("font-style", "italic")
                    .set("color", "var(--lumo-contrast-70pct)");
        
            getContent().add(hint, grid);
        
            poblarGrid();
        }
        
        private void openEditDialog(Beneficio beneficio) {
            Dialog dialog = new Dialog();
            dialog.setCloseOnOutsideClick(false);
            dialog.setCloseOnEsc(false);
        
            VerticalLayout dialogLayout = new VerticalLayout();
            dialogLayout.setPadding(true);
            dialogLayout.setSpacing(true);
        
            // Crear campos de entrada para editar los detalles del beneficio
            ComboBox<Nomencladora> tipoBeneficioComboBox = new ComboBox<>("Tipo Beneficio");
            tipoBeneficioComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
            tipoBeneficioComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
            tipoBeneficioComboBox.setValue(beneficio.getTipoBeneficioNomencladora());
        
            ComboBox<String> beneficioComboBox = new ComboBox<>("Beneficio");
            beneficioComboBox.setItems("SI", "NO", "EN TRAMITE");
            beneficioComboBox.setValue(beneficio.getBeneficioSino());
        
            DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
            fechaInicioCobroPicker.setValue(beneficio.getFechaInicioCobro());
        
            TextField obsSantaFeMas = new TextField("Observaciones SantaFeMas");
            obsSantaFeMas.setValue(beneficio.getObsStafeMas());
        
            TextField observaciones = new TextField("Observaciones");
            observaciones.setValue(beneficio.getObservaciones());
        
            // Botón de guardar cambios
            Button saveButton = new Button("Guardar", event -> {
                // Guardar los cambios en el beneficio
                beneficiosView = beneficio; //le digo que el beneficio que me llega (el que selecciono) es al que le tiene que poner eso
                beneficiosView.setTipoBeneficioNomencladora(tipoBeneficioComboBox.getValue());
                beneficiosView.setBeneficioSino(beneficioComboBox.getValue());
                beneficiosView.setFechaInicioCobro(fechaInicioCobroPicker.getValue());
        
                beneficioService.actualizarBeneficio(this.beneficiosView);//llama al servicio para actualizar el beneficio
                // Actualizar la grid después de editar
                refreshGrid();
        
                // Cerrar el diálogo
                dialog.close();
            });
            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            // Botón de cancelar
            Button cancelButton = new Button("Cancelar", event -> dialog.close());
        
            
        
            // Mostrar campos específicos según el tipo de beneficio seleccionado y el estado del beneficio
            tipoBeneficioComboBox.addValueChangeListener(event -> {
                Nomencladora tipoIngresoSeleccionado = event.getValue();
                dialogLayout.removeAll(); // Limpiar el layout antes de agregar los campos específicos y botones
                dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox, fechaInicioCobroPicker, observaciones, saveButton, cancelButton); // Mostrar campos comunes
                
                if (tipoIngresoSeleccionado != null) {
                    String descripcion = tipoIngresoSeleccionado.getDescripcion();
                    switch (descripcion) {
                        case "SANTA FE+":
                            dialogLayout.add(obsSantaFeMas);
                            break;
                        case "LEY 5110":
                            dialogLayout.add(nroExpte5110);
                            break;
                        default:
                            break;
                    }
                }
            });
        
            
              // Agregar componentes al layout del diálogo
                        // Obtener el valor seleccionado del ComboBox
            Nomencladora valorSeleccionado = tipoBeneficioComboBox.getValue();

            // Comparar el valor seleccionado con un objeto Nomencladora específico
            if (valorSeleccionado != null && "SANTA FE+".equals(valorSeleccionado.getDescripcion())) {
                // Si el valor seleccionado es la Nomencladora correspondiente a "SANTA FE+", agregar los componentes específicos al layout del diálogo
                dialogLayout.add(tipoBeneficioComboBox, obsSantaFeMas, beneficioComboBox, fechaInicioCobroPicker, observaciones);
            }
            if (valorSeleccionado != null && "LEY 5110".equals(valorSeleccionado.getDescripcion())) {
                dialogLayout.add(tipoBeneficioComboBox, nroExpte5110, beneficioComboBox, fechaInicioCobroPicker, observaciones);
            }
            else{
                dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox, fechaInicioCobroPicker, observaciones);
            }

            // Mostrar u ocultar campos específicos según el estado del beneficio (SI, NO, EN TRAMITE)
            beneficioComboBox.addValueChangeListener(event -> {
                String estadoBeneficio = event.getValue();
                if (estadoBeneficio != null) {
                    switch (estadoBeneficio) {
                        case "SI":
                        case "EN TRAMITE":
                            dialogLayout.add(fechaInicioCobro); // Mostrar campo específico
                            break;
                        default:
                            dialogLayout.remove(fechaInicioCobroPicker,nroExpte5110); // Ocultar campo específico
                            break;
                    }
                }
            });
            dialog.add(dialogLayout);
            dialog.add(saveButton,cancelButton);
            dialog.open();
        }
        

    private void openDeleteDialog(Beneficio beneficio) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        // Crear campos de entrada para editar los detalles del beneficio
        ComboBox<Nomencladora> tipoBeneficioComboBox = new ComboBox<>("Tipo Beneficio");
        tipoBeneficioComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        tipoBeneficioComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
        tipoBeneficioComboBox.setValue(beneficio.getTipoBeneficioNomencladora());
        tipoBeneficioComboBox.setEnabled(false);

        ComboBox<String> beneficioComboBox = new ComboBox<>("Beneficio");
        beneficioComboBox.setItems("SI", "NO", "EN TRAMITE");
        beneficioComboBox.setValue(beneficio.getBeneficioSino());
        beneficioComboBox.setEnabled(false);

        DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
        fechaInicioCobroPicker.setValue(beneficio.getFechaInicioCobro());
        fechaInicioCobroPicker.setEnabled(false);
        
        DatePicker fechaBajaPicker = new DatePicker("Fecha de baja de benficio");
        fechaBajaPicker.setValue(beneficio.getFechaBaja());


        Button saveButton = new Button("Guardar", event -> {
            // Guarda solo la fecha de baja
            beneficiosView.setFechaBaja(fechaBajaPicker.getValue());
            beneficioService.actualizarBeneficio(this.beneficiosView);//llama al servicio para que 
            // Actualizar la grid después de editar
            refreshGrid();

            // Cerrar el diálogo
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        // Botón de cancelar
        Button cancelButton = new Button("Cancelar", event -> dialog.close());

        // Agregar componentes al layout del diálogo
        dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox, fechaInicioCobroPicker,fechaBajaPicker, observaciones,saveButton, cancelButton);
        dialog.add(dialogLayout);

        dialog.open();
    }

    private void poblarGrid() {
        listaBeneficios = beneficioService.obtenerBeneficios(fichaId);
        if(listaBeneficios == null){}
        else{refreshGrid();}
    }

    private void refreshGrid() {
        if (listaBeneficios.isEmpty()) {
            grid.setVisible(false);
            hint.setVisible(true);
        } else {
            if (listaBeneficios.get(0).getTipoBeneficioNomencladora() == null){  //accedo al primer elemento porque siempre hay un beneficio asociado aunquen no tenga
                grid.setVisible(false);
                hint.setVisible(true);
            } else {
                grid.setVisible(true);
                hint.setVisible(false);
                grid.setItems(listaBeneficios);
            }
        }
        
    }

    private void actualizarBeneficio() {
        if (!fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        }
        Beneficio beneficioNuevo = new Beneficio();
        beneficioNuevo.setFicha(fichaService.obtenerPorId(fichaId));
        beneficioNuevo.setTipoBeneficioNomencladora(comboBoxTipoBeneficio.getValue());
        beneficioNuevo.setBeneficioSino(comboBoxBeneficio.getValue());
        beneficioNuevo.setFechaInicioCobro(fechaInicioCobro.getValue());
        beneficioNuevo.setObsStafeMas(obsSantaFeMas.getValue());
        beneficioNuevo.setFechaInicioCobro(fechaInicioCobro.getValue());
        String nroExpte5110Value = (nroExpte5110.getValue() != null) ? nroExpte5110.getValue().toString() : "";
        beneficioNuevo.setNroExpte5110(nroExpte5110Value);
        beneficioNuevo.setObservaciones(observaciones.getValue());
        beneficioService.crearBeneficio(beneficioNuevo);
        listaBeneficios.add(beneficioNuevo);
    
        //ACA
        
        
        refreshGrid();

        Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
    }
}
