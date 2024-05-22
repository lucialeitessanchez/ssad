package ar.gov.santafe.miydh.smgyd.views.fichas;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("Reportes")
@Route(value = "reportes", layout = MainLayout.class)
@RolesAllowed("USER")
public class ReportesView {

}
