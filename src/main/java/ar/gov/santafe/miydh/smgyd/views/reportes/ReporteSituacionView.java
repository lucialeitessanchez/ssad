package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.Line;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.lowagie.text.pdf.draw.DottedLineSeparator;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ScrollOptions.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.charts.model.style.Color;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.services.IntervencionService;
import ar.gov.santafe.miydh.smgyd.services.DerivacionService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import oshi.jna.platform.windows.NtDll.PEB;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Reportes")
@Route(value = "reporteSituacion", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
public class ReporteSituacionView extends Composite<VerticalLayout> {

        @Autowired
        private FichaService fichaService;
        private EquipoService equipoService;
        private SaludService saludService;
        private ViviendaService viviendaService;
        private BeneficioService beneficioService;
        private EducacionService educacionService;
        private TrabajoService trabajoService;
        private NomencladoraService nomencladoraService;
        private final LocalidadService localidadService;
        private SituacionService situacionService;
        private IntervencionService intervencionService;
        private DerivacionService derivacionService;
        private List<Checkbox> checkboxList = new ArrayList<>();
        private Button exportButton;
        private ComboBox<String> comboBoxOptions;
        private String selectedOption;
        private List<Beneficio> listaBeneficios;
        private List<Nomencladora> listMotivos;
        private List<Localidad> listLocalidades;
        private List<Ficha> listFichas;
        private List<Situacion> situacionesList;
        private List<Equipo> listEquipos;

        private TextField nrodoc;
        private ComboBox<Equipo> comboEquipo = new ComboBox<Equipo>("Equipo");
        private ComboBox<Nomencladora> comboMotivo = new ComboBox<Nomencladora>("Motivo de Contacto");
        private ComboBox<Ficha> comboFichas = new ComboBox<Ficha>("Nro de Ficha");
        private DatePicker fechaDesde;
        private DatePicker fechaHasta;
        private ComboBox<Localidad> comboLocalidad = new ComboBox<Localidad>("Localidad");
        private Grid<Situacion> gridSituacion;
        private Integer totalItems;
        private H5 subTLista = new H5();
        private Anchor downloadLink; // <-- declarada como atributo de la clase
        private DateTimeFormatter formatter;
        HorizontalLayout layoutRowContenedor = new HorizontalLayout();
        VerticalLayout busqueda = new VerticalLayout();
        VerticalLayout resultado = new VerticalLayout();

        public ReporteSituacionView(FichaService fichaService, EquipoService equipoService, SaludService saludService,
                        ViviendaService viviendaService,
                        BeneficioService beneficioService, EducacionService educacionService,
                        TrabajoService trabajoService,
                        NomencladoraService nomencladoraService, LocalidadService localidadService,
                        SituacionService situacionService, IntervencionService intervencionService,
                        DerivacionService derivacionService) {
                this.fichaService = fichaService;
                this.equipoService = equipoService;
                this.saludService = saludService;
                this.viviendaService = viviendaService;
                this.beneficioService = beneficioService;
                this.educacionService = educacionService;
                this.trabajoService = trabajoService;
                this.localidadService = localidadService;
                this.nomencladoraService = nomencladoraService;
                this.situacionService = situacionService;
                this.intervencionService = intervencionService;
                this.derivacionService = derivacionService;
                // Title
                H1 title = new H1("Reporte de situaciones");
                // Icon icon = new Icon(VaadinIcon.TOOLS);
                // icon.setSize("20px"); // Ajustar el tamaño del icono

                H5 subT = new H5("Filtros para búsqueda");
                // H5 subTLista = new H5("Situaciones ingresadas" + totalItems);

                // Content
                HorizontalLayout titulo = new HorizontalLayout();
                HorizontalLayout titulo2 = new HorizontalLayout();
                titulo.add(title);
                titulo.setWidth("100%");
                titulo.getStyle().setColor("grey");

                busqueda.setWidth("60%");
                busqueda.setPadding(false);
                busqueda.setJustifyContentMode(JustifyContentMode.CENTER);
                resultado.setWidthFull();
                resultado.setPadding(false);

                HorizontalLayout r1 = new HorizontalLayout();
                HorizontalLayout r2 = new HorizontalLayout();
                HorizontalLayout r3 = new HorizontalLayout();
                HorizontalLayout r4 = new HorizontalLayout();

                r1.setMargin(true);
                r2.setMargin(true);
                r3.setMargin(true);
                r4.setMargin(true);

                List<Ficha> listFichas;
                listFichas = fichaService.obtenerAllFichas();
                comboFichas.setItems(listFichas);
                comboFichas.setItemLabelGenerator((f -> {
                        return String.valueOf(f.getFichaId());
                }));
                comboFichas.setWidth("30%");
                List<Equipo> listEquipos;
                listEquipos = equipoService.traerTodos();
                comboEquipo.setItems(listEquipos);
                comboEquipo.setItemLabelGenerator(Equipo::getNombreEquipo);
                comboEquipo.setWidth("70%");
                nrodoc = new TextField("Nro Documento");
                nrodoc.setWidth("30%");
                List<Nomencladora> listMotivos;
                listMotivos = nomencladoraService.obtenerPorTipo("MOTIVO_CONTACTO");
                comboMotivo.setItems(listMotivos);
                comboMotivo.setItemLabelGenerator(Nomencladora::getDescripcion);
                comboMotivo.setWidth("70%");
                fechaDesde = new DatePicker("Fecha desde");
                fechaHasta = new DatePicker("Fecha hasta");

                List<Localidad> listLocalidades;
                listLocalidades = localidadService.traerTodas();
                comboLocalidad = new ComboBox<Localidad>("Localidad"); // es el de residencia
                comboLocalidad.setItems(listLocalidades);
                comboLocalidad.setItemLabelGenerator(Localidad::getLocalidad);
                comboLocalidad.setWidth("400px");

                HorizontalLayout layoutButton = new HorizontalLayout();
                Button buttonPrimary = new Button();
                Button buttonLimpiar = new Button();
                layoutButton.addClassName(Gap.MEDIUM);
                layoutButton.setWidth("80%");
                layoutButton.setJustifyContentMode(JustifyContentMode.END);

                buttonPrimary.setText("Consultar");               
                buttonLimpiar.setText("Limpiar Filtros");
                ;
                layoutButton.add(buttonPrimary,buttonLimpiar);

                r1.add(comboFichas, comboEquipo);
                r2.add(nrodoc, comboMotivo);
                r3.add(fechaDesde, fechaHasta);
                r4.add(comboLocalidad);

                busqueda.add(subT, r1, r2, r3, r4, layoutButton);
                titulo2.add(subTLista);
                resultado.add(titulo2);
                layoutRowContenedor.setWidthFull();

                buttonPrimary.addClickListener(e -> {
                        if (comboFichas.getValue() != null
                                        || fechaDesde.getValue() != null || fechaHasta.getValue() != null
                                        || comboMotivo.getValue() != null || comboEquipo.getValue() != null
                                        || nrodoc.getValue() != ""
                                        || comboLocalidad.getValue() != null) {

                                actualizarGridSituaciones();

                                List<Situacion> situaciones = gridSituacion.getListDataView().getItems().toList();
                                ByteArrayInputStream pdfStream = PdfReporteSituaciones.generarReporte(situaciones);
        
                                StreamResource resource = new StreamResource("reporte.pdf", () -> pdfStream);
                            
                                downloadLink = new Anchor(resource, "Descargar PDF");
                                downloadLink.getElement().setAttribute("download", true);
                            
                                // Lo agregás al layout, no a la view directa
                                layoutButton.add(downloadLink);
                                downloadLink.setVisible(true);
                        } else {
                                Notification notification = new Notification(
                                                "Debe ingresar al menos un parámetro de búsqueda", 3000,
                                                Position.MIDDLE);
                                notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a
                                                                                               // verde
                                notification.open();
                                return;
                        }
                });
               
                buttonLimpiar.addClickListener(e -> {
                        comboFichas.setValue(null);
                        comboEquipo.setValue(null);
                        nrodoc.setValue("");
                        comboMotivo.setValue(null);
                        fechaDesde.setValue(null);
                        fechaHasta.setValue(null);
                        comboLocalidad.setValue(null);

                        inicializarGridSituaciones();
                        // Ocultar el link de descarga
    //if (downloadLink != null) {
                        downloadLink.setVisible(false);
    //}
                });
                formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
                gridSituacion = new Grid<Situacion>(Situacion.class);
                gridSituacion.removeAllColumns();
                gridSituacion.addColumn(new ComponentRenderer<>(situacion -> {
                        if (situacion.getFicha().getPersonaPersona().getFFallec() != null) {
                                String fecha = situacion.getFicha().getPersonaPersona().getFFallec().format(formatter);
                                Span span = new Span(fecha);
                                span.getStyle().set("color", "red"); // pone el texto en rojo
                                return span;
                        } else {
                                return new Span(""); // vacío si no hay fecha
                        }
                        })).setHeader("Fallec")
                        .setAutoWidth(true);
                gridSituacion.addColumn(situacion -> situacion.getFechaBaja() != null
                                ? situacion.getFechaBaja().format(formatter)
                                : null).setHeader("Baja")
                                .setAutoWidth(true);
                gridSituacion.addColumn(situacion -> situacion.getFechaContacto().format(formatter)).setHeader("Fecha")
                .setWidth("15%");
                gridSituacion.addColumn(situacion -> situacion.getEquipo().getNombreEquipo()).setHeader("Equipo")
                                .setWidth("25%");
                gridSituacion.addColumn(situacion -> situacion.getMotivoContactoNomencladora().getDescripcion())
                                .setHeader("Motivo contacto")
                                .setWidth("30%");
                gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia")
                                .setWidth("30%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getFichaId()).setHeader("Ficha")
                                .setWidth("8%");

                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getApellido() + ", "
                                + situacion.getFicha().getPersonaPersona().getNombre())
                                .setHeader("Titular")
                                .setWidth("30%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getNrodoc())
                                .setHeader("Nro Documento")
                                .setWidth("20%");
                gridSituacion.addItemClickListener(item -> {

                        ventanaIntervencion(item.getItem());
                });

                inicializarGridSituaciones();

                getContent().add(titulo);
                resultado.add(gridSituacion);
                getContent().add(layoutRowContenedor);
                layoutRowContenedor.add(busqueda, resultado);
        }

        private void inicializarGridSituaciones() {
                situacionesList = situacionService.obtenerAllSituaciones();
                gridSituacion.setItems(situacionesList);
                totalItems = this.situacionesList != null ? situacionesList.size() : 0;
                subTLista.setText("Situaciones ingresadas " + totalItems);

        }

        private void actualizarGridSituaciones() {
                Ficha Pficha = comboFichas.getValue() == null ? null : comboFichas.getValue();
                Equipo Pequipo = comboEquipo.getValue() == null ? null : comboEquipo.getValue();
                Nomencladora PmotivoId = comboMotivo.getValue() == null ? null : comboMotivo.getValue();
                String Pnrodoc = nrodoc.getValue() == null ? "" : nrodoc.getValue();
                LocalDate PfechaDesde = fechaDesde.getValue() == null ? null : fechaDesde.getValue();
                LocalDate PfechaHasta = fechaHasta.getValue() == null ? null : fechaHasta.getValue();
                Localidad Ploc = comboLocalidad.getValue() == null ? null : comboLocalidad.getValue();

                BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                busquedaSituacionesDTO.setFicha(Pficha);
                busquedaSituacionesDTO.setEquipo(Pequipo);
                busquedaSituacionesDTO.setNrodoc(Pnrodoc);
                busquedaSituacionesDTO.setMotivoContactoNomencladora(PmotivoId);
                busquedaSituacionesDTO.setFechaDesde(PfechaDesde);
                busquedaSituacionesDTO.setFechaHasta(PfechaHasta);
                busquedaSituacionesDTO.setLocalidad(Ploc);

                List<Situacion> situaciones = situacionService.obtenerPorParametros(busquedaSituacionesDTO);
                gridSituacion.setItems(situaciones);
                totalItems = situaciones != null ? situaciones.size() : 0;
                subTLista.setText("Situaciones ingresadas " + totalItems);

        }

        private void ventanaIntervencion(Situacion item) {
                // busco la ultima derivacion, para saber donde esta la situacion
                List<Derivacion> derivacionList = derivacionService.obtenerDerivaciones(item);
                H4 lastDerivacion = new H4();
                if (derivacionList.size() > 0) {

                        Derivacion lastItem = derivacionList.get(derivacionList.size() - 1);

                        // lastDerivacion.setText("Ultima derivación:
                        // "+lastItem.getEquipoIdDestino().getNombreEquipo());
                        String destino = lastItem.getInstitucionDestino() != null ? lastItem.getInstitucionDestino()
                                        : lastItem.getEquipoIdDestino().getNombreEquipo();
                        lastDerivacion.setText("Ultima derivación: " + destino);
                }
                Dialog intervencionesDialog = new Dialog(
                                "Situación: " + item.getReferencia() + " - "
                                                + item.getFicha().getPersonaPersona().getApellido() + ", "
                                                + item.getFicha().getPersonaPersona().getNombre());
                Button salirButton = new Button("Cerrar");
                intervencionesDialog.setWidth("60%");

                Grid<Intervencion> intervencionesGrid = new Grid<Intervencion>(Intervencion.class);
                intervencionesGrid.removeAllColumns();
                formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                intervencionesGrid.addColumn(intervencion -> intervencion.getFechaBaja() != null
                                ? intervencion.getFechaBaja().format(formatter)
                                : null).setHeader("Baja")
                                .setAutoWidth(true);
                intervencionesGrid.addColumn(intervencion -> intervencion.getFechaIntervencion().format(formatter))
                                .setHeader("Fecha")
                                .setWidth("18%");
                intervencionesGrid.addColumn(Intervencion::getAccionesASeguir).setHeader("Acciones a seguir")
                                .setWidth("62%");
                intervencionesGrid.addColumn(Intervencion::getObservaciones).setHeader("Observaciones")
                                .setWidth("52%");
                H4 tituloGrid = new H4();
                if (intervencionService.obtenerPorSituacion(item).size() > 0) {

                        tituloGrid.setText("Historial de intervenciones");
                        intervencionesGrid.setItems(intervencionService.obtenerPorSituacion(item));
                } else {
                        tituloGrid = new H4("NO SE ENCONTRARON INTERVENCIONES");
                }
                salirButton.addClickListener(e -> {
                        intervencionesDialog.close();
                });
                HorizontalLayout titulosGrid = new HorizontalLayout(tituloGrid);
                intervencionesDialog.add(lastDerivacion, titulosGrid, intervencionesGrid);
                intervencionesDialog.getFooter().add(salirButton);
                intervencionesDialog.open();
        }


public class PdfReporteSituaciones {

    public static ByteArrayInputStream generarReporte(List<Situacion> situaciones) {

        // Documento en horizontal
        Document document = new Document(PageSize.A4.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
             // Asignás tu clase de encabezado/pie existente
           writer.setPageEvent(new HeaderFooterPageEvent()); // <-- reemplazá con el nombre real de tu clase
            document.open();

            // Título
            Paragraph espacio = new Paragraph("\n\n"); // tantos \n como necesites
            document.add(espacio);
            Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Paragraph titulo = new Paragraph("Reporte de Situaciones", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(20);
            document.add(titulo);

            // Tabla
            PdfPTable table = new PdfPTable(8); // Cambiá el número de columnas según tus campos
            table.setWidthPercentage(100);
            table.setWidths(new int[]{2,2, 3, 4, 4, 1,4,2}); // proporciones de columnas
            table.setHeaderRows(1); // Repetir encabezado en cada página

            // Encabezados
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD,10);
               String[] headers = {"Fallec","Fecha", "Equipo", "Motivo contacto", "Referencia", "Ficha", "Titular", "Nro documento"};
                for (String h : headers) {
                        PdfPCell hcell = new PdfPCell(new Phrase(h, headFont));
                        hcell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        hcell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
                        table.addCell(hcell);
                }
                Font cellFont = FontFactory.getFont(FontFactory.HELVETICA,10);
            // Filas con datos
            for (Situacion s : situaciones) {
                
                LocalDate fecha = s.getFechaAlta(); // ejemplo
                String fechaFormateada = "";
                if (fecha != null) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        fechaFormateada = fecha.format(formatter);
                }
                LocalDate fechaF = s.getFicha().getPersonaPersona().getFFallec(); // ejemplo
                String fechaFFormateada = "";
                Font rojo = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, java.awt.Color.RED);
                if (fechaF != null) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        fechaFFormateada = fechaF.format(formatter);
                }
                table.addCell(new PdfPCell(new Phrase(fechaFFormateada,rojo)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(fechaFormateada),cellFont)));
                table.addCell(new PdfPCell(new Phrase(s.getEquipo().getNombreEquipo(),cellFont)));
                table.addCell(new PdfPCell(new Phrase(s.getMotivoContactoNomencladora().getDescripcion(),cellFont)));
                table.addCell(new PdfPCell(new Phrase(s.getReferencia(),cellFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(s.getFicha().getFichaId()),cellFont)));
                String nombre =s.getFicha().getPersonaPersona().getApellido() + ", "+s.getFicha().getPersonaPersona().getNombre();
                table.addCell(new PdfPCell(new Phrase(nombre,cellFont)));
                table.addCell(new PdfPCell(new Phrase(s.getFicha().getPersonaPersona().getNrodoc(),cellFont )));
            
            }
            document.add(table);
            document.close();

        } catch (DocumentException ex) {
            ex.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}


}
