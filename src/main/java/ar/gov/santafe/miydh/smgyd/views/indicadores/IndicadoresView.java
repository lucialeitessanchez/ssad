package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.XAxis;
import com.vaadin.flow.component.charts.model.YAxis;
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
        gridGenero.setAllRowsVisible(true);
        gridGenero.getColumns().forEach(col -> col.setAutoWidth(true));
        gridGenero.setItems(service.porGenero());

        add(titulo, subtituloGenero, gridGenero, total);

        // 📊 GRÁFICO DINÁMICO
        Chart chart = new Chart(ChartType.COLUMN);
        chart.setWidthFull();

        Configuration conf = chart.getConfiguration();
        conf.setTitle("Cantidad por Departamento");

        List<IndicadorDTO> datos = service.porDepartamento();

        List<String> categorias = new ArrayList<>();
        DataSeries series = new DataSeries();
        series.setName("Cantidad");

        for (IndicadorDTO dto : datos) {
            categorias.add(dto.getDescripcion());
            series.add(new DataSeriesItem(dto.getDescripcion(), dto.getCantidad()));
        }

        conf.getxAxis().setCategories(categorias.toArray(new String[0]));
        conf.getyAxis().setTitle("Cantidad");
        conf.addSeries(series);

        add(chart);
    }
}