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

import java.time.LocalDate;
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
import com.vaadin.flow.component.textfield.TextArea;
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

    private Beneficio beneficiosView;

    private Span ventana;

    private Button beneficioCrudNuevo;
    private ComboBox<Nomencladora> comboBoxTipoBeneficio;
    private ComboBox<String> comboBoxEstadoBeneficio;
    private DatePicker fechaInicioCobro;
    private TextField obsSantaFeMas;
    private TextField nroExpte5110;
    private TextArea observaciones;
    private Div hint;

    private List<Beneficio> listaBeneficios;
    private Grid<Beneficio> grid;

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
        inicializarComponentes();
    }

    private void inicializarComponentes(){
        beneficioCrudNuevo=new Button("Asociar un nuevo beneficio");
        
        hint = new Div();
            hint.setText("No se han agregado beneficios");
            hint.getStyle().set("padding", "var(--lumo-size-l)")
                    .set("text-align", "center").set("font-style", "italic")
                    .set("color", "var(--lumo-contrast-70pct)");
        hint.setVisible(true);
        /*
        comboBoxTipoBeneficio.addValueChangeListener(v ->{
            nroExpte5110.setVisible(false);
            observaciones.setLabel("Observaciones");
            if(v.getValue().getDescripcion().equals("LEY 5110")){
                nroExpte5110.setVisible(true);
            }else if(v.getValue().getDescripcion().equals("SANTA FE+")){
                observaciones.setLabel("Observaciones | clase a la que asiste");
            }
        });
        */
        beneficioCrudNuevo.addClickListener(e->{
            openCreateDialog();
        });

        setupGrid();       
        

        getContent().add(beneficioCrudNuevo,grid);
    }
    
    private void refreshGrid() {
        listaBeneficios = beneficioService.obtenerBeneficios(fichaId);
        Notification.show(String.valueOf(listaBeneficios.size()));
        if (listaBeneficios.isEmpty()) {
            grid.setVisible(false);
            hint.setVisible(true);
        } else {
            grid.setVisible(true);
            hint.setVisible(false);
            grid.setItems(listaBeneficios);
        }
    } 

    private void setupGrid() {
        grid = new Grid<Beneficio>(Beneficio.class, false);
        // rellenar la grid si hay elementos
        grid.addColumn(beneficio -> beneficio.getTipoBeneficioNomencladora().getDescripcion())
                .setHeader("Tipo Beneficio");
        grid.addColumn(Beneficio::getBeneficioSino).setHeader("Estado");
        grid.addColumn(Beneficio::getFechaInicioCobro).setHeader("Fecha inicio cobro");

        grid.addComponentColumn(item -> {
            HorizontalLayout buttonsLayout = new HorizontalLayout();
            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            editButton.getElement().setAttribute("title", "Editar beneficio");// cartelito de ayuda
            editButton.addClickListener(e -> openEditDialog(item));
            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.getElement().setAttribute("title", "Baja de beneficio");// cartelito de ayuda
            deleteButton.addClickListener(e -> openDeleteDialog(item)); // que le abra y le pida la fecha de baja
            // listaBeneficios.remove(item);
            buttonsLayout.add(editButton, deleteButton);
            // si tiene fecha de baja el beneficio que desactive el boton de editar
            if (item.getFechaBaja() != null) {
                editButton.setEnabled(false);
            }
            return buttonsLayout;
        }).setHeader("Acciones");
        refreshGrid();
    }

        private void openCreateDialog() {
            Beneficio aBeneficio= new Beneficio();
            Dialog dialog = new Dialog();
            dialog.setCloseOnOutsideClick(false);
            dialog.setCloseOnEsc(false);
        
            VerticalLayout dialogLayout = new VerticalLayout();
            dialogLayout.setPadding(true);
            dialogLayout.setSpacing(true);
        
            comboBoxTipoBeneficio=new ComboBox<Nomencladora>("Tipo de beneficio");
            List<Nomencladora> lNomencladoras=nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO");
            comboBoxTipoBeneficio.setItems(lNomencladoras);
            comboBoxTipoBeneficio.setItemLabelGenerator(Nomencladora::getDescripcion);
            comboBoxEstadoBeneficio=new ComboBox<String>("Estado");
            comboBoxEstadoBeneficio.setItems( "En trámite","No otorgado","Otorgado","Suspendido");
            comboBoxEstadoBeneficio.setValue("No otorgado");
            comboBoxTipoBeneficio.setValue(lNomencladoras.get(0));
            HorizontalLayout r1=new HorizontalLayout(comboBoxTipoBeneficio,comboBoxEstadoBeneficio);
            
            nroExpte5110 = new TextField("Número de Expediente 5110");//visible solo en 5110
            nroExpte5110.setValue("");
            nroExpte5110.setVisible(false);
            fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
            fechaInicioCobro.setValue(LocalDate.now());
            HorizontalLayout r2=new HorizontalLayout(fechaInicioCobro,nroExpte5110);
    
            observaciones = new TextArea("Observaciones");
            observaciones.setValue("");
            
            dialogLayout=new VerticalLayout(r1,r2,observaciones);
            hint = new Div();
                hint.setText("No se han agregado beneficios");
                hint.getStyle().set("padding", "var(--lumo-size-l)")
                        .set("text-align", "center").set("font-style", "italic")
                        .set("color", "var(--lumo-contrast-70pct)");
            hint.setVisible(true);
    
            comboBoxTipoBeneficio.addValueChangeListener(v ->{
                nroExpte5110.setVisible(false);
                observaciones.setLabel("Observaciones");
                if(v.getValue().getDescripcion().equals("LEY 5110")){
                    nroExpte5110.setVisible(true);
                }else if(v.getValue().getDescripcion().equals("SANTA FE+")){
                    observaciones.setLabel("Observaciones | clase a la que asiste");
                }
            });
            // Botón de guardar cambios
            Button saveButton = new Button("Guardar", event -> {
                aBeneficio.setFicha(fichaService.obtenerPorId(fichaId));
                aBeneficio.setTipoBeneficioNomencladora(comboBoxTipoBeneficio.getValue());
                aBeneficio.setBeneficioSino(comboBoxEstadoBeneficio.getValue());
                aBeneficio.setFechaInicioCobro(fechaInicioCobro.getValue());
                aBeneficio.setNroExpte5110(nroExpte5110.getValue());
                aBeneficio.setObservaciones(observaciones.getValue());
                beneficioService.crearBeneficio(aBeneficio);
                refreshGrid();
        
                // Cerrar el diálogo
                dialog.close();
            });
            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            // Botón de cancelar
            Button cancelButton = new Button("Cancelar", event -> dialog.close());
        
            
              // Agregar componentes al layout del diálogo
                        // Obtener el valor seleccionado del ComboBox
            String valorSeleccionado = comboBoxTipoBeneficio.getValue().getDescripcion();

            // Comparar el valor seleccionado con un objeto Nomencladora específico
            if (valorSeleccionado != null && "SANTA FE+".equals(valorSeleccionado)) {
                observaciones.setLabel("Observaciones | clase a la que asiste");
            }

            
            dialog.add(dialogLayout);
            dialog.add(saveButton,cancelButton);
            dialog.open();
        }
        
        private void openEditDialog(Beneficio aBeneficio) {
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
            tipoBeneficioComboBox.setValue(aBeneficio.getTipoBeneficioNomencladora());
        
            ComboBox<String> beneficioComboBox = new ComboBox<>("Beneficio");
            beneficioComboBox.setItems("En trámite","No otorgado","Otorgado","Suspendido");
            beneficioComboBox.setValue(aBeneficio.getBeneficioSino() != null ? aBeneficio.getBeneficioSino() : "");
        
            DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
            fechaInicioCobroPicker.setValue(aBeneficio.getFechaInicioCobro() != null ? aBeneficio.getFechaInicioCobro() : LocalDate.now());
        
            TextField observaciones = new TextField("Observaciones");
            observaciones.setValue(aBeneficio.getObservaciones() != null ? aBeneficio.getObservaciones() : "");
        
            // Botón de guardar cambios
            Button saveButton = new Button("Guardar", event -> {
                // Guardar los cambios en el beneficio
                beneficiosView = aBeneficio; //le digo que el beneficio que me llega (el que selecciono) es al que le tiene que poner eso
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
        
            
              // Agregar componentes al layout del diálogo
                        // Obtener el valor seleccionado del ComboBox
            Nomencladora valorSeleccionado = tipoBeneficioComboBox.getValue();

            // Comparar el valor seleccionado con un objeto Nomencladora específico
            if (valorSeleccionado != null && "SANTA FE+".equals(valorSeleccionado.getDescripcion())) {
                observaciones.setLabel("Observaciones | clase a la que asiste");
            }
            if (valorSeleccionado != null && "LEY 5110".equals(valorSeleccionado.getDescripcion())) {
                dialogLayout.add(tipoBeneficioComboBox, nroExpte5110, beneficioComboBox, fechaInicioCobroPicker, observaciones);
                observaciones.setLabel("Observaciones");
            }
            else{
                dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox, fechaInicioCobroPicker, observaciones);
                observaciones.setLabel("Observaciones");
            }

            // Mostrar u ocultar campos específicos según el estado del beneficio (SI, NO, EN TRAMITE)
            beneficioComboBox.addValueChangeListener(event -> {
                String estadoBeneficio = event.getValue();
                if (estadoBeneficio != null) {
                    switch (estadoBeneficio) {
                        case "Otorgado":
                        case "En trámite":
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
        

    private void openDeleteDialog(Beneficio aBeneficio) {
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
        tipoBeneficioComboBox.setValue(aBeneficio.getTipoBeneficioNomencladora());
        
        ComboBox<String> beneficioComboBox = new ComboBox<>("Beneficio");
        beneficioComboBox.setItems("En trámite","No otorgado","Otorgado","Suspendido");
        beneficioComboBox.setValue(aBeneficio.getBeneficioSino() != null ? aBeneficio.getBeneficioSino() : "");
        
        DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
        fechaInicioCobroPicker.setValue(aBeneficio.getFechaInicioCobro() != null ? aBeneficio.getFechaInicioCobro() : LocalDate.now());
        
        TextField observaciones = new TextField("Observaciones");
        observaciones.setValue(aBeneficio.getObservaciones() != null ? aBeneficio.getObservaciones() : "");

        tipoBeneficioComboBox.setEnabled(false);
        beneficioComboBox.setEnabled(false);
        fechaInicioCobroPicker.setEnabled(false);
        
        DatePicker fechaBajaPicker = new DatePicker("Fecha de baja de benficio");
        fechaBajaPicker.setValue(aBeneficio.getFechaBaja()==null ? aBeneficio.getFechaBaja():LocalDate.now());


        Button saveButton = new Button("Guardar", event -> {
            // Guarda solo la fecha de baja
            aBeneficio.setFechaBaja(fechaBajaPicker.getValue());
            aBeneficio.setBeneficioSino("Dado de baja");
            beneficioService.actualizarBeneficio(aBeneficio);//llama al servicio para que 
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
    /*
    private void actualizarBeneficio() {
        if (!fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        }
        Beneficio beneficioNuevo = new Beneficio();
        beneficioNuevo.setFicha(fichaService.obtenerPorId(fichaId));
        beneficioNuevo.setTipoBeneficioNomencladora(comboBoxTipoBeneficio.getValue());
        beneficioNuevo.setBeneficioSino(comboBoxEstadoBeneficio.getValue());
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
    */
}
