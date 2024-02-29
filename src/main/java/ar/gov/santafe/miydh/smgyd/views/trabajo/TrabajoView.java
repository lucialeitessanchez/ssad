package ar.gov.santafe.miydh.smgyd.views.trabajo;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Trabajo")
@Route(value = "trabajo", layout = MainLayout.class)
@RolesAllowed("USER")
public class TrabajoView extends Composite<VerticalLayout> {

    public TrabajoView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
