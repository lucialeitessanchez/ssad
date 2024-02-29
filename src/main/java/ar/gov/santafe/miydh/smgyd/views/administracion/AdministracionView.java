package ar.gov.santafe.miydh.smgyd.views.administracion;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Administracion")
@Route(value = "administracion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class AdministracionView extends Composite<VerticalLayout> {

    public AdministracionView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
