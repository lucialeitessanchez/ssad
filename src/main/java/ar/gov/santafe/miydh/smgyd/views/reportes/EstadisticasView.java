package ar.gov.santafe.miydh.smgyd.views.reportes;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import ar.gov.santafe.miydh.smgyd.dto.EstadisticaDTO;
import ar.gov.santafe.miydh.smgyd.services.SituacionEstadisticaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;

@Route(value = "estadisticas", layout = MainLayout.class)
@PageTitle("Estadísticas")
public class EstadisticasView extends VerticalLayout {
    
    private final SituacionEstadisticaService estadisticaService;

    public EstadisticasView(SituacionEstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;

        add(new H3("Cantidad por Género"));

        List<EstadisticaDTO> datos = estadisticaService.obtenerCantidadPorGenero();

        datos.forEach(d ->
            add(new Span(d.getCategoria() + " - " + d.getCantidad()))
        );
    }
    
}
