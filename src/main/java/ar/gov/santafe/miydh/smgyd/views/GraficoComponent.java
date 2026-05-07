package ar.gov.santafe.miydh.smgyd.views;

import java.util.List;
import java.util.Map;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;

public class GraficoComponent extends VerticalLayout {

    public GraficoComponent(String titulo,
                            List<IndicadorDTO> datos,
                            String tipo,
                            String idCanvas) {

        setWidthFull();
        setAlignItems(Alignment.CENTER);

        H3 subtitulo = new H3(titulo);
        add(subtitulo);

        // 📊 CONTENEDOR DEL GRAFICO
        Div chartContainer = new Div();
        chartContainer.setWidth("700px");
        chartContainer.setHeight("400px");

        Div canvasWrapper = new Div();
        canvasWrapper.getElement()
                .setProperty("innerHTML",
                        "<canvas id='" + idCanvas + "'></canvas>");

        chartContainer.add(canvasWrapper);
        add(chartContainer);

        // 📋 TABLA
        Div tabla = new Div();
        tabla.setWidth("700px");

        StringBuilder tablaHtml = new StringBuilder();
        tablaHtml.append("<table style='width:100%; border-collapse:collapse;'>");
        tablaHtml.append("<tr><th style='border:1px solid #ccc;padding:5px;'>Descripción</th>");
        tablaHtml.append("<th style='border:1px solid #ccc;padding:5px;'>Cantidad</th></tr>");

        for (IndicadorDTO dto : datos) {
            tablaHtml.append("<tr>");
            tablaHtml.append("<td style='border:1px solid #ccc;padding:5px;'>")
                    .append(dto.getDescripcion())
                    .append("</td>");
            tablaHtml.append("<td style='border:1px solid #ccc;padding:5px;text-align:center;'>")
                    .append(dto.getCantidad())
                    .append("</td>");
            tablaHtml.append("</tr>");
        }

        tablaHtml.append("</table>");

        tabla.getElement().setProperty("innerHTML", tablaHtml.toString());
        add(tabla);

        // 📊 DATOS PARA JS
        StringBuilder labels = new StringBuilder("[");
        StringBuilder values = new StringBuilder("[");

        for (int i = 0; i < datos.size(); i++) {
            IndicadorDTO dto = datos.get(i);

            labels.append("'").append(dto.getDescripcion()).append("'");
            values.append(dto.getCantidad());

            if (i < datos.size() - 1) {
                labels.append(",");
                values.append(",");
            }
        }

        labels.append("]");
        values.append("]");

        // 🚀 CARGA Y DIBUJO DEL GRAFICO
        addAttachListener(event -> {

            getElement().executeJs(
                "if (!window.Chart) {" +
                "  var script = document.createElement('script');" +
                "  script.src = 'https://cdn.jsdelivr.net/npm/chart.js';" +
                "  script.onload = function() { crearGrafico(); };" +
                "  document.head.appendChild(script);" +
                "} else { crearGrafico(); }" +

                "function crearGrafico() {" +
                "  var ctx = document.getElementById('" + idCanvas + "').getContext('2d');" +
                "  new Chart(ctx, {" +
                "    type: '" + tipo + "'," +
                "    data: {" +
                "      labels: " + labels + "," +
                "      datasets: [{" +
                "        label: 'Cantidad'," +
                "        data: " + values +
                "      }]" +
                "    }," +
                "    options: { responsive: true }" +
                "  });" +
                "}"
            );

        });
    }
}