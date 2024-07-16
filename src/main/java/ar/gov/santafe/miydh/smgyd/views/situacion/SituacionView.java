package ar.gov.santafe.miydh.smgyd.views.situacion;

import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.IntervencionService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

@PageTitle("Situacion")
@Route(value = "situacion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)

public class SituacionView extends Composite<VerticalLayout> {

    private final IntervencionService intervencionService;
    private final FichaService fichaService;
    private final SituacionService situacionService;
    private final NomencladoraService nomencladoraService;
    private final EquipoService equipoService;
    private final UserService userService;
    private final IntegranteEquipoService integranteEquipoService;

    private List<Situacion> situacionesList;
    private List<IntegranteEquipo> listIntegrantes;
    private List<IntegranteEquipo> listIntegrantesInter;
    private Situacion situacionView;
    private ComboBox<Equipo> comboEquipo;
    private ComboBox<IntegranteEquipo> comboIntegEquipo;
    private ComboBox<Nomencladora> comboMotivo = new ComboBox<Nomencladora>("Motivo de Contacto");
    private ComboBox<Nomencladora> comboTipoContacto = new ComboBox<Nomencladora>("Tipo de Contacto");

    VerticalLayout layoutColSituacion = new VerticalLayout();
    VerticalLayout layoutColListado = new VerticalLayout();
    HorizontalLayout layoutRowContenedor = new HorizontalLayout();

    DatePicker fechaContactoDatePicker;
    TextArea descripcionSituacionTextArea; // descripcion situacion
    TextField referenciaTextField; // referencia
    TextField observacionesTextArea; // observaciones

    Button nuevaSituacion, cancelarNuevaSituacion;
    H5 situacionTittle;
    HorizontalLayout intervencionDerivacHorizontalLayout;
    Button intervencionButton,crearButton, actualizarButton;

    // componentes listSituacion
    
    H5 listSituacionTittle;
    Grid<Situacion> gridSituacion;

    private Integer fichaId;
    private Boolean fichaEditable;

    public SituacionView(UserService userS, IntervencionService intervencionS, FichaService fichaS, NomencladoraService nomecladoraS,SituacionService situacionS,EquipoService equipoS,IntegranteEquipoService integranteES) {

        userService=userS;
        intervencionService=intervencionS;
        fichaService = fichaS;
        situacionService = situacionS;
        situacionesList = new ArrayList<Situacion>();
        nomencladoraService = nomecladoraS;
        equipoService=equipoS;
        integranteEquipoService=integranteES;

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            Span ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        // componentes ficha numero
        HorizontalLayout layoutRow = new HorizontalLayout();
        layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        // field.setEnabled(false);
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
        field.getStyle().setBackgroundColor("#d2b4de"); // layoutColListado.setWidth("75%");
        field.getStyle().setFontSize("18px");

        layoutRow.add(h5);
        layoutRow.add(field);
        getContent().add(layoutRow);

        inicializarComponentes();
      
        layoutRowContenedor.setWidthFull();

        getContent().add(layoutRowContenedor);
        layoutRowContenedor.add(layoutColSituacion, layoutColListado);
    }

    private void poblarCamposSituacion() {
        
        referenciaTextField.setValue(situacionView.getReferencia());
        fechaContactoDatePicker.setValue(situacionView.getFechaContacto());
        fechaContactoDatePicker.setReadOnly(true);
        comboTipoContacto.setValue(situacionView.getTipoContactoNomencladora());
        comboEquipo.setValue(situacionView.getEquipo());
        comboEquipo.setReadOnly(true);
        comboIntegEquipo.setValue(situacionView.getIntegranteEquipo());
        comboIntegEquipo.setReadOnly(true);
        comboMotivo.setValue(situacionView.getMotivoContactoNomencladora());
        observacionesTextArea.setValue(situacionView.getObservaciones()!= null ? situacionView.getObservaciones(): "");
        descripcionSituacionTextArea.setValue(situacionView.getDescripcionSituacion()!= null ? situacionView.getDescripcionSituacion(): "");

        situacionTittle.setText("Situación: \"" + situacionView.getReferencia() + "\" del día: "
                + situacionView.getFechaContacto().toString());

    }

    private void inicializarComponentes() {
        nuevaSituacion = new Button("Crear una nueva situación");
        cancelarNuevaSituacion = new Button("Cancelar");
        cancelarNuevaSituacion.setVisible(false);
        actualizarButton = new Button("Actualizar Situación");
        crearButton = new Button("Crear Situación");
        actualizarButton.setVisible(false);
        actualizarButton.addClickListener(e->{
            situacionView.setReferencia(referenciaTextField.getValue());
            situacionView.setTipoContactoNomencladora(comboTipoContacto.getValue());
            situacionView.setMotivoContactoNomencladora(comboMotivo.getValue());
            situacionView.setObservaciones(observacionesTextArea.getValue());
            situacionView.setDescripcionSituacion(descripcionSituacionTextArea.getValue());
            try{
                situacionService.actualizarSituacion(situacionView);
            } catch (Exception l){
                Notification notification = new Notification("No se ha podido actualizar la información", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
            notification.open();
            }
            
            Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
        });
        crearButton.setVisible(false);
        situacionTittle = new H5("Seleccione una situación o cree una nueva");
        intervencionButton=new Button("Ver anteriores o crear intervenciones");


        intervencionDerivacHorizontalLayout=new HorizontalLayout(intervencionButton);
        intervencionDerivacHorizontalLayout.setVisible(false);
        
        HorizontalLayout layoutRow1 = new HorizontalLayout();
        HorizontalLayout layoutRow2 = new HorizontalLayout();
      
        fechaContactoDatePicker = new DatePicker("Fecha de contacto");
        fechaContactoDatePicker.setWidth("20VW");
        referenciaTextField = new TextField("Referencia");

        List<Nomencladora> listNomencladoras;
        listNomencladoras = nomencladoraService.obtenerPorTipo("TIPO_CONTACTO");
        comboTipoContacto.setItems(listNomencladoras);
        comboTipoContacto.setItemLabelGenerator(Nomencladora::getDescripcion);

        List<Equipo> listEquipos;
        listEquipos=equipoService.traerTodos();
        listIntegrantes=new ArrayList<IntegranteEquipo>();
        listIntegrantes=integranteEquipoService.traerPorEquipo(listEquipos.get(0));

        comboIntegEquipo = new ComboBox<IntegranteEquipo>("Integrante equipo");
        comboIntegEquipo.setItems(listIntegrantes);
        comboIntegEquipo.setItemLabelGenerator(integranteEquipo -> {
            User user = integranteEquipo.getUser();
            return user.getName();
        });
        
        comboEquipo = new ComboBox<Equipo>("Equipo");
        comboEquipo.setItems(listEquipos);
        comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboEquipo.setValue(listEquipos.get(0));
        comboEquipo.addValueChangeListener(v ->{
            if(v.getValue()!=null)
                listIntegrantes=integranteEquipoService.traerPorEquipo(v.getValue());
        });
 
        
        
        List<Nomencladora> listMotivos;
        listMotivos = nomencladoraService.obtenerPorTipo("MOTIVO_CONTACTO");
        comboMotivo.setItems(listMotivos);
        comboMotivo.setItemLabelGenerator(Nomencladora::getDescripcion);
      
        descripcionSituacionTextArea = new TextArea("Descripción de la situación");
        observacionesTextArea = new TextField("Observaciones");
        

        intervencionDerivacHorizontalLayout = new HorizontalLayout(intervencionButton);
        intervencionDerivacHorizontalLayout.setVisible(false);
        referenciaTextField.setVisible(false);
        fechaContactoDatePicker.setVisible(false);
        comboTipoContacto.setVisible(false);
        comboEquipo.setVisible(false);
        comboIntegEquipo.setVisible(false);
        comboMotivo.setVisible(false);
        descripcionSituacionTextArea.setVisible(false);
        observacionesTextArea.setVisible(false);
        actualizarButton.setVisible(false);
        descripcionSituacionTextArea.setValue("");
        observacionesTextArea.setValue("");
        layoutRow1.addClassName(Gap.MEDIUM);
        layoutRow1.setWidth("95%");
        layoutRow1.getStyle().set("flex-grow", "1");
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("95%");
        layoutRow2.getStyle().set("flex-grow", "1");
        layoutRow1.add(nuevaSituacion, situacionTittle);
        layoutRow2.add(situacionTittle);

        HorizontalLayout layoutButtonNvaSituacion = new HorizontalLayout();
        layoutButtonNvaSituacion.addClassName(Gap.MEDIUM);
        layoutButtonNvaSituacion.setJustifyContentMode(JustifyContentMode.END);
        layoutButtonNvaSituacion.setWidth("90%");
        layoutButtonNvaSituacion.getStyle().set("flex-grow", "1");
        layoutButtonNvaSituacion.add(crearButton, cancelarNuevaSituacion);

        HorizontalLayout layoutRowReferencia = new HorizontalLayout();
        layoutRowReferencia.addClassName(Gap.MEDIUM);
        layoutRowReferencia.setWidthFull();
        referenciaTextField.setWidth("90%");
        layoutRowReferencia.getStyle().set("flex-grow", "1");
        layoutRowReferencia.add(referenciaTextField);

        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("100%");
        layoutRow3.getStyle().set("flex-grow", "1");
        layoutRow3.add(fechaContactoDatePicker);
        comboTipoContacto.setWidth("300px");
        layoutRow3.add(comboTipoContacto);
        comboEquipo.setWidth("300px");
        comboIntegEquipo.setWidth("300px");
        comboMotivo.setWidth("300px");

        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.addClassName(Gap.MEDIUM);
        layoutRow4.getStyle().set("flex-grow", "1");
        layoutRow4.add(comboEquipo);
        layoutRow4.add(comboIntegEquipo);

        descripcionSituacionTextArea.setWidth("480px");
        descripcionSituacionTextArea.setHeight("150px");
        descripcionSituacionTextArea.setMaxLength(255);
        descripcionSituacionTextArea.setValueChangeMode(ValueChangeMode.EAGER);
        descripcionSituacionTextArea.addValueChangeListener(e -> {
            e.getSource()
                    .setHelperText(e.getValue().length() + "/" + 255);
        });
        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.addClassName(Gap.MEDIUM);
        layoutRow5.getStyle().set("flex-grow", "1");
        layoutRow5.add(comboMotivo);
        layoutRow5.add(descripcionSituacionTextArea);

        observacionesTextArea.setWidth("800px");
        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.addClassName(Gap.MEDIUM);
        layoutRow6.setWidth("95%");
        layoutRow6.getStyle().set("flex-grow", "1");
        layoutRow6.add(observacionesTextArea);

        HorizontalLayout layoutRow7 = new HorizontalLayout();
        layoutRow7.addClassName(Gap.MEDIUM);
        layoutRow7.setWidth("95%");
        layoutRow7.getStyle().set("flex-grow", "1");
        
        actualizarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        layoutRow7.setJustifyContentMode(JustifyContentMode.END);
        layoutRow7.add(actualizarButton);
        layoutRow7.setVisible(true);
        layoutColSituacion.add(layoutRow1, intervencionDerivacHorizontalLayout,layoutRow2, layoutRowReferencia, layoutRow3, layoutRow4, layoutRow5,
                layoutRow6, layoutRow7, layoutButtonNvaSituacion);

        listSituacionTittle = new H5("Histórico de situaciones");
        gridSituacion = new Grid<Situacion>(Situacion.class);
        gridSituacion.removeAllColumns();
        gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia").setWidth("60%");
        gridSituacion.addColumn(Situacion::getFechaContacto).setHeader("Fecha").setWidth("25%");
        gridSituacion.addComponentColumn(item -> {
            Button selectButton = new Button("");
            selectButton.setIcon(VaadinIcon.SEARCH_PLUS.create());
            selectButton.addClickListener(e -> {
                situacionView = item;
                
                intervencionDerivacHorizontalLayout.setVisible(true);
                nuevaSituacion.setVisible(true);
                crearButton.setVisible(false);
                cancelarNuevaSituacion.setVisible(false);
                actualizarButton.setVisible(true);

                referenciaTextField.setVisible(true);
                fechaContactoDatePicker.setVisible(true);
                comboTipoContacto.setVisible(true);
                comboEquipo.setVisible(true);
                comboIntegEquipo.setVisible(true);
                comboMotivo.setVisible(true);
                descripcionSituacionTextArea.setVisible(true);
                descripcionSituacionTextArea.setValue("");
                observacionesTextArea.setVisible(true);
                actualizarButton.setVisible(true);
                layoutRow7.setVisible(true);
                situacionView = item;
                poblarCamposSituacion();

            });
            HorizontalLayout buttonLayout = new HorizontalLayout(selectButton);
            return buttonLayout;
        }).setWidth("15%");

        nuevaSituacion.addClickListener(e -> {
            nuevaSituacion.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(true);
            layoutRow7.setVisible(false);
            crearButton.setVisible(true);

            situacionTittle.setText("Nueva situación: ");

            fechaContactoDatePicker.setValue(LocalDate.now());
            fechaContactoDatePicker.setReadOnly(false);
            comboTipoContacto.setVisible(true);
            comboEquipo.setVisible(true);
            comboEquipo.setReadOnly(false);
            comboIntegEquipo.setVisible(true);
            comboIntegEquipo.setReadOnly(false);
            comboMotivo.setVisible(true);
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(true);
            fechaContactoDatePicker.setVisible(true);
            descripcionSituacionTextArea.setVisible(true);
            observacionesTextArea.setVisible(true);

            intervencionDerivacHorizontalLayout.setVisible(false);
        });
        cancelarNuevaSituacion.addClickListener(e -> {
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
            comboTipoContacto.setVisible(false);
            comboMotivo.setVisible(false);
            comboEquipo.setVisible(false);
            comboIntegEquipo.setVisible(false);
            descripcionSituacionTextArea.setVisible(false);
            observacionesTextArea.setVisible(false);
            intervencionDerivacHorizontalLayout.setVisible(false);

        });
        crearButton.addClickListener(e -> {
            Ficha aFicha = fichaService.obtenerPorId(fichaId);
            // aqui agregar lógica de control de campos vacios
            situacionService.crearSituacion(aFicha, fechaContactoDatePicker.getValue(), referenciaTextField.getValue(),
                    descripcionSituacionTextArea.getValue(), observacionesTextArea.getValue(),comboEquipo.getValue(), comboIntegEquipo.getValue(), comboTipoContacto.getValue(),comboMotivo.getValue());
            actualizarListaSituaciones();
        });

        intervencionButton.addClickListener(e -> {
            // Construye la URL de la página de intervención
            this.ventanaIntervencion();
        });

        layoutColListado = new VerticalLayout();
        layoutColListado.add(listSituacionTittle, gridSituacion);
        layoutColListado.setWidth("58VW");

        actualizarListaSituaciones();
    }

    private void actualizarListaSituaciones() {
        situacionesList = situacionService.obtenerSituacions(fichaId);
        gridSituacion.setItems(situacionesList);
    }

    private void ventanaIntervencion(){
        Dialog intervencionesDialog=new Dialog("Situación: "+situacionView.getReferencia()+" - Ficha: "+fichaId);
        Button salirButton = new Button("Salir");
        salirButton.addClickListener(e -> {
            intervencionesDialog.close();
        });
        Button agregarIntButton = new Button("Agregar intervención");
        agregarIntButton.setVisible(false);
        agregarIntButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        //inicio parte izquierda
        DatePicker fechaIntervencionDatePicker = new DatePicker("Fecha de intervención");
        fechaIntervencionDatePicker.setWidth("20VW");

        List<Equipo> listEquipos;
        listEquipos=equipoService.traerTodos();
        listIntegrantesInter=new ArrayList<IntegranteEquipo>();
        listIntegrantesInter=integranteEquipoService.traerPorEquipo(listEquipos.get(0));
        comboIntegEquipo = new ComboBox<IntegranteEquipo>("Integrante equipo");
        comboIntegEquipo.setItems(listIntegrantesInter);
        comboIntegEquipo.setItemLabelGenerator(integranteEquipo -> {
            return integranteEquipo.getNombres();
        });        
        comboEquipo = new ComboBox<Equipo>("Equipo");
        comboEquipo.setItems(listEquipos);
        comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboEquipo.setValue(listEquipos.get(0));
        comboEquipo.addValueChangeListener(v ->{
            listIntegrantesInter=integranteEquipoService.traerPorEquipo(v.getValue());
        });
        HorizontalLayout rowEquipo=new HorizontalLayout(comboEquipo,comboIntegEquipo);

        TextArea accionaseguirTextArea = new TextArea("Acciones a Seguir");
        accionaseguirTextArea.setWidth("100%");
        TextArea observacionesTextArea = new TextArea("Observaciones");
        observacionesTextArea.setWidth("100%");

        fechaIntervencionDatePicker.setReadOnly(true);
        comboEquipo.setReadOnly(true);
        comboIntegEquipo.setReadOnly(true);
        accionaseguirTextArea.setReadOnly(true);
        observacionesTextArea.setReadOnly(true);

        VerticalLayout izquierdaVertical=new VerticalLayout(fechaIntervencionDatePicker,rowEquipo,accionaseguirTextArea,observacionesTextArea);
        //fin parte izquierda
        //parte derecha
        H4 tituloGrid = new H4("Historial de la situación");
        Button refreshGridIntervencion=new Button();
        refreshGridIntervencion.setIcon(VaadinIcon.REFRESH.create());
        
        HorizontalLayout titulosGrid=new HorizontalLayout(tituloGrid,refreshGridIntervencion);
        titulosGrid.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        Grid<Intervencion> intervencionesGrid = new Grid<Intervencion>(Intervencion.class);
        intervencionesGrid.removeAllColumns();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        intervencionesGrid.addColumn(intervencion->intervencion.getFechaIntervencion().format(formatter)).setHeader("Fecha")
                .setWidth("18%");
        intervencionesGrid.addColumn(Intervencion::getTipo).setHeader("Tipo")
                .setWidth("20%");
        intervencionesGrid.addColumn(Intervencion::getAccionesASeguir).setHeader("Referencia")
                .setWidth("62%");
        actualizarGridIntervenciones(intervencionesGrid);
        intervencionesGrid.asSingleSelect().addValueChangeListener(e ->{//o el select
            Intervencion seleccionada=e.getValue();
            if(seleccionada!=null){
                agregarIntButton.setVisible(false);
                fechaIntervencionDatePicker.setReadOnly(true);
                comboEquipo.setReadOnly(true);
                comboIntegEquipo.setReadOnly(true);
                accionaseguirTextArea.setReadOnly(true);
                observacionesTextArea.setReadOnly(true);
                //poblar cada campo con e.get de cada cosa
                fechaIntervencionDatePicker.setValue(seleccionada.getFechaIntervencion());
                comboEquipo.setValue(seleccionada.getEquipo());
                comboIntegEquipo.setValue(seleccionada.getIntegranteEquipo());
                accionaseguirTextArea.setValue(seleccionada.getAccionesASeguir());
                observacionesTextArea.setValue(seleccionada.getObservaciones());
            }
        });
        intervencionesGrid.setWidth("700px");
        intervencionesGrid.setHeight("300px");
        refreshGridIntervencion.addClickListener(e->{
            this.actualizarGridIntervenciones(intervencionesGrid);
        });
        VerticalLayout derechaVertical = new VerticalLayout(titulosGrid,intervencionesGrid);
        //fin parte derecha

        HorizontalLayout cuerpo =new HorizontalLayout(izquierdaVertical,derechaVertical);

        Button derivarButton = new Button("Derivar esta situación");
        derivarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        derivarButton.setIcon(VaadinIcon.ROAD_BRANCH.create());
        Button nuevaIntervencionButton= new Button("Cargar una intervención");
        nuevaIntervencionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nuevaIntervencionButton.setIcon(VaadinIcon.PLUS.create());
        HorizontalLayout rowAcciones=new HorizontalLayout(derivarButton,nuevaIntervencionButton);

        nuevaIntervencionButton.addClickListener(e->{
            IntegranteEquipo integranteEquipoValue=this.obtenerIntegranteEquipo();
            comboIntegEquipo.setItems(integranteEquipoService.obtenerPorEquipo(integranteEquipoValue.getEquipoEquipo()));

            fechaIntervencionDatePicker.setReadOnly(false);
            fechaIntervencionDatePicker.clear();
            //estos dos se tienen que completar con el usuario loggeado
            comboEquipo.setReadOnly(false);
            comboIntegEquipo.setReadOnly(false);
            comboEquipo.setEnabled(false);
            comboIntegEquipo.setEnabled(true);//puede cargarla como un integrante del equipo que no tiene usuario
            comboEquipo.setValue(integranteEquipoValue.getEquipoEquipo());
            comboIntegEquipo.setValue(integranteEquipoValue);


            accionaseguirTextArea.setReadOnly(false);
            accionaseguirTextArea.clear();
            observacionesTextArea.setReadOnly(false);
            observacionesTextArea.clear();

            agregarIntButton.setVisible(true);
            actualizarGridIntervenciones(intervencionesGrid);
        });
        //logica de creación de nuevas intervenciones
        agregarIntButton.addClickListener(e->{
            LocalDate fechaIntervencion;
            String accionesAseguir;
            String observaciones;
            Equipo equipoUsr;
            IntegranteEquipo integranteEquipoUsr;
            Boolean flag=true;
            if(fechaIntervencionDatePicker.getValue()==null){
                flag=false;
                Notification notification = new Notification("Error. Complete el campo fecha", 2500,
                    Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            }else if(accionaseguirTextArea.getValue()==null||accionaseguirTextArea.getValue().length()<1){
                flag=false;
                Notification notification = new Notification("Error. Complete el campo acciones a seguir", 2500,
                    Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            }
            fechaIntervencion=fechaIntervencionDatePicker.getValue();
            accionesAseguir=accionaseguirTextArea.getValue();
            if(observacionesTextArea.getValue()==null){
                observaciones="";
            } else {
                observaciones=observacionesTextArea.getValue();
            }
            equipoUsr=comboEquipo.getValue();
            integranteEquipoUsr=comboIntegEquipo.getValue();
            if (flag){
                if(intervencionService.crearIntervencion(fechaIntervencion,situacionView,accionesAseguir,observaciones,equipoUsr,integranteEquipoUsr,"Intervención")){
                    Notification notification = new Notification("La intervención se guardó correctamente", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                notification.open();
                }else {
                    Notification notification = new Notification("Error interno. Ref: 'Crear Intervención'. Comuníquese con su sectorial de informática.", 2500,
                        Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }
                actualizarGridIntervenciones(intervencionesGrid);
            }
        });

        derivarButton.addClickListener(e ->{
            this.ventanaDerivacion();
            actualizarGridIntervenciones(intervencionesGrid);
        });

        intervencionesDialog.add(rowAcciones,cuerpo);
        intervencionesDialog.getFooter().add(agregarIntButton,salirButton);
        intervencionesDialog.open();
    }

    private void ventanaDerivacion() {
        Dialog dialogDerivacion =new Dialog("Derivación");
        dialogDerivacion.setWidth("30%");
        Button aceptaDerivar=new Button ("Cargar derivación");
        Button cancelaDerivar=new Button ("Cancelar");
        ComboBox<String> comboTipoDerivacion=new ComboBox<String>("Tipo de derivación:");
        ComboBox<Equipo> equiposComboDerivacion=new ComboBox<Equipo>("Equipo de destino:");
        TextField destinoExternoDerivacion=new TextField("Organismo externo de destino:");
        TextField motivoDerivacion=new TextField("Motivo de la derivación:");
        comboTipoDerivacion.setWidth("70%");
        equiposComboDerivacion.setWidthFull();
        destinoExternoDerivacion.setWidthFull();
        motivoDerivacion.setWidthFull();
        VerticalLayout cuerpoDialog=new VerticalLayout(comboTipoDerivacion,equiposComboDerivacion,destinoExternoDerivacion,motivoDerivacion);
        comboTipoDerivacion.setItems(List.of("A otro equipo","A organismo externo"));
        comboTipoDerivacion.setValue("A organismo externo");
        equiposComboDerivacion.setVisible(false);
        comboTipoDerivacion.addValueChangeListener(e->{
            if (e.getValue().equals("A organismo externo")){
                equiposComboDerivacion.setVisible(false);
                destinoExternoDerivacion.setVisible(true);
            } else {
                equiposComboDerivacion.setVisible(true);
                destinoExternoDerivacion.setVisible(false);
            }
        });

        aceptaDerivar.addClickListener(e->{
            if(comboTipoDerivacion.getValue().equals("A organismo externo")){
                //valido todos los campos que son de organismo externo
                if(destinoExternoDerivacion.getValue()==null&&destinoExternoDerivacion.getValue().length()<1){
                    Notification notification = new Notification("Error. Complete el organismo de destino", 2500,
                    Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }else if(motivoDerivacion.getValue()==null&&motivoDerivacion.getValue().length()<1){
                    Notification notification = new Notification("Error. Complete el organismo de destino", 2500,
                    Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else {
                    if(intervencionService.crearIntervencion(LocalDate.now(),situacionView,"Derivada a: "+destinoExternoDerivacion.getValue(),motivoDerivacion.getValue(),situacionView.getEquipo(),situacionView.getIntegranteEquipo(),"Derivación")){
                        Notification notification = new Notification("La intervención se guardó correctamente", 3000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                    dialogDerivacion.close();
                    }else {
                        Notification notification = new Notification("Error interno. Ref: 'Crear Intervención'. Comuníquese con su sectorial de informática.", 2500,
                            Position.TOP_CENTER);
                        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                        notification.open();
                    }

                }
            } else {//es entre equipos pendiente hasta tener equipos

            }
        });
        cancelaDerivar.addClickListener(e->{
            dialogDerivacion.close();
        });

        dialogDerivacion.add(cuerpoDialog);
        dialogDerivacion.getFooter().add(aceptaDerivar,cancelaDerivar);
        dialogDerivacion.open();
    }

    private void actualizarGridIntervenciones(Grid<Intervencion> intervencionesGrid) {
        intervencionesGrid.setItems(intervencionService.obtenerPorSituacion(situacionView));
    }

    private IntegranteEquipo obtenerIntegranteEquipo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username=auth.getName();
        User loggedUser= userService.buscarPorUsername(username);
        return integranteEquipoService.obtenerPorUser(loggedUser);
    }

}
