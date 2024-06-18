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

import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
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
    private Span ventana;
    private Salud saludView;
    private final ArchivoAdjuntoService aas;

    // componentes
    private ComboBox<Nomencladora> comboBoxTratamientoRB = new ComboBox<Nomencladora>("Reasignación de sexo");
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

    public SaludView(FichaService fichaS, SaludService saludS, NomencladoraService nomecladoraS,
            ArchivoAdjuntoService aaService) {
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
        // layoutRow.setHeight("70px");
        // layoutRow.setAligtnItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        h5.setText("Número de ficha:");
        textField.setEnabled(false);
        //textField.setReadOnly(true);
        Font boldiFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        textField.setValue(String.valueOf(fichaId));
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        textField.setLabel("");
        textField.setWidth("min-content");
        textField.getStyle().setBackgroundColor("#000000");
        //textField.getStyle().setFont("HELVETICA_BOLD");
        //textField.getStyle().setFontSize("16px");
        //textField.getStyle().setTextColor("#FFFFFF");
     //   textField.getElement().getStyle().set("FontColor","white");
     //textField.getElement().getStyle().set("-webkit-text-color", "white");

        textField.getStyle().set("--vaadin-input-text-color", "white");
        
        layoutRow2.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow2);
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("100%");
        layoutRow2.getStyle().set("flex-grow", "1");
        layoutRow2.setJustifyContentMode(JustifyContentMode.END);
        layoutRow2.add(h5, textField);

        HorizontalLayout renglon2 = new HorizontalLayout();
        renglon2.addClassName(Gap.MEDIUM);
        renglon2.setWidthFull();
        getContent().setFlexGrow(1.0, renglon2);
        // renglon2.setJustifyContentMode(JustifyContentMode.END);
        // ToggleButton obraSocialRB = new ToggleButton();
        obraSocialRB.setLabel("Obra Social");
        obraSocialRB.setWidth("50%");
        cual.setLabel("Cuál obra social / Efector");
        cual.setWidth("50%");
        renglon2.add(obraSocialRB, cual);

        HorizontalLayout renglon3 = new HorizontalLayout();
        renglon3.addClassName(Gap.MEDIUM);
        renglon3.setWidthFull();
        getContent().setFlexGrow(1.0, renglon3);
        causaAsistencia.setLabel("Causa de asistencia al efector");
        causaAsistencia.setWidth("50%");
        profesionalReferencia.setLabel("Profesional de referencia");
        profesionalReferencia.setWidth("50%");
        renglon3.add(causaAsistencia, profesionalReferencia);

        HorizontalLayout renglon4 = new HorizontalLayout();
        renglon4.addClassName(Gap.MEDIUM);
        renglon4.setWidthFull();
        getContent().setFlexGrow(1.0, renglon4);
        controlMRB.setLabel("Control médico?");
        controlMRB.setWidth("15%");
        medicoCabecera.setLabel("Médico de cabecera");
        medicoCabecera.setWidth("35%");
        otrosTRB.setLabel("Otros tratamientos?");
        otrosTRB.setWidth("15%");
        tratCual.setLabel("Cuál tratamiento?");
        tratCual.setWidth("35%");

        renglon4.add(controlMRB, medicoCabecera, otrosTRB, tratCual);

        HorizontalLayout renglon5 = new HorizontalLayout();
        renglon5.addClassName(Gap.MEDIUM);
        renglon5.setWidthFull();
        getContent().setFlexGrow(1.0, renglon5);
        discapacitadoRB.setLabel("Discapacitado?");
        discapacitadoRB.setWidth("15%");
        discapacidadCual.setLabel("Cuál?");
        discapacidadCual.setWidth("20%");
        cudRB.setLabel("Tiene CUD?");
        cudRB.setWidth("12%");
        nroCud.setLabel("Nro CUD");
        nroCud.setWidth("15%");
        obsDiscapacidad.setLabel("Observaciones sobre la discapacidad");
        obsDiscapacidad.setWidth("35%");
        renglon5.add(discapacitadoRB, discapacidadCual, cudRB, nroCud, obsDiscapacidad);

        HorizontalLayout renglon6 = new HorizontalLayout();
        renglon6.addClassName(Gap.MEDIUM);
        renglon6.setWidthFull();
        saludMentalRB.setLabel("Atención por salud mental?");
        saludMentalRB.setWidth("15%");
        profesionalSaludMental.setLabel("Profesional");
        profesionalSaludMental.setWidth("20%");
        consumoRB.setLabel("Consumo de sustancias?");
        consumoRB.setWidth("12%");
        tratamientoConsumoRB.setLabel("Trat. por consumo?");
        tratamientoConsumoRB.setWidth("15%");
        obsConsumo.setLabel("Observaciones sobre el consumo");
        obsConsumo.setWidth("35%");
        renglon6.add(saludMentalRB, profesionalSaludMental, consumoRB, tratamientoConsumoRB, obsConsumo);

        HorizontalLayout renglon7 = new HorizontalLayout();
        renglon7.addClassName(Gap.MEDIUM);
        renglon7.setWidthFull();
        observaciones.setLabel("Observaciones");
        observaciones.setWidth("50%");

        buttonPrimary.setText("Actualizar Datos");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setWidth("15%");
        // renglon7.add(observaciones, buttonPrimary);

        // agrego los renglones
        // formLayout.add(layoutRow, layoutRow2, renglon2, renglon3);esto lo pone uno al
        // lado del otro
        // getContent().add(layoutRow, layoutRow2, renglon2, renglon3, renglon4,
        // renglon5, renglon6, renglon7);

        // poblar campos con los datos que hay en la base de datos
        saludView = saludService.obtenerPorFicha(fichaId);
        inicializarGrid();
        poblarComponentes();

        buttonPrimary.addClickListener(event -> {
            // Obtener los valores de los campos del formulario
            this.actualizarSalud();
        });

        // Agregar el formulario al contenido
        getContent().add(formLayout);

        // }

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
        renglon7.add(observaciones, buttonPrimary, upload);
        getContent().add(layoutRow, layoutRow2, renglon2, renglon3, renglon4, renglon5, renglon6, renglon7);
        getContent().add(gridAdjuntos);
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

        refreshGrid();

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
            Button removeConviviente = new Button("");
            removeConviviente.setIcon(VaadinIcon.CLOSE_CIRCLE.create());
            removeConviviente.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            removeConviviente.addClickListener(c -> {
                // ras.borrar(item);
            });

            // si no tiene permiso para editar solo poner el de ver.
            HorizontalLayout buttonLayout = new HorizontalLayout(downloadButton, removeConviviente);
            return buttonLayout;
        }).setHeader("Acciones");
    }

    private void refreshGrid() {
        List<ArchivoAdjuntoDTO> adjuntos = aas.obtenerPorArchivoOwner(this.saludView.getId());
        gridAdjuntos.setItems(adjuntos);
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

    private StreamResource createStreamResource(ArchivoAdjunto archivo) {
        return new StreamResource(archivo.getNombreArchivo(), () -> new ByteArrayInputStream(archivo.getData()));
    }
}
