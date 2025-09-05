package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
//import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
//import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.PersonaService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.FormItem;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Trabajo")
@Route(value = "trabajo", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
public class TrabajoView extends Composite<VerticalLayout> {

    private final NomencladoraService nomencladoraService;
    private final TrabajoService trabajoService;
    private final FichaService fichaService;
    private final ArchivoAdjuntoService aas;
    private final PersonaService personaService;

    private Integer fichaId;
    private LocalDate fechafallecido;
    private Persona persona;
    // private Boolean fichaEditable;

    private Trabajo trabajoView;

    private Span ventana;
    private HorizontalLayout tituloHorizontal;
    private H3 tituloTipoIngresoH3;
    private Button trabajoCrudNuevo;
    /*
     * private ComboBox<Nomencladora> comboBoxTipoBeneficio;
     * private ComboBox<String> comboBoxEstadoBeneficio;
     * private DatePicker fechaInicioCobro;
     * private TextField nroExpte5110;
     * private TextArea observaciones;
     */
    private TextField observaciones = new TextField("Observaciones");
    private Button buttonPrimary = new Button("Primary");
    private ComboBox<Nomencladora> comboBoxTipoIngreso = new ComboBox<Nomencladora>("Tipo Ingreso");
    private ComboBox<String> comboBoxCupoLaboral = new ComboBox<String>("Cupo Laboral");
    private Button retryButton;
    private Button closeButton;
    private Notification notificationAlerta;

    private Div hint;

    private List<Trabajo> listaTrabajos;
    private Grid<Trabajo> grid;

    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    public TrabajoView(TrabajoService trabajoS, FichaService fichaS, NomencladoraService nomencladoraS,
            ArchivoAdjuntoService aaService, PersonaService personaS) {
        trabajoService = trabajoS;
        fichaService = fichaS;
        nomencladoraService = nomencladoraS;
        aas = aaService;
        personaService=personaS;
        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // fichaEditable = (boolean)
            // VaadinSession.getCurrent().getAttribute("editable");

        } catch (Exception e) {
            fichaId = 0;
            // fichaEditable = false;
            ventana = new Span();
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> UI.getCurrent().navigate(FichasView.class));
            dialog.open();
        }

        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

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

        inicializarComponentes();

    }

    private void inicializarComponentes() {
        tituloHorizontal = new HorizontalLayout();
        tituloTipoIngresoH3 = new H3("Agregar Tipo de Ingreso ");
        trabajoCrudNuevo = new Button("");
        trabajoCrudNuevo.setIcon(VaadinIcon.PLUS.create());

        tituloHorizontal.add(tituloTipoIngresoH3, trabajoCrudNuevo);
        hint = new Div();
        hint.setText("No se han agregado tipos de ingresos");
        hint.getStyle().set("padding", "var(--lumo-size-l)")
                .set("text-align", "center").set("font-style", "italic")
                .set("color", "var(--lumo-contrast-70pct)");
        hint.setVisible(true);
        trabajoCrudNuevo.addClickListener(e -> {
            openCreateDialog();
        });

        setupGrid();
        getContent().add(tituloHorizontal, grid);
    }

    private void refreshGrid() {
        listaTrabajos = trabajoService.obtenerTrabajos(fichaId);
        if (listaTrabajos.isEmpty()) {
            grid.setVisible(false);
            hint.setVisible(true);
        } else {
            grid.setVisible(true);
            hint.setVisible(false);
            grid.setItems(listaTrabajos);
        }
    }

    private void setupGrid() {
        grid = new Grid<Trabajo>(Trabajo.class, false);
        // rellenar la grid si hay elementos
        grid.addColumn(trabajo -> trabajo.getTipoIngresoNomencladora().getDescripcion())
                .setHeader("Tipo Ingreso");
        grid.addColumn(Trabajo::getCualCooperativa).setHeader("Cual cooperativa");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        // String fInicioCobro = beneficio ->
        // beneficio.getTipoBeneficioNomencladora().format(formatter);
        grid.addColumn(Trabajo::getCupoLaboral).setHeader("Cupo laboral");
        grid.addColumn(Trabajo::getLugarCupoLaboral).setHeader("Lugar asignado");
        grid.addColumn(Trabajo::getDiasHoraCupoLaboral).setHeader("Dias y hora");
        grid.addColumn(Trabajo::getObservaciones).setHeader("Observaciones");

        grid.addComponentColumn(item -> {
            HorizontalLayout buttonsLayout = new HorizontalLayout();

            Button adjuntarButton = new Button(new Icon(VaadinIcon.PAPERCLIP));
            adjuntarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            adjuntarButton.getElement().setAttribute("title", "Adjuntar Archivo");// cartelito de ayuda
            adjuntarButton.addClickListener(e -> openAdjuntarDialog(item));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.getElement().setAttribute("title", "Borrar");// cartelito de ayuda
            // deleteButton.addClickListener(e -> openDeleteDialog(item)); // que le abra y
            // le pida la fecha de baja

            deleteButton.addClickListener(e -> {
                notificationAlerta = new Notification("Se dara de baja", 0, Position.TOP_CENTER);
                notificationAlerta.addThemeVariants(NotificationVariant.LUMO_WARNING);

                retryButton = new RetryButton(item);
                closeButton = new CloseButton();

                var layout = new HorizontalLayout(new Text("Se dará de baja el TIPO DE INGRESO. Continuar?"),
                        retryButton,
                        closeButton);
                notificationAlerta.add(layout);

                notificationAlerta.open();

                // integranteEquipoService.borrar(item);
                // refrescarIntegrantesGrid(equipo);
            });
            // listaBeneficios.remove(item);
            buttonsLayout.add(adjuntarButton, deleteButton);
            // si tiene fecha de baja el beneficio que desactive el boton de editar

            return buttonsLayout;
        }).setHeader("Acciones");
        refreshGrid();
    }

    private void openCreateDialog() {
        Trabajo aTrabajo = new Trabajo();
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        comboBoxTipoIngreso = new ComboBox<Nomencladora>("Tipo ingreso");
        List<Nomencladora> lNomencladoras = nomencladoraService.obtenerPorTipo("TIPO_INGRESO");
        comboBoxTipoIngreso.setItems(lNomencladoras);
        comboBoxTipoIngreso.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxCupoLaboral = new ComboBox<String>("Cupo laborarl");
        comboBoxCupoLaboral.setItems("UNR", "Municipal", "Provincial");
        comboBoxTipoIngreso.setValue(lNomencladoras.get(0));
        TextField queCooperativa = new TextField("Nombre Cooperativa");
        TextField lugarCupoLaboral = new TextField("Lugar asignado");
        TextField diasHoraCupoLaboral = new TextField("Dias y hora");
        // HorizontalLayout r1 = new
        // HorizontalLayout(comboBoxTipoIngreso,queCooperativa,comboBoxCupoLaboral);
        observaciones = new TextField("Observaciones");
        diasHoraCupoLaboral.setWidthFull();
        if (fichaId != 0) {
            FormLayout formLayout = new FormLayout();
            formLayout.setResponsiveSteps(
                    new ResponsiveStep("0", 1),
                    new ResponsiveStep("500px", 2));
            queCooperativa.setEnabled(false);
            comboBoxTipoIngreso.addValueChangeListener(event -> {
                Nomencladora tipoIngresoSeleccionado = event.getValue();

                if (tipoIngresoSeleccionado != null
                        && "COOPERATIVAS".equals(tipoIngresoSeleccionado.getDescripcion())) {
                    queCooperativa.setEnabled(true);
                } else {
                    queCooperativa.setEnabled(false);
                }

            });
           
            formLayout.add(comboBoxTipoIngreso, queCooperativa, comboBoxCupoLaboral, lugarCupoLaboral,diasHoraCupoLaboral);
           
            formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 2) // 2 columnas
            );
            // Fila de abajo: Observaciones
            formLayout.add(observaciones);
            formLayout.setColspan(observaciones, 2); // ocupa las 3 columnas → aparece abajo
            dialogLayout = new VerticalLayout(formLayout);
            hint = new Div();
            hint.setText("No se han agregado ingresos");
            hint.getStyle().set("padding", "var(--lumo-size-l)")
                    .set("text-align", "center").set("font-style", "italic")
                    .set("color", "var(--lumo-contrast-70pct)");
            hint.setVisible(true);

            // Botón de guardar cambios
            Button saveButton = new Button("Guardar", event -> {
                persona=personaService.obtenerPorId(fichaService.obtenerPorId(fichaId).getPersonaPersona().getId());
                aTrabajo.setFicha(fichaService.obtenerPorId(fichaId));
                aTrabajo.setPersonaPersona(null);
                aTrabajo.setTipoIngresoNomencladora(comboBoxTipoIngreso.getValue());
                aTrabajo.setCupoLaboral(comboBoxCupoLaboral.getValue());
                aTrabajo.setLugarCupoLaboral(lugarCupoLaboral.getValue());
                aTrabajo.setDiasHoraCupoLaboral(diasHoraCupoLaboral.getValue());
                aTrabajo.setCualCooperativa(queCooperativa.getValue());
                aTrabajo.setObservaciones(observaciones.getValue());
                aTrabajo.setPersonaPersona(persona);
                trabajoService.crearTrabajo(aTrabajo);
                refreshGrid();

                // Cerrar el diálogo
                dialog.close();
            });

            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            // Botón de cancelar
            Button cancelButton = new Button("Cancelar", event -> dialog.close());

            dialog.add(dialogLayout);
            dialog.add(saveButton, cancelButton);

            dialog.open();
        }
    }

    private void openAdjuntarDialog(Trabajo aTrabajo) {
        trabajoView = aTrabajo;
        inicializarGrid();
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);
        dialog.setWidth("1000px");
        // dialog.setHeight("500px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        // Crear campos de entrada para editar los detalles del beneficio
        ComboBox<Nomencladora> tipoIngresoComboBox = new ComboBox<>("Tipo ingreso");
        tipoIngresoComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_INGRESO"));
        tipoIngresoComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
        tipoIngresoComboBox.setValue(aTrabajo.getTipoIngresoNomencladora());

        // archivos adjuntos
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        // upload.setWidthFull();
        upload.setWidth("100%");
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setAcceptedFileTypes(".pdf", "image/*");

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
                Long ownerId = trabajoView.getId();
                // fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
                // Long ownerId = fichaId;

                boolean success = aas.crearArchivo(ownerId, fileName, "Trabajo", fileData, uploadDateTime, tamanio,
                        mimeType);
                if (success) {
                    Notification.show("Archivo cargado con éxito");
                    refreshGridAdjuntos();
                } else {
                    Notification.show("Error al guardar el archivo");
                }
            } catch (Exception e) {
                Notification.show("Error al procesar el archivo: " + e.getMessage());
            }
        });

        // Botón de cancelar
        Button cancelButton = new Button("Cerrar", event -> dialog.close());
        dialogLayout.add(tipoIngresoComboBox, upload, gridAdjuntos);

        // Agregar el botón a un diseño horizontal
        HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        dialog.add(dialogLayout, buttonLayout);

        refreshGridAdjuntos();
        dialog.open();
    }

    private void openDeleteDialog(Trabajo aTrabajo) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        // Crear campos de entrada para editar los detalles del beneficio
        ComboBox<Nomencladora> tipoIngresoComboBox = new ComboBox<>("Tipo ingreso");
        tipoIngresoComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        tipoIngresoComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
        tipoIngresoComboBox.setValue(aTrabajo.getTipoIngresoNomencladora());

        ComboBox<String> trabajoComboBox = new ComboBox<>("Tipo ");
        trabajoComboBox.setItems("UNR", "Municipal", "Provincial");
        trabajoComboBox.setValue(aTrabajo.getCupoLaboral() != null ? aTrabajo.getCupoLaboral() : "");

        TextField observaciones = new TextField("Observaciones");
        observaciones.setValue(aTrabajo.getObservaciones() != null ? aTrabajo.getObservaciones() : "");

        tipoIngresoComboBox.setEnabled(false);
        trabajoComboBox.setEnabled(false);
        // fechaInicioCobroPicker.setEnabled(false);

        DatePicker fechaBajaPicker = new DatePicker("Fecha de baja de benficio");
        fechaBajaPicker.setValue(LocalDate.now());

        Button saveButton = new Button("Guardar", event -> {
            // Guarda solo la fecha de baja
            /*
             * aBeneficio.setFechaBaja(fechaBajaPicker.getValue() != null ?
             * fechaBajaPicker.getValue() : LocalDate.now());
             * aBeneficio.setBeneficioSino("Dado de baja");
             * beneficioService.actualizarBeneficio(aBeneficio);// llama al servicio para
             * que
             */
            // Actualizar la grid después de editar
            refreshGrid();

            // Cerrar el diálogo
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        // Botón de cancelar
        Button cancelButton = new Button("Cancelar", event -> dialog.close());

        // Agregar componentes al layout del diálogo
        dialogLayout.add(tipoIngresoComboBox, trabajoComboBox, observaciones);
        dialog.add(dialogLayout);
        dialog.add(saveButton, cancelButton);
        dialog.open();
    }

    private void inicializarGrid() {
        gridAdjuntos = new Grid<ArchivoAdjuntoDTO>();
        gridAdjuntos.setAllRowsVisible(true);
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
                    refreshGridAdjuntos();
                    Notification notification = new Notification("Archivo borrado con éxito.", 3000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                } else {
                    Notification notification = new Notification("No se pudo borrar el archivo.", 3000,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
                    notification.open();
                }
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeArchivo);
            return buttonLayout;
        }).setHeader("Acciones");
    }

    private void refreshGridAdjuntos() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwnerYOrigen(this.trabajoView.getId(), "Trabajo");
        gridAdjuntos.setItems(adjuntos);
    }

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }

    public class RetryButton extends Button {
        public RetryButton(Trabajo item) {
            super("SI");
            addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            getElement().getStyle().set("margin-left",
                    "var(--lumo-space-xl)");
            addClickListener(e -> {
                trabajoService.borrar(item);
                refreshGrid();
                findAncestor(Notification.class).close();
            });
        }
    }

    public class CloseButton extends Button {
        public CloseButton() {
            super("NO");
            addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            setAriaLabel("No");
            addClickListener(e -> findAncestor(Notification.class).close());
        }
    }
}
