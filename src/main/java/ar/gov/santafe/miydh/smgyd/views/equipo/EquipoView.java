package ar.gov.santafe.miydh.smgyd.views.equipo;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("Equipo")
@Route(value = "equipo", layout = MainLayout.class)
@RolesAllowed("USER")
public class EquipoView extends Composite<VerticalLayout> {

}