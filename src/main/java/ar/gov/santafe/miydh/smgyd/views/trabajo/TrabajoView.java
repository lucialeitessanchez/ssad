package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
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
    private Span ventana;

    @Autowired
    public TrabajoView(FichaService fichaS) {
        fichaService=fichaS;

        Integer fichaId;
        Boolean fichaEditable;
        try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
            } catch (Exception e ){
                fichaId=0;
                fichaEditable=false;
                ventana = new Span(); //aviso de si no tiene ficha
                ventana.setVisible(false);
                ConfirmDialog dialog = new ConfirmDialog(); //ventana de dialogo
                dialog.setHeader("No existe una ficha asociada a la sesión");
                dialog.setText(
                "Asegúrate de elegir una en la pestaña de ''Fichas''");
                RouterLink link = new RouterLink("Ir a Fichas", FichasView.class); //se crea el link a fichas
        
                dialog.setConfirmText("Ir a ficha");
                dialog.addConfirmListener(event -> {
                   // setStatus("Saved");
                    UI.getCurrent().navigate(FichasView.class); //se agrega al boton "ir a ficha" el link creado
                });
                dialog.open(); //se agrega a la vista la ventana 
            }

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
        field.setEnabled(false);
        field.setLabel("Ficha número");
        field.setValue(String.valueOf(fichaId));
        //CUANDO ANDE LA BASE DE DATOS TIENE QUE TOMARLA DE AHI HACER LOGICA DESPUES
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
        field.setLabel(".");
       field.setWidth("min-content");
       field.setHeight("30px");
       layoutRow.add(h5,field);
        getContent().add(layoutRow);

         // Otros campos del formulario
        ToggleButton trabajoFormal = new ToggleButton();
        TextField lastName = new TextField("Last name");
        TextField observacionEEMPA = new TextField("Observacion EEMPA");
        TextField observaciones = new TextField("Observaciones");
        ToggleButton pensionNoContributiva = new ToggleButton();
        ToggleButton eempaSino = new ToggleButton();
        Button  buttonPrimary = new Button("Primary");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
     

        trabajoFormal.setLabel("Trabajo formal?");
        pensionNoContributiva.setLabel("Pension no contributiva?");
        eempaSino.setLabel("Sabe del EEMPA?");

        buttonPrimary.setText("Actualizar Datos");
        // ComboBox para Tipo de Ingreso
        ComboBox<String> comboBoxTipoIngreso = new ComboBox<>("Tipo Ingreso");
        setComboBoxTipoIngreso(comboBoxTipoIngreso);

        ComboBox<String> comboBoxCupoLaboral = new ComboBox<>("Cupo Laboral");
        setComboBoxCupoLaboral(comboBoxCupoLaboral);


        FormLayout formLayout = new FormLayout();
        formLayout.add(comboBoxTipoIngreso, trabajoFormal,comboBoxCupoLaboral, pensionNoContributiva, eempaSino,observacionEEMPA,observaciones );
        formLayout.setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2));
     //   formLayout.setColspan(username, 2);

        getContent().add(formLayout, buttonPrimary);
    }

    private void setComboBoxTipoIngreso(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Changas");
        opciones.add("Trabajo Formal");
        opciones.add("Trabajo Independiente");
        opciones.add("Cooperativa de trabajo"); //hacer la logica si trabajo de cooperativa que se abra cual
        comboBox.setItems(opciones);
    }

    private void setComboBoxCupoLaboral(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("UNR");
        opciones.add("Municipal");
        opciones.add("Provincial");
        comboBox.setItems(opciones);
    }

    private void setStatus(String value) {
        ventana.setText("Status: " + value);
        ventana.setVisible(true);
    }
}