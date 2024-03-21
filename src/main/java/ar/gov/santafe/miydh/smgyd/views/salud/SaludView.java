package ar.gov.santafe.miydh.smgyd.views.salud;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
        textField.setLabel(".");
        textField.setWidth("min-content");
        layoutRow2.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow2);
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("100%");
        layoutRow2.getStyle().set("flex-grow", "1");
        
        //radioButtom
        RadioButtonGroup obraSocialRB;
        obraSocialRB=new RadioButtonGroup<String>("Obra Social");
        obraSocialRB.setItems(List.of("SI","NO"));
        obraSocialRB.setValue("NO");
        obraSocialRB.setWidth("200px");

        textField2.setLabel("Cuál obra social / Efector");
        textField2.setWidth("300px");
        getContent().add(layoutRow);
        layoutRow.add(h5);
        layoutRow.add(textField);
        getContent().add(layoutRow2);
        layoutRow2.add(obraSocialRB);
        layoutRow2.add(textField2);

        TextField textField3  = new TextField();
        textField3.setLabel("Causa de asistencia al efector");
        textField3.setWidth("430px");
        layoutRow2.add(textField3);
        TextField textField4  = new TextField();
        textField4.setLabel("Profesional de referencia");
        textField4.setWidth("270px");
        layoutRow2.add(textField4);

        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow3);
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("100%");
        layoutRow3.getStyle().set("flex-grow", "1");
        getContent().add(layoutRow3);

        RadioButtonGroup tratamientoRB;
        tratamientoRB=new RadioButtonGroup<String>("Trat. de Hormonización?");
        tratamientoRB.setItems(List.of("SI","NO"));
        tratamientoRB.setValue("NO");
        tratamientoRB.setWidth("200px");
        layoutRow3.add(tratamientoRB);

        RadioButtonGroup controlMRB;
        controlMRB=new RadioButtonGroup<String>("Control médico?");
        controlMRB.setItems(List.of("SI","NO"));
        controlMRB.setValue("NO");
        controlMRB.setWidth("140px");
        layoutRow3.add(controlMRB);

        RadioButtonGroup otrosTRB;
        otrosTRB=new RadioButtonGroup<String>("Otros tratamientos?");
        otrosTRB.setItems(List.of("SI","NO"));
        otrosTRB.setValue("NO");
        otrosTRB.setWidth("140px");
        layoutRow3.add(otrosTRB);
       
        TextField textField5  = new TextField();
        textField5.setLabel("Cuál?");
        textField5.setWidth("200px");
        layoutRow3.add(textField5);
        comboBox.setLabel("Cirugía de modificación corporal");
        comboBox.setWidth("220px");
        setComboBoxSampleData(comboBox);
        layoutRow3.add(comboBox);
        TextField textField6  = new TextField();
        textField6.setLabel("Médico de cabecera");
        textField6.setWidth("270px");
        layoutRow3.add(textField6);

        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow4);
        layoutRow4.addClassName(Gap.MEDIUM);
        layoutRow4.setWidth("100%");
        layoutRow4.getStyle().set("flex-grow", "1");
        getContent().add(layoutRow4);

        RadioButtonGroup discapacitadoRB;
        discapacitadoRB=new RadioButtonGroup<String>("Discapacitado?");
        discapacitadoRB.setItems(List.of("SI","NO"));
        discapacitadoRB.setValue("NO");
        discapacitadoRB.setWidth("200px");
        layoutRow4.add(discapacitadoRB);
        TextField textField7  = new TextField();
        textField7.setLabel("Cuál?");
        textField7.setWidth("300px");
        layoutRow4.add(textField7);
        RadioButtonGroup cudRB;
        cudRB=new RadioButtonGroup<String>("Tiene CUD?");
        cudRB.setItems(List.of("SI","NO"));
        cudRB.setValue("NO");
        cudRB.setWidth("120px");
        layoutRow4.add(cudRB);
        TextField textField8  = new TextField();
        textField8.setLabel("Nro CUD");
        textField8.setWidth("190px");
        layoutRow4.add(textField8);
        TextField textField9  = new TextField();
        textField9.setLabel("Observaciones");
        textField9.setWidth("380px");
        layoutRow4.add(textField9);

        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.setWidthFull();
        //getContent().setFlexGrow(1.0, layoutRow4);
        //layoutRow4.addClassName(Gap.MEDIUM);
        //layoutRow4.setWidth("100%");
        //layoutRow4.getStyle().set("flex-grow", "1");
        getContent().add(layoutRow5);

        RadioButtonGroup saludMentalRB;
        saludMentalRB=new RadioButtonGroup<String>("Atención por salud mental?");
        saludMentalRB.setItems(List.of("SI","NO"));
        saludMentalRB.setValue("NO");
        saludMentalRB.setWidth("200px");
        layoutRow5.add(saludMentalRB);
        TextField textField10  = new TextField();
        textField10.setLabel("Profesional");
        textField10.setWidth("300px");
        layoutRow5.add(textField10);
        RadioButtonGroup consumoRB;
        consumoRB=new RadioButtonGroup<String>("Consumo de sustancias?");
        consumoRB.setItems(List.of("SI","NO"));
        consumoRB.setValue("NO");
        consumoRB.setWidth("180px");
        layoutRow5.add(consumoRB);
        RadioButtonGroup tratConsumoRB;
        tratConsumoRB=new RadioButtonGroup<String>("Trat. por consumo?");
        tratConsumoRB.setItems(List.of("SI","NO"));
        tratConsumoRB.setValue("NO");
        tratConsumoRB.setWidth("135px");
        layoutRow5.add(tratConsumoRB);
        TextField textField11  = new TextField();
        textField11.setLabel("Observaciones");
        textField11.setWidth("370px");
        layoutRow5.add(textField11);

        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.setWidthFull();
        getContent().add(layoutRow6);
        TextField textField12  = new TextField();
        textField12.setLabel("Observaciones");
        textField12.setWidth("840px");
        layoutRow6.add(textField12);
               
        buttonPrimary.setText("Actualizar Datos");
        buttonPrimary.setWidth("min-content");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        layoutRow6.add(buttonPrimary);
        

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
