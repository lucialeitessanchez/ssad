package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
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

@Route(value="informe-beneficios", layout = MainLayout.class)
@PageTitle("Informe de Beneficios")
@RolesAllowed({ "ADMIN" })
public class InformeBeneficiosView extends VerticalLayout {

    public InformeBeneficiosView(IndicadorService service) {

        H1 titulo = new H1("Informe de Beneficios");
        Span total = new Span("Total beneficios otorgados: " + service.totalBeneficiosOtorgados());

        add(titulo, total);

        // 🔹 Cargar Chart.js UNA sola vez
        getElement().executeJs(
            "if (!window.Chart) {" +
            "  var script = document.createElement('script');" +
            "  script.src = 'https://cdn.jsdelivr.net/npm/chart.js';" +
            "  document.head.appendChild(script);" +
            "}"
        );

        // 🔹 BLOQUES
        crearBloque(service.beneficiosPorGenero(), "Por Género", "pie", "generoChart");
        crearBloque(service.beneficiosPorOrientacion(), "Por Orientación", "pie", "orientacionChart");
        crearBloque(service.beneficiosPorTipo(), "Por Tipo de Beneficio", "bar", "tipoChart");
        crearBloque(service.beneficiosPorRangoEtario(), "Por Rango Etario", "bar", "edadChart");

        System.out.println("Genero: " + service.porGenero());
        System.out.println("Orientacion: " + service.porOrientacion());
        System.out.println("Edad: " + service.beneficiosPorRangoEtario());
    }

    private void crearBloque(List<IndicadorDTO> datos,
                                String titulo,
                                String tipo,
                                String chartId) {

        H3 subtitulo = new H3(titulo);

        // 🔹 GRID (TABLA)
        Grid<IndicadorDTO> grid = new Grid<>(IndicadorDTO.class);
        grid.setAllRowsVisible(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setItems(datos);

        // 🔹 CONTENEDOR DEL GRAFICO
        Div chartContainer = new Div();
        chartContainer.setWidth("600px");

        Div canvasWrapper = new Div();
        canvasWrapper.getElement().setProperty("innerHTML",
                "<canvas id='" + chartId + "'></canvas>");

        chartContainer.add(canvasWrapper);

        add(subtitulo, grid, chartContainer);

        // 🔹 PREPARAR DATOS
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();

        for (IndicadorDTO dto : datos) {
            labels.add(dto.getDescripcion());
            values.add(dto.getCantidad());
        }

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
              
        // 🔹 EJECUTAR GRAFICO
        getElement().executeJs("""
            
            setTimeout(() => {
                const ctx = document.getElementById($0);
                if (!ctx || !window.Chart) return;

                new Chart(ctx, {
                    type: $1,
                    data: {
                        labels: %s,
                        datasets: [{
                            data: %s
                        }]
                    }
                });
            }, 500);
        """.formatted(labelsJson, valuesJson),
                chartId,
                tipo
        );
    }
}