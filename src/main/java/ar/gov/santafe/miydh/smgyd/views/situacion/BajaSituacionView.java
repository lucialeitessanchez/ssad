package ar.gov.santafe.miydh.smgyd.views.situacion;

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
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.dom.Style.AlignItems;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

import ar.gov.santafe.miydh.smgyd.data.ArchivoAdjuntoDTO;
import ar.gov.santafe.miydh.smgyd.data.Beneficio;
import ar.gov.santafe.miydh.smgyd.data.Derivacion;
import ar.gov.santafe.miydh.smgyd.data.Educacion;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.data.Equipo;
import ar.gov.santafe.miydh.smgyd.data.Localidad;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.Persona;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import ar.gov.santafe.miydh.smgyd.services.BeneficioService;
import ar.gov.santafe.miydh.smgyd.services.EducacionService;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.EquipoService;
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.services.SaludService;
import ar.gov.santafe.miydh.smgyd.services.TrabajoService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.services.ViviendaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.services.IntervencionService;
import ar.gov.santafe.miydh.smgyd.services.DerivacionService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.equipo.EquipoView.CloseButton;
import ar.gov.santafe.miydh.smgyd.views.equipo.EquipoView.RetryButton;
import jakarta.annotation.security.RolesAllowed;
import oshi.jna.platform.windows.NtDll.PEB;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@PageTitle("Baja Situacion")
@Route(value = "bajaSituacion", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
public class BajaSituacionView extends Composite<VerticalLayout> {

        @Autowired
        private UserService userService;
        private FichaService fichaService;
        private EquipoService equipoService;
        private IntegranteEquipoService integranteEquipoService;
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
        private Notification notificationAlerta;
        private Notification notificationAlertaI;
        private Notification notificationAlertaD;

        private Button retryButtonSituacion;
        private Button closeButtonSituacion;
        private Button retryButtonIntervencion;
        private Button closeButtonIntervencion;
        private Button retryButtonDerivacion;
        private Button closeButtonDerivacion;

        private Button retryButton;
        private Button closeButton;

        private Integer totalItems;
        private H5 subTLista = new H5();
        HorizontalLayout layoutRowContenedor = new HorizontalLayout();
        HorizontalLayout layoutRowTitulos = new HorizontalLayout();
        HorizontalLayout layoutRowTitulos2 = new HorizontalLayout();
        HorizontalLayout layoutRowContenedor2 = new HorizontalLayout();
        VerticalLayout busqueda = new VerticalLayout();
        VerticalLayout resultado = new VerticalLayout();
        H5 listDerivacionTittle;
        private final Grid<Derivacion> gridDerivaciones;
        private final Grid<Intervencion> intervencionesGrid;
        H5 listIntervencionesTittle;

        public BajaSituacionView(FichaService fichaService, EquipoService equipoService, SaludService saludService,
                        ViviendaService viviendaService,
                        BeneficioService beneficioService, EducacionService educacionService,
                        TrabajoService trabajoService,
                        NomencladoraService nomencladoraService, LocalidadService localidadService,
                        SituacionService situacionService, IntervencionService intervencionService,
                        DerivacionService derivacionService, IntegranteEquipoService integranteEquipoService,
                        UserService userService) {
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
                this.userService = userService;
                this.integranteEquipoService = integranteEquipoService;

                // Title
                H1 title = new H1("Baja de situaciones");
                // Icon icon = new Icon(VaadinIcon.TOOLS);
                // icon.setSize("20px"); // Ajustar el tamaño del icono

                H5 subT = new H5("Buscar la situación por Nro de Ficha");

                // Content
                HorizontalLayout titulo = new HorizontalLayout();
                HorizontalLayout titulo2 = new HorizontalLayout();
                titulo.add(title);
                titulo.getStyle().setColor("grey");

                busqueda.setHeightFull();
                busqueda.setPadding(false);
                busqueda.setJustifyContentMode(JustifyContentMode.CENTER);
                busqueda.setMargin(true);
                resultado.setHeight("350px");

                HorizontalLayout r1 = new HorizontalLayout();
                HorizontalLayout r2 = new HorizontalLayout();
                r1.setMargin(true);

                List<Ficha> listFichas;
                listFichas = fichaService.obtenerAllFichas();
                comboFichas.setItems(listFichas);
                comboFichas.setItemLabelGenerator((f -> {
                        return String.valueOf(f.getFichaId());
                }));
                comboFichas.setWidth("90%");
                busqueda.getStyle().set("border", "2px solid black"); // Borde de 2px, color negro
                busqueda.getStyle().set("padding", "10px"); // Espacio interno de 10px
                busqueda.getStyle().set("width", "450px"); // Ancho del recuadro
                busqueda.getStyle().set("height", "300px"); // Altura del recuadro
                busqueda.getStyle().set("border-radius", "5px"); // Bordes redondeados, opcional

                HorizontalLayout layoutButton = new HorizontalLayout();
                Button buttonPrimary = new Button();
                Button buttonLimpiar = new Button();
                layoutButton.addClassName(Gap.MEDIUM);

                buttonPrimary.setText("Consultar");
                buttonLimpiar.setText("Limpiar Filtros");

                layoutButton.add(buttonPrimary, buttonLimpiar);
                layoutButton.setJustifyContentMode(JustifyContentMode.END);

                r1.add(comboFichas);
                r2.add(layoutButton);

                busqueda.add(subT, r1, r2);
                titulo2.add(subTLista);
                resultado.add(titulo2);
                layoutRowContenedor.setWidthFull();

                IntegranteEquipo integranteEquipoValue = this.obtenerIntegranteEquipo();

                buttonPrimary.addClickListener(e -> {
                        if (comboFichas.getValue() != null) {

                                actualizarGridSituaciones();

                        } else {
                                Notification notification = new Notification(
                                                "Debe ingresar el Nro de Ficha", 3000,
                                                Position.MIDDLE);
                                notification.addThemeVariants(NotificationVariant.LUMO_ERROR); // Cambiar el color a
                                                                                               // verde
                                notification.open();
                                return;
                        }
                });
                buttonLimpiar.addClickListener(e -> {
                        comboFichas.setValue(null);
                        inicializarGridSituaciones();
                });
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
                gridSituacion = new Grid<Situacion>(Situacion.class);

                gridSituacion.removeAllColumns();
                gridSituacion.addComponentColumn(item -> {

                        HorizontalLayout buttonsLayout = new HorizontalLayout();
                        Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
                        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
                        deleteButton.getElement().setAttribute("title", "Borrar Situacion");

                        deleteButton.addClickListener(e -> {

                                if (integranteEquipoValue.getEquipoEquipo().getEquipoId() != item.getEquipo()
                                                .getEquipoId()) {
                                        // Notification.show("NO ES PROPIETARIO DE LA SITUACION");
                                        notificationAlerta = new Notification("LA SITUACIÓN NO ESTÁ EN SU OFICINA",
                                                        3000,
                                                        Position.TOP_CENTER);
                                        notificationAlerta.addThemeVariants(NotificationVariant.LUMO_ERROR);

                                        var layout = new HorizontalLayout(
                                                        new Text("Error: El equipo al que pertenece no posee esta situación. Verifique"));
                                        notificationAlerta.add(layout);
                                        notificationAlerta.open();
                                } else {

                                        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR,
                                                        ButtonVariant.LUMO_SMALL);
                                        deleteButton.getElement().setAttribute("title", "Borrar intervención");

                                        notificationAlerta = new Notification("Se dara de baja Intervención", 0,
                                                        Position.TOP_CENTER);
                                        notificationAlerta.addThemeVariants(NotificationVariant.LUMO_WARNING);

                                        retryButtonSituacion = new retryButtonSituacion(item);
                                        closeButtonSituacion = new closeButtonSituacion();

                                        var layout = new HorizontalLayout(
                                                        new Text("Se dará de baja el una intervención. Continuar?"),
                                                        retryButtonSituacion,
                                                        closeButtonSituacion);
                                        notificationAlerta.add(layout);
                                        notificationAlerta.open();

                                        buttonsLayout.add(deleteButton);
                                }

                        });
                        buttonsLayout.add(deleteButton);
                        return buttonsLayout;
                }).setHeader("Acciones");
                gridSituacion.addColumn(situacion -> {
                        LocalDate fechaBaja = situacion.getFechaBaja();
                        return fechaBaja != null ? fechaBaja.format(formatter) : null;
                }).setHeader("F.Baja");

                gridSituacion.addColumn(situacion -> situacion.getFechaContacto().format(formatter)).setHeader("Fecha")
                                .setAutoWidth(true);

                gridSituacion.addColumn(situacion -> situacion.getEquipo().getNombreEquipo()).setHeader("Equipo")
                                .setWidth("20%");
                gridSituacion.addColumn(situacion -> situacion.getMotivoContactoNomencladora().getDescripcion())
                                .setHeader("Motivo contacto")
                                .setWidth("25%");
                gridSituacion.addColumn(Situacion::getReferencia).setHeader("Referencia")
                                .setWidth("30%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getFichaId()).setHeader("Ficha")
                                .setWidth("8%");

                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getApellido() + ", "
                                + situacion.getFicha().getPersonaPersona().getNombre())
                                .setHeader("Titular")
                                .setWidth("25%");
                gridSituacion.addColumn(situacion -> situacion.getFicha().getPersonaPersona().getNrodoc())
                                .setHeader("Nro Documento")
                                .setWidth("15%");
                gridSituacion.addItemClickListener(item -> {
                        actualizarGridDerivacion(item.getItem());
                        actualizarGridIntervencion(item.getItem());
                });

                inicializarGridSituaciones();

                // derivaciones
                listDerivacionTittle = new H5("Derivaciones: Seleccione una situación");
                gridDerivaciones = new Grid<Derivacion>();
                gridDerivaciones.setWidth("52%");
                gridDerivaciones.removeAllColumns();

                gridDerivaciones.addColumn(derivacion -> derivacion.getFechaAlta().format(formatter))
                                .setHeader("Fecha").setWidth("12%");
                gridDerivaciones.addColumn(derivacion -> {
                        LocalDateTime fechaBajaD = derivacion.getFechaBaja();
                        return fechaBajaD != null ? fechaBajaD.format(formatter) : null;
                }).setHeader("F.Baja").setWidth("12%");
                gridDerivaciones.addColumn(Derivacion::getInstitucionDestino).setHeader("Derivada a");
                gridDerivaciones.addColumn(Derivacion::getMotivo).setHeader("Motivo");

                gridDerivaciones.addComponentColumn(itemDerivacion -> {

                        HorizontalLayout buttonsLayoutD = new HorizontalLayout();
                        Button deleteButtonDerivacion = new Button(new Icon(VaadinIcon.TRASH));
                        deleteButtonDerivacion.addThemeVariants(ButtonVariant.LUMO_ERROR,
                                        ButtonVariant.LUMO_SMALL);
                        deleteButtonDerivacion.getElement().setAttribute("title",
                                        "Borrar DERIVACION");

                        deleteButtonDerivacion.addClickListener(e -> {
                                if (integranteEquipoValue.getEquipoEquipo().getEquipoId() != itemDerivacion
                                                .getEquipoIdDestino().getEquipoId()) {
                                        // Notification.show("NO ES PROPIETARIO DE LA SITUACION");
                                        notificationAlertaD = new Notification("LA SITUACIÓN NO ESTÁ EN SU OFICINA",
                                                        3000,
                                                        Position.TOP_CENTER);
                                        notificationAlertaD.addThemeVariants(NotificationVariant.LUMO_ERROR);

                                        var layout = new HorizontalLayout(
                                                        new Text("Error: El equipo al que pertenece no posee esta situación. Verifique"));
                                        notificationAlertaD.add(layout);
                                        notificationAlertaD.open();
                                } else {
                                        notificationAlertaD = new Notification("Se dara de baja DERIVACION", 3000,
                                                        Position.TOP_CENTER);
                                        notificationAlertaD.addThemeVariants(NotificationVariant.LUMO_WARNING);

                                        retryButtonDerivacion = new retryButtonDerivacion(itemDerivacion);
                                        closeButtonDerivacion = new closeButtonDerivacion();

                                        var layout = new HorizontalLayout(
                                                        new Text("Se dará de baja el una DERIVACION. Continuar?"),
                                                        retryButtonDerivacion,
                                                        closeButtonDerivacion);
                                        notificationAlertaD.add(layout);
                                        notificationAlertaD.open();
                                        // buttonsLayoutD.add(deleteButtonDerivacion);
                                }

                        });
                        buttonsLayoutD.add(deleteButtonDerivacion);
                        return buttonsLayoutD;
                }).setHeader("Acciones");

                gridDerivaciones.setVisible(true);

                // intervenciones
                listIntervencionesTittle = new H5("Intervenciones");
                intervencionesGrid = new Grid<Intervencion>(Intervencion.class);
                intervencionesGrid.setWidth("65%");
                intervencionesGrid.removeAllColumns();
                // DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                intervencionesGrid.addColumn(intervencion -> intervencion.getFechaIntervencion().format(formatter))
                                .setHeader("Fecha")
                                .setWidth("12%");
                intervencionesGrid.addColumn(intervencion -> {
                        LocalDateTime fechaBajaD = intervencion.getFechaBaja();
                        return fechaBajaD != null ? fechaBajaD.format(formatter) : null;
                }).setHeader("F.Baja").setWidth("12%");
                intervencionesGrid.addColumn(Intervencion::getAccionesASeguir).setHeader("Acciones a seguir")
                                .setWidth("40%");
                intervencionesGrid.addColumn(Intervencion::getObservaciones).setHeader("Observaciones")
                                .setWidth("25%");
                intervencionesGrid.addComponentColumn(itemIntervencion -> {

                        HorizontalLayout buttonsLayoutI = new HorizontalLayout();
                        Button deleteButtonIntervencion = new Button(new Icon(VaadinIcon.TRASH));
                        deleteButtonIntervencion.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
                        deleteButtonIntervencion.getElement().setAttribute("title", "Borrar intervención");

                        deleteButtonIntervencion.addClickListener(e -> {
                                notificationAlertaI = new Notification("Se dara de baja Intervención", 0,
                                                Position.TOP_CENTER);
                                notificationAlertaI.addThemeVariants(NotificationVariant.LUMO_WARNING);

                                retryButtonIntervencion = new retryButtonIntervencion(itemIntervencion);
                                closeButtonIntervencion = new closeButtonIntervencion();

                                var layout = new HorizontalLayout(
                                                new Text("Se dará de baja el una intervención. Continuar?"),
                                                retryButtonIntervencion,
                                                closeButtonIntervencion);
                                notificationAlertaI.add(layout);
                                notificationAlertaI.open();
                        });
                        buttonsLayoutI.add(deleteButtonIntervencion);

                        return buttonsLayoutI;

                }).setHeader("Acciones");
                getContent().add(titulo);
                resultado.add(titulo2, gridSituacion);
                layoutRowContenedor.add(busqueda, resultado);
                layoutRowTitulos.setWidth("95%");
                layoutRowTitulos.add(listDerivacionTittle, listIntervencionesTittle);
                layoutRowContenedor2.setWidth("95%");
                layoutRowContenedor2.add(gridDerivaciones, intervencionesGrid);
                getContent().add(layoutRowContenedor, layoutRowTitulos, layoutRowContenedor2);

        }

        private void inicializarGridSituaciones() {
                situacionesList = situacionService.obtenerAllSituaciones();
                gridSituacion.setItems(situacionesList);
                totalItems = this.situacionesList != null ? situacionesList.size() : 0;
                subTLista.setText("Situaciones ingresadas " + totalItems);

        }

        private void actualizarGridSituaciones() {
                Ficha Pficha = comboFichas.getValue() == null ? null : comboFichas.getValue();

                BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                busquedaSituacionesDTO.setFicha(Pficha);
                busquedaSituacionesDTO.setEquipo(null);
                busquedaSituacionesDTO.setNrodoc(null);
                busquedaSituacionesDTO.setMotivoContactoNomencladora(null);
                busquedaSituacionesDTO.setFechaDesde(null);
                busquedaSituacionesDTO.setFechaHasta(null);
                busquedaSituacionesDTO.setLocalidad(null);

                List<Situacion> situaciones = situacionService.obtenerPorParametros(busquedaSituacionesDTO);
                gridSituacion.setItems(situaciones);
                totalItems = situaciones != null ? situaciones.size() : 0;
                subTLista.setText("Situaciones ingresadas " + totalItems);

        }

        public class RetryButton extends Button {
                public RetryButton(Intervencion item) {
                        super("SI");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        getElement().getStyle().set("margin-left",
                                        "var(--lumo-space-xl)");
                        addClickListener(e -> {
                                intervencionService.borrar(item);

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

        private void actualizarGridDerivacion(Situacion situacion) {
                // Notification.show("entro en actualizar grid derivacion");
                listDerivacionTittle.setText("Derivaciones de: " + situacion.getReferencia());
                gridDerivaciones.setItems(derivacionService.obtenerDerivaciones(situacion));
        }

        private void actualizarGridIntervencion(Situacion situacion) {
                intervencionesGrid.setItems(intervencionService.obtenerPorSituacion(situacion));

        }

        public class retryButtonSituacion extends Button {
                public retryButtonSituacion(Situacion item) {
                        super("SI");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        getElement().getStyle().set("margin-left",
                                        "var(--lumo-space-xl)");
                        addClickListener(e -> {
                                // primero me fijo si es el propietario de la intervencion

                                List<Intervencion> intervenciones = intervencionService
                                                .obtenerPorSituacionActivas(item);
                                List<Derivacion> derivaciones = derivacionService.obtenerDerivacionesActivas(item);
                                if (intervenciones.size() == 0 && derivaciones.size() == 0) {
                                        situacionService.borrar(item);
                                        actualizarGridSituaciones();
                                        // Notification.show("SE DIO LA BAJA CORRECTAMENTE");

                                } else {

                                        notificationAlerta = new Notification(
                                                        "LA SITUACION TIENE INTERVENCIONES y/o DERIVACIONES ASOCIADAS. VERIFIQUE",
                                                        3000, Position.TOP_CENTER);
                                        notificationAlerta.addThemeVariants(NotificationVariant.LUMO_ERROR);
                                        notificationAlerta.open();

                                }
                                findAncestor(Notification.class).close();

                        });
                }
        }

        public class closeButtonSituacion extends Button {
                public closeButtonSituacion() {
                        super("NO");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        setAriaLabel("No");
                        addClickListener(e -> findAncestor(Notification.class).close());
                }
        }

        public class retryButtonIntervencion extends Button {
                public retryButtonIntervencion(Intervencion item) {
                        super("SI");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        getElement().getStyle().set("margin-left",
                                        "var(--lumo-space-xl)");
                        addClickListener(e -> {
                                intervencionService.borrar(item);
                                // Notification.show("SE DIO LA BAJA CORRECTAMENTE");
                                actualizarGridIntervencion(item.getSituacion());
                                findAncestor(Notification.class).close();
                        });

                }
        }

        public class closeButtonIntervencion extends Button {
                public closeButtonIntervencion() {
                        super("NO");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        setAriaLabel("No");
                        addClickListener(e -> findAncestor(Notification.class).close());
                }
        }

        public class retryButtonDerivacion extends Button {
                public retryButtonDerivacion(Derivacion item) {
                        super("SI");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        getElement().getStyle().set("margin-left",
                                        "var(--lumo-space-xl)");
                        addClickListener(e -> {

                                derivacionService.borrar(item);
                                // Notification.show("SE DIO LA BAJA CORRECTAMENTE");
                                actualizarGridDerivacion(item.getSituacion());
                                findAncestor(Notification.class).close();
                        });

                }
        }

        public class closeButtonDerivacion extends Button {
                public closeButtonDerivacion() {
                        super("NO");
                        addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        setAriaLabel("No");
                        addClickListener(e -> findAncestor(Notification.class).close());
                }
        }

        private IntegranteEquipo obtenerIntegranteEquipo() {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                String username = auth.getName();
                User loggedUser = userService.buscarPorUsername(username);
                return integranteEquipoService.obtenerPorUser(loggedUser);
        }
}
