package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import ar.gov.santafe.miydh.smgyd.dto.IndicadorDTO;
import ar.gov.santafe.miydh.smgyd.services.IndicadorService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "informe-beneficios", layout = MainLayout.class)
@PageTitle("Informe de Beneficios")
@RolesAllowed({ "USER","ADMIN" })
public class InformeBeneficiosView extends VerticalLayout {

    public InformeBeneficiosView(IndicadorService service) {

        // ── Inyectar CSS de impresión ──────────────────────────────────────
        getElement().executeJs("""
            if (!document.getElementById('print-styles')) {
                var style = document.createElement('style');
                style.id = 'print-styles';
                style.textContent = `
                    @media print {
                        /* Ocultar navegación, botones y sidebar */
                        vaadin-app-layout::part(navbar),
                        vaadin-app-layout::part(drawer),
                        vaadin-side-nav,
                        vaadin-button,
                        button {
                            display: none !important;
                        }

                        /* Evitar cortes dentro de bloques */
                        canvas {
                            page-break-inside: avoid;
                            break-inside: avoid;
                            max-width: 100% !important;
                        }

                        h3 {
                            page-break-before: auto;
                            break-before: auto;
                        }

                        vaadin-grid {
                            page-break-inside: avoid;
                            break-inside: avoid;
                        }

                        /* Bloque completo sin cortes */
                        .bloque-indicador {
                            page-break-inside: avoid;
                            break-inside: avoid;
                            margin-bottom: 24px;
                        }

                        body {
                            font-size: 12pt;
                            color: #000;
                        }
                    }
                `;
                document.head.appendChild(style);
            }
        """);

        // ── Cargar Chart.js una sola vez ──────────────────────────────────
        getElement().executeJs("""
            if (!window.Chart) {
                var script = document.createElement('script');
                script.src = 'https://cdn.jsdelivr.net/npm/chart.js';
                document.head.appendChild(script);
            }
        """);

        // ── Encabezado ────────────────────────────────────────────────────
        H1 titulo = new H1("Informe de Beneficios");

        Span total = new Span("Total beneficios otorgados: " + service.totalBeneficiosOtorgados());
        total.getStyle()
            .set("font-size", "1.1em")
            .set("font-weight", "bold");

        // ── Botón exportar PDF ────────────────────────────────────────────
        Button exportarPdf = new Button("Exportar PDF", VaadinIcon.DOWNLOAD.create());
        exportarPdf.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportarPdf.addClickListener(e ->
            UI.getCurrent().getPage().executeJs("""
                // Re-renderizar todos los gráficos antes de imprimir
                if (window.Chart && Chart.instances) {
                    Object.values(Chart.instances).forEach(c => c.resize());
                }
                setTimeout(() => window.print(), 300);
            """)
        );

        HorizontalLayout encabezado = new HorizontalLayout(titulo, exportarPdf);
        encabezado.setAlignItems(Alignment.CENTER);
        encabezado.setWidthFull();
        encabezado.setJustifyContentMode(JustifyContentMode.BETWEEN);

        add(encabezado, total);

        // ── Bloques de indicadores ────────────────────────────────────────
        crearBloque(service.beneficiosPorGenero(),       "Por Género",           "pie", "generoChart");
        crearBloque(service.beneficiosPorOrientacion(),  "Por Orientación",      "pie", "orientacionChart");
        crearBloque(service.beneficiosPorTipo(),         "Por Tipo de Beneficio","bar", "tipoChart");
        crearBloque(service.beneficiosPorRangoEtario(),  "Por Rango Etario",     "bar", "edadChart");
    }

    private void crearBloque(List<IndicadorDTO> datos,
                             String titulo,
                             String tipo,
                             String chartId) {

        // Contenedor con clase CSS para el @media print
        Div bloque = new Div();
        bloque.addClassName("bloque-indicador");
        bloque.setWidthFull();

        H3 subtitulo = new H3(titulo);

        // ── Tabla ─────────────────────────────────────────────────────────
        Grid<IndicadorDTO> grid = new Grid<>(IndicadorDTO.class);
        grid.setAllRowsVisible(true);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setItems(datos);

        // ── Gráfico ───────────────────────────────────────────────────────
        Div chartContainer = new Div();
        chartContainer.setWidth("500px");

        Div canvasWrapper = new Div();
        canvasWrapper.getElement().setProperty("innerHTML",
                "<canvas id='" + chartId + "' style='max-width:100%'></canvas>");

        chartContainer.add(canvasWrapper);

        bloque.add(subtitulo, grid, chartContainer);
        add(bloque);

        // ── Preparar datos para Chart.js ──────────────────────────────────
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

        // ── Renderizar gráfico con reintento si Chart.js aún no cargó ────
        getElement().executeJs("""
            function renderChart() {
                const ctx = document.getElementById($0);
                if (!ctx || !window.Chart) {
                    setTimeout(renderChart, 300);
                    return;
                }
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
                        plugins: {
                            legend: { position: 'bottom' }
                        }
                    }
                });
            }
            renderChart();
        """.formatted(labelsJson, valuesJson),
                chartId,
                tipo
        );
    }
}