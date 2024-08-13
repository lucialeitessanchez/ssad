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

import com.lowagie.text.Chapter;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ScrollOptions.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Header;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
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
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import oshi.jna.platform.windows.NtDll.PEB;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Reportes")
@Route(value = "reporteSituacion", layout = MainLayout.class)
@RolesAllowed("USER")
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
        HorizontalLayout layoutRowContenedor = new HorizontalLayout();
        VerticalLayout busqueda = new VerticalLayout();
        VerticalLayout resultado = new VerticalLayout();

        public ReporteSituacionView(FichaService fichaService, EquipoService equipoService, SaludService saludService,
                        ViviendaService viviendaService,
                        BeneficioService beneficioService, EducacionService educacionService,
                        TrabajoService trabajoService,
                        NomencladoraService nomencladoraService, LocalidadService localidadService,
                        SituacionService situacionService) {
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
                // Title
                H1 title = new H1("Reporte de situaciones");
                Icon icon = new Icon(VaadinIcon.TOOLS);
                icon.setSize("20px"); // Ajustar el tamaño del icono
                H3 Texto = new H3("En desarrollo...");

                H5 subT = new H5("Criterios de búsqueda");
                H5 subTLista = new H5("Situaciones ingresadas");

                // Content
                HorizontalLayout titulo = new HorizontalLayout();
                HorizontalLayout titulo2 = new HorizontalLayout();
                titulo.add(title, icon, Texto);
                titulo.setWidth("100%");
                titulo.getStyle().setColor("grey");
                Texto.getStyle().setColor("grey");

                busqueda.setWidth("60%");
                busqueda.setPadding(false);
                busqueda.setJustifyContentMode(JustifyContentMode.CENTER);
                resultado.setWidth("100%");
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
                layoutButton.addClassName(Gap.MEDIUM);
                layoutButton.setWidth("80%");
                layoutButton.setJustifyContentMode(JustifyContentMode.END);

                buttonPrimary.setText("Consultar");
                layoutButton.add(buttonPrimary);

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

                                // Notification.show(" " + busqueda.getChildren().toArray().length);

                                actualizarGridSituaciones();

                        } else {

                                Notification notification = new Notification(
                                                "Debe ingresar al menos un parámetro de búsqueda", 3000,
                                                Position.MIDDLE);
                                notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a
                                                                                               // verde
                                notification.open();
                                return;
                                // Notification.show("debe ingresar al menos un paramétro de búsqueda");
                        }
                });
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
                gridSituacion = new Grid<Situacion>(Situacion.class);
                // gridSituacion.setWidth("100%");
                gridSituacion.removeAllColumns();
                gridSituacion.addColumn(situacion -> situacion.getFechaContacto().format(formatter)).setHeader("Fecha")
                                .setWidth("12%");
                gridSituacion.addColumn(situacion -> situacion.getEquipo().getNombreEquipo()).setHeader("Equipo")
                                .setWidth("20%");
                gridSituacion.addColumn(situacion -> situacion.getMotivoContactoNomencladora().getDescripcion())
                                .setHeader("Motivo contacto")
                                .setWidth("20%");
                gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia")
                                .setWidth("30%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getFichaId()).setHeader("Ficha")
                                .setWidth("8%");

                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getApellido() + ", "
                                + situacion.getFicha().getPersonaPersona().getNombre())
                                .setHeader("Titular")
                                .setWidth("20%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getNrodoc())
                                .setHeader("Nro Documento")
                                .setWidth("20%");

                inicializarGridSituaciones();

                getContent().add(titulo);
                resultado.add(gridSituacion);
                getContent().add(layoutRowContenedor);
                layoutRowContenedor.add(busqueda, resultado);
        }

        private void inicializarGridSituaciones() {
                situacionesList = situacionService.obtenerAllSituaciones();
                gridSituacion.setItems(situacionesList);
        }

        private void actualizarGridSituaciones() {
                Integer Pficha = comboFichas.getValue() == null ? null : comboFichas.getValue().getFichaId();
                Integer Pequipo = comboEquipo.getValue() == null ? null : comboEquipo.getValue().getEquipoId();
                Integer PmotivoId = comboMotivo.getValue() == null ? null : comboMotivo.getValue().getNomencladoraId();
                String Pnrodoc = nrodoc.getValue() == null ? "" : nrodoc.getValue();
                LocalDate PfechaDesde = fechaDesde.getValue() == null ? null : fechaDesde.getValue();
                LocalDate PfechaHasta = fechaHasta.getValue() == null ? null : fechaHasta.getValue();
                Integer Ploc = comboLocalidad.getValue() == null ? null : comboLocalidad.getValue().getLocalidadId();

                BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                busquedaSituacionesDTO.setFicha(Pficha);
                busquedaSituacionesDTO.setEquipo(Pequipo);
                busquedaSituacionesDTO.setNrodoc(Pnrodoc);
                busquedaSituacionesDTO.setMotivoContactoNomencladora(PmotivoId);
                busquedaSituacionesDTO.setFechaDesde(PfechaDesde);
                busquedaSituacionesDTO.setFechaHasta(PfechaHasta);
                busquedaSituacionesDTO.setLocalidad(Ploc);

                Notification.show("entrar a buscar + Pnrodoc" + Pnrodoc);
                // Notification.show(" " + busqueda.getChildren().toArray().length);
                Notification.show(" " + Pficha);
                Notification.show(" " + busquedaSituacionesDTO.getFicha());
                Notification.show(" " + busquedaSituacionesDTO.getMotivoContactoNomencladora());
                List<Situacion> situaciones = situacionService.obtenerPorParametros(busquedaSituacionesDTO);
                Notification.show(String.valueOf(situaciones.size()));
                 gridSituacion.setItems(situaciones);

        }
        public interface SituacionRepositoryCustom {
                List<Situacion> findByParametros(Integer ficha, Integer equipo, String nrodoc, 
                                                 Integer motivoContactoNomencladora, LocalDate fechaDesde, 
                                                 LocalDate fechaHasta, Integer localidad);
            }

}
