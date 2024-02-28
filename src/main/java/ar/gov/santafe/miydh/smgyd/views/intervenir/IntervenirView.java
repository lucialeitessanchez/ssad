package ar.gov.santafe.miydh.smgyd.views.intervenir;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Intervenir")
@Route(value = "intervenir", layout = MainLayout.class)
@AnonymousAllowed
@Uses(Icon.class)
public class IntervenirView extends Composite<VerticalLayout> {

    public IntervenirView() {
        getContent().setHeightFull();
        getContent().setWidthFull();
    }
}
