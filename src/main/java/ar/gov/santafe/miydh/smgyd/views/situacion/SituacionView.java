package ar.gov.santafe.miydh.smgyd.views.situacion;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.UiUtils;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.DerivacionService;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.IntervencionService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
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
import com.vaadin.flow.component.dependency.CssImport;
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
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;

@PageTitle("Situacion")
@Route(value = "situacion", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
@Uses(Icon.class)

public class SituacionView extends Composite<VerticalLayout> {

    private final IntervencionService intervencionService;
    private final FichaService fichaService;
    private final SituacionService situacionService;
    private final NomencladoraService nomencladoraService;
    private final EquipoService equipoService;
    private final UserService userService;
    private final IntegranteEquipoService integranteEquipoService;
    private final DerivacionService derivacionService;
    private final ArchivoAdjuntoService aas;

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
   // Button intervencionButton, crearButton, actualizarButton, verAgregarAdjuntoButton;
    HorizontalLayout filaBotonesLayout;
    // componentes listSituacion

    H5 listSituacionTittle;
    Grid<Situacion> gridSituacion;
    H5 listDerivacionTittle;
    H5 listIntervencionTittle;
    Grid<Derivacion> gridDerivaciones;
    Grid<Intervencion> gridIntervenciones;

    private Long id;
    
    private Integer fichaId;
    private LocalDate fechafallecido;
    // private Boolean fichaEditable;
    private Button derivarButton;
    private Button crearButton;
    private Button intervencionButton;
    private Button verAgregarAdjuntoButton;
    private Button actualizarButton;
    HorizontalLayout intervencionDerivacHorizontalLayout_B;

    public SituacionView(ArchivoAdjuntoService aaS, UserService userS, DerivacionService dService,
            IntervencionService intervencionS, FichaService fichaS, NomencladoraService nomecladoraS,
            SituacionService situacionS, EquipoService equipoS, IntegranteEquipoService integranteES) {

        userService = userS;
        intervencionService = intervencionS;
        fichaService = fichaS;
        situacionService = situacionS;
        situacionesList = new ArrayList<Situacion>();
        nomencladoraService = nomecladoraS;
        equipoService = equipoS;
        derivacionService = dService;
        integranteEquipoService = integranteES;
        aas = aaS;

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            // fichaEditable = (boolean)
            // VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            // fichaEditable = false;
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
        /*----------------- */
         // componentes ficha numero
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

        if(fichaId!=0){
                inicializarComponentes();
                layoutRowContenedor.setWidthFull();
                layoutColSituacion.setWidth("50%"); 
                layoutColSituacion.setHeight(null); // 👈 importante

                // Columna derecha → que se estire
                layoutColListado.setWidth("50%");
                layoutColListado.setHeightFull(); // este sí puede crecer
            VerticalLayout mainLayout = new VerticalLayout();

            // Fila 1 → botones
            intervencionButton.setVisible(true);
            verAgregarAdjuntoButton.setVisible(true);
            intervencionDerivacHorizontalLayout_B = new HorizontalLayout( nuevaSituacion);
            intervencionDerivacHorizontalLayout_B.setWidthFull();
            
            // Fila 2 → tus dos columnas
            HorizontalLayout layoutRowContenedor = new HorizontalLayout(
                layoutColSituacion, layoutColListado
            );
            layoutRowContenedor.setWidthFull();
            layoutRowContenedor.setFlexGrow(1, layoutColSituacion);
            layoutRowContenedor.setFlexGrow(1, layoutColListado);
            
            // Armo el orden: primero botones, después columnas
            mainLayout.add(intervencionDerivacHorizontalLayout_B, layoutRowContenedor);
            mainLayout.setSizeFull();
            getContent().add(mainLayout);

                // 🔹 Listener para mostrar botones al seleccionar
            gridSituacion.addSelectionListener(event -> {
                if (event.getFirstSelectedItem().isPresent()) {
                    derivarButton.setVisible(true);
                    intervencionButton.setVisible(true);
                    verAgregarAdjuntoButton.setVisible(true);

                    // También los agrego al layout si no estaban
                    if (!intervencionDerivacHorizontalLayout_B.getChildren()
                            .anyMatch(c -> c.equals(derivarButton))) {
                        intervencionDerivacHorizontalLayout_B.add(
                            derivarButton, intervencionButton, verAgregarAdjuntoButton
                        );
                    }
                } else {
                    derivarButton.setVisible(false);
                    intervencionButton.setVisible(false);
                    verAgregarAdjuntoButton.setVisible(false);
                }
            });
        }

    }

    private void poblarCamposSituacion() {

        referenciaTextField.setValue(situacionView.getReferencia());
        fechaContactoDatePicker.setValue(situacionView.getFechaContacto());
        fechaContactoDatePicker.setReadOnly(false);
        comboTipoContacto.setValue(situacionView.getTipoContactoNomencladora());
        comboEquipo.setValue(situacionView.getEquipo());
        comboEquipo.setReadOnly(true);
        comboIntegEquipo.setValue(situacionView.getIntegranteEquipo());
        comboIntegEquipo.setReadOnly(true);
        comboMotivo.setValue(situacionView.getMotivoContactoNomencladora());
        observacionesTextArea
                .setValue(situacionView.getObservaciones() != null ? situacionView.getObservaciones() : "");
        descripcionSituacionTextArea.setValue(
                situacionView.getDescripcionSituacion() != null ? situacionView.getDescripcionSituacion() : "");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        situacionTittle.setText("Situación: \"" + situacionView.getReferencia() + "\" del día: "
        // + situacionView.getFechaContacto().toString());
                + situacionView.getFechaContacto().format(formatter).toString());
    }

    private void inicializarComponentes() {
        nuevaSituacion = new Button("Crear una nueva situación");
        nuevaSituacion.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nuevaSituacion.setIcon(VaadinIcon.PLUS_SQUARE_O.create());
        derivarButton = new Button("Derivar esta situación");
        derivarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        derivarButton.setIcon(VaadinIcon.ROAD_BRANCH.create());
        derivarButton.setVisible(false);
        HorizontalLayout rowCrearDerivar = new HorizontalLayout(nuevaSituacion);
        cancelarNuevaSituacion = new Button("Cancelar");
        cancelarNuevaSituacion.setVisible(false);
        actualizarButton = new Button("Actualizar Situación");
        crearButton = new Button("Crear Situación");
        actualizarButton.setVisible(false);
        actualizarButton.addClickListener(e -> {
            situacionView.setReferencia(referenciaTextField.getValue());
            situacionView.setFechaContacto(fechaContactoDatePicker.getValue());
            situacionView.setTipoContactoNomencladora(comboTipoContacto.getValue());
            situacionView.setMotivoContactoNomencladora(comboMotivo.getValue());
            situacionView.setObservaciones(observacionesTextArea.getValue());
            situacionView.setDescripcionSituacion(descripcionSituacionTextArea.getValue());
            if (referenciaTextField.getValue() == null || referenciaTextField.getValue().length() < 2) {
                Notification notification = new Notification("Por favor complete la referencia", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (descripcionSituacionTextArea.getValue() == null
                    || descripcionSituacionTextArea.getValue().length() < 2) {
                Notification notification = new Notification("Por favor complete la descripción", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } /*else if (!verificaTieneSituacionEquipo(situacionView)) {
                Notification notification = new Notification("El equipo al que pertenece no posee esta situación", 4000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else {*/
                try {
                    situacionService.actualizarSituacion(situacionView);
                } catch (Exception l) {
                    Notification notification = new Notification("No se ha podido actualizar la información", 3000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a verde
                    notification.open();
                }
                this.actualizarGridSituaciones();
                Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                notification.open();
           // }

        });
        crearButton.setVisible(false);
        situacionTittle = new H5("Seleccione una situación o cree una nueva");
        intervencionButton = new Button("Ver anteriores o crear intervenciones");
        intervencionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        intervencionButton.setIcon(VaadinIcon.CLOCK.create());
        verAgregarAdjuntoButton = new Button("Ver o agregar archivos adjuntos");
        verAgregarAdjuntoButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        verAgregarAdjuntoButton.setIcon(VaadinIcon.FILE_SEARCH.create());
        intervencionButton.setVisible(false);
        verAgregarAdjuntoButton.setVisible(false);

        HorizontalLayout layoutRow1 = new HorizontalLayout();

        fechaContactoDatePicker = new DatePicker("Fecha de contacto");
        fechaContactoDatePicker.setWidth("50%");
        referenciaTextField = new TextField("Motivo de consulta");
        referenciaTextField.setWidthFull();

        List<Nomencladora> listNomencladoras;
        listNomencladoras = nomencladoraService.obtenerPorTipo("TIPO_CONTACTO");
        comboTipoContacto.setItems(listNomencladoras);
        comboTipoContacto.setItemLabelGenerator(Nomencladora::getDescripcion);

        List<Equipo> listEquipos;
        listEquipos = equipoService.traerTodos();
        listIntegrantes = new ArrayList<IntegranteEquipo>();
        listIntegrantes = integranteEquipoService.traerPorEquipo(listEquipos.get(0));

        comboIntegEquipo = new ComboBox<IntegranteEquipo>("Integrante equipo");
        comboIntegEquipo.setItems(listIntegrantes);
        comboIntegEquipo.setItemLabelGenerator(integranteEquipo -> {
            return integranteEquipo.getNombres();
        });

        comboEquipo = new ComboBox<Equipo>("Equipo");
        comboEquipo.setItems(listEquipos);
        comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboEquipo.setValue(listEquipos.get(0));
        comboEquipo.addValueChangeListener(v -> {
            if (v.getValue() != null)
                listIntegrantes = integranteEquipoService.traerPorEquipo(v.getValue());
        });
        comboEquipo.setReadOnly(true);

        List<Nomencladora> listMotivos;
        listMotivos = nomencladoraService.obtenerPorTipo("MOTIVO_CONTACTO");
        comboMotivo.setItems(listMotivos);
        comboMotivo.setItemLabelGenerator(Nomencladora::getDescripcion);

        descripcionSituacionTextArea = new TextArea("Descripción de la situación");
        descripcionSituacionTextArea.setWidthFull();
        descripcionSituacionTextArea.setHeight("140px");
        descripcionSituacionTextArea.setValueChangeMode(ValueChangeMode.EAGER);
    
        observacionesTextArea = new TextField("Observaciones");
        observacionesTextArea.setValueChangeMode(ValueChangeMode.EAGER);

        observacionesTextArea.setWidthFull();
        observacionesTextArea.setHeight("100px"); // 
        
        intervencionDerivacHorizontalLayout = new HorizontalLayout(nuevaSituacion);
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
        layoutRow1.setWidth("60%");
        layoutRow1.getStyle().set("flex-grow", "1");

        fechaContactoDatePicker.setWidth("300px");
        comboTipoContacto.setWidth("300px");
        comboEquipo.setWidth("300px");
        comboIntegEquipo.setWidth("300px");
        comboMotivo.setWidth("300px");

        layoutRow1.add(rowCrearDerivar, situacionTittle);

        HorizontalLayout layoutButtonNuevaSituacion = new HorizontalLayout(crearButton, cancelarNuevaSituacion);
        layoutButtonNuevaSituacion.addClassName(Gap.MEDIUM);
        layoutButtonNuevaSituacion.setJustifyContentMode(JustifyContentMode.END);
        layoutButtonNuevaSituacion.setWidth("90%");
        layoutButtonNuevaSituacion.getStyle().set("flex-grow", "1");

        HorizontalLayout rowFechaTipoContacto = new HorizontalLayout(fechaContactoDatePicker, comboTipoContacto);
        HorizontalLayout rowEquipoIntegEquipo = new HorizontalLayout(comboEquipo, comboIntegEquipo);

       // HorizontalLayout layoutRow7 = new HorizontalLayout();
        actualizarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
       // layoutRow7.setJustifyContentMode(JustifyContentMode.END);
        //layoutRow1.add(actualizarButton);
        //layoutRow7.setVisible(true);
        layoutColSituacion.add(rowCrearDerivar, situacionTittle,
                referenciaTextField, rowFechaTipoContacto, rowEquipoIntegEquipo, comboMotivo,
                descripcionSituacionTextArea, observacionesTextArea,actualizarButton, layoutButtonNuevaSituacion);
// Asegurás que el botón se alinee al final de la columna izquierda
layoutColSituacion.setAlignSelf(FlexComponent.Alignment.END, actualizarButton);                
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        listSituacionTittle = new H5("Lista de situaciones");
        gridSituacion = new Grid<Situacion>(Situacion.class);
        gridSituacion.removeAllColumns();
        gridSituacion.addComponentColumn(situacion -> {
            boolean tiene = aas.tieneAdjuntos(
                situacion.getSituacionId().longValue(),
                "Situación"
            );
            if (tiene) {
                Button btn = new Button("📎");
                btn.addClickListener(e -> {
                    // acá abrís un diálogo, popup o redirigís
                  //  this.ventanaAdjuntos();
                  ventanaAdjuntos_param(situacion);
                });
                return btn;
            } else {
                return new Span("");
            }
        }).setHeader("").setWidth("15%");
        gridSituacion.addColumn(Situacion::getSituacionId).setHeader("Id situación").setWidth("15%");
        gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia").setWidth("35%");
        gridSituacion.addColumn(situacion -> situacion.getFechaContacto().format(formatter)).setHeader("Fecha contacto")
                .setWidth("25%");
        gridSituacion.addColumn(situacion -> 
                situacion.getFechaBaja() != null 
                    ? situacion.getFechaBaja().format(formatter) 
                    : ""
        ).setHeader("Baja").setWidth("25%");
        gridSituacion.setClassNameGenerator(situacion -> {
            if (situacion.getFechaBaja() != null) {
                     return "disabled-row"; // Aplica clase CSS si tiene fecha de baja
               }
               return null;
        });              
        
        gridSituacion.addItemClickListener(item -> {
            situacionView = item.getItem();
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
          //  layoutRow7.setVisible(true);

            poblarCamposSituacion();
            derivarButton.setVisible(true);
            actualizarGridDerivacion();
            actualizarGridIntervencion();
        });

        //intervenciones
        listIntervencionTittle = new H5("Intervenciones: Seleccione una situación");
        gridIntervenciones = new Grid<Intervencion>();
        gridIntervenciones.removeAllColumns();
        gridIntervenciones.addColumn(intervencion -> intervencion.getFechaAlta().format(formatter)).setHeader("Fecha");
        gridIntervenciones.addColumn(Intervencion::getAccionesASeguir).setHeader("Acciones a seguir");
        gridIntervenciones.addColumn(intervencion -> 
        intervencion.getFechaBaja() != null 
            ? intervencion.getFechaBaja().format(formatter) 
            : ""
            ).setHeader("Baja").setWidth("25%");
        gridIntervenciones.setVisible(false);
       
        ///////////////////////////////
        // derivaciones
        listDerivacionTittle = new H5("Derivaciones: Seleccione una situación");
        gridDerivaciones = new Grid<Derivacion>();
        gridDerivaciones.removeAllColumns();
        // gridDerivaciones.addColumn(Derivacion::getFechaAlta).setHeader("Fecha");
        gridDerivaciones.addColumn(derivacion -> derivacion.getFechaAlta().format(formatter)).setHeader("Fecha");
        gridDerivaciones.addColumn(Derivacion::getInstitucionDestino).setHeader("Derivada a");
        gridDerivaciones.addColumn(Derivacion::getMotivo).setHeader("Motivo");
        gridDerivaciones.setVisible(false);
        gridDerivaciones.addItemClickListener(e -> {
            this.mostrarDetallesDerivacion(e.getItem());
        });
   
  
       
        // por el tamaño del grid se muestran estos, al hacer click en uno mostrar en un
        // dialog toda la info
        // fin derivaciones
        VerticalLayout verticalDerivaciones = new VerticalLayout(listDerivacionTittle, gridDerivaciones);
        VerticalLayout verticalIntervenciones = new VerticalLayout(listIntervencionTittle, gridIntervenciones);
        nuevaSituacion.addClickListener(e -> {
            nuevaSituacion.setVisible(false);
            actualizarButton.setVisible(false);
            cancelarNuevaSituacion.setVisible(true);
           // layoutRow7.setVisible(false);
            crearButton.setVisible(true);
            derivarButton.setVisible(false);

            situacionTittle.setText("Nueva situación: ");
            Equipo equipoLoggedUser = this.obtenerIntegranteEquipo().getEquipoEquipo();
            fechaContactoDatePicker.setValue(LocalDate.now());
            fechaContactoDatePicker.setReadOnly(false);
            comboTipoContacto.setVisible(true);
            comboEquipo.setVisible(true);
            comboEquipo.setReadOnly(true);
            comboEquipo.setValue(equipoLoggedUser);
            comboIntegEquipo.setVisible(true);
            comboIntegEquipo.setItems(integranteEquipoService.obtenerPorEquipo(equipoLoggedUser));
            comboIntegEquipo.setValue(this.obtenerIntegranteEquipo());
            comboIntegEquipo.setReadOnly(false);
            comboMotivo.setVisible(true);
            descripcionSituacionTextArea.setValue("");
            observacionesTextArea.setValue("");
            referenciaTextField.setVisible(true);
            fechaContactoDatePicker.setVisible(true);
            descripcionSituacionTextArea.setVisible(true);
            observacionesTextArea.setVisible(true);
            listDerivacionTittle.setText("Derivaciones: Seleccione una situación");
            gridDerivaciones.setVisible(false);
            intervencionDerivacHorizontalLayout.setVisible(false);
        });
        derivarButton.addClickListener(e -> {
            this.ventanaDerivacion();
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
            nuevaSituacion.setVisible(true);

        });
        crearButton.addClickListener(e -> {
            Ficha aFicha = fichaService.obtenerPorId(fichaId);
            if (referenciaTextField.getValue() == null || referenciaTextField.getValue().length() < 2) {
                Notification notification = new Notification("Por favor complete la referencia", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (descripcionSituacionTextArea.getValue() == null
                    || descripcionSituacionTextArea.getValue().length() < 2) {
                Notification notification = new Notification("Por favor complete la descripción", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (comboTipoContacto.getValue() == null || fechaContactoDatePicker.getValue()==null) {
                Notification notification = new Notification("Por favor ingrese fecha de contacto y/o seleccione el tipo de contacto", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (comboIntegEquipo.getValue() == null) {
                Notification notification = new Notification("Por favor seleccione un integrante de equipo", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (comboMotivo.getValue() == null) {
                Notification notification = new Notification("Por favor seleccione el motivo de contacto", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if(situacionService.existeMotivoFicha(aFicha,comboMotivo.getValue())){
                this.dialogCrearConMotivoExistente(aFicha);
            } else {
                if(situacionService.crearSituacion(aFicha, fechaContactoDatePicker.getValue(),
                        referenciaTextField.getValue(),
                        descripcionSituacionTextArea.getValue(), observacionesTextArea.getValue(),
                        comboEquipo.getValue(), comboIntegEquipo.getValue(), comboTipoContacto.getValue(),
                        comboMotivo.getValue())){
                            Notification notification = new Notification("Situación cargada con éxito", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                notification.open();
                        }else {
                            Notification notification = new Notification("No fue posible cargar la situación comuníquese con informática", 3000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
                        }
                actualizarGridSituaciones();
            }

        });

        intervencionButton.addClickListener(e -> {
            // Construye la URL de la página de intervención
            this.ventanaIntervencion();
        });
        verAgregarAdjuntoButton.addClickListener(e -> {

            this.ventanaAdjuntos();
        });

        layoutColListado = new VerticalLayout();
        VerticalLayout verticalSituaciones = new VerticalLayout(listSituacionTittle, gridSituacion);
        layoutColListado.add(verticalSituaciones,verticalIntervenciones, verticalDerivaciones);
        
        layoutColListado.setWidth("58VW");

        actualizarGridSituaciones();
    }

    private void dialogCrearConMotivoExistente(Ficha aFicha) {
        Dialog motivoExistenteDialog=new Dialog("Motivo existente");
        H4 contenido=new H4("Ya existe una situación con este motivo asociado. ¿Desea cargarla?");
        Button siCargar= new Button("Si");
        Button noCargar= new Button("No");

        motivoExistenteDialog.add(contenido);
        motivoExistenteDialog.getFooter().add(siCargar,noCargar);
        motivoExistenteDialog.open();

        siCargar.addClickListener(e ->{
            if(situacionService.crearSituacion(aFicha, fechaContactoDatePicker.getValue(),
            referenciaTextField.getValue(),
            descripcionSituacionTextArea.getValue(), observacionesTextArea.getValue(),
            comboEquipo.getValue(), comboIntegEquipo.getValue(), comboTipoContacto.getValue(),
            comboMotivo.getValue())){
                Notification notification = new Notification("Situación cargada con éxito", 3000,
            Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            notification.open();
            }else {
                Notification notification = new Notification("No fue posible cargar la situación comuníquese con informática", 3000,
                Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            notification.open();
                }
            actualizarGridSituaciones();
            motivoExistenteDialog.close();
        });
        noCargar.addClickListener(e->{
            motivoExistenteDialog.close();
        });
        
    }

    private void ventanaAdjuntos() {
        Dialog d = new Dialog("Archivos de la situación: " + situacionView.getReferencia());
        d.setWidth("70%");
    
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        Upload upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        upload.setWidthFull();
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setAcceptedFileTypes(".pdf","image/*");
        // js para que cambie el label del drop
        upload.getElement().executeJs("setTimeout(() => {" +
                "const upload = document.querySelector('vaadin-upload');" +
                "if (upload) {" +
                "   const dropArea = upload.shadowRoot.querySelector('[part=drop-label]');" +
                "   if (dropArea) {" +
                "       dropArea.textContent = 'Soltar Archivo';" +
                "   }" +
                "}" +
                "}, 0);");
        // grid init
        Grid<ArchivoAdjuntoDTO> gridAdjuntos = new Grid<ArchivoAdjuntoDTO>();
        gridAdjuntos.removeAllColumns();
        gridAdjuntos.addColumn(item -> item.getNombreArchivo()).setHeader("Archivo");
        gridAdjuntos.addColumn(item -> item.getTamanioArchivo()).setHeader("Tamaño");
        gridAdjuntos.addColumn(item -> item.getFechaHoraSubida()).setHeader("Fecha");
        gridAdjuntos.addComponentColumn(item -> {
            Button downloadButton = new Button("Descargar");
            downloadButton.setIcon(VaadinIcon.DOWNLOAD.create());
            downloadButton.addClickListener(e -> {
                ArchivoAdjunto archivoDescarga = aas.obtenerArchivoPorId(item.getId());
                if (archivoDescarga != null) {
                    StreamResource streamResource = createStreamResource(archivoDescarga);
                    // Register the resource and get its URL
                    StreamRegistration registration = VaadinSession.getCurrent().getResourceRegistry()
                            .registerResource(streamResource);
                    String resourceUrl = registration.getResourceUri().toString();
                    // Trigger the download by navigating to the resource URL
                    UI.getCurrent().getPage().executeJs("window.open($0)", resourceUrl);
                } else {
                    // Handle file not found case
                    Notification.show("File not found.");
                }
            });
            Button removeArchivo = new Button("");
            removeArchivo.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
            removeArchivo.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            removeArchivo.addClickListener(c -> {
                // ras.borrar(item);
                aas.borrarArchivo(item.getId());
                if (aas.borrarArchivo(item.getId())) {
                    gridAdjuntos
                            .setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(this.situacionView.getSituacionId()),"Situación"));
                    Notification.show("Archivo borrado con éxito.");
                } else {
                    Notification.show("No se pudo borrar el archivo.");
                }

            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeArchivo);
            return buttonLayout;
        }).setHeader("Acciones");
        // fin grid init
        // poblar grid
        gridAdjuntos.setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(this.situacionView.getSituacionId()),"Situación"));
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            InputStream inputStream = archivo.getInputStream(fileName);
            String mimeType = event.getMIMEType();
            Double tamanioMb = ((event.getContentLength() / 1024.0) / 1024.0);
            String tamanio = Double.toString(tamanioMb).substring(0, 5) + " Mb";
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
            String uploadDateTime = LocalDateTime.now().format(formatter);

            try {
                byte[] fileData = inputStream.readAllBytes();
                Long ownerId = Long.valueOf(situacionView.getSituacionId());
                boolean success = aas.crearArchivo(ownerId, fileName,"Situación", fileData, uploadDateTime, tamanio, mimeType);
                if (success) {
                    Notification.show("Archivo cargado con éxito");
                    gridAdjuntos
                            .setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(this.situacionView.getSituacionId()),"Situación"));
                } else {
                    Notification.show("Error al guardar el archivo");
                }
            } catch (Exception e) {
                Notification.show("Error al procesar el archivo: " + e.getMessage());
            }

        });

        VerticalLayout bodyDialogVertical = new VerticalLayout(upload, gridAdjuntos);
        d.add(bodyDialogVertical);
        Button cerrarButton = new Button("Salir");
        cerrarButton.addClickListener(e -> {
            d.close();
        });
        d.getFooter().add(cerrarButton);
        d.open();

    }
//VENTANA ADJUNTOS CON PARAMETROS
private void ventanaAdjuntos_param(Situacion situacion) {

    if (situacion == null) return;

    Dialog d = new Dialog("Archivos de la situación: " + situacion.getReferencia());
    d.setWidth("70%");

    MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
    Upload upload = new Upload(archivo);
    upload.setUploadButton(new Button("Subir Archivo"));
    upload.setWidthFull();
    upload.setMaxFileSize(10 * 1024 * 1024);
    upload.setAcceptedFileTypes(".pdf","image/*");
    // js para que cambie el label del drop
    upload.getElement().executeJs("setTimeout(() => {" +
            "const upload = document.querySelector('vaadin-upload');" +
            "if (upload) {" +
            "   const dropArea = upload.shadowRoot.querySelector('[part=drop-label]');" +
            "   if (dropArea) {" +
            "       dropArea.textContent = 'Soltar Archivo';" +
            "   }" +
            "}" +
            "}, 0);");
    // grid init
    Grid<ArchivoAdjuntoDTO> gridAdjuntos = new Grid<ArchivoAdjuntoDTO>();
    gridAdjuntos.removeAllColumns();
    gridAdjuntos.addColumn(item -> item.getNombreArchivo()).setHeader("Archivo");
    gridAdjuntos.addColumn(item -> item.getTamanioArchivo()).setHeader("Tamaño");
    gridAdjuntos.addColumn(item -> item.getFechaHoraSubida()).setHeader("Fecha");
    gridAdjuntos.addComponentColumn(item -> {
        Button downloadButton = new Button("Descargar");
        downloadButton.setIcon(VaadinIcon.DOWNLOAD.create());
        downloadButton.addClickListener(e -> {
            ArchivoAdjunto archivoDescarga = aas.obtenerArchivoPorId(item.getId());
            if (archivoDescarga != null) {
                StreamResource streamResource = createStreamResource(archivoDescarga);
                // Register the resource and get its URL
                StreamRegistration registration = VaadinSession.getCurrent().getResourceRegistry()
                        .registerResource(streamResource);
                String resourceUrl = registration.getResourceUri().toString();
                // Trigger the download by navigating to the resource URL
                UI.getCurrent().getPage().executeJs("window.open($0)", resourceUrl);
            } else {
                // Handle file not found case
                Notification.show("File not found.");
            }
        });
        Button removeArchivo = new Button("");
        removeArchivo.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
        removeArchivo.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        removeArchivo.addClickListener(c -> {
            // ras.borrar(item);
            aas.borrarArchivo(item.getId());
            if (aas.borrarArchivo(item.getId())) {
                gridAdjuntos
                        .setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(situacion.getSituacionId()),"Situación"));
                Notification.show("Archivo borrado con éxito.");
            } else {
                Notification.show("No se pudo borrar el archivo.");
            }

        });

        // si no tiene permiso para editar solo poner el de ver.
        HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeArchivo);
        return buttonLayout;
    }).setHeader("Acciones");
    // fin grid init
    // poblar grid
    gridAdjuntos.setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(situacion.getSituacionId()),"Situación"));
    upload.addSucceededListener(event -> {
        String fileName = event.getFileName();
        InputStream inputStream = archivo.getInputStream(fileName);
        String mimeType = event.getMIMEType();
        Double tamanioMb = ((event.getContentLength() / 1024.0) / 1024.0);
        String tamanio = Double.toString(tamanioMb).substring(0, 5) + " Mb";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
        String uploadDateTime = LocalDateTime.now().format(formatter);

        try {
            byte[] fileData = inputStream.readAllBytes();
            Long ownerId = Long.valueOf(situacion.getSituacionId());
            boolean success = aas.crearArchivo(ownerId, fileName,"Situación", fileData, uploadDateTime, tamanio, mimeType);
            if (success) {
                Notification.show("Archivo cargado con éxito");
                gridAdjuntos
                        .setItems(aas.obtenerPorArchivoOwnerYOrigen(Long.valueOf(situacion.getSituacionId()),"Situación"));
            } else {
                Notification.show("Error al guardar el archivo");
            }
        } catch (Exception e) {
            Notification.show("Error al procesar el archivo: " + e.getMessage());
        }

    });

    VerticalLayout bodyDialogVertical = new VerticalLayout(upload, gridAdjuntos);
    d.add(bodyDialogVertical);
    Button cerrarButton = new Button("Salir");
    cerrarButton.addClickListener(e -> {
        d.close();
    });
    d.getFooter().add(cerrarButton);
    d.open();

}
//-----------------------------------
    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }

    private void mostrarDetallesDerivacion(Derivacion item) {
        Dialog d = new Dialog("Detalle de derivación");
        DatePicker fechaField = new DatePicker("Fecha");
        fechaField.setValue(item.getFechaDerivacion());
        fechaField.setReadOnly(true);
        TextField motivoField = new TextField("Motivo");
        motivoField.setValue(item.getMotivo());
        motivoField.setReadOnly(true);
        TextField origenField = new TextField("Origen");
        origenField.setValue(item.getEquipoIdOrigen().getNombreEquipo());
        origenField.setReadOnly(true);
        TextField destinoField = new TextField("Destino");
        destinoField.setValue(item.getInstitucionDestino());
        destinoField.setReadOnly(true);
        HorizontalLayout movivientoRow = new HorizontalLayout(origenField, destinoField);
        VerticalLayout bodyDialogLayout = new VerticalLayout(fechaField, motivoField, movivientoRow);
        d.add(bodyDialogLayout);
        Button aceptarDialog = new Button("Aceptar");
        aceptarDialog.addClickListener(e -> {
            d.close();
        });
        d.getFooter().add(aceptarDialog);
        d.open();
    }

    private void actualizarGridDerivacion() {
        listDerivacionTittle.setText("Derivaciones de: " + situacionView.getReferencia());
        //gridDerivaciones.setItems(derivacionService.obtenerDerivaciones(situacionView));
        gridDerivaciones.setItems(derivacionService.obtenerDerivacionesActivas(situacionView));
        gridDerivaciones.setVisible(true);
    }

    private void actualizarGridIntervencion() {
        listIntervencionTittle.setText("Intervenciones de: " + situacionView.getReferencia());
        //gridDerivaciones.setItems(derivacionService.obtenerDerivaciones(situacionView));
        gridIntervenciones.setItems(intervencionService.obtenerPorSituacion(situacionView));
        gridIntervenciones.setVisible(true);
    }

    private void actualizarGridSituaciones() {
        situacionesList = situacionService.obtenerSituacions(fichaId);
     //   situacionesList = situacionService.obtenerSituacionsActivas(fichaId);
        gridSituacion.setItems(situacionesList);
    }

    private void ventanaIntervencion() {
        Dialog intervencionesDialog = new Dialog(
                "Situación: " + situacionView.getReferencia() + " - Ficha: " + fichaId);
        Button salirButton = new Button("Salir");
        salirButton.addClickListener(e -> {
            intervencionesDialog.close();
        });
        Button agregarIntButton = new Button("Agregar intervención");
        agregarIntButton.setVisible(false);
        agregarIntButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // inicio parte izquierda
        DatePicker fechaIntervencionDatePicker = new DatePicker("Fecha de intervención");
        fechaIntervencionDatePicker.setWidth("20VW");

        List<Equipo> listEquipos;
        listEquipos = equipoService.traerTodos();
        listIntegrantesInter = new ArrayList<IntegranteEquipo>();
        listIntegrantesInter = integranteEquipoService.traerPorEquipo(listEquipos.get(0));
        comboIntegEquipo = new ComboBox<IntegranteEquipo>("Integrante equipo");
        comboIntegEquipo.setItems(listIntegrantesInter);
        comboIntegEquipo.setItemLabelGenerator(integranteEquipo -> {
            return integranteEquipo.getNombres();
        });
        comboEquipo = new ComboBox<Equipo>("Equipo");
        comboEquipo.setItems(listEquipos);
        comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
        comboEquipo.setValue(listEquipos.get(0));
        comboEquipo.addValueChangeListener(v -> {
            listIntegrantesInter = integranteEquipoService.traerPorEquipo(v.getValue());
        });
        HorizontalLayout rowEquipo = new HorizontalLayout(comboEquipo, comboIntegEquipo);

        TextArea accionaseguirTextArea = new TextArea("Acciones a Seguir");
        accionaseguirTextArea.setWidth("100%");
        TextArea observacionesTextArea = new TextArea("Observaciones");
        observacionesTextArea.setWidth("100%");

        fechaIntervencionDatePicker.setReadOnly(true);
        comboEquipo.setReadOnly(true);
        comboIntegEquipo.setReadOnly(true);
        accionaseguirTextArea.setReadOnly(true);
        observacionesTextArea.setReadOnly(true);

        VerticalLayout izquierdaVertical = new VerticalLayout(fechaIntervencionDatePicker, rowEquipo,
                accionaseguirTextArea, observacionesTextArea);
        // fin parte izquierda
        // parte derecha
        H4 tituloGrid = new H4("Historial de de intervenciones");
        Button refreshGridIntervencion = new Button();
        refreshGridIntervencion.setIcon(VaadinIcon.REFRESH.create());

        HorizontalLayout titulosGrid = new HorizontalLayout(tituloGrid, refreshGridIntervencion);
        titulosGrid.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        Grid<Intervencion> intervencionesGrid = new Grid<Intervencion>(Intervencion.class);
        intervencionesGrid.removeAllColumns();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        intervencionesGrid.addColumn(intervencion -> intervencion.getFechaIntervencion().format(formatter))
                .setHeader("Fecha")
                .setWidth("18%");
        intervencionesGrid.addColumn(Intervencion::getAccionesASeguir).setHeader("Acciones a seguir")
                .setWidth("62%");
        intervencionesGrid.addColumn(intervencion -> 
                intervencion.getFechaBaja() != null 
                ? intervencion.getFechaBaja().format(formatter) 
                : ""
                ).setHeader("Baja").setWidth("25%");
        actualizarGridIntervenciones(intervencionesGrid);
        intervencionesGrid.asSingleSelect().addValueChangeListener(e -> {// o el select
            Intervencion seleccionada = e.getValue();
            if (seleccionada != null) {
                agregarIntButton.setVisible(false);
                fechaIntervencionDatePicker.setReadOnly(true);
                comboEquipo.setReadOnly(true);
                comboIntegEquipo.setReadOnly(true);
                accionaseguirTextArea.setReadOnly(true);
                observacionesTextArea.setReadOnly(true);
                // poblar cada campo con e.get de cada cosa
                fechaIntervencionDatePicker.setValue(seleccionada.getFechaIntervencion());
                comboEquipo.setValue(seleccionada.getEquipo());
                comboIntegEquipo.setValue(seleccionada.getIntegranteEquipo());
                accionaseguirTextArea.setValue(seleccionada.getAccionesASeguir());
                observacionesTextArea.setValue(seleccionada.getObservaciones());
            }
        });
        intervencionesGrid.setWidth("700px");
        intervencionesGrid.setHeight("300px");
        refreshGridIntervencion.addClickListener(e -> {
            this.actualizarGridIntervenciones(intervencionesGrid);
        });
        VerticalLayout derechaVertical = new VerticalLayout(titulosGrid, intervencionesGrid);
        // fin parte derecha

        HorizontalLayout cuerpo = new HorizontalLayout(izquierdaVertical, derechaVertical);

        Button nuevaIntervencionButton = new Button("Cargar una intervención");
        nuevaIntervencionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nuevaIntervencionButton.setIcon(VaadinIcon.PLUS.create());

        nuevaIntervencionButton.addClickListener(e -> {
            IntegranteEquipo integranteEquipoValue = this.obtenerIntegranteEquipo();
            comboIntegEquipo
                    .setItems(integranteEquipoService.obtenerPorEquipo(integranteEquipoValue.getEquipoEquipo()));

            fechaIntervencionDatePicker.setReadOnly(false);
            fechaIntervencionDatePicker.clear();
            // estos dos se tienen que completar con el usuario loggeado
            comboEquipo.setReadOnly(false);
            comboIntegEquipo.setReadOnly(false);
            comboEquipo.setEnabled(false);
            comboIntegEquipo.setEnabled(true);// puede cargarla como un integrante del equipo que no tiene usuario
            comboEquipo.setValue(integranteEquipoValue.getEquipoEquipo());
            comboIntegEquipo.setValue(integranteEquipoValue);

            accionaseguirTextArea.setReadOnly(false);
            accionaseguirTextArea.clear();
            observacionesTextArea.setReadOnly(false);
            observacionesTextArea.clear();

            agregarIntButton.setVisible(true);
            actualizarGridIntervenciones(intervencionesGrid);
        });
        // logica de creación de nuevas intervenciones
        agregarIntButton.addClickListener(e -> {
            LocalDate fechaIntervencion;
            String accionesAseguir;
            String observaciones;
            Equipo equipoUsr;
            IntegranteEquipo integranteEquipoUsr;
            Boolean flag = true;
            if (fechaIntervencionDatePicker.getValue() == null) {
                flag = false;
                Notification notification = new Notification("Error. Complete el campo fecha", 2500,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (accionaseguirTextArea.getValue() == null || accionaseguirTextArea.getValue().length() < 1) {
                flag = false;
                Notification notification = new Notification("Error. Complete el campo acciones a seguir", 2500,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            }
            fechaIntervencion = fechaIntervencionDatePicker.getValue();
            accionesAseguir = accionaseguirTextArea.getValue();
            if (observacionesTextArea.getValue() == null) {
                observaciones = "";
            } else {
                observaciones = observacionesTextArea.getValue();
            }
            equipoUsr = comboEquipo.getValue();
            integranteEquipoUsr = comboIntegEquipo.getValue();
         /*    if (!verificaTieneSituacionEquipo(situacionView)) {
                Notification notification = new Notification("El equipo al que pertenece no posee esta situación", 4000,
                        Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                notification.open();
            } else if (flag) {*/
                if (intervencionService.crearIntervencion(fechaIntervencion, situacionView, accionesAseguir,
                        observaciones, equipoUsr, integranteEquipoUsr, "Intervención")) {
                    Notification notification = new Notification("La intervención se guardó correctamente", 3000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                } else {
                    Notification notification = new Notification(
                            "Error interno. Ref: 'Crear Intervención'. Comuníquese con su sectorial de informática.",
                            2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }
                actualizarGridIntervenciones(intervencionesGrid);
            //}
        });

        intervencionesDialog.add(nuevaIntervencionButton, cuerpo);
        intervencionesDialog.getFooter().add(agregarIntButton, salirButton);
        intervencionesDialog.open();
    }

    private void ventanaDerivacion() {
        Dialog dialogDerivacion = new Dialog("Derivación");
        dialogDerivacion.setWidth("30%");
        Button aceptaDerivar = new Button("Cargar derivación");
        Button cancelaDerivar = new Button("Cancelar");
        ComboBox<String> comboTipoDerivacion = new ComboBox<String>("Tipo de derivación:");
        ComboBox<Equipo> equiposComboDerivacion = new ComboBox<Equipo>("Equipo de destino:");
        TextField destinoExternoDerivacion = new TextField("Organismo externo de destino:");
        TextField motivoDerivacion = new TextField("Motivo de la derivación:");
        comboTipoDerivacion.setWidth("70%");
        equiposComboDerivacion.setWidthFull();
        destinoExternoDerivacion.setWidthFull();
        motivoDerivacion.setWidthFull();
        equiposComboDerivacion.setItemLabelGenerator(Equipo::getNombreEquipo);
        VerticalLayout cuerpoDialog = new VerticalLayout(comboTipoDerivacion, equiposComboDerivacion,
                destinoExternoDerivacion, motivoDerivacion);
        comboTipoDerivacion.setItems(List.of("A otro equipo", "A organismo externo"));
        comboTipoDerivacion.setValue("A organismo externo");
        equiposComboDerivacion.setVisible(false);
        comboTipoDerivacion.addValueChangeListener(e -> {
            if (e.getValue().equals("A organismo externo")) {
                equiposComboDerivacion.setVisible(false);
                destinoExternoDerivacion.setVisible(true);
            } else {
                List<Equipo> equipos = equipoService.traerTodos();
                equiposComboDerivacion.setItems(equipos);
                equiposComboDerivacion.setValue(equipos.get(0));
                equiposComboDerivacion.setVisible(true);
                destinoExternoDerivacion.setVisible(false);
            }
        });

        aceptaDerivar.addClickListener(e -> {

            if (comboTipoDerivacion.getValue().equals("A organismo externo")) {
                // valido todos los campos que son de organismo externo
                if (destinoExternoDerivacion.getValue() == null || destinoExternoDerivacion.getValue().length() < 1) {
                    Notification notification = new Notification("Error. Complete el organismo de destino", 2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (motivoDerivacion.getValue() == null || motivoDerivacion.getValue().length() < 1) {
                    Notification notification = new Notification("Error. Complete el motivo de derivación", 2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (!verificaTieneSituacionEquipo(situacionView)) {
                    Notification notification = new Notification("El equipo al que pertenece no posee esta situación",
                            4000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (derivacionService.crearDerivacion(LocalDate.now(), LocalDateTime.now(),
                        motivoDerivacion.getValue(), situacionView.getEquipo(), situacionView.getEquipo(),
                        destinoExternoDerivacion.getValue(), situacionView)) {
                    Notification notification = new Notification("La derivación se guardó correctamente", 3000,
                            Position.TOP_CENTER);
                    this.actualizarGridDerivacion();
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                    dialogDerivacion.close();
                } else {
                    Notification notification = new Notification(
                            "Error interno. Ref: 'Crear Derivación externa'. Comuníquese con su sectorial de informática.",
                            2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }
            } else {// es entre equipos pendiente hasta tener equipos
                if (equiposComboDerivacion.getValue().equals(situacionView.getEquipo())) {
                    Notification notification = new Notification("Error. La situación ya está en este equipo", 2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (motivoDerivacion.getValue() == null || motivoDerivacion.getValue().length() < 1) {
                    Notification notification = new Notification("Error. Complete el motivo de derivación", 2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (!verificaTieneSituacionEquipo(situacionView)) {
                    Notification notification = new Notification("El equipo al que pertenece no posee esta situación",
                            4000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                } else if (derivacionService.crearDerivacion(LocalDate.now(), LocalDateTime.now(),
                        motivoDerivacion.getValue(), situacionView.getEquipo(), equiposComboDerivacion.getValue(),
                        equiposComboDerivacion.getValue().getNombreEquipo(), situacionView)) {
                    situacionView.setEquipo(equiposComboDerivacion.getValue());
                    situacionService.actualizarSituacion(situacionView);
                    Notification notification = new Notification("La derivación se guardó correctamente", 3000,
                            Position.TOP_CENTER);
                    this.actualizarGridDerivacion();
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                    dialogDerivacion.close();
                } else {
                    Notification notification = new Notification(
                            "Error interno. Ref: 'Crear Derivación interna'. Comuníquese con su sectorial de informática.",
                            2500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }
            }
        });
        cancelaDerivar.addClickListener(e -> {
            dialogDerivacion.close();
        });

        dialogDerivacion.add(cuerpoDialog);
        dialogDerivacion.getFooter().add(aceptaDerivar, cancelaDerivar);
        dialogDerivacion.open();
    }

    private void actualizarGridIntervenciones(Grid<Intervencion> intervencionesGrid) {
        //intervencionesGrid.setItems(intervencionService.obtenerPorSituacion(situacionView));
        intervencionesGrid.setItems(intervencionService.obtenerPorSituacion(situacionView));
        
    }

    private IntegranteEquipo obtenerIntegranteEquipo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User loggedUser = userService.buscarPorUsername(username);
        return integranteEquipoService.obtenerPorUser(loggedUser);
    }

    private Boolean verificaTieneSituacionEquipo(Situacion aSituacion) {
        return equipoService.tieneSituacion(aSituacion, this.obtenerIntegranteEquipo().getEquipoEquipo());
    }
}
