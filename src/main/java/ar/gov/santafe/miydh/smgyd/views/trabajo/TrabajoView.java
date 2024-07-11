package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;

import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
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
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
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
    private final ArchivoAdjuntoService aas;

    // componentes
    // private ToggleButton trabajoFormal = new ToggleButton();
    // private TextField observacionEEMPA = new TextField("Observacion EEMPA");
    private TextField observaciones = new TextField("Observaciones");
    // private ToggleButton pensionNoContributiva = new ToggleButton();
    // private ToggleButton eempaSino = new ToggleButton();
    private Button buttonPrimary = new Button("Primary");
    private Integer fichaId;
    private Boolean fichaEditable;
    private ComboBox<Nomencladora> comboBoxTipoIngreso = new ComboBox<Nomencladora>("Tipo Ingreso");
    private ComboBox<String> comboBoxCupoLaboral = new ComboBox<String>("Cupo Laboral");
    private TextField queCooperativa = new TextField("Nombre Cooperativa");
    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    @Autowired
    public TrabajoView(FichaService fichaS, TrabajoService trabajoS, NomencladoraService nomecladoraS,
            ArchivoAdjuntoService aaService) {
        fichaService = fichaS;
        trabajoService = trabajoS;
        nomencladoraService = nomecladoraS;
        aas = aaService;
        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");

        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText(
                    "Asegúrate de elegir una en la pestaña de ''Fichas''");
            RouterLink link = new RouterLink("Ir a Fichas", FichasView.class); // se crea el link a fichas

            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(event -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
        setComboBoxCupoLaboral(comboBoxCupoLaboral);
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
        // field.setEnabled(false);
        field.setReadOnly(true);
        field.setLabel("Ficha número");
        field.setValue(String.valueOf(fichaId));
        // CUANDO ANDE LA BASE DE DATOS TIENE QUE TOMARLA DE AHI HACER LOGICA DESPUES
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
        field.setLabel("");
        field.setWidth("min-content");
       // field.setHeight("30px");
        field.getStyle().setBackgroundColor("#d2b4de");
        field.getStyle().setFontSize("18px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // trabajoFormal.setLabel("Trabajo formal?");
        // pensionNoContributiva.setLabel("Pension no contributiva?");
        // eempaSino.setLabel("Sabe del EEMPA?");

        buttonPrimary.setText("Actualizar Datos");

        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2));
        // formLayout.setColspan(username, 2);
        queCooperativa.setEnabled(false);
        comboBoxTipoIngreso.addValueChangeListener(event -> {
            Nomencladora tipoIngresoSeleccionado = event.getValue();

            if (tipoIngresoSeleccionado != null
                    && "COOPERATIVAS".equals(tipoIngresoSeleccionado.getDescripcion())) {
                // formLayout.add(comboBoxTipoIngreso,queCooperativa, comboBoxCupoLaboral,
                // observaciones );
                queCooperativa.setEnabled(true);
            } else {
                // formLayout.add(comboBoxTipoIngreso,comboBoxCupoLaboral,observaciones );
                queCooperativa.setEnabled(false);
            }

        });
        formLayout.add(comboBoxTipoIngreso, queCooperativa, comboBoxCupoLaboral, observaciones);
        // poblar campos con los datos que hay en la base de datos
        trabajoView = trabajoService.obtenerPorFicha(fichaId);
        inicializarGrid();
        poblarComponentes();
        // actualizar datos
        buttonPrimary.addClickListener(event -> {
            // Obtener los valores de los campos del formulario
            this.actualizarTrabajo();
        });

        // archivos adjuntos
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        // upload.setWidthFull();
        upload.setWidth("25%");
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setAcceptedFileTypes(".pdf");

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

                boolean success = aas.crearArchivo(ownerId, fileName, fileData, uploadDateTime, tamanio, mimeType);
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

        getContent().add(formLayout);
        HorizontalLayout renglon8 = new HorizontalLayout();
        renglon8.addClassName(Gap.MEDIUM);
        renglon8.setWidth("100%");
        renglon8.setJustifyContentMode(JustifyContentMode.END);
        renglon8.add(buttonPrimary);
        getContent().add(renglon8);
        getContent().setAlignItems(Alignment.START);
        getContent().add(upload);
        getContent().add(gridAdjuntos);
    }

    private void poblarComponentes() {
        List<Nomencladora> listNomencladoras;

        listNomencladoras = nomencladoraService.obtenerPorTipo("TIPO_INGRESO");

        comboBoxTipoIngreso.setItems(listNomencladoras);
        comboBoxTipoIngreso.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxTipoIngreso.setValue(trabajoView.getTipoIngresoNomencladora());// pone el valor de la db, si no lo tenía

        // String tipoIngresoInicial =
        // (trabajoView.getTipoIngresoNomencladora().getDescripcion()!= null ?
        // trabajoView.getTipoIngresoNomencladora().getDescripcion():"");

        // si es una cooperativa el trabajo, deberia mostrar el nombre de esa
        // cooperativa
        queCooperativa.setValue(trabajoView.getCualCooperativa() != null ? trabajoView.getCualCooperativa() : "");
        /*
         * if ("COOPERATIVAS".equals(tipoIngresoInicial)) {
         * queCooperativa.setEnabled(true);
         * queCooperativa.setValue(trabajoView.getCualCooperativa());
         * }
         */
        comboBoxCupoLaboral.setValue(trabajoView.getCupoLaboral());

        // si esta vacio lo pone como falso a los SI-NO
        // pensionNoContributiva.setValue(trabajoView.getPensionNoContributiva()!= null
        // ? trabajoView.getPensionNoContributiva() : false);
        // eempaSino.setValue(trabajoView.getSabeDelEempa() != null ?
        // trabajoView.getSabeDelEempa() : false);

        // si son nulos los lleno con nada para que no se rompa la vista
        // observacionEEMPA.setValue(trabajoView.getObservacionesEempa() != null ?
        // trabajoView.getObservacionesEempa():"");
        observaciones.setValue(trabajoView.getObservaciones() != null ? trabajoView.getObservaciones() : "");
        refreshGrid();
    }

    private void setComboBoxCupoLaboral(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("UNR");
        opciones.add("Municipal");
        opciones.add("Provincial");
        comboBox.setItems(opciones);
    }

    public void actualizarTrabajo() {
        // viviendaView Es el objeto de vivienda

        if (!this.fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        } else {

            trabajoView.setTipoIngresoNomencladora(comboBoxTipoIngreso.getValue());
            // trabajoView.setTrabajoFormal(trabajoFormal.getValue());
            trabajoView.setCualCooperativa(queCooperativa.getValue());
            trabajoView.setCupoLaboral(comboBoxCupoLaboral.getValue());
            // trabajoView.setPensionNoContributiva(pensionNoContributiva.getValue());
            // trabajoView.setSabeDelEempa(eempaSino.getValue());
            // trabajoView.setObservacionesEempa(observacionEEMPA.getValue());
            trabajoView.setObservaciones(observaciones.getValue());

            trabajoService.actualizarTrabajo(this.trabajoView);

            // Mostrar notificación de que se guardaron los datos correctamente
            Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
            return;
        }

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
                // ras.borrar(item);
                aas.borrarArchivo(item.getId());
                if (aas.borrarArchivo(item.getId())) {
                    refreshGrid();
                    Notification.show("Archivo borrado con éxito.");
                } else {
                    Notification.show("No se pudo borrar el archivo.");
                }
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeArchivo);
            return buttonLayout;
        }).setHeader("Acciones");
    }

    private void refreshGrid() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwner(this.trabajoView.getId());
        gridAdjuntos.setItems(adjuntos);
    }

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }
}
