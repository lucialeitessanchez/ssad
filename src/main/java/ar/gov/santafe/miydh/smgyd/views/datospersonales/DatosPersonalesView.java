package ar.gov.santafe.miydh.smgyd.views.datospersonales;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.theme.lumo.LumoUtility.Padding;
import jakarta.annotation.security.RolesAllowed;
import java.util.ArrayList;
import java.util.List;

@PageTitle("Datos Personales")
@Route(value = "datos-personales", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class DatosPersonalesView extends Composite<VerticalLayout> {

    public DatosPersonalesView() {
        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        field.setEnabled(false);
        field.setLabel("Ficha número");
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel(".");
        field.setWidth("min-content");
        field.setHeight("30px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        //formulario
        FormLayout formLayout = new FormLayout();

        TextField nombreT = new TextField("Nombre");
        TextField apellidoT = new TextField("Apellido");
        DatePicker fechaNacT = new DatePicker("Fecha de nacimiento");
        TextField cuilT = new TextField("CUIL");
        NumberField dniT = new NumberField();
        dniT.setLabel("DNI");
        EmailField correoET = new EmailField("Correo Electrónico");
        ComboBox<String> comboBoxGenero = new ComboBox<>("Género"); //hacer la opcion de otro
        TextField otroGeneroT = new TextField("");
        ComboBox<String> comboBoxOrientacion = new ComboBox<>("Orientación sexual");//hacer la opcion de otro
        TextField otroOrientacionSexT = new TextField("");
        ComboBox<String> comboBoxEstadocivil = new ComboBox<>("Estado civil");

        ComboBox<String> comboBoxLocalidadDoc = new ComboBox<>("Localidad documento"); //localidad solo
        TextField calleLegalT = new TextField("Calle del documento");
        NumberField alturaLegalT = new NumberField();
        dniT.setLabel("Altura");
        TextField departamentoLegalT = new TextField("Departamento/interno documento");

        ComboBox<String> comboBoxLocalidadReal = new ComboBox<>("Localidad real"); //es el de residencia
        TextField calleResidenciaT = new TextField("Calle real");
        NumberField alturaResidenciaT = new NumberField();
        dniT.setLabel("Altura real");
        TextField departamentoRealT = new TextField("Departamento/interno real");

        

        
    }

    record SampleItem(String value, String label, Boolean disabled) {
    }

    private void setComboBoxSampleData(ComboBox comboBox) {
        List<SampleItem> sampleItems = new ArrayList<>();
        sampleItems.add(new SampleItem("first", "First", null));
        sampleItems.add(new SampleItem("second", "Second", null));
        sampleItems.add(new SampleItem("third", "Third", Boolean.TRUE));
        sampleItems.add(new SampleItem("fourth", "Fourth", null));
        comboBox.setItems(sampleItems);
        comboBox.setItemLabelGenerator(item -> ((SampleItem) item).label());
    }
}
