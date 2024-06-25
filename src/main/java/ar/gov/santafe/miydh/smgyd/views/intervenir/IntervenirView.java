package ar.gov.santafe.miydh.smgyd.views.intervenir;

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
import java.util.List;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.H6;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Intervenir")
@Route(value = "intervenir", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class IntervenirView extends Composite<VerticalLayout> {

    private final NomencladoraService nomencladoraService;
    private final FichaService fichaService;
    private final SituacionService situacionService;
    private List<Situacion> situacionesList;
    private Situacion situacionView;


    Button nuevaSituacion,cancelarNuevaSituacion;
    VerticalLayout situacionLayout;
    VerticalLayout listSituacionesLayout;
    //componentes situacion
    Button intervencionButton,derivacionButton;
    HorizontalLayout intervencionDerivacHorizontalLayout;
    H5 situacionTittle;
    VerticalLayout componentesSituacion;
    DatePicker fechaContactoDatePicker;
    TextField referenciaTextField;
    TextArea descripcionSituacionTextArea;
    TextArea observacionesTextArea;
    Button crearButton,actualizarButton;
    //componentes listSituacion
    H5 listSituacionTittle;
    Grid<Situacion> gridSituacion;



    private Integer fichaId;
    private Boolean fichaEditable;


    public IntervenirView(NomencladoraService nomencladoraS,FichaService fichaS,SituacionService situacionS) {
        nomencladoraService = nomencladoraS;
        fichaService=fichaS;
        situacionService=situacionS;
        situacionesList=new ArrayList<Situacion>();
        //fin de inyección de dependencias
        
        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
            } catch (Exception e ){
                fichaId=0;
                fichaEditable=false;
                Span ventana = new Span(); //aviso de si no tiene ficha
                ventana.setVisible(false);
                ConfirmDialog dialog = new ConfirmDialog(); //ventana de dialogo
                dialog.setHeader("No existe una ficha asociada a la sesión");
                dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
                dialog.setConfirmText("Ir a ficha");
                dialog.addConfirmListener(event -> {
                   // setStatus("Saved");
                    UI.getCurrent().navigate(FichasView.class); //se agrega al boton "ir a ficha" el link creado
                });
                dialog.open(); //se agrega a la vista la ventana 
            }

            //componentes ficha numero
            HorizontalLayout layoutRow = new HorizontalLayout();
            layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
            H5 h5 = new H5();
            h5.setText("Ficha número:");
            layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
            h5.setWidth("max-content");
            TextField field = new TextField();
            //field.setEnabled(false);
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
            //field.setHeight("30px");
            layoutRow.add(h5, field);
            getContent().add(layoutRow);

            
            inicializarComponentes();
            HorizontalLayout intervenirHorizontalLayout=new HorizontalLayout(situacionLayout,listSituacionesLayout);
            getContent().add(nuevaSituacion,cancelarNuevaSituacion,intervenirHorizontalLayout);

            
            
            //poblarComponentes();

        }

    private void poblarCamposSituacion() {
        fechaContactoDatePicker.setValue(situacionView.getFechaContacto());
        referenciaTextField.setValue(situacionView.getReferencia());
        descripcionSituacionTextArea.setValue(situacionView.getDescripcionSituacion());
        observacionesTextArea.setValue(situacionView.getObservaciones());
        situacionTittle.setText("Situación: \""+situacionView.getReferencia()+"\" del día: "+situacionView.getFechaContacto().toString());
        
    }

    private void inicializarComponentes() {
        nuevaSituacion=new Button("Crear una nueva situación");
        cancelarNuevaSituacion=new Button("Cancelar");
        cancelarNuevaSituacion.setVisible(false);
        situacionTittle=new H5("Seleccione una situación o cree una nueva");
        intervencionButton=new Button("Intervenciones");
        derivacionButton=new Button("Derivaciones");
        intervencionDerivacHorizontalLayout=new HorizontalLayout(intervencionButton,derivacionButton);
        intervencionDerivacHorizontalLayout.setVisible(false);
        fechaContactoDatePicker=new DatePicker("Fecha de contacto");
        descripcionSituacionTextArea=new TextArea("Descripción de la situación");
        observacionesTextArea=new TextArea("Observaciones");
        referenciaTextField=new TextField("Referencia");
        referenciaTextField.setVisible(false);
        fechaContactoDatePicker.setVisible(false);
        descripcionSituacionTextArea.setVisible(false);
        observacionesTextArea.setVisible(false);
        referenciaTextField.setWidth("45VW");
        descripcionSituacionTextArea.setWidth("45VW");
        observacionesTextArea.setWidth("45VW");
        actualizarButton=new Button("Actualizar Situación");
        crearButton=new Button("Crear Situación");
        actualizarButton.setVisible(false);
        crearButton.setVisible(false);
        componentesSituacion=new VerticalLayout(intervencionDerivacHorizontalLayout,fechaContactoDatePicker,referenciaTextField,descripcionSituacionTextArea,observacionesTextArea,actualizarButton,crearButton);
        situacionLayout=new VerticalLayout(situacionTittle,componentesSituacion);
        situacionLayout.setWidth("65VW");

        listSituacionTittle=new H5("Histórico de situaciones");
        gridSituacion= new Grid<Situacion>(Situacion.class);
        gridSituacion.removeAllColumns();
        gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia");

        gridSituacion.addColumn(Situacion::getFechaContacto).setHeader("Fecha");
        gridSituacion.addComponentColumn(item -> {
            Button selectButton=new Button("");
            selectButton.setIcon(VaadinIcon.SEARCH_PLUS.create());
            selectButton.addClickListener(e->{
                situacionView=item;
                intervencionDerivacHorizontalLayout.setVisible(true);
                nuevaSituacion.setVisible(true);
                crearButton.setVisible(false);
                actualizarButton.setVisible(true);
                cancelarNuevaSituacion.setVisible(false);

                referenciaTextField.setVisible(true);
                fechaContactoDatePicker.setVisible(true);
                descripcionSituacionTextArea.setVisible(true);
                observacionesTextArea.setVisible(true);
                situacionView=item;
                poblarCamposSituacion();

            });
            /*
            Button buttonDelete=new Button("");
            buttonDelete.setIcon(VaadinIcon.PENCIL.create());
            buttonDelete.addClickListener(e->{
                showEditConvivienteDialog(item.getPersona().getNrodoc(),item.getVinculo());
            });
            */
            HorizontalLayout buttonLayout= new HorizontalLayout(selectButton);
            return buttonLayout;
        });
        listSituacionesLayout=new VerticalLayout(listSituacionTittle,gridSituacion);
        listSituacionesLayout.setWidth("28VW");
        
        nuevaSituacion.addClickListener(e->{
            nuevaSituacion.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(true);

            situacionTittle.setText("Nueva situación: ");

            fechaContactoDatePicker.setValue(LocalDate.now());
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(true);
            fechaContactoDatePicker.setVisible(true);
            descripcionSituacionTextArea.setVisible(true);
            observacionesTextArea.setVisible(true);
            crearButton.setVisible(true);
            intervencionDerivacHorizontalLayout.setVisible(false);
        });
        cancelarNuevaSituacion.addClickListener(e->{
            nuevaSituacion.setVisible(true);
            crearButton.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(false);

            situacionTittle.setText("Seleccione una situación o cree una nueva");

            fechaContactoDatePicker.setValue(LocalDate.now());
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(false);
            fechaContactoDatePicker.setVisible(false);
            descripcionSituacionTextArea.setVisible(false);
            observacionesTextArea.setVisible(false);
            intervencionDerivacHorizontalLayout.setVisible(false);
            
        });
        crearButton.addClickListener(e->{
            Ficha aFicha=fichaService.obtenerPorId(fichaId);
            //aqui agregar lógica de control de campos vacios
            situacionService.crearSituacion(aFicha, fechaContactoDatePicker.getValue(), referenciaTextField.getValue(), descripcionSituacionTextArea.getValue(), observacionesTextArea.getValue());
            actualizarListaSituaciones();
        });

        actualizarListaSituaciones();

    }

    private void actualizarListaSituaciones() {
        situacionesList=situacionService.obtenerSituacions(fichaId);
        gridSituacion.setItems(situacionesList);
    }
}
