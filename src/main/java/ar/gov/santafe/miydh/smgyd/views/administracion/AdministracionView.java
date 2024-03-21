package ar.gov.santafe.miydh.smgyd.views.administracion;

import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import org.springframework.beans.factory.annotation.Autowired;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import java.util.List;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;

@PageTitle("Administracion")
@Route(value = "administracion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)

public class AdministracionView extends Composite<VerticalLayout> {

    private Map<TipoNomecladora, Accordion> accordionMap = new HashMap<>();
    @Autowired
    private NomencladoraService nomencladoraService; //inyeccion de dependencia
    private VerticalLayout accordionLayout = new VerticalLayout();
    private boolean accordionVisible = false;

    public AdministracionView() {
        getContent().getStyle().set("padding-left", "5em");
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        // Crear el grid de TipoNomecladora
        Grid<TipoNomecladora> grid = new Grid<>();
        grid.addColumn(TipoNomecladora::toString).setHeader("Tipo de Nomecladora");

        // Configurar el manejo del clic en la fila del grid
        grid.addItemClickListener(event -> {
            // Obtener el tipo de Nomecladora seleccionado
            TipoNomecladora selectedTipo = event.getItem();
            // Obtener los tipos de Nomecladora existentes
            List<Nomencladora> nomencladoras = nomencladoraService.obtenerPorTipo(selectedTipo.toString());
            if (accordionVisible && event.getItem() == selectedTipo) {
                // Si es así, ocultar el acordeón
                accordionLayout.setVisible(false);
                accordionVisible = false;
            } else {
                // Crear un Accordion para mostrar los tipos existentes
                Accordion accordion = new Accordion();
                nomencladoras.forEach(nomencladora -> {
                    AccordionPanel panel = createPanelContent(selectedTipo, nomencladora);
                    accordion.add(panel);
                });
                // Limpiar y actualizar el contenido del VerticalLayout que contiene el Accordion
                accordionLayout.removeAll();
                accordionLayout.add(accordion);
                // Hacer visible el acordeón
                accordionLayout.setVisible(true);
                // Actualizar el estado del acordeón
                accordionVisible = true;
            }
        });

        // Configurar la columna de botones y acciones
        grid.addComponentColumn(item -> {
            // Crear los botones y otros componentes necesarios
            Button nuevoButton = new Button("Nuevo");
            // Reemplaza la creación de MessageInput con TextField
            TextField input = new TextField();
            input.setPlaceholder("Descripción");
            input.setVisible(false);
            Button guardarnewButton = new Button("Guardar");
            guardarnewButton.setVisible(false);

            // Manejar acciones para el botón "Nuevo"
            nuevoButton.addClickListener(event -> {
                // Mostrar el campo de texto al hacer clic en "Nuevo"
                nuevoButton.setVisible(false);
                input.setVisible(true);
                guardarnewButton.setVisible(true);
            });

            // Guardar nuevo nomeclador
            guardarnewButton.addClickListener(event -> {
                String inputText = input.getValue();
                if (Objects.nonNull(item) && !inputText.isEmpty() && nomencladoraService.crearNomenclacion(item.toString(), inputText.toString())) {
                    Notification.show("Guardado correctamente").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    input.setVisible(false);
                    guardarnewButton.setVisible(false);
                    nuevoButton.setVisible(true);
                } else {
                    Notification.show("Fallo al guardar").addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            });

            // Crear un layout horizontal y agregar los componentes
            HorizontalLayout layout = new HorizontalLayout();
            layout.add(nuevoButton, input, guardarnewButton);

            return layout;
        }).setHeader("Acciones");

        // Inicializar el mapa de Accordions
        for (TipoNomecladora tipo : TipoNomecladora.values()) {
            Accordion accordion = new Accordion();
            AccordionPanel panel = accordion.add("Personal information", new VerticalLayout());
            panel.setVisible(false); // Por defecto, el panel está oculto
            accordionMap.put(tipo, accordion);
        }

        // Establecer los datos en el grid
        grid.setItems(TipoNomecladora.values());

        // Agregar el grid al contenido del VerticalLayout
        getContent().add(grid);
        // Agregar el accordionLayout al contenido del VerticalLayout
        getContent().add(accordionLayout);
    }

    private AccordionPanel createPanelContent(TipoNomecladora tipo, Nomencladora nomencladora) {
        VerticalLayout panelContent = new VerticalLayout();
        panelContent.add(new Text(nomencladora.getDescripcion()));

        // Agregar el botón de editar dentro del ítem del acordeón
        Button editarButton = new Button("Editar");
       // Agregar el botón de editar dentro del ítem del acordeón
            editarButton.addClickListener(editEvent -> {
                // Obtener el texto actual del panel
                Text descripcionText = (Text) panelContent.getComponentAt(0);
                String descripcion = descripcionText.getText();

                // Crear un cuadro de diálogo para la edición
                Dialog dialog = new Dialog();
                dialog.setCloseOnOutsideClick(false);

                // Crear el contenido del diálogo
                VerticalLayout dialogLayout = new VerticalLayout();
                dialogLayout.add(new Text("Editar " + descripcion));

                // Crear el campo de texto para la nueva descripción
                TextField nuevaDescripcionField = new TextField();
                nuevaDescripcionField.setLabel("Nueva Descripción");
                dialogLayout.add(nuevaDescripcionField);

                // Crear el botón de guardar
                Button guardarEditButton = new Button("Guardar", event -> {
                    String nuevaDescripcion = nuevaDescripcionField.getValue();
                    // Realizar la lógica para guardar los cambios
                    // Aquí puedes utilizar el servicio nomencladoraService para actualizar la descripción
                    if (!nuevaDescripcion.isEmpty() && nomencladoraService.actualizarDescripcionNomencladora(tipo.toString(), descripcion, nuevaDescripcion)) {
                        Notification.show("Nomencladora actualizada correctamente").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        descripcionText.setText(nuevaDescripcion);
                    } else {
                        Notification.show("Error al actualizar la nomencladora").addThemeVariants(NotificationVariant.LUMO_ERROR);
                    } 
                    dialog.close();
                });
                dialogLayout.add(guardarEditButton);

                // Agregar el contenido al diálogo
                dialog.add(dialogLayout);

                // Abrir el diálogo
                dialog.open();
            });




        panelContent.add(editarButton);

        AccordionPanel panel = new AccordionPanel(tipo.toString(), panelContent);
        return panel;
    }
}
