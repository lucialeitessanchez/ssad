package ar.gov.santafe.miydh.smgyd.views.datospersonales;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.PersonaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import jakarta.annotation.security.RolesAllowed;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

@PageTitle("Datos Personales")
@Route(value = "datos-personales", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class DatosPersonalesView extends Composite<VerticalLayout> {
    private final NomencladoraService nomencladoraService; //inyeccion de dependencia
    private final PersonaService personaService; 
    private final LocalidadService localidadService;
    private final FichaService fichaService;

    private Span ventana;

    private Ficha fichaView;
    private Persona personaView;

    //componentes
    private TextField nombreT;
    private TextField apellidoT;
    private DatePicker fechaNacT;
    private TextField cuilT;
    private TextField dniT;
    private EmailField correoE;
    private ComboBox<Nomencladora> comboBoxGenero; 
    private ComboBox<Nomencladora> comboBoxOrientacion;
    private ToggleButton cambioRegistral;
    private ComboBox<String> comboBoxEstadocivil;
    private ComboBox<String> comboBoxLocalidadDoc;
    private TextField calleLegalT;
    private NumberField alturaLegalT;
    private TextField departamentoLegalT;
    private ComboBox<Localidad> comboBoxLocalidadReal;
    private TextField calleResidenciaT;
    private NumberField alturaResidenciaT;
    private TextField departamentoRealT;
    private TextField codigoAreaT;
    private TextField telefonoT;
    private TextField codigoAreaAlT ;
    private TextField telefonoAlT;
    private NumberField edadContacto;


    //atributos de sesión
    private Integer fichaId;
    private Boolean fichaEditable;

    public DatosPersonalesView(NomencladoraService nomencladoraS,PersonaService personaS,LocalidadService localidadS,FichaService fichaS) {
        nomencladoraService = nomencladoraS;
        personaService=personaS;
        localidadService=localidadS;
        fichaService=fichaS;
        //fin de inyección de dependencias
        
        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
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
        

        HorizontalLayout layoutRow = new HorizontalLayout();
        layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        field.setEnabled(false);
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
        field.setHeight("30px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        //formulario
        FormLayout formLayout = new FormLayout();
        getContent().setWidth("80%");
        getContent().getStyle().set("flex-grow", "1");
        getContent().setAlignItems(Alignment.CENTER);
        
        this.inicializarComponentes();
        personaView=new Persona();
        if(fichaId!=0){

        fichaView=fichaS.obtenerPorId(fichaId);
        personaView=fichaView.getPersonaPersona();
        this.poblarComponentes();
        }

        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        Upload upload = new Upload(archivo);
        
        upload.setUploadButton(new Button("Subir Archivo"));
        //js para que cambie el label del drop
        upload.getElement().executeJs("setTimeout(() => {" +
        "const upload = document.querySelector('vaadin-upload');" +
        "if (upload) {" +
        "   const dropArea = upload.shadowRoot.querySelector('[part=drop-label]');" +
        "   if (dropArea) {" +
        "       dropArea.textContent = 'Soltar Archivo';" +
        "   }" +
        "}" +
        "}, 0);");
    

        Button  buttonPrimary = new Button("Primary");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setText("Actualizar Datos");
        buttonPrimary.addClickListener(e -> {
            this.actualizarPersona();
        });

        
        
        //accion de la subida del archivo va aca
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            InputStream inputStream = archivo.getInputStream(fileName);

            // Do something with the file data
            // processFile(inputStream, fileName);
        });
        
        //centro los elementos
        getContent().setAlignItems(Alignment.CENTER);
        formLayout.add(apellidoT,nombreT,fechaNacT,cuilT,dniT,correoE,comboBoxGenero,comboBoxOrientacion,cambioRegistral,
        comboBoxEstadocivil,comboBoxLocalidadDoc,calleLegalT,alturaLegalT,departamentoLegalT,comboBoxLocalidadReal,
        calleResidenciaT,alturaResidenciaT,departamentoRealT,codigoAreaT,telefonoT,codigoAreaAlT,telefonoAlT,edadContacto,upload);
        formLayout.setResponsiveSteps(
                // Use one column by default
                new ResponsiveStep("0", 1),
                // Use two columns, if the layout's width exceeds 320px
                new ResponsiveStep("320px", 2),
                // Use three columns, if the layout's width exceeds 500px
                new ResponsiveStep("300px", 3));

        SplitLayout splitLayout = new SplitLayout(formLayout, new Div());
        getContent().add(splitLayout,buttonPrimary);
    }

    public void poblarComponentes(){
        nombreT.setValue(personaView.getNombre() != null ? personaView.getNombre() : "");
        apellidoT.setValue(personaView.getApellido() != null ? personaView.getApellido() : "");
        fechaNacT.setValue(personaView.getFNac() != null ? personaView.getFNac() : LocalDate.of(1900,01,01));
        cuilT.setValue(personaView.getCuil() != null ? personaView.getCuil() : "");
        dniT.setValue(personaView.getNrodoc());
        correoE.setValue(personaView.getMail() != null ? personaView.getMail() : "");
        cambioRegistral.setValue(personaView.getCambioRegistral() != null ? personaView.getCambioRegistral() : false);
        comboBoxEstadocivil.setValue(personaView.getEstadoCivil());
        comboBoxLocalidadDoc.setValue(personaView.getLocalidadDni());
        calleLegalT.setValue(personaView.getCalleLegal() != null ? personaView.getCalleLegal() : "");
        alturaLegalT.setValue(personaView.getNroLegal() != null ? (double) personaView.getNroLegal() : 0); // Assuming it's a Double type
        comboBoxLocalidadReal.setValue(personaView.getLocalidadReal());
        calleResidenciaT.setValue(personaView.getCalleResidencia() != null ? personaView.getCalleResidencia() : "");
        alturaResidenciaT.setValue(personaView.getNroResidencia() != null ? (double) personaView.getNroResidencia() : 0); // Assuming it's a Double type
        codigoAreaT.setValue(personaView.getCodArea() != null ? personaView.getCodArea() : "");
        telefonoT.setValue(personaView.getTelefono() != null ? personaView.getTelefono() : "");
        codigoAreaAlT.setValue(personaView.getCodAreaOtro() != null ? personaView.getCodAreaOtro() : "");
        telefonoAlT.setValue(personaView.getTelefonoOtro() != null ? personaView.getTelefonoOtro() : "");
        edadContacto.setValue(personaView.getEdad1erContacto() != null ? (double)personaView.getEdad1erContacto() : 0); // Assuming it's a Double type
        comboBoxGenero.setValue(personaView.getGeneroNomencladora());
        comboBoxOrientacion.setValue(personaView.getOrientacionSexualNomencladora());
        departamentoLegalT.setValue(personaView.getDeptoInternoLegal() != null ? personaView.getDeptoInternoLegal() : "");
        departamentoRealT.setValue(personaView.getDeptoInternoReal() != null ? personaView.getDeptoInternoReal() : "");

    }
    private void inicializarComponentes() {
        nombreT = new TextField("Nombre");
        apellidoT = new TextField("Apellido");
        fechaNacT = new DatePicker("Fecha de nacimiento");
        cuilT = new TextField("CUIL");
        dniT = new TextField("DNI");
        dniT.setEnabled(false);
        correoE = new EmailField("Correo Electrónico");
        cambioRegistral = new ToggleButton("Cambio registral?");
        comboBoxEstadocivil = new ComboBox<String>("Estado civil");
        comboBoxEstadocivil.setItems(List.of("Casada/o/e","En pareja","Soltera/o/e","Viuda/o/e"));
        comboBoxLocalidadDoc = new ComboBox<String>("Localidad documento");
        comboBoxLocalidadDoc.setItems(localidadService.obtenerNombresLocalidades());
        comboBoxLocalidadDoc.setAllowCustomValue(true);// por si en el dni figura en otra prov

        calleLegalT = new TextField("Calle del documento");
        alturaLegalT = new NumberField("Altura");
        departamentoLegalT = new TextField("Departamento/interno documento");

        List<Localidad> listLocalidades;
        listLocalidades=localidadService.traerTodas();
        comboBoxLocalidadReal = new ComboBox<Localidad>("Localidad real"); //es el de residencia
        comboBoxLocalidadReal.setItems(listLocalidades);
        comboBoxLocalidadReal.setItemLabelGenerator(Localidad::getLocalidad);

        calleResidenciaT = new TextField("Calle real");
        alturaResidenciaT = new NumberField("Altura real");
        departamentoRealT = new TextField("Departamento/interno real");
        codigoAreaT = new TextField("Código de Area");
        codigoAreaT.setHelperText("sin 0");
        telefonoT = new TextField("Teléfono");
        codigoAreaAlT = new TextField("Código de Area - alternativo");
        codigoAreaAlT.setHelperText("sin 0");
        telefonoAlT = new TextField("Teléfono - alternativo");
        edadContacto = new NumberField("Edad en el primer contacto");

        List<Nomencladora> listNomencladoras;

        listNomencladoras=nomencladoraService.obtenerPorTipo(TipoNomecladora.TIPO_GENERO.toString());
        comboBoxGenero = new ComboBox<>("Género");
        comboBoxGenero.setItems(listNomencladoras);
        comboBoxGenero.setItemLabelGenerator(Nomencladora::getDescripcion);
        

        listNomencladoras=nomencladoraService.obtenerPorTipo(TipoNomecladora.TIPO_ORIENTACION.toString());
        comboBoxOrientacion = new ComboBox<>("Orientación sexual");
        comboBoxOrientacion.setItems(listNomencladoras);
        comboBoxOrientacion.setItemLabelGenerator(Nomencladora::getDescripcion);
 
    }

    private void actualizarPersona(){
        if(fichaEditable){
            personaView.setNombre(nombreT.getValue());
            personaView.setApellido(apellidoT.getValue());
            personaView.setFNac(fechaNacT.getValue());
            personaView.setCuil(cuilT.getValue());
            personaView.setMail(correoE.getValue());
            personaView.setCambioRegistral(cambioRegistral.getValue());
            personaView.setEstadoCivil(comboBoxEstadocivil.getValue());
            personaView.setLocalidadDni(comboBoxLocalidadDoc.getValue());
            personaView.setCalleLegal(calleLegalT.getValue());
            personaView.setNroLegal((int)Math.round(alturaLegalT.getValue()));
            personaView.setLocalidadReal(comboBoxLocalidadReal.getValue());
            personaView.setCalleResidencia(calleResidenciaT.getValue());
            personaView.setNroResidencia((int)Math.round(alturaResidenciaT.getValue()));
            personaView.setDeptoInternoLegal(departamentoLegalT.getValue());
            personaView.setDeptoInternoReal(departamentoRealT.getValue());
            personaView.setCodArea(codigoAreaT.getValue());
            personaView.setTelefono(telefonoT.getValue());
            personaView.setCodAreaOtro(codigoAreaAlT.getValue()); 
            personaView.setTelefonoOtro(telefonoAlT.getValue());
            personaView.setEdad1erContacto((int)Math.round(edadContacto.getValue()));
            personaView.setGeneroNomencladora(comboBoxGenero.getValue());
            personaView.setOrientacionSexualNomencladora(comboBoxOrientacion.getValue());

        } else {
            Notification.show("No tiene permiso para editar en esta ficha");
        }

        personaService.actualizarPersona(personaView);

    }
/*
    record SampleItem(String value, String label, Boolean disabled) {
    }
*/
}
