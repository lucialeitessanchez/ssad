package ar.gov.santafe.miydh.smgyd.views.reportes;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;

import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.services.SituacionExportService;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.data.CamposExportables;
import ar.gov.santafe.miydh.smgyd.data.CsvExporter;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;


@PageTitle("Reportes")
@Route(value = "reporteObservatorio", layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
public class ReporteObservatorioView extends Composite<VerticalLayout> {

    @Autowired
    private SituacionService situacionService;

    @Autowired
    private SituacionExportService situacionExportService;

    // Link de descarga fijo
    private Anchor downloadLink = new Anchor();

    // Mapa de alias (privado, no static, no public)
    private final Map<String, String> alias;

    public ReporteObservatorioView() {
        // --- Inicializo el mapa de alias ---
    alias = new HashMap<>();
    alias.put("Departamento", "departamento");
    alias.put("Localidad", "localidad");
    alias.put("Nro Ficha", "nroFicha");
    alias.put("Cambio registral", "cambioRegistral");
    alias.put("Fecha Fallec", "fechaFallecimiento");
    alias.put("Obra Social", "obraSocial");
    alias.put("Cirugía modif corp", "cirugiaModifCorp");
    alias.put("Trat de hormonizacion", "tratHormonizacion");
    alias.put("Persona con discapacidad", "personaDiscapacidad");
    alias.put("Atencion por salud mental", "atencionSaludMental");
    alias.put("Consumo de sustancias", "consumoSustancias");
    alias.put("Tratamiento por consumo", "tratConsumo");
    alias.put("Beneficios", "beneficios");    
    alias.put("Max Nivel Educativo", "maxNivelEstudios");
    alias.put("Cursa", "cursa");
    alias.put("Trabajos", "trabajos");
    alias.put("Red afectiva", "redAfectiva");
    alias.put("Motivo de contacto", "motivoContacto");
    alias.put("Fecha de contacto", "fechaContacto");
    alias.put("Equipo", "equipo");
    // agregá los demás campos si hace falta

        HorizontalLayout layoutTitulo = new HorizontalLayout();
        H3 h3 = new H3();
        h3.setText("Seleccione los campos a exportar:");
        layoutTitulo.add(h3);

        VerticalLayout layout = getContent();
        layout.setSpacing(true);
        layout.setPadding(true);
        
        // Margen superior extra
        layout.getStyle().set("margin-top", "40px");

        // --- Layout horizontal principal (una fila con columnas) ---
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setSpacing(true);
        
        // --- Helper para crear columna ---
        java.util.function.BiFunction<String, java.util.List<String>, VerticalLayout> crearColumna = (titulo, items) -> {
            VerticalLayout col = new VerticalLayout();
            col.setSpacing(true);
            col.setPadding(false);
            col.setMargin(false);
            col.add(new H3(titulo));
        
            CheckboxGroup<String> cg = new CheckboxGroup<>();
            cg.setItems(items);
            cg.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
            col.add(cg);
        
            col.setId(titulo); // para poder referenciar luego si hace falta
            return col;
        };
        
        // --- Crear todas las columnas ---
        VerticalLayout colPersonales = crearColumna.apply("Datos Personales",
                java.util.List.of("Departamento", "Localidad", "Nro Ficha", "Cambio registral", "Fecha Fallec"));
        VerticalLayout colSalud = crearColumna.apply("Salud",
                java.util.List.of("Obra Social", "Cirugía modif corp", "Trat de hormonizacion","Persona con discapacidad",
                "Atencion por salud mental","Consumo de sustancias","Tratamiento por consumo"));
        //VerticalLayout colVivienda = crearColumna.apply("Vivienda",
        //        java.util.List.of("Tipo Vivienda", "Tenencia", "Servicios Básicos"));
        VerticalLayout colBeneficios = crearColumna.apply("Beneficios",
                java.util.List.of("Beneficios"));
        VerticalLayout colEducacion = crearColumna.apply("Educación",
                java.util.List.of("Max Nivel Educativo", "Cursa"));
        VerticalLayout colTrabajo = crearColumna.apply("Trabajo",
                java.util.List.of("Trabajos"));
        VerticalLayout colRedAfectiva = crearColumna.apply("Red Afectiva",
                java.util.List.of("Red afectiva"));
        VerticalLayout colSituaciones = crearColumna.apply("Situaciones",
                java.util.List.of("Motivo de contacto", "Fecha de contacto", "Equipo"));
        
        // --- Agregar columnas a la fila ---
        row.add(colPersonales, colSalud, colBeneficios,
                colEducacion, colTrabajo, colRedAfectiva, colSituaciones);
        

// Aplicar a todas tus columnas
for (VerticalLayout col : List.of(colPersonales, colSalud, colBeneficios, colEducacion,
        colTrabajo, colRedAfectiva, colSituaciones)) {
    agregarTodosCheckbox(col);
}

        // --- Botón Exportar ---
        Button exportButton = new Button("Exportar CSV", e -> {
            List<String> seleccionados = new ArrayList<>();
        
            for (VerticalLayout col : java.util.List.of(
                    colPersonales, colSalud, colBeneficios,
                    colEducacion, colTrabajo, colRedAfectiva, colSituaciones)) {
        
                for (Component comp : col.getChildren().toList()) {
                    if (comp instanceof CheckboxGroup<?> cg) {
                        cg.getSelectedItems().forEach(item -> {
                            // Mapeo usando ALIAS
                            String key = alias.getOrDefault(item.toString(), item.toString());
                            seleccionados.add(key);
                        });
                    }
                }
            }
        
            BusquedaSituacionesDTO dto = new BusquedaSituacionesDTO();
           // List<Situacion> situaciones = situacionService.obtenerPorParametros(dto);
        
            //ByteArrayInputStream csvStream = CsvExporter.exportar(situaciones, seleccionados);

              // Usamos el service transaccional
            ByteArrayInputStream csvStream = situacionExportService.exportarCSV(dto, seleccionados);
        
            StreamResource resource = new StreamResource("reporte.csv", () -> csvStream);
          // --- Crear el Anchor con botón dentro ---
            downloadLink.removeAll(); // limpia si ya había algo
            downloadLink.setHref(resource);
            downloadLink.getElement().setAttribute("download", true);
             Button descargarButton = new Button("Descargar CSV");
            descargarButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            
            // Ocultar el link al hacer click
            descargarButton.addClickListener(ev -> downloadLink.setVisible(false));

            downloadLink.add(descargarButton);
            downloadLink.setVisible(true);
         
        });
         
        // --- Inicialmente oculto ---
            downloadLink.setVisible(false);

            // --- Centrado del botón y link ---
            VerticalLayout botonera = new VerticalLayout(exportButton, downloadLink);
            botonera.setWidthFull();
            botonera.setAlignItems(FlexComponent.Alignment.CENTER);

            // --- Agregar al layout principal ---
            layout.add(layoutTitulo, row, botonera);

            // --- Estilizar el botón principal ---
            exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
           
    }        

     // Función recursiva usando getComponentCount() / getComponentAt()
private void marcarCheckboxes(Component c, boolean marcado) {
    if (c instanceof Checkbox cb) {
        cb.setValue(marcado);
    } else if (c instanceof com.vaadin.flow.component.orderedlayout.FlexComponent hc) {
        int count = ((FlexComponent) hc).getComponentCount();
        for (int i = 0; i < count; i++) {
            marcarCheckboxes(((FlexComponent) hc).getComponentAt(i), marcado);
        }
    }
}

// Función para agregar checkbox "Todos" a la columna
private void agregarTodosCheckbox(VerticalLayout columna) {
    Checkbox todos = new Checkbox("Todos");

    columna.getChildren()
            .filter(c -> c instanceof CheckboxGroup<?>)
            .map(c -> (CheckboxGroup<String>) c)   // cast controlado
            .findFirst()
            .ifPresent(cg -> {
                todos.addValueChangeListener(event -> {
                    if (event.getValue()) {
                        cg.setValue(new HashSet<>(cg.getListDataView().getItems().toList()));
                    } else {
                        cg.clear();
                    }
                });
            });

    columna.add(todos); // o columna.addComponentAtIndex(1, todos);
}

}
