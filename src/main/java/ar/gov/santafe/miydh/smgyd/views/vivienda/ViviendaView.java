package ar.gov.santafe.miydh.smgyd.views.vivienda;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Vivienda")
@Route(value = "vivienda", layout = MainLayout.class)
@RolesAllowed("USER")
public class ViviendaView extends Composite<VerticalLayout> {

    public ViviendaView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        
    }
}
