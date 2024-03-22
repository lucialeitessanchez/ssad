package ar.gov.santafe.miydh.smgyd.views.educación;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;

@PageTitle("Educación")
@Route(value = "educacion", layout = MainLayout.class)
@RolesAllowed("USER")
public class EducaciónView extends Composite<VerticalLayout> {
    
    public EducaciónView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
        ComboBox<String> nivelEducacionComboBox;
        ComboBox<String> nivelEducacionMaxComboBox;
        HorizontalLayout horiz1=new HorizontalLayout();
        H5 fichaH5 =new H5("Ficha: ");
        TextField fichaTextField= new TextField();
        fichaTextField.setEnabled(false);
        horiz1.add(fichaH5,fichaTextField);
        horiz1.setWidthFull();
        getContent().setFlexGrow(1.0, horiz1);
        horiz1.addClassName(Gap.MEDIUM);
        horiz1.setWidth("100%");
        horiz1.setHeight("min-content");
        horiz1.setAlignItems(Alignment.CENTER);
        horiz1.setJustifyContentMode(JustifyContentMode.END);
        getContent().add(horiz1);



    }
}
