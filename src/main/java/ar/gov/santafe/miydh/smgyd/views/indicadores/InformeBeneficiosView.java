package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;
import ar.gov.santafe.miydh.smgyd.services.IndicadorService;
import ar.gov.santafe.miydh.smgyd.services.InformeBeneficioPdfService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "informe-beneficios", layout = MainLayout.class)
@PageTitle("Informe de Beneficios")
@RolesAllowed({ "USER", "ADMIN" })
public class InformeBeneficiosView extends VerticalLayout {

    public InformeBeneficiosView(IndicadorService service, InformeBeneficioPdfService pdfService) {

        // ── Cargar Chart.js ───────────────────────────────────────────────
        getElement().executeJs("""
            if (!window.Chart) {
                var script = document.createElement('script');
                script.src = 'https://cdn.jsdelivr.net/npm/chart.js';
                document.head.appendChild(script);
            }
        """);

        // ── Datos (se cargan una sola vez) ────────────────────────────────
        Long totalOtorgados    = service.totalBeneficiosOtorgados();
        Long totalConBeneficio = service.totalConBeneficio();
        List<IndicadorDTO> porGenero      = service.beneficiosPorGenero();
        List<IndicadorDTO> porOrientacion = service.beneficiosPorOrientacion();
        List<IndicadorDTO> porTipo        = service.beneficiosPorTipo();
        List<IndicadorDTO> porEdad        = service.beneficiosPorRangoEtario();

        // ── Botón exportar PDF ────────────────────────────────────────────
        Button exportarPdf = new Button("Exportar PDF", VaadinIcon.DOWNLOAD.create());
        exportarPdf.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportarPdf.addClickListener(e -> {
            try {
                byte[] pdf = pdfService.generarInformeBeneficios(
                    totalOtorgados,
                    totalConBeneficio,
                    porTipo,
                    porGenero,
                    porOrientacion,
                    porEdad
                );

                StreamResource resource = new StreamResource(
                    "informe-beneficios.pdf",
                    () -> new ByteArrayInputStream(pdf)
                );

                StreamRegistration registration =
                    VaadinSession.getCurrent().getResourceRegistry().registerResource(resource);

                String url = registration.getResourceUri().toString();

                // Igual que en ReportesView: descarga directa via XHR
                String script =
                    "var xhr=new XMLHttpRequest();" +
                    "xhr.open('GET','" + url + "',true);" +
                    "xhr.responseType='blob';" +
                    "xhr.onload=function(e){" +
                        "if(this.status==200){" +
                            "var blob=new Blob([this.response],{type:'application/pdf'})," +
                            "url=window.URL.createObjectURL(blob);" +
                            "var a=document.createElement('a');" +
                            "a.href=url;" +
                            "a.download='informe-beneficios.pdf';" +
                            "document.body.appendChild(a);" +
                            "a.click();" +
                            "a.remove();" +
                        "}" +
                    "};" +
                    "xhr.send();";

                UI.getCurrent().getPage().executeJs(script);

            } catch (Exception ex) {
                Notification.show("Error al generar el PDF: " + ex.getMessage());
            }
        });

        // ── Encabezado ────────────────────────────────────────────────────
        H1 titulo = new H1("Informe de Beneficios");

        HorizontalLayout encabezado = new HorizontalLayout(titulo, exportarPdf);
        encabezado.setAlignItems(Alignment.CENTER);
        encabezado.setWidthFull();
        encabezado.setJustifyContentMode(JustifyContentMode.BETWEEN);

        Span totalSpan = new Span(
            "Personas con beneficio: " + totalConBeneficio +
            "   |   Total beneficios otorgados: " + totalOtorgados
        );
        totalSpan.getStyle().set("font-weight", "bold");

        add(encabezado, totalSpan);

        // ── Bloques ───────────────────────────────────────────────────────
        crearBloque(porGenero,      "Por Género",            "pie", "generoChart");
        crearBloque(porOrientacion, "Por Orientación",       "pie", "orientacionChart");
        crearBloque(porTipo,        "Por Tipo de Beneficio", "bar", "tipoChart");
        crearBloque(porEdad,        "Por Rango Etario",      "bar", "edadChart");
    }

    private void crearBloque(List<IndicadorDTO> datos,
                             String titulo,
                             String tipo,
                             String chartId) {

        Div bloque = new Div();
        bloque.setWidthFull();

        H3 subtitulo = new H3(titulo);

        Grid<IndicadorDTO> grid = new Grid<>(IndicadorDTO.class);
        grid.setAllRowsVisible(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setItems(datos);

        Div chartContainer = new Div();
        chartContainer.setWidth("500px");

        Div canvasWrapper = new Div();
        canvasWrapper.getElement().setProperty("innerHTML",
            "<canvas id='" + chartId + "' style='max-width:100%'></canvas>");

        chartContainer.add(canvasWrapper);
        bloque.add(subtitulo, grid, chartContainer);
        add(bloque);

        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();

        for (IndicadorDTO dto : datos) {
            labels.add(dto.getDescripcion() != null ? dto.getDescripcion() : "Sin especificar");
            values.add(dto.getCantidad());
        }

        String labelsJson = labels.stream()
            .map(s -> "'" + s.replace("'", "\\'") + "'")
            .reduce((a, b) -> a + "," + b)
            .map(s -> "[" + s + "]")
            .orElse("[]");

        String valuesJson = values.stream()
            .map(Object::toString)
            .reduce((a, b) -> a + "," + b)
            .map(s -> "[" + s + "]")
            .orElse("[]");

        getElement().executeJs("""
            function renderChart() {
                const ctx = document.getElementById($0);
                if (!ctx || !window.Chart) { setTimeout(renderChart, 300); return; }
                new Chart(ctx, {
                    type: $1,
                    data: {
                        labels: %s,
                        datasets: [{
                            data: %s,
                            backgroundColor: [
                                '#4e79a7','#f28e2b','#e15759','#76b7b2',
                                '#59a14f','#edc948','#b07aa1','#ff9da7',
                                '#9c755f','#bab0ac'
                            ]
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: { legend: { position: 'bottom' } }
                    }
                });
            }
            renderChart();
        """.formatted(labelsJson, valuesJson), chartId, tipo);
    }
}