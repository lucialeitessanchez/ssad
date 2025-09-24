package ar.gov.santafe.miydh.smgyd.views.reportes;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;
import ar.gov.santafe.miydh.smgyd.data.Situacion;
import ar.gov.santafe.miydh.smgyd.services.SituacionService;
import ar.gov.santafe.miydh.smgyd.data.CamposExportables;
import ar.gov.santafe.miydh.smgyd.data.CsvExporter;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.dto.BusquedaSituacionesDTO;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

@PageTitle("Reportes")
@Route(value = "reporteObservatorio" , layout = MainLayout.class)
@RolesAllowed({ "USER", "ADMIN" })
public class ReporteObservatorioView extends Composite<VerticalLayout> {

    @Autowired
    private SituacionService situacionService;

    // Componente para seleccionar campos
    private CheckboxGroup<String> camposCheckbox = new CheckboxGroup<>();

    public ReporteObservatorioView() {

        // Configuramos el CheckboxGroup
        camposCheckbox.setLabel("Seleccioná los campos a exportar");
        camposCheckbox.setItems(CamposExportables.CAMPOS.keySet());

        // Botón para generar CSV
        Button exportCsvButton = new Button("Exportar CSV", e -> {
            BusquedaSituacionesDTO busquedaSituacionesDTO = new BusquedaSituacionesDTO();
            // Obtener los datos filtrados
            List<Situacion> situaciones = situacionService.obtenerPorParametros(busquedaSituacionesDTO);

            // Campos seleccionados por el usuario
            List<String> camposSeleccionados = new ArrayList<>(camposCheckbox.getSelectedItems());

            // Generar CSV
            ByteArrayInputStream csvStream = CsvExporter.exportar(situaciones, camposSeleccionados);

            // Preparar descarga
            StreamResource resource = new StreamResource("reporte.csv", () -> csvStream);
            Anchor download = new Anchor(resource, "Descargar CSV");
            download.getElement().setAttribute("download", true);

            // Agregar al layout
            getContent().add(download);
        });

        // Agregar componentes al layout principal
        getContent().add(camposCheckbox, exportCsvButton);
    }
}
