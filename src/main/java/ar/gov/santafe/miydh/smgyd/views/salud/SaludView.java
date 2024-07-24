package ar.gov.santafe.miydh.smgyd.views.salud;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjunto;
import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Salud;
import ar.gov.santafe.miydh.smgyd.data.Trabajo;
import ar.gov.santafe.miydh.smgyd.services.ArchivoAdjuntoService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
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
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@PageTitle("Salud")
@Route(value = "salud", layout = MainLayout.class)
@RolesAllowed("USER")
public class SaludView extends Composite<VerticalLayout> {

    private final FichaService fichaService;
    private final SaludService saludService;
    private final NomencladoraService nomencladoraService;
    private final ArchivoAdjuntoService aas;

    private Span ventana;
    private Salud saludView;

    // componentes
    private ComboBox<Nomencladora> comboBoxTratamientoRB = new ComboBox<Nomencladora>("Trat. de Hormonización?");
    private Integer fichaId;
    private Boolean fichaEditable;
    // H5 h5 = new H5();
    // TextField textField = new TextField();
    private TextField cual = new TextField();
    private ToggleButton obraSocialRB = new ToggleButton();
    private TextField causaAsistencia = new TextField();
    private TextField profesionalReferencia = new TextField();
    private ToggleButton controlMRB = new ToggleButton();
    private ToggleButton otrosTRB = new ToggleButton();
    private TextField tratCual = new TextField();
    private TextField medicoCabecera = new TextField();
    private ToggleButton discapacitadoRB = new ToggleButton();
    private TextField discapacidadCual = new TextField();
    private ToggleButton cudRB = new ToggleButton();
    private TextField nroCud = new TextField();
    private TextField obsDiscapacidad = new TextField();
    private ToggleButton saludMentalRB = new ToggleButton();
    private TextField profesionalSaludMental = new TextField();
    private ToggleButton consumoRB = new ToggleButton();
    private ToggleButton tratamientoConsumoRB = new ToggleButton();
    private TextField obsConsumo = new TextField();
    private TextField observaciones = new TextField();
    private Upload upload;
    private Grid<ArchivoAdjuntoDTO> gridAdjuntos;

    public SaludView(FichaService fichaS, SaludService saludS, NomencladoraService nomecladoraS, ArchivoAdjuntoService aaService) {
        fichaService = fichaS;
        saludService = saludS;
        nomencladoraService = nomecladoraS;
        aas = aaService;

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
            // poblar campos con los datos que hay en la base de datos
            saludView = saludService.obtenerPorFicha(fichaId);
            
            // this.poblarComponentes();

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
        // this.poblarComponentes();
        

        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        HorizontalLayout layoutRow = new HorizontalLayout();
        FormLayout formLayout = new FormLayout();
        H5 h5 = new H5();
        TextField textField = new TextField();
        HorizontalLayout layoutRow2 = new HorizontalLayout();

        // TextField cual = new TextField();
        Button buttonPrimary = new Button();
        getContent().setWidth("100%");
        getContent().setHeight("min-content");
        getContent().setJustifyContentMode(JustifyContentMode.CENTER);
        getContent().setAlignItems(Alignment.END);
        layoutRow.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow);
        layoutRow.addClassName(Gap.MEDIUM);
        layoutRow.setWidth("100%");
    
        HorizontalLayout horiz1 = new HorizontalLayout();
        H5 fichaH5 = new H5("Ficha número: ");
        TextField fichaTextField = new TextField();
        fichaTextField.getStyle().setBackgroundColor("#d2b4de"); //color
        fichaTextField.setReadOnly(true); //reborde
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
        // radioButtom
        // ToggleButton obraSocialRB = new ToggleButton();
        obraSocialRB.setLabel("Obra Social");
        cual.setLabel("Cuál obra social / Efector");
        cual.setWidth("300px");

        getContent().add(layoutRow);
        getContent().add(layoutRow2);

        // TextField causaAsistencia = new TextField();
        causaAsistencia.setLabel("Causa de asistencia al efector");
        causaAsistencia.setWidth("430px");

        // TextField profesionalReferencia = new TextField();
        profesionalReferencia.setLabel("Profesional de referencia");
        profesionalReferencia.setWidth("270px");

        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow3);
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("100%");
        layoutRow3.getStyle().set("flex-grow", "1");

        // ToggleButton controlMRB = new ToggleButton();
        controlMRB.setLabel("Control médico?");

        // ToggleButton otrosTRB = new ToggleButton();
        otrosTRB.setLabel("Otros tratamientos?");

        // TextField tratCual = new TextField();
        tratCual.setLabel("Cuál tratamiento?");
        tratCual.setWidth("200px");

        // TextField medicoCabecera = new TextField();
        medicoCabecera.setLabel("Médico de cabecera");
        medicoCabecera.setWidth("270px");

        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow4);
        layoutRow4.addClassName(Gap.MEDIUM);
        layoutRow4.setWidth("100%");
        layoutRow4.getStyle().set("flex-grow", "1");

        // ToggleButton discapacitadoRB = new ToggleButton();
        discapacitadoRB.setLabel("Discapacitado?");

        // TextField discapacidadCual = new TextField();
        discapacidadCual.setLabel("Cuál?");
        discapacidadCual.setWidth("300px");

        // ToggleButton cudRB = new ToggleButton();
        cudRB.setLabel("Tiene CUD?");

        // TextField nroCud = new TextField();
        nroCud.setLabel("Nro CUD");
        nroCud.setWidth("190px");
        // TextField obsDiscapacidad = new TextField();
        obsDiscapacidad.setLabel("Observaciones sobre la discapacidad");
        obsDiscapacidad.setWidth("380px");

        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.setWidthFull();

        // ToggleButton saludMentalRB = new ToggleButton();
        saludMentalRB.setLabel("Atención por salud mental?");
        // TextField profesionalSaludMental = new TextField();
        profesionalSaludMental.setLabel("Profesional");
        profesionalSaludMental.setWidth("300px");

        // ToggleButton consumoRB = new ToggleButton();
        consumoRB.setLabel("Consumo de sustancias?");

        // ToggleButton tratConsumoRB = new ToggleButton();
        // TextField obsConsumo = new TextField();
        tratamientoConsumoRB.setLabel("Trat. por consumo?");
        tratamientoConsumoRB.setWidth("135px");
        obsConsumo.setLabel("Observaciones sobre el consumo");
        obsConsumo.setWidth("370px");

        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.setWidthFull();
        getContent().add(layoutRow6);
        // TextField observaciones = new TextField();
        observaciones.setLabel("Observaciones");
        observaciones.setWidth("840px");
        
        buttonPrimary.setText("Actualizar Datos");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // Agregar el botón a un diseño horizontal
        HorizontalLayout buttonLayout = new HorizontalLayout(buttonPrimary);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        // Aquí agregamos el componente de carga de archivos
        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        upload = new Upload(archivo);
        upload.setUploadButton(new Button("Subir Archivo"));
        upload.setWidthFull();
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setAcceptedFileTypes(".pdf");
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
                Long ownerId = saludView.getId();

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
        if(fichaId!=0){
            // Agregar los componentes al formulario
            formLayout.add(obraSocialRB, causaAsistencia, profesionalReferencia, controlMRB, comboBoxTratamientoRB,
                    controlMRB, otrosTRB, tratCual,
                    medicoCabecera, discapacitadoRB, discapacidadCual, cudRB, nroCud,
                    obsDiscapacidad, saludMentalRB, profesionalSaludMental, consumoRB, tratamientoConsumoRB, obsConsumo,
                    observaciones, upload);
            // Agregar el diseño horizontal con el botón al formulario
            formLayout.add(buttonLayout);
            // poblar campos con los datos que hay en la base de datos
            saludView = saludService.obtenerPorFicha(fichaId);
            inicializarGrid(); //datos adjuntos
            refreshGrid(); //grilla datos ajuntos
            poblarComponentes();
            
            buttonPrimary.addClickListener(event -> {
                // Obtener los valores de los campos del formulario
                this.actualizarSalud();
            });

            // Agregar el formulario al contenido
            getContent().add(formLayout,gridAdjuntos);
        }

    }

    record SampleItem(String value, String label, Boolean disabled) {
    }

    private void refreshGrid() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwner(this.saludView.getId());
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

        listNomencladoras = nomencladoraService.obtenerPorTipo("CIRUGIA_MOD_CORPORAL");

        comboBoxTratamientoRB.setItems(listNomencladoras);
        comboBoxTratamientoRB.setItemLabelGenerator(Nomencladora::getDescripcion);
        comboBoxTratamientoRB.setValue(saludView.getCirugiaModCorporalNomencladora());// pone el valor de la db, si no
                                                                                      // lo tenía no pone nada.

        // si esta vacio lo pone como falso a los SI-NO
        profesionalReferencia
                .setValue(saludView.getProfesionalReferencia() != null ? saludView.getProfesionalReferencia() : "");
        controlMRB.setValue(saludView.getControlMedico() != null ? saludView.getControlMedico() : false);

        // si son nulos los lleno con nada para que no se rompa la vista
        // causaAsistencia.setValue(saludView.getCausaAsistencia());

        obraSocialRB.setValue(saludView.getEfectorObrasocial() != null ? saludView.getEfectorObrasocial() : false);
        comboBoxTratamientoRB.setValue(saludView.getTratHormonizacionNomencladora());
        // comboBoxTratamientoRB.setValue(saludView.getTratHormonizacionNomencladora()
        // != null ? saludView.getTratHormonizacionNomencladora() : "");
        causaAsistencia.setValue(saludView.getCausaAsistencia() != null ? saludView.getCausaAsistencia() : "");
        otrosTRB.setValue(saludView.getOtrosTrat() != null ? saludView.getOtrosTrat() : false);
        tratCual.setValue(saludView.getTratCual() != null ? saludView.getTratCual() : "");
        medicoCabecera.setValue(saludView.getMedicoCabecera() != null ? saludView.getMedicoCabecera() : "");
        discapacitadoRB.setValue(saludView.getDiscapacitado() != null ? saludView.getDiscapacitado() : false);
        discapacidadCual.setValue(saludView.getDiscapacidadCual() != null ? saludView.getDiscapacidadCual() : "");
        cudRB.setValue(saludView.getCertificadoCud() != null ? saludView.getCertificadoCud() : false);
        nroCud.setValue(saludView.getNroCud() != null ? saludView.getNroCud() : "");
        obsDiscapacidad.setValue(saludView.getObsDiscapacidad() != null ? saludView.getObsDiscapacidad() : "");
        saludMentalRB.setValue(saludView.getAtencionSaludMental() != null ? saludView.getAtencionSaludMental() : false);
        profesionalSaludMental
                .setValue(saludView.getProfesionalSaludMental() != null ? saludView.getProfesionalSaludMental() : "");
        consumoRB.setValue(saludView.getConsumoSustancias() != null ? saludView.getConsumoSustancias() : false);
        tratamientoConsumoRB
                .setValue(saludView.getConsumoTratamiento() != null ? saludView.getConsumoTratamiento() : false);
        obsConsumo.setValue(saludView.getObsConsumo() != null ? saludView.getObsConsumo() : "");
        observaciones.setValue(saludView.getObservaciones() != null ? saludView.getObservaciones() : "");
        
        
        
    }

    private void setComboBoxSampleData(ComboBox comboBox) {
        List<SampleItem> sampleItems = new ArrayList<>();
        sampleItems.add(new SampleItem("1", "Vaginoplastía", null));
        sampleItems.add(new SampleItem("2", "Faloplastía", null));
        sampleItems.add(new SampleItem("3", "Toracoplastía masculinizante", Boolean.TRUE));
        // sampleItems.add(new SampleItem("fourth", "Fourth", null));
        comboBox.setItems(sampleItems);
        comboBox.setItemLabelGenerator(item -> ((SampleItem) item).label());
    }

    public void actualizarSalud() {
        // viviendaView Es el objeto de vivienda

        if (!this.fichaEditable) {
            Notification.show("No tiene permiso para modificar esta ficha");
            return;
        } else {

            saludView.setEfectorObrasocial(obraSocialRB.getValue());
            saludView.setCausaAsistencia(causaAsistencia.getValue());
            saludView.setProfesionalReferencia(profesionalReferencia.getValue());
            saludView.setControlMedico(controlMRB.getValue());
            saludView.setTratHormonizacionNomencladora(comboBoxTratamientoRB.getValue());
            saludView.setOtrosTrat(otrosTRB.getValue());
            saludView.setTratCual(tratCual.getValue());
            saludView.setMedicoCabecera(medicoCabecera.getValue());
            saludView.setDiscapacitado(discapacitadoRB.getValue());
            saludView.setCertificadoCud(cudRB.getValue());
            saludView.setAtencionSaludMental(saludMentalRB.getValue());
            saludView.setProfesionalSaludMental(profesionalSaludMental.getValue());
            saludView.setConsumoSustancias(consumoRB.getValue());
            saludView.setConsumoTratamiento(tratamientoConsumoRB.getValue());
            saludView.setObsConsumo(obsConsumo.getValue());
            saludView.setObservaciones(observaciones.getValue());

            saludService.actualizarSalud(this.saludView);

            // Mostrar notificación de que se guardaron los datos correctamente
            Notification notification = new Notification("Los datos se guardaron correctamente", 3000,
                    Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS); // Cambiar el color a verde
            notification.open();
            return;
        }
    }
}
