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
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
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

@PageTitle("Beneficios")
@Route(value = "beneficios", layout = MainLayout.class)
@RolesAllowed("USER")
public class BeneficiosView extends Composite<VerticalLayout> {
    //inyeccion de dependencia
    private final NomencladoraService nomencladoraService; 
    private final BeneficioService beneficioService;
    private final FichaService fichaService;

    private List<Beneficio> listaBeneficios = new ArrayList<>();

    private Beneficio beneficiosView;

    //atributos de sesión
    private Integer fichaId;
    private Boolean fichaEditable;

    //componenetes
    private Span ventana; //el dialogo que te sale para volver a ficha
    private ComboBox<Nomencladora> comboBoxTipoBeneficio = new ComboBox<Nomencladora>("Tipo Beneficio");
    private TextField obsSantaFeMas; //ver de si el tipo de bendicio es ese que se 
    private NumberField nroExpte5110; // ver de convertir en string para guardar y que lo muestre si selecciono este tipo de beneficio
    private ComboBox<String> comboBoxBeneficio= new ComboBox<>("Beneficio");
    private DatePicker fechaInicioCobro;
    private TextField observaciones;
    private Button  buttonPrimary = new Button("Actualizar datos");
    private Button buttonAgregar = new Button("Agregar otro beneficio");


    @Autowired
    public BeneficiosView(BeneficioService beneficioS, FichaService fichaS,NomencladoraService nomencladoraS) {
        beneficioService = beneficioS;
        fichaService = fichaS;
        nomencladoraService = nomencladoraS;
        
        

        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
            beneficiosView=beneficioService.obtenerPorFicha(fichaId);
            this.poblarComponentes();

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
        
        //inicializacion componentes     
        obsSantaFeMas = new TextField("Observaciones SantaFeMas"); // Inicializa el TextField
        setComboBoxBeneficio(comboBoxBeneficio); //le pongo las opciones adentro al combo
        nroExpte5110 = new NumberField("Número de Expediente 5110");
        fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
        observaciones = new TextField("Observaciones");
        
        //botones finales
        HorizontalLayout hLayout = new HorizontalLayout();
        hLayout.add(buttonPrimary,buttonAgregar);
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonAgregar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2));


        //actualizar datos
        buttonPrimary.addClickListener(event -> {
            // Obtener los valores de los campos del formulario
        try{ 
            this.actualizarBeneficio();
        }
        catch(Exception e){
            // Mostrar notificación de que se NO guardaron los datos 
            Notification notification = new Notification("Los datos no se guardaron correctamente", 3000, Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a rojo
            notification.open();
        }
        });

        //agrega a vista los campos y boton
        formLayout.add(comboBoxTipoBeneficio,observaciones);
        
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

        buttonAgregar.addClickListener(event -> agregarBeneficio());

        getContent().add(formLayout, hLayout);



    }

    private void setComboBoxBeneficio(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("SI");
        opciones.add("NO");
        opciones.add("EN TRAMITE");
        comboBox.setItems(opciones);
    }

    private void poblarComponentes() {
        List<Nomencladora> listNomencladoras;

        listNomencladoras=nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO");
        
        comboBoxTipoBeneficio.setItems(listNomencladoras);
        comboBoxTipoBeneficio.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxTipoBeneficio.setValue(beneficiosView.getTipoBeneficioNomencladora());//pone el valor de la db, si no lo tenía no pone nada.

        
    }

    public void actualizarBeneficio(){
        //viviendaView Es el objeto de vivienda

        if(!this.fichaEditable){
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        }else {

            beneficiosView.setTipoBeneficioNomencladora(comboBoxTipoBeneficio.getValue());
            beneficiosView.setObsStafeMas(obsSantaFeMas.getValue());
            
            // Obtenemos el valor del campo NumberField
            Double valorNumero = nroExpte5110.getValue();
            // Convertimos el valor a String
            String valorString = String.valueOf(valorNumero);
            // Asignamos el valor convertido al atributo correspondiente
            beneficiosView.setNroExpte5110(valorString);

            
            beneficiosView.setBeneficioSino(comboBoxBeneficio.getValue());  

        
            beneficiosView.setFechaInicioCobro(fechaInicioCobro.getValue());
            beneficiosView.setObservaciones(observaciones.getValue());
            
    
        beneficioService.actualizarBeneficio(this.beneficiosView);

       // Mostrar notificación de que se guardaron los datos correctamente
        Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
        notification.open();
            return;
        }
        
    }

    private void agregarBeneficio() {
        FormLayout nuevoFormulario = new FormLayout();

        // Agregar campos para ingresar datos del nuevo beneficio
        ComboBox<Nomencladora> comboBoxTipoBeneficio = new ComboBox<>("Tipo Beneficio");
        TextField obsSantaFeMas = new TextField("Observaciones SantaFeMas");
        NumberField nroExpte5110 = new NumberField("Número de Expediente 5110");
        ComboBox<String> comboBoxBeneficio = new ComboBox<>("Beneficio");
        DatePicker fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
        TextField observaciones = new TextField("Observaciones");

        // Agregar los campos al nuevo formulario
        nuevoFormulario.add(comboBoxTipoBeneficio, obsSantaFeMas, nroExpte5110, comboBoxBeneficio, fechaInicioCobro, observaciones);

        // Agregar un botón "Actualizar" para guardar los datos del beneficio
        Button botonActualizar = new Button("Actualizar");
        botonActualizar.addClickListener(event -> {
            // Actualizar el beneficio correspondiente en la lista
            Beneficio beneficio = new Beneficio();
            // Configura los campos del beneficio con los valores ingresados por el usuario
            // beneficio.setTipoBeneficioNomencladora(...);
            // beneficio.setObsStafeMas(...);
            // beneficio.setNroExpte5110(...);
            // beneficio.setBeneficioSino(...);
            // beneficio.setFechaInicioCobro(...);
            // beneficio.setObservaciones(...);

            // beneficioService.actualizarBeneficio(beneficio);

            // Mostrar notificación de que se guardaron los datos correctamente
            Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
        });

        nuevoFormulario.add(botonActualizar);
        listaBeneficios.add(new Beneficio());
        getContent().add(nuevoFormulario);
    }
}
