package ar.gov.santafe.miydh.smgyd.views.salud;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import java.util.ArrayList;
import java.util.List;

@PageTitle("Salud")
@Route(value = "salud", layout = MainLayout.class)
@RolesAllowed("USER")
public class SaludView extends Composite<VerticalLayout> {

    public SaludView() {
        HorizontalLayout layoutRow = new HorizontalLayout();
        FormLayout formLayout = new FormLayout();
        H5 h5 = new H5();
        TextField textField = new TextField();
        HorizontalLayout layoutRow2 = new HorizontalLayout();
        ComboBox comboBox = new ComboBox();
        TextField textField2  = new TextField();
        Button buttonPrimary = new Button();
        getContent().setWidth("100%");
        getContent().setHeight("min-content");
        getContent().setJustifyContentMode(JustifyContentMode.CENTER);
        getContent().setAlignItems(Alignment.END);
        layoutRow.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow);
        layoutRow.addClassName(Gap.MEDIUM);
        layoutRow.setWidth("100%");
        layoutRow.setHeight("70px");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        h5.setText("Número de ficha:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        textField.setLabel("");
        textField.setWidth("min-content");
        layoutRow2.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow2);
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("100%");
        layoutRow2.getStyle().set("flex-grow", "1");
        layoutRow2.setJustifyContentMode(JustifyContentMode.END);
        layoutRow2.add(h5,textField);
        //radioButtom
        ToggleButton obraSocialRB = new ToggleButton();
        obraSocialRB.setLabel("Obra Social");
 

        textField2.setLabel("Cuál obra social / Efector");
        textField2.setWidth("300px");
        getContent().add(layoutRow);

        getContent().add(layoutRow2);
 
        TextField textField3  = new TextField();
        textField3.setLabel("Causa de asistencia al efector");
        textField3.setWidth("430px");
   
        TextField textField4  = new TextField();
        textField4.setLabel("Profesional de referencia");
        textField4.setWidth("270px");

        
        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow3);
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("100%");
        layoutRow3.getStyle().set("flex-grow", "1");



        ToggleButton tratamientoRB = new ToggleButton();
        tratamientoRB.setLabel("Trat. de Hormonización?");

        ToggleButton controlMRB = new ToggleButton();
        controlMRB.setLabel("Control médico?");


        ToggleButton otrosTRB = new ToggleButton();
        otrosTRB.setLabel("Otros tratamientos?");
  
       
        TextField textField5  = new TextField();
        textField5.setLabel("Cuál?");
        textField5.setWidth("200px");

        comboBox.setLabel("Cirugía de modificación corporal");
        comboBox.setWidth("220px");
        setComboBoxSampleData(comboBox);

        TextField textField6  = new TextField();
        textField6.setLabel("Médico de cabecera");
        textField6.setWidth("270px");


        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow4);
        layoutRow4.addClassName(Gap.MEDIUM);
        layoutRow4.setWidth("100%");
        layoutRow4.getStyle().set("flex-grow", "1");



        ToggleButton discapacitadoRB = new ToggleButton();
        discapacitadoRB.setLabel("Discapacitado?");

        TextField textField7  = new TextField();
        textField7.setLabel("Cuál?");
        textField7.setWidth("300px");

    
        ToggleButton cudRB = new ToggleButton();
        cudRB.setLabel("Tiene CUD?");

        TextField textField8  = new TextField();
        textField8.setLabel("Nro CUD");
        textField8.setWidth("190px");
        TextField textField9  = new TextField();
        textField9.setLabel("Observaciones");
        textField9.setWidth("380px");

        
        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.setWidthFull();

        ToggleButton saludMentalRB = new ToggleButton(); 
        saludMentalRB.setLabel("Atención por salud mental?");
        TextField textField10  = new TextField();
        textField10.setLabel("Profesional");
        textField10.setWidth("300px");

        
        ToggleButton consumoRB = new ToggleButton(); 
        consumoRB.setLabel("Consumo de sustancias?");

        ToggleButton tratConsumoRB = new ToggleButton(); 
        tratConsumoRB.setLabel("Trat. por consumo?");
        tratConsumoRB.setWidth("135px");

        TextField textField11  = new TextField();
        textField11.setLabel("Observaciones");
        textField11.setWidth("370px");


        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.setWidthFull();
        getContent().add(layoutRow6);
        TextField textField12  = new TextField();
        textField12.setLabel("Observaciones");
        textField12.setWidth("840px");

        
        

        buttonPrimary.setText("Actualizar Datos");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // Agregar el botón a un diseño horizontal
        HorizontalLayout buttonLayout = new HorizontalLayout(buttonPrimary);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        // Agregar los componentes al formulario
        formLayout.add(obraSocialRB, textField2, textField3, textField4, tratamientoRB, controlMRB, otrosTRB,
                        textField5, comboBox, textField6, discapacitadoRB, textField7, cudRB, textField8, 
                        textField9, saludMentalRB, textField10, consumoRB, tratConsumoRB, textField11,
                        textField12);

        // Agregar el diseño horizontal con el botón al formulario
        formLayout.add(buttonLayout);

        // Agregar el formulario al contenido
        getContent().add(formLayout);
        
        
    }

    record SampleItem(String value, String label, Boolean disabled) {
    }

    private void setComboBoxSampleData(ComboBox comboBox) {
        List<SampleItem> sampleItems = new ArrayList<>();
        sampleItems.add(new SampleItem("1", "Vaginoplastía", null));
        sampleItems.add(new SampleItem("2", "Faloplastía", null));
        sampleItems.add(new SampleItem("3", "Toracoplastía masculinizante", Boolean.TRUE));
        //sampleItems.add(new SampleItem("fourth", "Fourth", null));
        comboBox.setItems(sampleItems);
        comboBox.setItemLabelGenerator(item -> ((SampleItem) item).label());
    }
}
