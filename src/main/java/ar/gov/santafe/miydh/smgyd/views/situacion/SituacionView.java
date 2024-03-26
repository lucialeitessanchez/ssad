package ar.gov.santafe.miydh.smgyd.views.situacion;

import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;


@PageTitle("Situacion")
@Route(value = "situacion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class SituacionView extends Composite<VerticalLayout> {

    public SituacionView() {
        HorizontalLayout layoutRow = new HorizontalLayout();
        TextField textField = new TextField();
        H5 h5 = new H5();
        H5 titulo1 = new H5("Situación");
        H5 titulo2 = new H5("Situaciones ingresadas");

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
        HorizontalLayout layoutRow2 = new HorizontalLayout();
        textField.setLabel(".");
        textField.setWidth("min-content");
        layoutRow.add(h5);
        layoutRow.add(textField);
        getContent().add(layoutRow);
        layoutRow2.setWidthFull();
        getContent().setFlexGrow(1.0, layoutRow2);
        layoutRow2.addClassName(Gap.MEDIUM);
        layoutRow2.setWidth("100%");
        layoutRow2.getStyle().set("flex-grow", "1");
        getContent().add(layoutRow2);
        
        HorizontalLayout layoutRowContenedor = new HorizontalLayout();
        layoutRowContenedor.setWidthFull();
       
        VerticalLayout layoutColSituacion = new VerticalLayout();
        layoutRowContenedor.add(layoutColSituacion);
        VerticalLayout layoutColListado = new VerticalLayout();
        layoutRowContenedor.add(layoutColListado);
//colSituacion------------------------------------------------------------------
        HorizontalLayout layoutRow3 = new HorizontalLayout();
        layoutRow3.addClassName(Gap.MEDIUM);
        layoutRow3.setWidth("95%");
        layoutRow3.getStyle().set("flex-grow", "1");
        
        DatePicker datePicker = new DatePicker("Fecha de contacto");
        layoutRow3.add(datePicker);
      
        ComboBox comboEquipo = new ComboBox();
        ComboBox comboIntegEquipo = new ComboBox();
        ComboBox comboMotivo = new ComboBox();
        ComboBox comboTipoContacto=new ComboBox();

        comboTipoContacto.setLabel("Tipo de Contacto");
        comboTipoContacto.setWidth("300px");
        setComboBoxSampleData(comboTipoContacto);

        layoutRow3.add(comboTipoContacto);
        comboEquipo.setLabel("Equipo");
        comboEquipo.setWidth("300px");
        setComboBoxSampleData(comboEquipo);
     
        comboIntegEquipo.setLabel("Integrande de Equipo");
        comboIntegEquipo.setWidth("300px");
        setComboBoxSampleData(comboIntegEquipo);
     
      
        comboMotivo.setLabel("Motivo de Contacto");
        comboMotivo.setWidth("300px");
        setComboBoxSampleData(comboMotivo);
       
        TextArea textArea = new TextArea();
        textArea.setLabel("Descripción de la situación");
        textArea.setWidth("480px");
        textArea.setHeight("150px");
        textArea.setMaxLength(255);
        textArea.setValueChangeMode(ValueChangeMode.EAGER);
        textArea.addValueChangeListener(e -> {
                e.getSource()
                .setHelperText(e.getValue().length() + "/" + 255);
        });

        HorizontalLayout layoutRow4 = new HorizontalLayout();
        layoutRow4.addClassName(Gap.MEDIUM);
        //layoutRow4.setWidth("95%");
        layoutRow4.getStyle().set("flex-grow", "1");
        layoutRow4.add(comboEquipo);
        layoutRow4.add(comboIntegEquipo);
                  
        HorizontalLayout layoutRow5 = new HorizontalLayout();
        layoutRow5.addClassName(Gap.MEDIUM);
        //layoutRow5.setWidth("95%");
        layoutRow5.getStyle().set("flex-grow", "1");
        layoutRow5.add(comboMotivo);
        layoutRow5.add(textArea);
        TextField textField1  = new TextField();
        textField1.setLabel("Observaciones");
        textField1.setWidth("800px");
            
        HorizontalLayout layoutRow6 = new HorizontalLayout();
        layoutRow6.addClassName(Gap.MEDIUM);
        layoutRow6.setWidth("95%");
        layoutRow6.getStyle().set("flex-grow", "1");
        layoutRow6.add(textField1);

        HorizontalLayout layoutRow7 = new HorizontalLayout();
        layoutRow7.addClassName(Gap.MEDIUM);
        layoutRow7.setWidth("95%");
        layoutRow7.getStyle().set("flex-grow", "1");

        Button buttonPrimary = new Button("Actualizar Datos");
        Button buttonAdjuntar = new Button("Adjuntar archivo");      
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        layoutRow7.add(buttonAdjuntar);
        layoutRow7.add(buttonPrimary);
      //Fin colSituacion------------------------------------------------------------------

      //colListado------------------------------------------------------------------
      HorizontalLayout layoutRowL2 = new HorizontalLayout();
      //layoutRowL2.addClassName(Gap.MEDIUM);
      //layoutRowS2.setWidth("95%");
      //layoutRowL2.getStyle().set("flex-grow", "1");
         
      H2 aux = new H2("Aca va el listado de situaciones");
      layoutRowL2.add(aux);
      

      //Fin colListado------------------------------------------------------------------
        layoutColSituacion.add(titulo1,layoutRow3,layoutRow4,layoutRow5,layoutRow6,layoutRow7);
        layoutColListado.add(titulo2,layoutRowL2);
        //getContent().add(layoutColSituacion,layoutColListado);
        getContent().add(layoutRowContenedor);
        layoutRowContenedor.add(layoutColSituacion,layoutColListado);
    }
    record SampleItem(String value, String label, Boolean disabled) {
    }
     private void setComboBoxSampleData(ComboBox comboEquipo) {
        List<SampleItem> sampleItems = new ArrayList<>();
        sampleItems.add(new SampleItem("first", "First", null));
        sampleItems.add(new SampleItem("second", "Second", null));
        sampleItems.add(new SampleItem("third", "Third", Boolean.TRUE));
        sampleItems.add(new SampleItem("fourth", "Fourth", null));
        comboEquipo.setItems(sampleItems);
        comboEquipo.setItemLabelGenerator(item -> ((SampleItem) item).label());
    }
}
