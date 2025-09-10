package ar.gov.santafe.miydh.smgyd.views.fichas;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.IntegranteEquipo;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.IntegranteEquipoService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.services.UserService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.Map;
import java.util.Set;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.model.Label;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Fichas")
@Route(value = "fichas", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
@Uses(Icon.class)
public class FichasView extends Composite<VerticalLayout> {
    @Autowired
    private FichaService fs;
    private UserService us;
    private IntegranteEquipoService ies;
    private SituacionService ss;
    private final RadioButtonGroup<String> tipoBusquedaRBG;
    private final Button buscarButton, crearNuevaButton;
    private final TextField textoBusquedaField;
    private Integer fichaViewId;
    private TextField idFichafield;

    List<Ficha> fichasObtenidas = new ArrayList<>();
    List<Ficha> fichasDerivadas = new ArrayList<>();
    List<Ficha> fichasOrdenadas = new ArrayList<>();
    List<Situacion> situacionesDerivadas;
    boolean existe;

    public FichasView(UserService userService, IntegranteEquipoService integranteEquipoService,
            SituacionService situacionService) {
        this.us = userService;
        this.ies = integranteEquipoService;
        this.ss = situacionService;
        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        idFichafield = new TextField();
        idFichafield.setReadOnly(true); // recuadro
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        
        idFichafield.getStyle().setBackgroundColor("#d2b4de"); // color
        layoutRow.setWidth("100%");
        layoutRow.add(h5, idFichafield);

        HorizontalLayout horiz1 = new HorizontalLayout();
        HorizontalLayout horiz2 = new HorizontalLayout();
        VerticalLayout nuevaFichaVerticalLayout = new VerticalLayout();
        tipoBusquedaRBG = new RadioButtonGroup<String>("Tipo de búsqueda");
        tipoBusquedaRBG.setItems(List.of("Documento", "Apellidos", "Nro de ficha"));
        tipoBusquedaRBG.setValue("Documento");
        tipoBusquedaRBG.setWidth("800px");
        Grid<Ficha> gridFichas = new Grid<>();
       
        gridFichas.setWidth("90%");
        
        crearNuevaButton = new Button("Crear nueva ficha");
        crearNuevaButton.addClickListener(e -> {// si lo mostaba lo oculta y viceversa. siempre oculta la grilla, para
                                                // que quede ordenada la interfaz
            nuevaFichaVerticalLayout.setVisible(!nuevaFichaVerticalLayout.isVisible());
            gridFichas.setVisible(false);
        });

        VerticalLayout fichaInfoVerticalLayout = new VerticalLayout(layoutRow, crearNuevaButton);
        fichaInfoVerticalLayout.setHorizontalComponentAlignment(FlexComponent.Alignment.CENTER, crearNuevaButton);

        horiz1.add(tipoBusquedaRBG);
        textoBusquedaField = new TextField();
        buscarButton = new Button("Buscar");
        horiz2.add(textoBusquedaField, buscarButton);
        VerticalLayout busquedasVerticalLayout = new VerticalLayout(horiz1, horiz2);

        // busqueda de fichas preexistentes
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        gridFichas.addColumn(Ficha::getFichaId).setHeader("Nro Ficha");
        gridFichas.addColumn(ficha -> ficha.getEquipoEquipo().getNombreEquipo())
                .setHeader("Equipo que ingresó la Ficha");
        gridFichas.addColumn(ficha -> ficha.getPersonaPersona().getNrodoc()).setHeader("DNI");
        gridFichas.addColumn(ficha -> ficha.getPersonaPersona().getApellido() + ", "
                + ficha.getPersonaPersona().getNombre())
                .setHeader("Titular")
                .setWidth("20%");
        gridFichas.addColumn(new ComponentRenderer<>(ficha -> {
                                                                LocalDate fecha = ficha.getPersonaPersona().getFFallec();
                                                                if (fecha != null) {
                                                                    Span span = new Span(fecha.format(formatter));
                                                                    span.getStyle().set("color", "red");
                                                                    return span;
                                                                } else {
                                                                    return new Span(""); // vacío si es null
                                                                }
                                                            })).setHeader("Fallecido")
                                                            .setWidth("25%");      
        
        gridFichas.addComponentColumn(ficha -> {
            Button selectButton = new Button("Seleccionar");
            selectButton.addClickListener(e -> {
                // Ficha seleccionada
                fichaViewId = ficha.getFichaId();
             //   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                VaadinSession.getCurrent().setAttribute("fichaId", fichaViewId);
                VaadinSession.getCurrent().setAttribute("fechaFallecimiento", ficha.getPersonaPersona().getFFallec());
               
                // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
                Boolean editable = true;
                VaadinSession.getCurrent().setAttribute("editable", editable);
                this.actualizarFieldFicha();
                ConfirmDialog informaFicha = new ConfirmDialog();
                informaFicha.setHeader("Ficha " + fichaViewId + " seleccionada");
                informaFicha.setConfirmText("Aceptar");
                informaFicha.open();

            });
            return selectButton;
        }).setHeader(" ");
        gridFichas.setVisible(false);// se oculta hasta que se efectue búsqueda
           

        IntegranteEquipo integranteEquipoLog = this.obtenerIntegranteEquipo();
        User rolUser = this.obtenerPoUser();

        buscarButton.addClickListener(e -> {
            nuevaFichaVerticalLayout.setVisible(false);// oculta el del crear

            if (tipoBusquedaRBG.getValue().equals("Documento")) {// buscar por documento
               /*  if (rolUser.getRoles().toString().contains("USER")) {
                    fichasObtenidas = fs.buscarPorDNIandEquipo(textoBusquedaField.getValue(),
                            integranteEquipoLog.getEquipoEquipo());

                    // busco las situaciones derivadas
                    BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                    busquedaSituacionesDTO.setFicha(null);
                    busquedaSituacionesDTO.setEquipo(integranteEquipoLog.getEquipoEquipo());
                    busquedaSituacionesDTO.setNrodoc(textoBusquedaField.getValue());
                    busquedaSituacionesDTO.setMotivoContactoNomencladora(null);
                    busquedaSituacionesDTO.setFechaDesde(null);
                    busquedaSituacionesDTO.setFechaHasta(null);
                    busquedaSituacionesDTO.setLocalidad(null);

                    situacionesDerivadas = ss.obtenerPorParametros(busquedaSituacionesDTO);
                    
                    for (Situacion situacion : situacionesDerivadas) {
                        List<Ficha>fichasDerivadas = convertirSituacionAFicha(situacion);
                        for (Ficha fichaDerivada : fichasDerivadas) {
                            boolean existe = false;
                            for (Ficha fichaObtenida : fichasObtenidas) {
                                if (fichaObtenida.getFichaId().equals(fichaDerivada.getFichaId()) &&
                                    fichaObtenida.getEquipoEquipo().getEquipoId().equals(fichaDerivada.getEquipoEquipo().getEquipoId())) {
                                    existe = true;
                                    break;
                                }
                            }
                            if (!existe) {
                                fichasObtenidas.add(fichaDerivada);
                            }
                    } 
                }
                    /fichasOrdenadas = fichasObtenidas.stream()
                            .sorted(Comparator.comparing(Ficha::getFichaId))
                            .collect(Collectors.toList());
                    Notification.show("las derivadas: " + fichasDerivadas.size());

                } else {*/
                    fichasObtenidas = fs.buscarPorDNI(textoBusquedaField.getValue());

               // }
                if (fichasObtenidas.size() <= 0) {// no se encontraron

                    gridFichas.setVisible(false);// se vuelve a ocultar la grilla
                    // Notification.show("No se encontraron fichas.");
                    Notification notification = new Notification(
                            "No se encontraron fichas o no fueron ingresasas por  su equipo",
                            3500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_CONTRAST);
                    notification.open();
                } else {
                    gridFichas.setVisible(true);
                    gridFichas.setItems(fichasObtenidas);
                    //gridFichas.setItems(fichasOrdenadas);
                   // gridDerivadas.setVisible(true);
                   // gridDerivadas.setItems(fichasDerivadas);

                }
            } else if (tipoBusquedaRBG.getValue().equals("Apellidos")) {// por apellidos
                /*if (rolUser.getRoles().toString().contains("USER")) {
                    fichasObtenidas = fs.buscarPorApellidoAndEquipo(textoBusquedaField.getValue(),
                            integranteEquipoLog.getEquipoEquipo());
                    // busco las situaciones derivadas
                    BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                    busquedaSituacionesDTO.setFicha(null);
                    busquedaSituacionesDTO.setEquipo(integranteEquipoLog.getEquipoEquipo());
                    busquedaSituacionesDTO.setNrodoc(null);
                    busquedaSituacionesDTO.setApellido(textoBusquedaField.getValue());
                    busquedaSituacionesDTO.setMotivoContactoNomencladora(null);
                    busquedaSituacionesDTO.setFechaDesde(null);
                    busquedaSituacionesDTO.setFechaHasta(null);
                    busquedaSituacionesDTO.setLocalidad(null);

                    situacionesDerivadas = ss.obtenerPorParametros(busquedaSituacionesDTO);
                    for (Situacion situacion : situacionesDerivadas) {
                        List<Ficha>fichasDerivadas = convertirSituacionAFicha(situacion);
                        for (Ficha fichaDerivada : fichasDerivadas) {
                            boolean existe = false;
                            for (Ficha fichaObtenida : fichasObtenidas) {
                                if (fichaObtenida.getFichaId().equals(fichaDerivada.getFichaId()) &&
                                    fichaObtenida.getEquipoEquipo().getEquipoId().equals(fichaDerivada.getEquipoEquipo().getEquipoId())) {
                                    existe = true;
                                    break;
                                }
                            }
                            if (!existe) {
                                fichasObtenidas.add(fichaDerivada);
                            }
                    } }
                } else {*/
                    fichasObtenidas = fs.buscarPorApellido(textoBusquedaField.getValue());
               // }
                if (fichasObtenidas.size() <= 0) {// no se encontraron
                    gridFichas.setVisible(false);// se vuelve a ocultar la grilla
                    // Notification.show("No se encontraron fichas.");
                    Notification notification = new Notification(
                            "No se encontraron fichas o no fueron ingresasas por  su equipo",
                            3500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_CONTRAST);
                    notification.open();
                } else {
                    gridFichas.setVisible(true);
                    gridFichas.setItems(fichasObtenidas);
                }
            } else {// por id de ficha
                int idFichaBuscar;
                try {
                    idFichaBuscar = Integer.parseInt(textoBusquedaField.getValue());
                } catch (Exception f) {
                    Notification notification = new Notification(
                            "Los ID de ficha solo pueden ser números",
                            3500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                   // Notification.show("Los ID de ficha solo pueden ser números");
                    idFichaBuscar = 0;
                    
                }
                /*if (rolUser.getRoles().toString().contains("USER")) {// pregunto rol de usuario
                    // fichasObtenidas = fs.buscarPorId(idFichaBuscar);
                    fichasObtenidas = fs.buscarPorIdFichaYEquipo(idFichaBuscar, integranteEquipoLog.getEquipoEquipo());

                    // busco las situaciones derivadas
                    Ficha ficha = new Ficha();
                    ficha.setFichaId(idFichaBuscar);
                    BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
                    busquedaSituacionesDTO.setFicha(ficha);
                    busquedaSituacionesDTO.setEquipo(integranteEquipoLog.getEquipoEquipo());
                    busquedaSituacionesDTO.setNrodoc(null);
                    busquedaSituacionesDTO.setApellido(null);
                    busquedaSituacionesDTO.setMotivoContactoNomencladora(null);
                    busquedaSituacionesDTO.setFechaDesde(null);
                    busquedaSituacionesDTO.setFechaHasta(null);
                    busquedaSituacionesDTO.setLocalidad(null);

                    situacionesDerivadas = ss.obtenerPorParametros(busquedaSituacionesDTO);
                    for (Situacion situacion : situacionesDerivadas) {
                        fichasDerivadas = convertirSituacionAFicha(situacion);
                        fichasObtenidas.addAll(fichasDerivadas);
                    }
                   // fichasObtenidas.addAll(fichasDerivadas);

                } else {*/
                    fichasObtenidas = fs.buscarPorId(idFichaBuscar);
              //  }

                if (fichasObtenidas.size() <= 0 && idFichaBuscar!=0) {// no se encontraron
                    gridFichas.setVisible(false);// se vuelve a ocultar la grilla
                    // Notification.show("No se encontraron fichas.");
                    Notification notification = new Notification(
                            "No se encontraron fichas o no fueron ingresasas por  su equipo",
                            3500,
                            Position.TOP_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_CONTRAST);
                    notification.open();
                } else {
                    gridFichas.setVisible(true);
                    gridFichas.setItems(fichasObtenidas);
                }
            }
        });

        // creación de nueva ficha
        TextField dniTextField = new TextField("DNI persona");
        dniTextField.setValue("");
        Button crearFichaButton = new Button("Crear");
        crearFichaButton.addClickListener(e -> {
            // llamar al servicio donde se validara cada uno de los campos. y desarmar los
            // errores en notificaciones como se muestra a cont. si todo ok llamar a crear

            if (dniTextField.getValue().equals("")) {
                Notification.show("Debe ingresar un DNI de persona");
            } else {
                ConfirmDialog informaCreacion = new ConfirmDialog();

                informaCreacion.setConfirmText("Aceptar");

                if (fs.crearFicha(dniTextField.getValue(), this.obtenerIntegranteEquipo())) {
                    informaCreacion.setHeader("Ficha creada con éxito");
                    informaCreacion.open();
                } else {
                    List<Ficha> fichasControl;
                    fichasControl = fs.buscarPorDNI(dniTextField.getValue());
                    informaCreacion.setHeader("Ya existe una ficha asociada a este DNI<br> con el número: "
                            + fichasControl.get(0).getFichaId() + "ingresada por el Equipo: "
                            + fichasControl.get(0).getEquipoEquipo().getNombreEquipo());
                    informaCreacion.open();
                }

            }
        });

        actualizarFieldFicha();

        nuevaFichaVerticalLayout.add(dniTextField, crearFichaButton);
        nuevaFichaVerticalLayout.setVisible(false);

        busquedasVerticalLayout.setMaxWidth("70%");
        busquedasVerticalLayout.setMinWidth("70%");
        fichaInfoVerticalLayout.setMaxWidth("30%");
        fichaInfoVerticalLayout.setMinWidth("30%");
        SplitLayout splitHeadsLayout = new SplitLayout(busquedasVerticalLayout, fichaInfoVerticalLayout);
        splitHeadsLayout.setWidth("99%");

        getContent().add(splitHeadsLayout, gridFichas, nuevaFichaVerticalLayout);

    }

    private void actualizarFieldFicha() {
        try {
            int result = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            idFichafield.setValue(String.valueOf(result));
         
        } catch (Exception e) {
            idFichafield.setValue(String.valueOf(0));
        }
    }

    private IntegranteEquipo obtenerIntegranteEquipo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User loggedUser = us.buscarPorUsername(username);
        return ies.obtenerPorUser(loggedUser);
    }

    private User obtenerPoUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User loggedUser = us.buscarPorUsername(username);
        return loggedUser;
    }

    private List<Ficha> convertirSituacionAFicha(Situacion situacion) {
        // Aquí defines cómo convertir una Situacion en una Ficha
        List<Ficha> fichas = new ArrayList<>();
        Ficha ficha1 = situacion.getFicha();
        fichas.add(ficha1);

        return fichas;
    }
}
