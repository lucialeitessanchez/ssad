package ar.gov.santafe.miydh.smgyd.views.intervenir;
import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Intervencion;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Label;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Intervenir")
@Route(value = "intervenir", layout = MainLayout.class)
@RolesAllowed("USER")
public class IntervenirView extends Composite<VerticalLayout> implements BeforeEnterObserver {

    private final NomencladoraService nomencladoraService;
    private final FichaService fichaService;
    private List<Intervencion> intervencionesList;
    private Intervencion intervenirView;

    private TextField fichaIdField;
    private Grid<Intervencion> intervencionesGrid;
    private Label errorMessage;
    private Integer fichaId;
    private Boolean fichaEditable;

    public IntervenirView(NomencladoraService nomencladoraService, FichaService fichaService) {
        this.nomencladoraService = nomencladoraService;
        this.fichaService = fichaService;
        this.intervencionesList = new ArrayList<>();

        initializeView();
    }

    private void initializeView() {
        VerticalLayout mainLayout = new VerticalLayout();

        fichaIdField = new TextField("ID de Ficha");
        fichaIdField.setReadOnly(true);

        intervencionesGrid = new Grid<>(Intervencion.class);
        intervencionesGrid.setWidth("400px");
        intervencionesGrid.setHeight("300px");

        HorizontalLayout horizontalLayout = new HorizontalLayout();
        horizontalLayout.add(fichaIdField, intervencionesGrid);

        Button regresarButton = new Button("Regresar", e -> UI.getCurrent().navigate(FichasView.class));

        errorMessage = new Label();
        errorMessage.setVisible(false);
        errorMessage.getStyle().set("color", "red");

        mainLayout.add(horizontalLayout, regresarButton, errorMessage);

        getContent().add(mainLayout);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        RouteParameters parameters = event.getRouteParameters();
        Optional<String> fichaIdOpt = parameters.get("fichaId");

        try {
            fichaId = (int) VaadinSession.getCurrent().getAttribute("fichaId");
            // LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            // buscar datos asociados a esta entidad mediante su servicio
        } catch (Exception e) {
            fichaId = 0;
            fichaEditable = false;
            Span ventana = new Span(); // aviso de si no tiene ficha
            ventana.setVisible(false);
            ConfirmDialog dialog = new ConfirmDialog(); // ventana de dialogo
            dialog.setHeader("No existe una ficha asociada a la sesión");
            dialog.setText("Asegúrate de elegir una en la pestaña de ''Fichas''");
            dialog.setConfirmText("Ir a ficha");
            dialog.addConfirmListener(confirmEvent -> {
                // setStatus("Saved");
                UI.getCurrent().navigate(FichasView.class); // se agrega al boton "ir a ficha" el link creado
            });
            dialog.open(); // se agrega a la vista la ventana
        }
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
    }

    private void cargarIntervenciones(int fichaId) {
        intervencionesList.clear();
        // Aquí deberías llamar al servicio para obtener las intervenciones por ID de ficha
        // intervencionesList = intervencionService.findByFichaId(fichaId);
        intervencionesGrid.setItems(intervencionesList);
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }
}
