package ar.gov.santafe.miydh.smgyd.views.indicadores;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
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
import ar.gov.santafe.miydh.smgyd.services.LocalidadService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "informe-beneficios", layout = MainLayout.class)
@PageTitle("Informe de Beneficios")
@RolesAllowed({ "USER", "ADMIN" })
public class InformeBeneficiosView extends VerticalLayout {

    // Contenedores de cada bloque para poder refrescarlos
    private final Div bloqueGenero      = new Div();
    private final Div bloqueOrientacion = new Div();
    private final Div bloqueTipo        = new Div();
    private final Div bloqueEdad        = new Div();
    private final Span totalSpan        = new Span();

    private final IndicadorService service;

    public InformeBeneficiosView(IndicadorService service,
                                  InformeBeneficioPdfService pdfService,
                                  LocalidadService localidadService) {
        this.service = service;

        // ── Cargar Chart.js ───────────────────────────────────────────────
        getElement().executeJs("""
            if (!window.Chart) {
                var script = document.createElement('script');
                script.src = 'https://cdn.jsdelivr.net/npm/chart.js';
                document.head.appendChild(script);
            }
        """);

        // ── Encabezado ────────────────────────────────────────────────────
        H1 titulo = new H1("Informe de Beneficios");

        // ── ComboBox localidad ────────────────────────────────────────────
        ComboBox<String> comboLocalidad = new ComboBox<>("Filtrar por localidad");
        comboLocalidad.setItems(localidadService.obtenerNombresLocalidades());
        comboLocalidad.setPlaceholder("Todas las localidades");
        comboLocalidad.setClearButtonVisible(true);
        comboLocalidad.setWidth("280px");

        // ── Botón exportar PDF ────────────────────────────────────────────
        Button exportarPdf = new Button("Exportar PDF", VaadinIcon.DOWNLOAD.create());
        exportarPdf.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        exportarPdf.addClickListener(e -> {
            String localidad = comboLocalidad.getValue();
            try {
                Long totalOtorgados    = localidad != null
                    ? service.totalBeneficiosOtorgadosPorLocalidad(localidad)
                    : service.totalBeneficiosOtorgados();
                Long totalConBeneficio = localidad != null
                    ? service.totalConBeneficioPorLocalidad(localidad)
                    : service.totalConBeneficio();
                List<IndicadorDTO> porTipo        = localidad != null
                    ? service.beneficiosPorTipoPorLocalidad(localidad)
                    : service.beneficiosPorTipo();
                List<IndicadorDTO> porGenero      = localidad != null
                    ? service.beneficiosPorGeneroPorLocalidad(localidad)
                    : service.beneficiosPorGenero();
                List<IndicadorDTO> porOrientacion = localidad != null
                    ? service.beneficiosPorOrientacionPorLocalidad(localidad)
                    : service.beneficiosPorOrientacion();
                List<IndicadorDTO> porEdad        = localidad != null
                    ? service.beneficiosPorRangoEtarioPorLocalidad(localidad)
                    : service.beneficiosPorRangoEtario();

                byte[] pdf = pdfService.generarInformeBeneficios(
                    totalOtorgados, totalConBeneficio,
                    porTipo, porGenero, porOrientacion, porEdad
                );

                StreamResource resource = new StreamResource(
                    "informe-beneficios.pdf",
                    () -> new ByteArrayInputStream(pdf)
                );
                StreamRegistration registration =
                    VaadinSession.getCurrent().getResourceRegistry().registerResource(resource);
                String url = registration.getResourceUri().toString();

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

        // ── Barra superior ────────────────────────────────────────────────
        HorizontalLayout barraTop = new HorizontalLayout();
        barraTop.setWidthFull();
        barraTop.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout acciones = new HorizontalLayout(comboLocalidad, exportarPdf);
        acciones.setAlignItems(FlexComponent.Alignment.END);

        barraTop.add(titulo, acciones);
        barraTop.expand(titulo); // empuja acciones a la derecha

        totalSpan.getStyle().set("font-weight", "bold");

        add(barraTop, totalSpan);

        // Contenedores de bloques (se refrescan al cambiar localidad)
        add(bloqueGenero, bloqueOrientacion, bloqueTipo, bloqueEdad);

        // ── Carga inicial sin filtro ──────────────────────────────────────
        actualizarDatos(null);

        // ── Listener del ComboBox ─────────────────────────────────────────
        comboLocalidad.addValueChangeListener(e -> actualizarDatos(e.getValue()));
    }

    // ── Actualiza todos los bloques según la localidad seleccionada ───────
    private void actualizarDatos(String localidad) {

        Long totalOtorgados    = localidad != null
            ? service.totalBeneficiosOtorgadosPorLocalidad(localidad)
            : service.totalBeneficiosOtorgados();
        Long totalConBeneficio = localidad != null
            ? service.totalConBeneficioPorLocalidad(localidad)
            : service.totalConBeneficio();

        totalSpan.setText(
            "Personas con beneficio: " + totalConBeneficio +
            "   |   Total beneficios otorgados: " + totalOtorgados +
            (localidad != null ? "   |   Localidad: " + localidad : "")
        );

        List<IndicadorDTO> porGenero      = localidad != null
            ? service.beneficiosPorGeneroPorLocalidad(localidad)
            : service.beneficiosPorGenero();
        List<IndicadorDTO> porOrientacion = localidad != null
            ? service.beneficiosPorOrientacionPorLocalidad(localidad)
            : service.beneficiosPorOrientacion();
        List<IndicadorDTO> porTipo        = localidad != null
            ? service.beneficiosPorTipoPorLocalidad(localidad)
            : service.beneficiosPorTipo();
        List<IndicadorDTO> porEdad        = localidad != null
            ? service.beneficiosPorRangoEtarioPorLocalidad(localidad)
            : service.beneficiosPorRangoEtario();

        renderizarBloque(bloqueGenero,      porGenero,      "Por Género",            "pie", "generoChart");
        renderizarBloque(bloqueOrientacion, porOrientacion, "Por Orientación",       "pie", "orientacionChart");
        renderizarBloque(bloqueTipo,        porTipo,        "Por Tipo de Beneficio", "bar", "tipoChart");
        renderizarBloque(bloqueEdad,        porEdad,        "Por Rango Etario",      "bar", "edadChart");
    }

    // ── Renderiza un bloque limpiando el contenido anterior ──────────────
    private void renderizarBloque(Div bloque,
                                  List<IndicadorDTO> datos,
                                  String titulo,
                                  String tipo,
                                  String chartId) {
        bloque.removeAll();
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

        // Preparar datos para Chart.js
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

        // Destruir gráfico anterior si existe y renderizar el nuevo
        getElement().executeJs("""
            function renderChart() {
                const ctx = document.getElementById($0);
                if (!ctx || !window.Chart) { setTimeout(renderChart, 300); return; }
                // Destruir instancia previa para evitar conflictos al refrescar
                const existing = Chart.getChart(ctx);
                if (existing) existing.destroy();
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