package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import com.vaadin.flow.component.button.Button;

@PageTitle("Trabajo")
@Route(value = "trabajo", layout = MainLayout.class)
@RolesAllowed("USER")
public class TrabajoView extends Composite<VerticalLayout> {

    public TrabajoView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");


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
}
