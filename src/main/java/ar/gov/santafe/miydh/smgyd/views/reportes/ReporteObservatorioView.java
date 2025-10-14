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

//import org.hibernate.mapping.Set;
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
import java.util.Set;       // ✅ este es el correcto
import java.util.HashSet;
import java.util.LinkedHashSet;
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
    alias.put("Baja Pers", "bajaPersona");
    alias.put("Nro Ficha", "nroFicha");
    alias.put("Genero","genero");
    alias.put("Orientacion sexual","orientacionSexual");
    alias.put("Cambio registral", "cambioRegistral");
    alias.put("Estado civil", "estadoCivil"); 
    alias.put("Fecha nacimiento","fNac");
    alias.put("Edad", "edad");     
    alias.put("Fecha Fallec", "fechaFallecimiento");
    alias.put("Obra Social", "obraSocial");
    alias.put("Cirugía modif corp", "cirugiaModifCorp");
    alias.put("Trat de hormonizacion", "tratHormonizacion");
    alias.put("Cual Trat de hormonizacion", "cualTratHormonizacion");
    alias.put("Persona con discapacidad", "personaDiscapacidad");
    alias.put("Cual discapacidad", "cualDiscapacidad");
    alias.put("Tiene CUD", "tieneCud");
    alias.put("Atencion por salud mental", "atencionSaludMental");
    alias.put("Consumo de sustancias", "consumoSustancias");
    alias.put("Tratamiento por consumo", "tratConsumo");
    alias.put("Baja S", "bajaSalud");
    alias.put ("Tipo Vivienda","tipoVivienda");
    alias.put ("Condicion Vivienda","condicionVivienda");
    alias.put ("Zona Vivienda","zonaVivienda");
    alias.put ("Condicion Baño","condicionBanio");
    alias.put ("Agua","agua");
    alias.put ("Gas","gas");
    alias.put ("Luz","luz");
    alias.put("Beneficios", "beneficios");
    alias.put("Baja B", "bajaBeneficio");   
    alias.put("Nivel Educativo", "nivelEstudios");
    alias.put("Taller de capacitacion", "tallerCapacitacion");
    alias.put("Cursa actualmente", "cursa");
    alias.put("Max Nivel Educativo", "maxNivelEstudios"); 
    alias.put("Baja E", "bajaEducacion");   
    alias.put("Trabajos", "trabajos");
    alias.put("Baja T", "bajaTrabajo");   
    alias.put("Red afectiva", "redAfectiva");
    alias.put("Baja RA", "bajaRedA");   
    alias.put("Motivo de contacto", "motivoContacto");
    alias.put("Fecha de contacto", "fechaContacto");
    alias.put("Equipo", "equipo");
    alias.put("Baja Sit", "bajaSituacion");   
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
                java.util.List.of("Departamento", "Localidad", "Nro Ficha", "Genero","Orientacion Sexual","Cambio registral","Fecha nacimiento","Edad", "Fecha Fallec","Baja Pers"));
        VerticalLayout colSalud = crearColumna.apply("Salud",
                java.util.List.of("Obra Social", "Cirugía modif corp", "Trat de hormonizacion","Cual Trat de hormonizacion","Persona con discapacidad",
                "Cual Discapacidad","Tiene CUD","Atencion por salud mental","Consumo de sustancias","Tratamiento por consumo","Baja S"));
        VerticalLayout colVivienda = crearColumna.apply("Vivienda",
                java.util.List.of("Tipo Vivienda", "Condicion Vivienda", "Zona Vivienda",
        "Condicion Baño","Agua","Gas","Luz"));
        VerticalLayout colBeneficios = crearColumna.apply("Beneficios",
                java.util.List.of("Beneficios","Baja B"));
        VerticalLayout colEducacion = crearColumna.apply("Educación",
                java.util.List.of("Nivel Educativo","Taller de capacitacion","Max Nivel Educativo", "Cursa actualmente","Baja E"));
        VerticalLayout colTrabajo = crearColumna.apply("Trabajo",
                java.util.List.of("Trabajos","Baja T"));
        VerticalLayout colRedAfectiva = crearColumna.apply("Red Afectiva",
                java.util.List.of("Red afectiva","Baja RA"));
        VerticalLayout colSituaciones = crearColumna.apply("Situaciones",
                java.util.List.of("Motivo de contacto", "Fecha de contacto", "Equipo","Baja Sit"));
        
        // --- Agregar columnas a la fila ---
        row.add(colPersonales, colSalud, colVivienda,colBeneficios,
                colEducacion, colTrabajo, colRedAfectiva, colSituaciones);
    
 
        // Aplicar a todas tus columnas
        for (VerticalLayout col : List.of(colPersonales, colSalud, colVivienda,colBeneficios, colEducacion,
                colTrabajo, colRedAfectiva, colSituaciones)) {
                    
                    agregarTodosCheckbox(col);
                    List<String> seleccionados = new ArrayList<>();
                    col.getChildren()
                    .filter(c -> c instanceof CheckboxGroup<?>)
                    .map(c -> (CheckboxGroup<String>) c)
                    .findFirst()
                    .ifPresent(cg -> {
                        // Detectar item Baja de esta columna
                        String bajaItem = cg.getListDataView().getItems()
                                .filter(i -> i.startsWith("Baja"))
                                .findFirst()
                                .orElse(null);
            
                        // Todos los items seleccionados menos Baja
                        Set<String> seleccionSinBaja = cg.getSelectedItems().stream()
                                .filter(i -> !i.equals(bajaItem))
                                .collect(Collectors.toSet());
            
                        if (!seleccionSinBaja.isEmpty() && bajaItem != null) {
                            // Si seleccionó al menos un item (sin Baja), agregamos los items y la Baja
                            seleccionados.addAll(seleccionSinBaja);
                            seleccionados.add(bajaItem);
                        }
                    });
           
        }

        // --- Botón Exportar ---
        Button exportButton = new Button("Exportar CSV", e -> {
            LinkedHashSet<String> seleccionados = new LinkedHashSet<>();

        // --- Recorre todas las columnas en el orden natural ---
        for (VerticalLayout col : List.of(
                colPersonales, colSalud, colBeneficios, colEducacion,
                colTrabajo, colRedAfectiva, colSituaciones)) {

            col.getChildren()
                .filter(c -> c instanceof CheckboxGroup<?>)
                .map(c -> (CheckboxGroup<String>) c)
                .findFirst()
                .ifPresent(cg -> {
                    String bajaItem = cg.getListDataView().getItems()
                            .filter(i -> i.startsWith("Baja"))
                            .findFirst()
                            .orElse(null);

                    // 🔹 Agregar ítems en el orden en que aparecen en el CheckboxGroup
                    cg.getListDataView().getItems()
                        .filter(i -> !"Todos".equals(i) && !i.equals(bajaItem))
                        .forEach(item -> {
                            if (cg.getSelectedItems().contains(item)) {
                                String key = alias.getOrDefault(item, item);
                                seleccionados.add(key);
                            }
                        });

                    // 🔹 Al final de la columna, agregamos la Baja (si estaba seleccionada)
                    if (bajaItem != null && cg.getSelectedItems().contains(bajaItem)) {
                        seleccionados.add(bajaItem);
                    }
                });
        }
        
            BusquedaSituacionesDTO dto = new BusquedaSituacionesDTO();
           // List<Situacion> situaciones = situacionService.obtenerPorParametros(dto);
        
            //ByteArrayInputStream csvStream = CsvExporter.exportar(situaciones, seleccionados);

              // Usamos el service transaccional
            ByteArrayInputStream csvStream = situacionExportService.exportarCSV(dto,  new ArrayList<>(seleccionados));
        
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
                .map(c -> (CheckboxGroup<String>) c)
                .findFirst()
                .ifPresent(cg -> {
                    // Detectar item Baja
                    String bajaItem = cg.getListDataView().getItems()
                            .filter(i -> i.startsWith("Baja"))
                            .findFirst()
                            .orElse(null);

                    if (bajaItem != null) {
                        // Deshabilitar Baja para que no se pueda tocar manualmente
                        cg.setItemEnabledProvider(item -> !item.equals(bajaItem));

                        // Escuchar cambios de selección para marcar/destildar Baja automáticamente
                        cg.addValueChangeListener(event -> {
                            Set<String> selected = new HashSet<>(event.getValue());
                            if (selected.isEmpty()) {
                                cg.deselect(bajaItem);
                            } else {
                                cg.select(bajaItem);
                            }
                        });
                    }

                    // Lógica del checkbox "Todos"
                    todos.addValueChangeListener(event -> {
                        Set<String> itemsAMarcar = cg.getListDataView().getItems()
                                .filter(item -> !item.equals(bajaItem))
                                .collect(Collectors.toSet());
                        if (event.getValue()) {
                            cg.setValue(itemsAMarcar); // marcar todos los items (Baja se tildará automáticamente)
                        } else {
                            cg.clear(); // destildar todos (Baja se destildará automáticamente)
                        }
                    });
                });

        columna.add(todos);
        }

}
