package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;

import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.html.Span;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.flow.component.button.Button;

@PageTitle("Trabajo")
@Route(value = "trabajo", layout = MainLayout.class)
@RolesAllowed("USER")
public class TrabajoView extends Composite<VerticalLayout> {
    private final FichaService fichaService;
    private final TrabajoService trabajoService;
    private final NomencladoraService nomencladoraService; 
    private Span ventana;
    private Trabajo trabajoView;

    //componentes
    private ToggleButton trabajoFormal = new ToggleButton();
    private TextField observacionEEMPA = new TextField("Observacion EEMPA");
    private TextField observaciones = new TextField("Observaciones");
    private ToggleButton pensionNoContributiva = new ToggleButton();
    private ToggleButton eempaSino = new ToggleButton();
    private Button  buttonPrimary = new Button("Primary");
    private Integer fichaId;
    private Boolean fichaEditable;
    private ComboBox<Nomencladora> comboBoxTipoIngreso = new ComboBox<Nomencladora>("Tipo Ingreso");
    private ComboBox<String> comboBoxCupoLaboral = new ComboBox<String>("Cupo Laboral");
    private TextField queCooperativa = new TextField("Nombre Cooperativa");

    @Autowired
    public TrabajoView(FichaService fichaS,TrabajoService trabajoS,NomencladoraService nomecladoraS) {
        fichaService=fichaS;
        trabajoService=trabajoS;
        nomencladoraService=nomecladoraS;
        setComboBoxCupoLaboral(comboBoxCupoLaboral);

        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
             //poblar campos con los datos que hay en la base de datos
            trabajoView=trabajoService.obtenerPorFicha(fichaId);
            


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
        this.poblarComponentes();
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:"); 
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.END);
        field.setEnabled(false);
        field.setLabel("Ficha número");
        field.setValue(String.valueOf(fichaId));
        //CUANDO ANDE LA BASE DE DATOS TIENE QUE TOMARLA DE AHI HACER LOGICA DESPUES
        layoutRow.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow);
        layoutRow.addClassName(Gap.MEDIUM);
        layoutRow.setWidth("100%");
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel(".");
        field.setWidth("min-content");
        field.setHeight("30px");
        layoutRow.add(h5,field);
        getContent().add(layoutRow);


        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);


        trabajoFormal.setLabel("Trabajo formal?");
        pensionNoContributiva.setLabel("Pension no contributiva?");
        eempaSino.setLabel("Sabe del EEMPA?");

        buttonPrimary.setText("Actualizar Datos");




        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2));
        //   formLayout.setColspan(username, 2);
        comboBoxTipoIngreso.addValueChangeListener(event -> {
            Nomencladora tipoIngresoSeleccionado = event.getValue();
            // Verificar si el tipo de ingreso seleccionado es "Sin empleo"
            if (tipoIngresoSeleccionado != null && "SIN TRABAJO".equals(tipoIngresoSeleccionado.getDescripcion() )) {
                trabajoFormal.setEnabled(false); // Desactivar el ToggleButton
                trabajoFormal.setValue(false); // Establecer su valor a falso
            } else {
                trabajoFormal.setEnabled(true); // Habilitar el ToggleButton
            }
            if("COOPERATIVAS".equals(tipoIngresoSeleccionado.getDescripcion())){
                formLayout.add(comboBoxTipoIngreso,queCooperativa, trabajoFormal,comboBoxCupoLaboral, pensionNoContributiva, eempaSino,observacionEEMPA,observaciones );
            }

        });

        formLayout.add(comboBoxTipoIngreso, trabajoFormal,comboBoxCupoLaboral, pensionNoContributiva, eempaSino,observacionEEMPA,observaciones );
        //actualizar datos
        buttonPrimary.addClickListener(event -> {
            // Obtener los valores de los campos del formulario
            this.actualizarTrabajo();
        });


        getContent().add(formLayout, buttonPrimary);

    }

    private void poblarComponentes() {
        List<Nomencladora> listNomencladoras;

        listNomencladoras=nomencladoraService.obtenerPorTipo("TIPO_INGRESO");
        
        comboBoxTipoIngreso.setItems(listNomencladoras);
        comboBoxTipoIngreso.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxTipoIngreso.setValue(trabajoView.getTipoIngresoNomencladora());//pone el valor de la db, si no lo tenía no pone nada.

        //Toggle button de trabajo formal 
        // Verificar si el tipo de ingreso inicial es "Sin empleo" y desactivar el ToggleButton correspondiente
        String tipoIngresoInicial = trabajoView.getTipoIngresoNomencladora().getDescripcion();
        if ("SIN TRABAJO".equals(tipoIngresoInicial)) {
            trabajoFormal.setEnabled(false); // Desactivar el ToggleButton
            trabajoFormal.setValue(false); // Establecer su valor a falso
        }
        else{ 
        trabajoFormal.setValue(trabajoView.getTrabajoFormal());
            }
            //si es una cooperativa el trabajo, deberia mostrar el nombre de esa cooperativa
            if("COOPERATIVAS".equals(tipoIngresoInicial)){
                queCooperativa.setValue(trabajoView.getCualCooperativa());
            }
            
        comboBoxCupoLaboral.setValue(trabajoView.getCupoLaboral());    
        

        //si esta vacio lo pone como falso a los SI-NO
        pensionNoContributiva.setValue(trabajoView.getPensionNoContributiva()!= null ? trabajoView.getPensionNoContributiva() : false);
        eempaSino.setValue(trabajoView.getSabeDelEempa() != null ? trabajoView.getSabeDelEempa() : false);    
        
        //si son nulos los lleno con nada para que no se rompa la vista
        observacionEEMPA.setValue(trabajoView.getObservacionesEempa() != null ? trabajoView.getObservacionesEempa():"");
        observaciones.setValue(trabajoView.getObservaciones() != null ? trabajoView.getObservaciones():"");

    }

    private void setComboBoxCupoLaboral(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("UNR");
        opciones.add("Municipal");
        opciones.add("Provincial");
        comboBox.setItems(opciones);
    }

    public void actualizarTrabajo(){
        //viviendaView Es el objeto de vivienda

        if(!this.fichaEditable){
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        }else {

            trabajoView.setTipoIngresoNomencladora(comboBoxTipoIngreso.getValue());
            trabajoView.setTrabajoFormal(trabajoFormal.getValue());
            trabajoView.setCualCooperativa(queCooperativa.getValue());
            trabajoView.setCupoLaboral(comboBoxCupoLaboral.getValue());
            trabajoView.setPensionNoContributiva(pensionNoContributiva.getValue());
            trabajoView.setSabeDelEempa(eempaSino.getValue());
            trabajoView.setObservacionesEempa(observacionEEMPA.getValue());
            trabajoView.setObservaciones(observaciones.getValue());

    
        trabajoService.actualizarTrabajo(this.trabajoView);

       // Mostrar notificación de que se guardaron los datos correctamente
        Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
        notification.open();
            return;
        }
        
    }
}
