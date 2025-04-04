package ar.gov.santafe.miydh.smgyd.views.beneficios;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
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
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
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

@PageTitle("Beneficios")
@Route(value = "beneficios", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
public class BeneficiosView extends Composite<VerticalLayout> {

    private final NomencladoraService nomencladoraService;
    private final BeneficioService beneficioService;
    private final FichaService fichaService;
    private final ArchivoAdjuntoService aas;

    private Integer fichaId;
    // private Boolean fichaEditable;

    private Beneficio beneficiosView;

    private Span ventana;

    private Button beneficioCrudNuevo;
    private ComboBox<Nomencladora> comboBoxTipoBeneficio;
    private ComboBox<String> comboBoxEstadoBeneficio;
    private DatePicker fechaInicioCobro;
    private DatePicker fechaInicioTramite;
    private TextField nroExpte5110;
    private TextArea observaciones;
    private Div hint;

    private List<Beneficio> listaBeneficios;
    private Grid<Beneficio> grid;

    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    public BeneficiosView(BeneficioService beneficioS, FichaService fichaS, NomencladoraService nomencladoraS,
            ArchivoAdjuntoService aaService) {
        beneficioService = beneficioS;
        fichaService = fichaS;
        nomencladoraService = nomencladoraS;
        aas = aaService;
        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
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
        horiz1.setWidth("100%");
        horiz1.setHeight("min-content");
        horiz1.setAlignItems(Alignment.CENTER);
        horiz1.setJustifyContentMode(JustifyContentMode.END);
        getContent().add(horiz1);

        inicializarComponentes();

    }

    private void inicializarComponentes() {
        beneficioCrudNuevo = new Button("Asociar un nuevo beneficio");

        hint = new Div();
        hint.setText("No se han agregado beneficios");
        hint.getStyle().set("padding", "var(--lumo-size-l)")
                .set("text-align", "center").set("font-style", "italic")
                .set("color", "var(--lumo-contrast-70pct)");
        hint.setVisible(true);
        beneficioCrudNuevo.addClickListener(e -> {
            openCreateDialog();
        });

        setupGrid();
        getContent().add(beneficioCrudNuevo, grid);

    }

    private void refreshGrid() {
        listaBeneficios = beneficioService.obtenerBeneficios(fichaId);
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
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        // String fInicioCobro = beneficio ->
        // beneficio.getTipoBeneficioNomencladora().format(formatter);
        grid.addColumn(beneficio -> 
        beneficio.getFechaInicioTramite() != null ? beneficio.getFechaInicioTramite().format(formatter) : ""
            ).setHeader("Fecha inicio Trámite");
            
            grid.addColumn(beneficio -> 
                beneficio.getFechaInicioCobro() != null ? beneficio.getFechaInicioCobro().format(formatter) : ""
            ).setHeader("Fecha inicio Cobro");
        

        grid.addComponentColumn(item -> {
            HorizontalLayout buttonsLayout = new HorizontalLayout();
            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            editButton.getElement().setAttribute("title", "Editar beneficio");// cartelito de ayuda
            editButton.addClickListener(e -> openEditDialog(item));

            Button adjuntarButton = new Button(new Icon(VaadinIcon.PAPERCLIP));
            adjuntarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            adjuntarButton.getElement().setAttribute("title", "Adjuntar Archivo");// cartelito de ayuda
            adjuntarButton.addClickListener(e -> openAdjuntarDialog(item));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.getElement().setAttribute("title", "Baja de beneficio");// cartelito de ayuda
            deleteButton.addClickListener(e -> openDeleteDialog(item)); // que le abra y le pida la fecha de baja
            // listaBeneficios.remove(item);
            buttonsLayout.add(editButton, adjuntarButton, deleteButton);
            // si tiene fecha de baja el beneficio que desactive el boton de editar
            if (item.getFechaBaja() != null) {
                editButton.setEnabled(false);
            }
            return buttonsLayout;
        }).setHeader("Acciones");
        refreshGrid();
    }

    private void openCreateDialog() {
        Beneficio aBeneficio = new Beneficio();
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        comboBoxTipoBeneficio = new ComboBox<Nomencladora>("Tipo de beneficio");
        List<Nomencladora> lNomencladoras = nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO");
        comboBoxTipoBeneficio.setItems(lNomencladoras);
        comboBoxTipoBeneficio.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxEstadoBeneficio = new ComboBox<String>("Estado");
        comboBoxEstadoBeneficio.setItems("En trámite", "No otorgado", "Otorgado", "Suspendido");
        comboBoxEstadoBeneficio.setValue("No otorgado");
        comboBoxTipoBeneficio.setValue(lNomencladoras.get(0));
        HorizontalLayout r1 = new HorizontalLayout(comboBoxTipoBeneficio, comboBoxEstadoBeneficio);

        nroExpte5110 = new TextField("Número de Expediente 5110");// visible solo en 5110
        nroExpte5110.setValue("");
        nroExpte5110.setVisible(false);
        fechaInicioCobro = new DatePicker("Fecha Inicio Cobro");
        fechaInicioCobro.setValue(LocalDate.now());
        fechaInicioTramite = new DatePicker("Fecha Inicio de Tramite");
        fechaInicioTramite.setValue(LocalDate.now());
        HorizontalLayout r2 = new HorizontalLayout(fechaInicioTramite, fechaInicioCobro, nroExpte5110);

        observaciones = new TextArea("Observaciones");
        observaciones.setValue("");

        dialogLayout = new VerticalLayout(r1, r2, observaciones);
        hint = new Div();
        hint.setText("No se han agregado beneficios");
        hint.getStyle().set("padding", "var(--lumo-size-l)")
                .set("text-align", "center").set("font-style", "italic")
                .set("color", "var(--lumo-contrast-70pct)");
        hint.setVisible(true);

        comboBoxTipoBeneficio.addValueChangeListener(v -> {
            nroExpte5110.setVisible(false);
            observaciones.setLabel("Observaciones");
            if (v.getValue().getDescripcion().equals("LEY 5110")) {
                nroExpte5110.setVisible(true);
            } else if (v.getValue().getDescripcion().equals("SANTA FE+")) {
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
            aBeneficio.setFechaInicioTramite(fechaInicioTramite.getValue());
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
        dialog.add(saveButton, cancelButton);

        dialog.open();

    }

    private void openEditDialog(Beneficio aBeneficio) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(false);
        // dialog.setWidth("800px");
        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        // Crear campos de entrada para editar los detalles del beneficio
        ComboBox<Nomencladora> tipoBeneficioComboBox = new ComboBox<>("Tipo Beneficio");
        tipoBeneficioComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        tipoBeneficioComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
        tipoBeneficioComboBox.setValue(aBeneficio.getTipoBeneficioNomencladora());

        nroExpte5110 = new TextField("Número de Expediente 5110");
        nroExpte5110.setVisible(false); // o true si corresponde según el caso
        nroExpte5110.setValue(""); // opcional, para limpiar por si quedó algo

        ComboBox<String> beneficioComboBox = new ComboBox<>("Beneficio");
        beneficioComboBox.setItems("En trámite", "No otorgado", "Otorgado", "Suspendido");
        beneficioComboBox.setValue(aBeneficio.getBeneficioSino() != null ? aBeneficio.getBeneficioSino() : "");

        DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
        fechaInicioCobroPicker.setValue(
                aBeneficio.getFechaInicioCobro() != null ? aBeneficio.getFechaInicioCobro() : LocalDate.now());

        DatePicker fechaInicioTramitePicker = new DatePicker("Fecha Inicio de Tramite");
        fechaInicioTramitePicker.setValue(
                aBeneficio.getFechaInicioTramite() != null ? aBeneficio.getFechaInicioTramite() : LocalDate.now());        

        TextField observaciones = new TextField("Observaciones");
        observaciones.setValue(aBeneficio.getObservaciones() != null ? aBeneficio.getObservaciones() : "");

        // Botón de guardar cambios
        Button saveButton = new Button("Guardar", event -> {
            // Guardar los cambios en el beneficio
            beneficiosView = aBeneficio; // le digo que el beneficio que me llega (el que selecciono) es al que le tiene
                                         // que poner eso
            beneficiosView.setTipoBeneficioNomencladora(tipoBeneficioComboBox.getValue());
            beneficiosView.setBeneficioSino(beneficioComboBox.getValue());
            beneficiosView.setFechaInicioCobro(fechaInicioCobroPicker.getValue());
            beneficiosView.setFechaInicioTramite(fechaInicioTramitePicker.getValue());
            beneficiosView.setObservaciones(observaciones.getValue());
            beneficioService.actualizarBeneficio(this.beneficiosView);// llama al servicio para actualizar el beneficio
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
            dialogLayout.add(tipoBeneficioComboBox, nroExpte5110, beneficioComboBox, fechaInicioTramitePicker, fechaInicioCobroPicker, observaciones);
            observaciones.setLabel("Observaciones");
        } else {
            dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox, fechaInicioTramitePicker, fechaInicioCobroPicker, observaciones);
            observaciones.setLabel("Observaciones");
        }

        // Mostrar u ocultar campos específicos según el estado del beneficio (SI, NO,
        // EN TRAMITE)
        beneficioComboBox.addValueChangeListener(event -> {
            String estadoBeneficio = event.getValue();
            if (estadoBeneficio != null) {
                if ("Otorgado".equals(estadoBeneficio) || "En trámite".equals(estadoBeneficio)) {
                    dialogLayout.add(fechaInicioTramitePicker, fechaInicioCobroPicker);
                } else {
                    if (nroExpte5110 != null) { //verifica si 5110 esta inicializado antes de usarlo
                        dialogLayout.remove(fechaInicioTramitePicker, fechaInicioCobroPicker,fechaInicioTramitePicker, nroExpte5110);
                    } else {
                        dialogLayout.remove(fechaInicioTramitePicker, fechaInicioCobroPicker, fechaInicioTramitePicker);
                    }
                }
            }
        });
        dialog.add(dialogLayout);
        dialog.add(saveButton, cancelButton);
        dialog.open();
    }

    private void openAdjuntarDialog(Beneficio aBeneficio) {
        beneficiosView = aBeneficio;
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
        ComboBox<Nomencladora> tipoBeneficioComboBox = new ComboBox<>("Tipo Beneficio");
        tipoBeneficioComboBox.setItems(nomencladoraService.obtenerPorTipo("TIPO_BENEFICIO"));
        tipoBeneficioComboBox.setItemLabelGenerator(Nomencladora::getDescripcion);
        tipoBeneficioComboBox.setValue(aBeneficio.getTipoBeneficioNomencladora());

        // archivos adjuntos
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        // upload.setWidthFull();
        upload.setWidth("100%");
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
                Long ownerId = beneficiosView.getId();
                // fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
                // Long ownerId = fichaId;

                boolean success = aas.crearArchivo(ownerId, fileName, "Beneficio", fileData, uploadDateTime, tamanio, mimeType);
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
        dialogLayout.add(tipoBeneficioComboBox, upload, gridAdjuntos);

        // Agregar el botón a un diseño horizontal
        HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        dialog.add(dialogLayout, buttonLayout);

        refreshGridAdjuntos();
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
        beneficioComboBox.setItems("En trámite", "No otorgado", "Otorgado", "Suspendido");
        beneficioComboBox.setValue(aBeneficio.getBeneficioSino() != null ? aBeneficio.getBeneficioSino() : "");

        DatePicker fechaInicioCobroPicker = new DatePicker("Fecha Inicio Cobro");
        fechaInicioCobroPicker.setValue(
                aBeneficio.getFechaInicioCobro() != null ? aBeneficio.getFechaInicioCobro() : LocalDate.now());

        DatePicker fechaInicioTramitePicker = new DatePicker("Fecha Inicio de Tramite");
        fechaInicioTramitePicker.setValue(
                aBeneficio.getFechaInicioTramite() != null ? aBeneficio.getFechaInicioTramite() : LocalDate.now());

        TextField observaciones = new TextField("Observaciones");
        observaciones.setValue(aBeneficio.getObservaciones() != null ? aBeneficio.getObservaciones() : "");

        tipoBeneficioComboBox.setEnabled(false);
        beneficioComboBox.setEnabled(false);
        fechaInicioCobroPicker.setEnabled(false);
        fechaInicioTramitePicker.setEnabled(false);

        DatePicker fechaBajaPicker = new DatePicker("Fecha de baja de benficio");
        fechaBajaPicker.setValue(LocalDate.now());

        Button saveButton = new Button("Guardar", event -> {
            // Guarda solo la fecha de baja
            aBeneficio.setFechaBaja(fechaBajaPicker.getValue() != null ? fechaBajaPicker.getValue() : LocalDate.now());
            aBeneficio.setBeneficioSino("Dado de baja");
            beneficioService.actualizarBeneficio(aBeneficio);// llama al servicio para que
            // Actualizar la grid después de editar
            refreshGrid();

            // Cerrar el diálogo
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        // Botón de cancelar
        Button cancelButton = new Button("Cancelar", event -> dialog.close());

        // Agregar componentes al layout del diálogo
        dialogLayout.add(tipoBeneficioComboBox, beneficioComboBox,fechaInicioTramitePicker, fechaInicioCobroPicker, fechaBajaPicker,
                observaciones);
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
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwnerYOrigen(this.beneficiosView.getId(),"Beneficio");
        gridAdjuntos.setItems(adjuntos);
    }

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }
}
