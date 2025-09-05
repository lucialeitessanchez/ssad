package ar.gov.santafe.miydh.smgyd.views.educación;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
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

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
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
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Educación")
@Route(value = "educacion", layout = MainLayout.class)
@RolesAllowed({"USER","ADMIN"})
public class EducaciónView extends Composite<VerticalLayout> {

    // private final FichaService fichaService;
    private final EducacionService educacionService;
    private final NomencladoraService nomencladoraService;
    private Span ventana;
    private Educacion educacionView;
    private final ArchivoAdjuntoService aas;

    // componentes
    private ToggleButton cursaActualmente = new ToggleButton();
    private TextField observaciones = new TextField("Observaciones");

    private Button buttonPrimary = new Button("Primary");
    private Integer fichaId;
    private LocalDate fechafallecido;
    private Boolean fichaEditable;
    private TextField tallerCual = new TextField("Cual Taller");
    private ToggleButton sabeDelEmpa = new ToggleButton();
    private TextField obsEmpa = new TextField("Observaciones EEMPA");
    private Upload upload;

    private ComboBox<Nomencladora> comboBoxNivelEstudio = new ComboBox<Nomencladora>("Nivel de estudio");
    private ComboBox<Nomencladora> comboBoxNivelMaxEstudio = new ComboBox<>("Maximo nivel de estudio");
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    public EducaciónView(/* FichaService fichaS, */EducacionService educacionS, NomencladoraService nomecladoraS,
            ArchivoAdjuntoService aaService) {

        // fichaService = fichaS;
        educacionService = educacionS;
        nomencladoraService = nomecladoraS;
        aas = aaService;

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            fechafallecido= (LocalDate) VaadinSession.getCurrent().getAttribute("fechaFallecimiento");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
            // poblar campos con los datos que hay en la base de datos
            educacionView = educacionService.obtenerPorFicha(fichaId);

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

        cursaActualmente.setLabel("Cursa actualmente?");
        observaciones.setLabel("Observaciones");
        sabeDelEmpa.setLabel("Sabe del EEMPA");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setText("Actualizar Datos");

        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2));
        tallerCual.setEnabled(false);
        comboBoxNivelEstudio.addValueChangeListener(event -> {
            Nomencladora nivelEstudioSeleccionado = event.getValue();
            // Verificar si el nivel de estudio seleccionado es "taller"
            if (nivelEstudioSeleccionado != null
                    && "TALLER DE CAPACITACION".equals(nivelEstudioSeleccionado.getDescripcion())) {
                tallerCual.setEnabled(true); // activar el texto
            } else {
                tallerCual.setEnabled(false); // desHabilitar el texto
            }
        });

        // Aquí agregamos el componente de carga de archivos
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        upload.setWidthFull();
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setAcceptedFileTypes(".pdf","image/*");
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
                Long ownerId = educacionView.getId();

                boolean success = aas.crearArchivo(ownerId, fileName,"Educación", fileData, uploadDateTime, tamanio, mimeType);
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

        if (fichaId != 0) {
            // poblar campos con los datos que hay en la base de datos
            educacionView = educacionService.obtenerPorFicha(fichaId);
            inicializarGrid(); // datos adjuntos
            refreshGrid(); // grilla datos ajuntos
            poblarComponentes();

            formLayout.add(comboBoxNivelEstudio, tallerCual, cursaActualmente, comboBoxNivelMaxEstudio, sabeDelEmpa,
                    obsEmpa, observaciones, upload);
            getContent().add(formLayout);

            // actualizar datos
            buttonPrimary.addClickListener(event -> {
                // Obtener los valores de los campos del formulario
                this.actualizarEducacion();
            });
            getContent().add(formLayout, buttonPrimary, gridAdjuntos);
        }
    }

    private void refreshGrid() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwnerYOrigen(this.educacionView.getId(),"Educación");
        gridAdjuntos.setItems(adjuntos);
    }

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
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

    private void poblarComponentes() {
        List<Nomencladora> listNomencladoras;

        // NIVEL DE EDUCACION
        listNomencladoras = nomencladoraService.obtenerPorTipo("NIVEL_EDUCACION");

        comboBoxNivelEstudio.setItems(listNomencladoras);
        comboBoxNivelEstudio.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxNivelEstudio.setValue(educacionView.getNivelEstudiosNomencladora());// pone el valor de la db, si no lo
                                                                                    // tenía no pone nada.

        // NIVEL MAX DE EDUCACION
        List<Nomencladora> listNomencladoras2;
        listNomencladoras2 = nomencladoraService.obtenerPorTipo("NIVEL_EDUCACION");

        comboBoxNivelMaxEstudio.setItems(listNomencladoras2);
        comboBoxNivelMaxEstudio.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxNivelMaxEstudio.setValue(educacionView.getNivelEstudiosNomencladora());// pone el valor de la db, si no
                                                                                       // lo tenía no pone nada.

        // si son nulos los lleno con nada para que no se rompa la vista
        cursaActualmente
                .setValue(educacionView.getCursaActualmente() != null ? educacionView.getCursaActualmente() : false);
        tallerCual.setValue(educacionView.getTallerCual() != null ? educacionView.getTallerCual() : "");
        observaciones.setValue(educacionView.getObservaciones() != null ? educacionView.getObservaciones() : "");
        sabeDelEmpa.setValue(educacionView.getSabeDelEempa() != null ? educacionView.getSabeDelEempa() : false);
        obsEmpa.setValue(educacionView.getObservacionesEempa() != null ? educacionView.getObservacionesEempa() : "");

    }

    public void actualizarEducacion() {
        // viviendaView Es el objeto de vivienda

        if (!this.fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        } else {

            educacionView.setNivelEstudiosNomencladora(comboBoxNivelEstudio.getValue());
            educacionView.setTallerCual(tallerCual.getValue());
            educacionView.setCursaActualmente(cursaActualmente.getValue());
            educacionView.setMaxNivelEstudiosNomencladora(comboBoxNivelMaxEstudio.getValue());
            educacionView.setObservaciones(observaciones.getValue());
            educacionView.setSabeDelEempa(sabeDelEmpa.getValue());
            educacionView.setObservacionesEempa(obsEmpa.getValue());
            educacionService.actualizarEducacion(this.educacionView);

            // Mostrar notificación de que se guardaron los datos correctamente
            Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
            return;
        }
    }
}
