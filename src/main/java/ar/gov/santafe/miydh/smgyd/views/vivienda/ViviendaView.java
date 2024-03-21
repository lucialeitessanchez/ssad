package ar.gov.santafe.miydh.smgyd.views.vivienda;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Vivienda")
@Route(value = "vivienda", layout = MainLayout.class)
@RolesAllowed("USER")
public class ViviendaView extends Composite<VerticalLayout> {

    public ViviendaView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        //numero de ficha es esto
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

        //aca form
        TextField firstName = new TextField("First name");
        TextField lastName = new TextField("Last name");
        EmailField email = new EmailField("Email");

        FormLayout formLayout = new FormLayout();
        formLayout.add(firstName, lastName, email);
        formLayout.setResponsiveSteps(
                // Use one column by default
                new ResponsiveStep("0", 1),
                // Use two columns, if the layout's width exceeds 320px
                new ResponsiveStep("320px", 2),
                // Use three columns, if the layout's width exceeds 500px
                new ResponsiveStep("500px", 3));

        SplitLayout splitLayout = new SplitLayout(formLayout, new Div());
        getContent().add(splitLayout);

    }
}
