package ar.gov.santafe.miydh.smgyd.views.educación;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Educación")
@Route(value = "educacion", layout = MainLayout.class)
@RolesAllowed("USER")
public class EducaciónView extends Composite<VerticalLayout> {

    public EducaciónView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
