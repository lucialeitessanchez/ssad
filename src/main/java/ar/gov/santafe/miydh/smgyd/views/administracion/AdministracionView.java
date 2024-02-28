package ar.gov.santafe.miydh.smgyd.views.administracion;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Administracion")
@Route(value = "administracion", layout = MainLayout.class)
@AnonymousAllowed
@Uses(Icon.class)
public class AdministracionView extends Composite<VerticalLayout> {

    public AdministracionView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
