package ar.gov.santafe.miydh.smgyd.views.beneficios;

import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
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
import com.vaadin.flow.component.formlayout.FormLayout;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.data.renderer.ComponentRenderer;

@PageTitle("Beneficios")
@Route(value = "beneficios", layout = MainLayout.class)
@RolesAllowed("USER")
public class BeneficiosView extends Composite<VerticalLayout> {
    //inyeccion de dependencia
    private final NomencladoraService nomencladoraService; 
    private final BeneficioService beneficioService;
    private final FichaService fichaService;

    //atributos de sesión
    private Integer fichaId;
    private Boolean fichaEditable;

    private Beneficio beneficio;
    //componenetes
    private Span ventana;
    private ComboBox<Nomencladora> comboBoxTipoBeneficio = new ComboBox<>("Tipo Beneficio");
    private ComboBox<String> comboBoxBeneficio = new ComboBox<>("Beneficio");
    private DatePicker fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
    private TextField obsSantaFeMas; //ver de si el tipo de bendicio es ese que se
    private NumberField nroExpte5110; // ver de convertir en string para guardar y que lo muestre si selecciono  
    private TextField observaciones;

    private Div hint;
    private Beneficio beneficiosView;

    private List<Beneficio> listaBeneficios = new ArrayList<>();
    private Grid<Beneficio> grid;

    @Autowired
    public BeneficiosView(BeneficioService beneficioS, FichaService fichaS,
        NomencladoraService nomencladoraS) {
            beneficioService = beneficioS;
            fichaService = fichaS;
            nomencladoraService = nomencladoraS;
        
        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
            beneficiosView=beneficioService.obtenerPorFicha(fichaId);
           // this.poblarComponentes();

            } catch (Exception e ){
                fichaId=0;
                fichaEditable=false;
                ventana = new Span(); //aviso de si no tiene ficha
                ventana.setVisible(false);
                ConfirmDialog dialog = new ConfirmDialog(); //ventana de dialogo
                dialog.setHeader("No existe una ficha asociada a la sesión");
                dialog.setText(
                "Asegúrate de elegir una en la pestaña de ''Fichas''");
                RouterLink link = new RouterLink("Ir a Fichas", FichasView.class); //se crea el link a fichas
        
                dialog.setConfirmText("Ir a ficha");
                dialog.addConfirmListener(event -> {
                   // setStatus("Saved");
                    UI.getCurrent().navigate(FichasView.class); //se agrega al boton "ir a ficha" el link creado
                });
                dialog.open(); //se agrega a la vista la ventana 
            }

        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        // Crear layout horizontal para mostrar el número de ficha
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
        
        
    // Configuración de la vista
        setupForm();
        setupGrid();
        refreshGrid();
    //    loadFichaData(); 
    }

    private void setupForm() {
        //inicializacion componentes     
        obsSantaFeMas = new TextField("Observaciones SantaFeMas"); // Inicializa el TextField
        nroExpte5110 = new NumberField("Número de Expediente 5110");
        fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
        observaciones = new TextField("Observaciones");
        comboBoxTipoBeneficio.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        comboBoxTipoBeneficio.setItemLabelGenerator(Nomencladora::getDescripcion);

        comboBoxBeneficio.setItems("SI", "NO", "EN TRAMITE");

        FormLayout formLayout = new FormLayout();
         //si cambia el tipo de beneficio
         comboBoxTipoBeneficio.addValueChangeListener(event -> {
            Nomencladora tipoIngresoSeleccionado = event.getValue();
            formLayout.removeAll(); // primero saco todo para que no me agregue sobre lo que tengo y desorganice los elementos
            comboBoxBeneficio.setEnabled(false);
            if ("SANTA FE+".equals(tipoIngresoSeleccionado.getDescripcion() )) {
                formLayout.add(comboBoxTipoBeneficio,obsSantaFeMas,comboBoxBeneficio,fechaInicioCobro,observaciones);
            } 
            if ("LEY 5110".equals(tipoIngresoSeleccionado.getDescripcion() )) {
                formLayout.add(comboBoxTipoBeneficio,nroExpte5110,fechaInicioCobro,observaciones);
            } 
            comboBoxBeneficio.setEnabled(true);
            formLayout.add(comboBoxTipoBeneficio,comboBoxBeneficio,observaciones);
        });
        comboBoxBeneficio.addValueChangeListener(event -> {
            String seleccion = event.getValue();
            formLayout.removeAll(); // primero saco todo para que no me agregue sobre lo que tengo y desorganice los elementos
            if(seleccion.equals("SI") || seleccion.equals("EN TRAMITE") ){
                formLayout.add(comboBoxTipoBeneficio,comboBoxBeneficio,fechaInicioCobro,observaciones);
            }
            else{
                formLayout.add(comboBoxTipoBeneficio,comboBoxBeneficio,observaciones);
            }
        });

        formLayout.add(comboBoxTipoBeneficio, comboBoxBeneficio, fechaInicioCobro);
        Button actualizarButton = new Button("Actualizar datos");
        actualizarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        actualizarButton.addClickListener(e -> actualizarBeneficio());
        formLayout.add(actualizarButton);
        getContent().add(formLayout);
    }

    private void setupGrid() {
        grid = new Grid<>(Beneficio.class, false);
        grid.setAllRowsVisible(true);
        grid.addColumn(Beneficio::getTipoBeneficioNomencladora).setHeader("Tipo Beneficio");
        grid.addColumn(Beneficio::getBeneficioSino).setHeader("Beneficio");
        grid.addColumn(Beneficio::getFechaInicioCobro).setHeader("Fecha Inicio Cobro");
        
        grid.addColumn(new ComponentRenderer<>(item -> {
            Button button = new Button(new Icon(VaadinIcon.TRASH));
            button.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            button.addClickListener(e -> {
                listaBeneficios.remove(item);
                refreshGrid();
            });
            return button;
        })).setHeader("Eliminar");

        hint = new Div();
        hint.setText("No se han agregado beneficios");
        hint.getStyle().set("padding", "var(--lumo-size-l)")
                .set("text-align", "center").set("font-style", "italic")
                .set("color", "var(--lumo-contrast-70pct)");

        getContent().add(hint, grid);
    }

    private void poblarGrid() {
        listaBeneficios = beneficioService.obtenerBeneficios(fichaId); // Obtener los beneficios de la base de datos
        refreshGrid(); // Actualizar la cuadrícula con los nuevos datos
    }

    private void refreshGrid() {
        if (listaBeneficios.size() > 0) {
            grid.setVisible(true);
            hint.setVisible(false);
            grid.setItems(listaBeneficios);
        } else {
            grid.setVisible(false);
            hint.setVisible(true);
        }
    }

    private void actualizarBeneficio() {
        if (!fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        }

        beneficio = new Beneficio();
        beneficio.setTipoBeneficioNomencladora(comboBoxTipoBeneficio.getValue());
        beneficio.setBeneficioSino(comboBoxBeneficio.getValue());
        beneficio.setFechaInicioCobro(fechaInicioCobro.getValue());

        // Actualizar beneficio en la lista
        listaBeneficios.add(beneficio);

        // Limpiar campos
        comboBoxTipoBeneficio.clear();
        comboBoxBeneficio.clear();
        fechaInicioCobro.clear();

        // Actualizar grid
        refreshGrid();

        // Mostrar notificación de éxito
        Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
    }
}
