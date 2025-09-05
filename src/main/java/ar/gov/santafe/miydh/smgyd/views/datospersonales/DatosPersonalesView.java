package ar.gov.santafe.miydh.smgyd.views.datospersonales;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.MotivoFallecimiento;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.PersonaConviviente;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.PersonaConvivienteService;
import ar.gov.santafe.miydh.smgyd.services.PersonaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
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
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

import jakarta.annotation.security.RolesAllowed;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@PageTitle("Datos Personales")
@Route(value = "datos-personales", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
@Uses(Icon.class)
public class DatosPersonalesView extends Composite<VerticalLayout> {
    private final NomencladoraService nomencladoraService; // inyeccion de dependencia
    private final PersonaService personaService;
    private final LocalidadService localidadService;
    private final PersonaConvivienteService personaConvivienteService;
    private final FichaService fichaService;
    private final ArchivoAdjuntoService aas;

    private Span ventana;

    private Ficha fichaView;
    private Persona personaView;

    // componentes
    private TextField nombreT;
    private TextField apellidoT;
    private DatePicker fechaNacT;
    private DatePicker fechaFallec;
    private TextField cuilT;
    private TextField dniT;
    private EmailField correoE;
    private Upload upload;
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
    private TextField empresaTelfT;
    private TextField codigoAreaAlT;
    private TextField telefonoAlT;
    private TextField empresaTelfAlT;
    private NumberField edadContacto;
    private TextField cbuT;

    // componentes convivientes
    private VerticalLayout convivienteAreaVerticalLayout;// aca va todo lo de conviviente

    private HorizontalLayout tituloConvivientesHorizontal;
    private H3 tituloConvivientesH3;
    private Button newConvivienteButton;
    private Grid<PersonaConviviente> gridConvivientes;

    private Dialog newConvivienteDialog;
    private VerticalLayout dialogVerticalLayout;
    private TextField dniConvivienteTextField, nombreConvivienteTextField, apellidoConvivienteTextField;
    private ComboBox<String> vinculoComboBox;
    private Button agregarConvivienteButton;
    private Button cancelarAgregarConvivienteButton;

    // componentes de personas convivientes
    private Dialog personaConvivienteDialog;
    private TextField nombreConviviente;
    private TextField apellidoConviviente;
    private DatePicker fechaNacConviviente;
    private TextField cuilConviviente;
    private TextField dniConviviente;
    private FormLayout convivienteFormLayout;
    private Button salirDialogConvivienteButton;// si se ingresa en lectura y escritura
    private Button actualizarConvivienteButton;// si se ingresa en escritura

    private List<PersonaConviviente> convivientesList;

    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    // atributos de sesión
    private Integer fichaId;
    private LocalDate fechafallecido;
    private Boolean fichaEditable;
    Icon iconoMotivos = new Icon(VaadinIcon.INFO_CIRCLE);
    public DatosPersonalesView(NomencladoraService nomencladoraS, PersonaService personaS, LocalidadService localidadS,
            FichaService fichaS, PersonaConvivienteService pcS, ArchivoAdjuntoService aaService) {
        nomencladoraService = nomencladoraS;
        personaService = personaS;
        localidadService = localidadS;
        fichaService = fichaS;
        personaConvivienteService = pcS;
        aas = aaService;
        convivientesList = new ArrayList<PersonaConviviente>();
        // fin de inyección de dependencias

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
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
        
        // ficha numero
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

        // formulario
        FormLayout formLayout = new FormLayout();
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
        getContent().setAlignItems(Alignment.CENTER);

        this.inicializarComponentes();
        personaView = new Persona();
        if (fichaId != 0) {
            fichaView = fichaService.obtenerPorId(fichaId);
            personaView = fichaView.getPersonaPersona();
            this.poblarComponentes();
        }

        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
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
                Long ownerId = personaView.getId();

                boolean success = aas.crearArchivo(ownerId, fileName, "Datos personales", fileData, uploadDateTime, tamanio, mimeType);
                if (success) {
                    Notification.show("Archivo cargado con éxito");
                    refreshGrid();
                } else {
                    Notification.show("Error al guardar el archivo");
                }
            } catch (Exception e) {
                Notification.show("Error al procesar el archivo: " + e.getMessage());
            }
        });

        HorizontalLayout layoutButton = new HorizontalLayout();
        Button buttonPrimary = new Button();
        layoutButton.addClassName(Gap.MEDIUM);
        layoutButton.setWidth("100%");
        layoutButton.setJustifyContentMode(JustifyContentMode.END);
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setText("Actualizar Datos");

        layoutButton.add(buttonPrimary);

        buttonPrimary.addClickListener(e -> {
            this.actualizarPersona();
        });
        H4 domicilioLegal = new H4("Domicilio Legal");
        H4 domicilioReal = new H4("Domicilio Real");
        H4 telfPrincipal = new H4("Teléfono principal");
        H4 telfSecundario = new H4("Teléfono secundario");

        // centro los elementos
        getContent().setAlignItems(Alignment.CENTER);
        HorizontalLayout fechaLayout = new HorizontalLayout(fechaFallec, iconoMotivos);
        fechaFallec.setWidthFull();
        iconoMotivos.setSize("20px");
        iconoMotivos.setColor("red");
        iconoMotivos.getElement().setProperty("title", "Información sobre motivos");
        fechaLayout.setWidth("100%");
        fechaLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        formLayout.add(apellidoT, nombreT, dniT,
                cuilT, fechaNacT,fechaLayout, 
                comboBoxGenero, comboBoxOrientacion, cambioRegistral,
                comboBoxEstadocivil, edadContacto, correoE,cbuT,
                domicilioLegal,
                comboBoxLocalidadDoc, new HorizontalLayout(), new HorizontalLayout(),
                calleLegalT, alturaLegalT, departamentoLegalT,
                domicilioReal,
                comboBoxLocalidadReal, new HorizontalLayout(), new HorizontalLayout(),
                calleResidenciaT, alturaResidenciaT, departamentoRealT,
                telfPrincipal,
                codigoAreaT, telefonoT, empresaTelfT,
                telfSecundario,
                codigoAreaAlT, telefonoAlT, empresaTelfAlT);
        formLayout.setResponsiveSteps(new ResponsiveStep("0", 3));
        formLayout.setColspan(domicilioLegal, 3);
        formLayout.setColspan(domicilioReal, 3);
        formLayout.setColspan(telfPrincipal, 3);
        formLayout.setColspan(telfSecundario, 3);
        upload.setWidth("97%");
        H3 archAdjun = new H3("Archivos adjuntos");
        getContent().add(formLayout, layoutButton, convivienteAreaVerticalLayout, archAdjun, upload, gridAdjuntos);
    }

    public void poblarComponentes() {
        nombreT.setValue(personaView.getNombre() != null ? personaView.getNombre() : "");
        apellidoT.setValue(personaView.getApellido() != null ? personaView.getApellido() : "");
        fechaNacT.setValue(personaView.getFNac() != null ? personaView.getFNac() : LocalDate.of(1980, 01, 01));
        fechaFallec.setValue(personaView.getFFallec());
        //fecha fallec
     
        iconoMotivos.setSize("20px"); // o "24px" según quieras
        iconoMotivos.getStyle().set("cursor", "pointer");
        iconoMotivos.setVisible(false); // inicialmente oculto

        if (personaView.getFFallec() != null 
                && !personaView.getMotivos().isEmpty()) {
            iconoMotivos.setVisible(true);
        } else {
            iconoMotivos.setVisible(false);
        }
        cuilT.setValue(personaView.getCuil() != null ? personaView.getCuil() : "");
        dniT.setValue(personaView.getNrodoc());
        correoE.setValue(personaView.getMail() != null ? personaView.getMail() : "");
        cbuT.setValue(personaView.getCbu() != null ? personaView.getCbu() : "");
        cambioRegistral.setValue(personaView.getCambioRegistral() != null ? personaView.getCambioRegistral() : false);
        comboBoxEstadocivil.setValue(personaView.getEstadoCivil());
        comboBoxLocalidadDoc.setValue(personaView.getLocalidadDni());
        calleLegalT.setValue(personaView.getCalleLegal() != null ? personaView.getCalleLegal() : "");
        alturaLegalT.setValue(personaView.getNroLegal() != null ? (double) personaView.getNroLegal() : 0); // Assuming

        comboBoxLocalidadReal.setValue(personaView.getLocalidadReal());
        calleResidenciaT.setValue(personaView.getCalleResidencia() != null ? personaView.getCalleResidencia() : "");
        alturaResidenciaT
                .setValue(personaView.getNroResidencia() != null ? (double) personaView.getNroResidencia() : 0); // Assuming

        codigoAreaT.setValue(personaView.getCodArea() != null ? personaView.getCodArea() : "");
        telefonoT.setValue(personaView.getTelefono() != null ? personaView.getTelefono() : "");
        codigoAreaAlT.setValue(personaView.getCodAreaOtro() != null ? personaView.getCodAreaOtro() : "");
        telefonoAlT.setValue(personaView.getTelefonoOtro() != null ? personaView.getTelefonoOtro() : "");
        edadContacto.setValue(personaView.getEdad1erContacto() != null ? (double) personaView.getEdad1erContacto() : 0); // Assuming

        comboBoxGenero.setValue(personaView.getGeneroNomencladora());
        comboBoxOrientacion.setValue(personaView.getOrientacionSexualNomencladora());
        departamentoLegalT
                .setValue(personaView.getDeptoInternoLegal() != null ? personaView.getDeptoInternoLegal() : "");
        departamentoRealT.setValue(personaView.getDeptoInternoReal() != null ? personaView.getDeptoInternoReal() : "");
        empresaTelfT.setValue(personaView.getEmpresaTelf() != null ? personaView.getEmpresaTelf() : "");
        empresaTelfAlT.setValue(personaView.getEmpresaTelfAlt() != null ? personaView.getEmpresaTelfAlt() : "");
        actualizarListaConvivientes();
        refreshGrid();
    }

    private void inicializarComponentes() {
        nombreT = new TextField("Nombre");
        apellidoT = new TextField("Apellido");
        fechaNacT = new DatePicker("Fecha de nacimiento");
        fechaFallec = new DatePicker("Fecha de fallecimiento");

         // Listener: cuando cambie la fecha de fallecimiento
         fechaFallec.addValueChangeListener(event -> {
            if (event.isFromClient() && event.getValue() != null ) {
                abrirDialogMotivos(personaView);
            }
        });
        // Listener:  del icono
        iconoMotivos.addClickListener(e -> {
            abrirDialogMotivos(personaView); // abre el diálogo mostrando los motivos ya guardados
        });
        cuilT = new TextField("CUIL");
        dniT = new TextField("DNI");
        dniT.setEnabled(false);
        correoE = new EmailField("Correo Electrónico");
        cbuT = new TextField("CBU");
        cambioRegistral = new ToggleButton("Cambio registral?");
        comboBoxEstadocivil = new ComboBox<String>("Estado civil");
        comboBoxEstadocivil.setItems(List.of("Casada/o/e", "En pareja", "Soltera/o/e", "Viuda/o/e"));
        comboBoxLocalidadDoc = new ComboBox<String>("Localidad documento");
        comboBoxLocalidadDoc.setItems(localidadService.obtenerNombresLocalidades());
        comboBoxLocalidadDoc.setAllowCustomValue(true);// por si en el dni figura en otra prov

        calleLegalT = new TextField("Calle del documento");
        alturaLegalT = new NumberField("Altura");
        departamentoLegalT = new TextField("Departamento/interno documento");

        List<Localidad> listLocalidades;
        listLocalidades = localidadService.traerTodas();
        comboBoxLocalidadReal = new ComboBox<Localidad>("Localidad real"); // es el de residencia
        comboBoxLocalidadReal.setItems(listLocalidades);
        comboBoxLocalidadReal.setItemLabelGenerator(Localidad::getLocalidad);

        calleResidenciaT = new TextField("Calle real");
        alturaResidenciaT = new NumberField("Altura real");
        departamentoRealT = new TextField("Departamento/interno real");
        codigoAreaT = new TextField("Código de Area");
        codigoAreaT.setHelperText("sin 0");
        telefonoT = new TextField("Teléfono");
        empresaTelfT = new TextField("Empresa telefónica");
        codigoAreaAlT = new TextField("Código de Area");
        codigoAreaAlT.setHelperText("sin 0");
        telefonoAlT = new TextField("Teléfono");
        empresaTelfAlT = new TextField("Empresa telefónica");
        edadContacto = new NumberField("Edad en el primer contacto");

        List<Nomencladora> listNomencladoras;

        listNomencladoras = nomencladoraService.obtenerPorTipo(TipoNomecladora.TIPO_GENERO.toString());
        comboBoxGenero = new ComboBox<>("Género");
        comboBoxGenero.setItems(listNomencladoras);
        comboBoxGenero.setItemLabelGenerator(Nomencladora::getDescripcion);

        listNomencladoras = nomencladoraService.obtenerPorTipo(TipoNomecladora.TIPO_ORIENTACION.toString());
        comboBoxOrientacion = new ComboBox<>("Orientación sexual");
        comboBoxOrientacion.setItems(listNomencladoras);
        comboBoxOrientacion.setItemLabelGenerator(Nomencladora::getDescripcion);

        // seccion convivientes
        convivienteAreaVerticalLayout = new VerticalLayout();
        tituloConvivientesHorizontal = new HorizontalLayout();
        tituloConvivientesHorizontal.setAlignItems(FlexComponent.Alignment.CENTER);
        tituloConvivientesH3 = new H3("Convivientes:  ");
        newConvivienteButton = new Button("");
        newConvivienteButton.setIcon(VaadinIcon.PLUS.create());
        newConvivienteButton.addClickListener(e -> {
            newConvivienteDialog.open();
        });
        tituloConvivientesHorizontal.add(tituloConvivientesH3, newConvivienteButton);

        gridConvivientes = new Grid<PersonaConviviente>(PersonaConviviente.class);
        gridConvivientes.removeAllColumns();
        gridConvivientes.addColumn(PersonaConviviente::getNombres).setHeader("Nombres");
        gridConvivientes.addColumn(PersonaConviviente::getApellidos).setHeader("Apellidos");
        gridConvivientes.addColumn(PersonaConviviente::getVinculo).setHeader("Vínculo");
        gridConvivientes.addComponentColumn(item -> {
            Button buttonView = new Button("");
            buttonView.setIcon(VaadinIcon.SEARCH.create());
            buttonView.addClickListener(e -> {
                showViewConvivienteDialog(item);
            });
            Button buttonEdit = new Button("");
            buttonEdit.setIcon(VaadinIcon.PENCIL.create());
            buttonEdit.addClickListener(e -> {
                showEditConvivienteDialog(item);
            });
            Button removeConviviente = new Button("Desasociar");
            removeConviviente.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
            removeConviviente.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            removeConviviente.addClickListener(c -> {
                personaConvivienteService.borrar(item);
                actualizarListaConvivientes();
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(buttonView, buttonEdit, removeConviviente);
            return buttonLayout;
        });
        convivienteAreaVerticalLayout.add(tituloConvivientesHorizontal, gridConvivientes);

        newConvivienteDialog = new Dialog("Agregar conviviente");
        dialogVerticalLayout = new VerticalLayout();
        dniConvivienteTextField = new TextField("DNI: ");
        nombreConvivienteTextField = new TextField("Nombres: ");
        apellidoConvivienteTextField = new TextField("Apellidos: ");
        List<String> vinculosList = nomencladoraService.obtenerDescripcionesPorTipo("VINCULO");
        vinculoComboBox = new ComboBox<String>("Vínculo: ");
        vinculoComboBox.setItems(vinculosList);
        vinculoComboBox.setAllowCustomValue(true);
        agregarConvivienteButton = new Button("Agregar");
        agregarConvivienteButton.addClickListener(e -> {
            // nueva entrada tabla conviviente
            if (personaConvivienteService.crearConviviente(fichaId, "",dniConvivienteTextField.getValue(),
                    vinculoComboBox.getValue(), nombreConvivienteTextField.getValue(),
                    apellidoConvivienteTextField.getValue())) {
                Notification.show("Se asoció un conviviente con éxito");
            } else {
                Notification.show("Error no fue posible asociar conviviente");
            }
            newConvivienteDialog.close();
            dniConvivienteTextField.setValue("");
            nombreConvivienteTextField.setValue("");
            apellidoConvivienteTextField.setValue("");
            actualizarListaConvivientes();
        });
        cancelarAgregarConvivienteButton = new Button("Cancelar");
        cancelarAgregarConvivienteButton.addClickListener(e -> {
            newConvivienteDialog.close();
            dniConvivienteTextField.setValue("");
            nombreConvivienteTextField.setValue("");
            apellidoConvivienteTextField.setValue("");
        });
        cancelarAgregarConvivienteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        convivienteAreaVerticalLayout.add(tituloConvivientesHorizontal, gridConvivientes);
        dialogVerticalLayout.add(dniConvivienteTextField, nombreConvivienteTextField, apellidoConvivienteTextField,
                vinculoComboBox);
        newConvivienteDialog.add(dialogVerticalLayout);

        newConvivienteDialog.getFooter().add(cancelarAgregarConvivienteButton, agregarConvivienteButton);
        inicializarGrid();
    }

    private void abrirDialogMotivos(Persona personaView) {
    Dialog dialog = new Dialog();
    dialog.setHeaderTitle("Seleccione motivos");
    // Hacer el dialog más grande
    dialog.setWidth("500px");   // ancho
    dialog.setHeight("400px");  // alto
    // Ejemplo con MultiSelectComboBox
    //MultiSelectComboBox<String> motivos = new MultiSelectComboBox<>();
    CheckboxGroup<String> motivos = new CheckboxGroup<>();
    motivos.setLabel("Motivos de fallecimiento");
    motivos.setItems("Accidente", "Enfermedad", "Natural", "Otro");

// 🔹 Precargar los motivos que ya tiene la persona
    Set<String> seleccionados = personaView.getMotivos().stream()
            .map(MotivoFallecimiento::getDescripcion)
            .collect(Collectors.toSet());
    motivos.setValue(seleccionados);

    Button guardar = new Button("Guardar", e -> {
        Set<String> nuevosSeleccionados = motivos.getSelectedItems();
        List<MotivoFallecimiento> nuevosMotivos = new ArrayList<>();
      
        for (String desc : nuevosSeleccionados) {
            MotivoFallecimiento m = new MotivoFallecimiento();
            m.setDescripcion(desc);
            m.setPersona(personaView);
            nuevosMotivos.add(m);
        }
        personaView.setMotivos(nuevosMotivos);
    // Cerramos el dialog (no guardamos en BD todavía)
        dialog.close();
    });
        // Leyenda al pie
        Span leyenda = new Span("RECUERDE: No se guardará hasta confirmar en el formulario principal.");
        leyenda.getStyle().set("font-size", "12px");
        leyenda.getStyle().set("color", "gray");

    Button cancelar = new Button("Cancelar", e -> dialog.close());
   
    HorizontalLayout acciones = new HorizontalLayout(guardar, cancelar);
    acciones.setJustifyContentMode(JustifyContentMode.END);
    dialog.add(motivos, acciones,leyenda);

    dialog.open();
}
    private void showViewConvivienteDialog(PersonaConviviente pc) {
        personaConvivienteDialog = new Dialog(pc.getVinculo());
        nombreConviviente = new TextField("Nombre/s: ");
        nombreConviviente.setValue(pc.getNombres() != null ? pc.getNombres() : "");
        apellidoConviviente = new TextField("Apellido/s: ");
        apellidoConviviente.setValue(pc.getApellidos() != null ? pc.getApellidos() : "");
        dniConviviente = new TextField("DNI: ");
        dniConviviente.setValue(pc.getDni() != null ? pc.getDni() : "");
        convivienteFormLayout = new FormLayout();
        convivienteFormLayout.setResponsiveSteps(new ResponsiveStep("0px", 2));
        convivienteFormLayout.add(dniConviviente, nombreConviviente, apellidoConviviente);
        convivienteFormLayout.setEnabled(false);
        salirDialogConvivienteButton = new Button("Cerrar");
        salirDialogConvivienteButton.addClickListener(c -> {
            personaConvivienteDialog.close();
        });
        personaConvivienteDialog.add(convivienteFormLayout);
        personaConvivienteDialog.getFooter().add(salirDialogConvivienteButton);
        personaConvivienteDialog.open();
    }

    private void showEditConvivienteDialog(PersonaConviviente pc) {
        personaConvivienteDialog = new Dialog(pc.getVinculo());
        nombreConviviente = new TextField("Nombre/s: ");
        nombreConviviente.setValue(pc.getNombres() != null ? pc.getNombres() : "");
        apellidoConviviente = new TextField("Apellido/s: ");
        apellidoConviviente.setValue(pc.getApellidos() != null ? pc.getApellidos() : "");
        dniConviviente = new TextField("DNI: ");
        dniConviviente.setValue(pc.getDni() != null ? pc.getDni() : "");
        convivienteFormLayout = new FormLayout();
        convivienteFormLayout.setResponsiveSteps(new ResponsiveStep("0px", 2));
        convivienteFormLayout.add(dniConviviente, nombreConviviente, apellidoConviviente);

        salirDialogConvivienteButton = new Button("Cerrar");
        salirDialogConvivienteButton.addClickListener(c -> {
            personaConvivienteDialog.close();
        });
        actualizarConvivienteButton = new Button("Actualizar");
        actualizarConvivienteButton.addClickListener(c -> {
            pc.setNombres(nombreConviviente.getValue());
            pc.setApellidos(apellidoConviviente.getValue());
            pc.setFechaBaja(LocalDate.now());// que
            personaConvivienteService.actualizar(pc);
            actualizarListaConvivientes();
            personaConvivienteDialog.close();
        });
        personaConvivienteDialog.add(convivienteFormLayout);
        personaConvivienteDialog.getFooter().add(salirDialogConvivienteButton, actualizarConvivienteButton);
        personaConvivienteDialog.open();
    }

    private void actualizarListaConvivientes() {
        convivientesList = personaConvivienteService.obtenerConvivientes(fichaId);
        gridConvivientes.setItems(convivientesList);
    }

    private void actualizarPersona() {

        if (!fichaEditable) {
            Notification.show("No tiene permiso para editar en esta ficha");
            return;
        }
       // if (fichaEditable) {
            personaView.setNombre(nombreT.getValue());
            personaView.setApellido(apellidoT.getValue());
            personaView.setFNac(fechaNacT.getValue());
            personaView.setFFallec(fechaFallec.getValue());
            personaView.setCuil(cuilT.getValue());
            personaView.setMail(correoE.getValue());
            personaView.setCambioRegistral(cambioRegistral.getValue());
            personaView.setEstadoCivil(comboBoxEstadocivil.getValue());
            personaView.setLocalidadDni(comboBoxLocalidadDoc.getValue());
            personaView.setCalleLegal(calleLegalT.getValue());
            personaView.setNroLegal((int) Math.round(alturaLegalT.getValue()));
            personaView.setLocalidadReal(comboBoxLocalidadReal.getValue());
            personaView.setCalleResidencia(calleResidenciaT.getValue());
            personaView.setNroResidencia((int) Math.round(alturaResidenciaT.getValue()));
            personaView.setDeptoInternoLegal(departamentoLegalT.getValue());
            personaView.setDeptoInternoReal(departamentoRealT.getValue());
            personaView.setCodArea(codigoAreaT.getValue());
            personaView.setTelefono(telefonoT.getValue());
            personaView.setCodAreaOtro(codigoAreaAlT.getValue());
            personaView.setTelefonoOtro(telefonoAlT.getValue());
            personaView.setEdad1erContacto((int) Math.round(edadContacto.getValue()));
            personaView.setGeneroNomencladora(comboBoxGenero.getValue());
            personaView.setOrientacionSexualNomencladora(comboBoxOrientacion.getValue());
            personaView.setCbu(cbuT.getValue());
            personaView.setEmpresaTelf(empresaTelfT.getValue());
            personaView.setEmpresaTelfAlt(empresaTelfAlT.getValue());

             // si tiene fecha de fallecimiento -> pedir confirmación
            if (personaView.getFFallec() != null) {
                Dialog confirmDialog = new Dialog();
                confirmDialog.setHeaderTitle("Confirmar baja");

                Span message = new Span(
                    "La persona tiene fecha de fallecimiento. " +
                    "Se dará de baja la ficha, sus situaciones y las derivaciones asociadas. " +
                    "¿Desea continuar?"
                );
                Button confirmButton = new Button("Sí, continuar", e -> {
                    personaService.actualizarPersona(personaView);
                  //  Notification.show("Los datos se guardaron correctamente y se dieron de baja las entidades asociadas");
                    Notification notification = new Notification("Los datos se guardaron correctamente y se dieron de baja las entidades asociadas", 3000, Notification.Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.open();  
                  
                  confirmDialog.close();
                });
                confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        
                Button cancelButton = new Button("Cancelar", e -> confirmDialog.close());
        
                confirmDialog.add(message);
                confirmDialog.getFooter().add(cancelButton, confirmButton);
                confirmDialog.open();
            } else {
                // caso normal, sin bajas
                personaService.actualizarPersona(personaView);
        
                Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Notification.Position.TOP_CENTER);
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                notification.open();
            }


       /* } else {
            Notification.show("No tiene permiso para editar en esta ficha");
        }
        personaService.actualizarPersona(personaView);

        Notification notification = new Notification("Los datos se guardaron correctamente", 3000, Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();*/
    }

    private void inicializarGrid() {
        gridAdjuntos = new Grid<ArchivoAdjuntoDTO>();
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
                aas.borrarArchivo(item.getId());
                refreshGrid();
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeArchivo);
            return buttonLayout;
        }).setHeader("Acciones");

    }

    private StreamResource createStreamResource(ArchivoAdjunto archivoDescarga) {
        return new StreamResource(archivoDescarga.getNombreArchivo(),
                () -> new ByteArrayInputStream(archivoDescarga.getData()));
    }

    private void refreshGrid() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwnerYOrigen(this.personaView.getId(),"Datos personales");
        gridAdjuntos.setItems(adjuntos);
    }
}
