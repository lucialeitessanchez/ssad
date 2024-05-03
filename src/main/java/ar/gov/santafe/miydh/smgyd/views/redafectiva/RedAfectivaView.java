package ar.gov.santafe.miydh.smgyd.views.redafectiva;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Red Afectiva")
@Route(value = "red_afectiva", layout = MainLayout.class)
@RolesAllowed("USER")
public class RedAfectivaView extends Composite<VerticalLayout> {

    public RedAfectivaView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
