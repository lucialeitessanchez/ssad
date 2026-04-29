package ar.gov.santafe.miydh.smgyd.views.indicadores;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;
import ar.gov.santafe.miydh.smgyd.services.IndicadorService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value="indicadores", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
@PageTitle("Indicadores")
public class IndicadoresView extends VerticalLayout {

    public IndicadoresView(IndicadorService service) {

        H1 titulo = new H1("Indicadores SSAD");
        H3 subtituloGenero = new H3("Indicadores por género");
        Span total = new Span("Total personas: " + service.totalPersonas());

        Grid<IndicadorDTO> gridGenero = new Grid<>(IndicadorDTO.class);
        gridGenero.setAllRowsVisible(true); // altura según contenido
        gridGenero.setItems(service.porGenero());

        add(titulo, subtituloGenero, gridGenero, total);
    }
}