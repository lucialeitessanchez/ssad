package ar.gov.santafe.miydh.smgyd.views.fichas;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Fichas")
@Route(value = "fichas", layout = MainLayout.class)
@AnonymousAllowed
@Uses(Icon.class)
public class FichasView extends Composite<VerticalLayout> {

    public FichasView() {
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");
    }
}
