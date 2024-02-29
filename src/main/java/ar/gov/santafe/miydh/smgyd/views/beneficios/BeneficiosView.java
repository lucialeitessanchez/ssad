package ar.gov.santafe.miydh.smgyd.views.beneficios;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Beneficios")
@Route(value = "beneficios", layout = MainLayout.class)
@RolesAllowed("USER")
public class BeneficiosView extends Composite<VerticalLayout> {

    public BeneficiosView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
