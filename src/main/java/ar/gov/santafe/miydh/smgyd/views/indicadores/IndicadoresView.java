package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.XAxis;
import com.vaadin.flow.component.charts.model.YAxis;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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

        H1 titulo = new H1("Indicadores población");
        H3 subtituloGenero = new H3("Indicadores por género");
        Span total = new Span("Total personas: " + service.totalPersonas());

        Grid<IndicadorDTO> gridGenero = new Grid<>(IndicadorDTO.class);
        gridGenero.setAllRowsVisible(true);
        gridGenero.getColumns().forEach(col -> col.setAutoWidth(true));
        gridGenero.setItems(service.porGenero());

    

        // 📊 GRÁFICO DINÁMICO
        Div chartContainer = new Div();
        chartContainer.setWidth("600px");
        
        Div canvasWrapper = new Div();
        canvasWrapper.getElement().setProperty("innerHTML", 
            "<canvas id='generoChart'></canvas>"); //aca es donde dibuja sin esto no hay grafico
        
        chartContainer.add(canvasWrapper);
        
        HorizontalLayout contenido = new HorizontalLayout();
        contenido.setWidthFull();
        contenido.setSpacing(true);
        contenido.setAlignItems(FlexComponent.Alignment.START);

        // achica el gráfico
        chartContainer.setWidth("400px");

        //  la grid que ocupe el resto
        gridGenero.setWidthFull();
        contenido.expand(gridGenero); // la grid ocupa el espacio disponible

        contenido.add(gridGenero, chartContainer);

        // layout
        add(titulo, subtituloGenero, contenido, total);
        
        // Cargar Chart.js
        getElement().executeJs(
            "if (!window.Chart) {" +
            "  var script = document.createElement('script');" +
            "  script.src = 'https://cdn.jsdelivr.net/npm/chart.js';" +
            "  document.head.appendChild(script);" +
            "}"
        );
        
        // Preparar datos
        List<IndicadorDTO> datosGenero = service.porGenero(); //aca traigo los datos asi repository, query, dt, servicio y lo pone en la vista
        //aca con las siguientes dos se convierten los datos en listas
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        
        for (IndicadorDTO dto : datosGenero) {
            labels.add(dto.getDescripcion());
            values.add(dto.getCantidad());
        }
        
        // Ejecutar gráfico cuando esté cargado
       // Convertimos a JSON manualmente
            String labelsJson = labels.stream()
            .map(s -> "'" + s + "'")
            .reduce((a, b) -> a + "," + b)
            .map(s -> "[" + s + "]")
            .orElse("[]");

            String valuesJson = values.stream()
            .map(Object::toString)
            .reduce((a, b) -> a + "," + b)
            .map(s -> "[" + s + "]")
            .orElse("[]");

            getElement().executeJs("""
            setTimeout(() => {
            const ctx = document.getElementById('generoChart');
            if (!ctx) return;

            new Chart(ctx, {
                type: 'pie',
                data: {
                    labels: %s,
                    datasets: [{
                        data: %s
                    }]
                }
            });
            }, 500);
            """.formatted(labelsJson, valuesJson));

    //por orientacion
    H3 subtituloOrientacion = new H3("Indicadores por orientación");
    Grid<IndicadorDTO> gridOrientacion = new Grid<>(IndicadorDTO.class);
 
    gridOrientacion.setAllRowsVisible(true);
    gridOrientacion.getColumns().forEach(col -> col.setAutoWidth(true));
    gridOrientacion.setItems(service.porOrientacion());



    // 📊 GRÁFICO DINÁMICO
    Div chartContainerOrientacionDiv = new Div();
    chartContainerOrientacionDiv.setWidth("600px");
    
    Div canvasWrapperOrientacion = new Div();
    canvasWrapperOrientacion.getElement().setProperty("innerHTML", 
        "<canvas id='OrientacionChart'></canvas>"); //aca es donde dibuja sin esto no hay grafico
    
    chartContainerOrientacionDiv.add(canvasWrapperOrientacion);
    
    HorizontalLayout contenidoOrientacion = new HorizontalLayout();
    contenidoOrientacion.setWidthFull();
    contenidoOrientacion.setSpacing(true);
    contenidoOrientacion.setAlignItems(FlexComponent.Alignment.START);

    // achica el gráfico
    chartContainerOrientacionDiv.setWidth("400px");

    //  la grid que ocupe el resto
    gridOrientacion.setWidthFull();
    contenidoOrientacion.expand(gridOrientacion); // la grid ocupa el espacio disponible

    contenidoOrientacion.add(gridOrientacion, chartContainerOrientacionDiv);

    // layout
    add(subtituloOrientacion, contenidoOrientacion, total);
    
    // Cargar Chart.js
    getElement().executeJs(
        "if (!window.Chart) {" +
        "  var script = document.createElement('script');" +
        "  script.src = 'https://cdn.jsdelivr.net/npm/chart.js';" +
        "  document.head.appendChild(script);" +
        "}"
    );
    
    // Preparar datos
    List<IndicadorDTO> datosOrientacion = service.porOrientacion(); //aca traigo los datos asi repository, query, dt, servicio y lo pone en la vista
    //aca con las siguientes dos se convierten los datos en listas
    List<String> labelsO = new ArrayList<>();
    List<Number> valuesO = new ArrayList<>();
    
    for (IndicadorDTO dto : datosOrientacion) {
        labelsO.add(dto.getDescripcion());
        valuesO.add(dto.getCantidad());
    }
    
    // Ejecutar gráfico cuando esté cargado
   // Convertimos a JSON manualmente
        String labelsJsonOrientacion = labelsO.stream()
        .map(s -> "'" + s + "'")
        .reduce((a, b) -> a + "," + b)
        .map(s -> "[" + s + "]")
        .orElse("[]");

        String valuesJsonO = valuesO.stream()
        .map(Object::toString)
        .reduce((a, b) -> a + "," + b)
        .map(s -> "[" + s + "]")
        .orElse("[]");

        getElement().executeJs("""
        setTimeout(() => {
        const ctx = document.getElementById('OrientacionChart');
        if (!ctx) return;

        new Chart(ctx, {
            type: 'pie',
            data: {
                labels: %s,
                datasets: [{
                    data: %s
                }]
            }
        });
        }, 500);
        """.formatted(labelsJsonOrientacion, valuesJsonO));    
    }


}
