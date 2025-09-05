package ar.gov.santafe.miydh.smgyd.views.vivienda;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.data.Vivienda;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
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
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Vivienda")
@Route(value = "vivienda", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})

public class ViviendaView extends Composite<VerticalLayout> {
    private final NomencladoraService nomencladoraService; // inyeccion de dependencia
    // private final FichaService fichaService;
    private final ViviendaService viviendaService;
    private final ArchivoAdjuntoService aas;
    private Span ventana;

    private Vivienda viviendaView;

    // componenetes
    private ComboBox<Nomencladora> comboBoxTipoVivienda;
    private ComboBox<Nomencladora> comboBoxCondicionVivienda;
    private ComboBox<String> comboBoxCondicionBaño;
    private ComboBox<String> comboBoxZonaVivienda;
    private ComboBox<String> comboBoxGas;
    private ComboBox<String> comboBoxAgua;
    private ComboBox<String> comboBoxLuz;
    private TextField otroTextField;
    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    // atributos de sesión
    private Integer fichaId;
    private LocalDate fechafallecido;
    // private Boolean fichaEditable;

    public ViviendaView(NomencladoraService nomencladoraS, /* FichaService fichaS, */ViviendaService viviendaS,
            ArchivoAdjuntoService aaService) {
        nomencladoraService = nomencladoraS;
        // fichaService = fichaS;
        viviendaService = viviendaS;
        aas = aaService;
        // fin de inyección de dependencias

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            // fichaEditable = (boolean)
            // VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
            viviendaView = viviendaService.obtenerPorFicha(fichaId);
        } catch (Exception e) {
            fichaId = 0;
            // fichaEditable = false;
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
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        // Crear layout horizontal para mostrar el número de ficha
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


        try {// ojo con esto........
            inicializarComponentes();
            inicializarGrid();
            poblarComponentes();
        } catch (Exception e) {

        }

        Button buttonPrimary = new Button("Actualizar Datos");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.addClickListener(e -> {
            this.actualizarVivienda();
        });
        // Listener para mostrar el TextField cuando se seleccione "Otro" en ComboBox de
        // Agua
        comboBoxAgua.addValueChangeListener(event -> {
            if ("Otro".equals(event.getValue())) {
                otroTextField.setVisible(true);
            } else {
                otroTextField.setVisible(false);
            }
        });

        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.CENTER);
        // Crear FormLayout para organizar los campos del formulario
        FormLayout formLayout = new FormLayout();
        formLayout.add(comboBoxTipoVivienda, comboBoxCondicionVivienda, comboBoxCondicionBaño, comboBoxZonaVivienda,
                comboBoxAgua, otroTextField, comboBoxGas, comboBoxLuz);
        formLayout.setResponsiveSteps(
                // Use one column by default
                new ResponsiveStep("0", 1),
                // Use two columns, if the layout's width exceeds 320px
                new ResponsiveStep("320px", 2),
                // Use three columns, if the layout's width exceeds 500px
                new ResponsiveStep("500px", 3));
        // Crear SplitLayout para dividir el formulario
        SplitLayout splitLayout = new SplitLayout(formLayout, new Div());
        getContent().add(splitLayout, buttonPrimary, upload, gridAdjuntos);
        getContent().setAlignItems(Alignment.END);
    }

    private void inicializarComponentes() {
        // Crear ComboBox para Tipo de Vivienda
        comboBoxTipoVivienda = new ComboBox<Nomencladora>("Tipo de vivienda");
        // Crear ComboBox para Condicion de la Vivienda
        comboBoxCondicionVivienda = new ComboBox<Nomencladora>("Condicion de la vivienda");
        // Crear ComboBox para Condicion del Baño
        comboBoxCondicionBaño = new ComboBox<String>("Condicion Baño");
        // Crear ComboBox para Zona de la Vivienda
        comboBoxZonaVivienda = new ComboBox<>("Zona Vivienda");
        // Crear ComboBox para Zona de la Vivienda
        comboBoxGas = new ComboBox<>("Gas");
        // Crear ComboBox para Tipo de Agua
        comboBoxAgua = new ComboBox<>("Agua");
        comboBoxLuz = new ComboBox<>("Luz");
        // TextField para la opción "Otro" en ComboBox de Agua
        otroTextField = new TextField("Otro");
        otroTextField.setVisible(false); // Ocultar por defecto

        // poblar campos con los datos que hay en la base de datos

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
                Long ownerId = viviendaView.getId();

                boolean success = aas.crearArchivo(ownerId, fileName,"Vivienda", fileData, uploadDateTime, tamanio, mimeType);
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
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwnerYOrigen(this.viviendaView.getId(),"Vivienda");
        gridAdjuntos.setItems(adjuntos);
    }

    private void poblarComponentes() {
        List<Nomencladora> listNomencladoras;
        Nomencladora emptyNomencladora = new Nomencladora();
        emptyNomencladora.setDescripcion("");
        listNomencladoras = nomencladoraService.obtenerPorTipo(TipoNomecladora.TIPO_VIVIENDA.toString());
        comboBoxTipoVivienda.setItems(listNomencladoras);
        comboBoxTipoVivienda.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxTipoVivienda.setValue(
                viviendaView.getTipoViviendaNomencladora() != null ? viviendaView.getTipoViviendaNomencladora()
                        : emptyNomencladora);// pone el valor de la db, si no lo tenía no pone nada.

        listNomencladoras = nomencladoraService.obtenerPorTipo(TipoNomecladora.CONDICION_VIVIENDA.toString());
        comboBoxCondicionVivienda.setItems(listNomencladoras);
        comboBoxCondicionVivienda.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxCondicionVivienda.setValue(viviendaView.getCondicionViviendaNomencladora() != null
                ? viviendaView.getCondicionViviendaNomencladora()
                : emptyNomencladora);

        comboBoxCondicionBaño.setItems(
                List.of("Baño", "Compartido", "Instalado", "Letrina", "Propio", "Semi instalado", "Sin baño"));
        comboBoxCondicionBaño.setValue(viviendaView.getCondicionBaO() != null ? viviendaView.getCondicionBaO() : "");

        comboBoxZonaVivienda.setItems(List.of("Barrio periférico", "Rural", "Urbana"));
        comboBoxZonaVivienda.setValue(viviendaView.getZonaVivienda() != null ? viviendaView.getZonaVivienda() : "");

        comboBoxGas.setItems(List.of("Garrafa", "Garrafa social", "No posee", "Red"));
        comboBoxGas.setValue(viviendaView.getGas() != null ? viviendaView.getGas() : "");

        comboBoxAgua.setItems(List.of("Red o tanque", "Canilla pública", "Agua de vecines"));
        comboBoxAgua.setAllowCustomValue(true);
        comboBoxAgua.setValue(viviendaView.getAgua() != null ? viviendaView.getAgua() : "");

        comboBoxLuz.setItems(List.of("Provista por vecines", "Sin energía eléctrica", "Usuarie de la EPE"));
        comboBoxLuz.setValue(viviendaView.getLuz() != null ? viviendaView.getLuz() : "");

        refreshGrid();
    }

    public void actualizarVivienda() {
        if (!comboBoxTipoVivienda.getValue().getDescripcion().equals("")) {
            viviendaView.setTipoViviendaNomencladora(comboBoxTipoVivienda.getValue());
        }
        if (!comboBoxCondicionVivienda.getValue().getDescripcion().equals("")) {
            viviendaView.setCondicionViviendaNomencladora(comboBoxCondicionVivienda.getValue());
        }
        viviendaView.setCondicionBaO(comboBoxCondicionBaño.getValue());
        viviendaView.setZonaVivienda(comboBoxZonaVivienda.getValue());
        viviendaView.setGas(comboBoxGas.getValue());
        viviendaView.setAgua(comboBoxAgua.getValue());
        viviendaView.setLuz(comboBoxLuz.getValue());

        viviendaService.actualizarVivienda(this.viviendaView);
        Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
        return;

    }

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }

}
