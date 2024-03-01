package ar.gov.santafe.miydh.smgyd.views.administracion;


import ar.gov.santafe.miydh.smgyd.data.TipoNomecladora;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import com.vaadin.flow.component.grid.Grid;

import java.util.HashMap;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import java.util.Map;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import com.vaadin.flow.component.notification.Notification;

@PageTitle("Administracion")
@Route(value = "administracion", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)

public class AdministracionView extends Composite<VerticalLayout> {

     private Map<TipoNomecladora, Accordion> accordionMap = new HashMap<>();
     private NomencladoraService nomencladoraService; //inyeccion de dependencia

    public AdministracionView() {
        getContent().getStyle().set("padding-left", "5em");
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        // Crear el grid de TipoNomecladora
        Grid<TipoNomecladora> grid = new Grid<>();

        // Configurar la columna del grid para mostrar los valores de la enumeración
        grid.addColumn(TipoNomecladora::name).setHeader("Tipo de Nomecladora");
     
        // Configurar el manejo del clic en la fila del grid
         grid.addItemClickListener(event -> {
            // Obtener el tipo de Nomecladora seleccionado
            TipoNomecladora selectedTipo = event.getItem();
            // Obtener el Accordion correspondiente al tipo de Nomecladora
            Accordion accordionForItem = accordionMap.get(selectedTipo);
            // Expandir el Accordion al hacer clic en la fila
            if (accordionForItem != null) {
                accordionForItem.setVisible(true);

            }
        });
       
       
        // Configurar la columna de botones y acordeón
        grid.addComponentColumn(item -> {
            Button editarButton = new Button("Editar");
            Button nuevoButton = new Button("Nuevo");
            TextField descripcionField = new TextField("Descripción");
            descripcionField.setVisible(false); // Ocultar el campo por defecto
            Button guardarnewButton = new Button("Guardar");
            // Manejar acciones para el botón "Nuevo"
            guardarnewButton.setVisible(false); 
            nuevoButton.addClickListener(event -> {
                // Mostrar el campo de texto al hacer clic en "Nuevo"
                descripcionField.setVisible(true);
                guardarnewButton.setVisible(true); 
            });

            // Agregar el botón y el campo de texto al layout vertical
            HorizontalLayout layoutH = new HorizontalLayout();
            VerticalLayout layout = new VerticalLayout();

            layoutH.add(nuevoButton);
            layout.add(layoutH, descripcionField,guardarnewButton);

            //guarda nuevo nomeclador
                guardarnewButton.addClickListener(event->{
                if(nomencladoraService.crearNomenclacion(item.toString(), descripcionField.getValue())){
                    Notification.show("Guardado correctamente").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                }
                else{
                    Notification.show("Fallo al guardar").addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            });
            // Manejar acciones para el botón "Editar"
            editarButton.addClickListener(event -> {
                // Obtener el tipo de Nomecladora seleccionado
                TipoNomecladora selectedTipo = item;
                // Obtener el Accordion correspondiente al tipo de Nomecladora
                Accordion accordionForItem = accordionMap.get(selectedTipo);
                // Expandir el Accordion al hacer clic en "Editar"
                if (accordionForItem != null) {
                    accordionForItem.setVisible(true);
                }
            });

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
    }


      // Método para manejar la acción de editar un ítem
      private void editarItem(TipoNomecladora item) {
        // Lógica para editar el ítem
    }

}
