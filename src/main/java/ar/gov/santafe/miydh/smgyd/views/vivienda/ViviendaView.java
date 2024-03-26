package ar.gov.santafe.miydh.smgyd.views.vivienda;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.data.Nomencladora;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.services.NomencladoraService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import jakarta.annotation.security.RolesAllowed;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.charts.model.Navigator;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.H6;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.dom.Element;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@PageTitle("Vivienda")
@Route(value = "vivienda", layout = MainLayout.class)
@RolesAllowed("USER")

public class ViviendaView extends Composite<VerticalLayout> {
    private final NomencladoraService nomencladoraService; //inyeccion de dependencia
    private final FichaService fichaService;
    private Span ventana;
    
    @Autowired
    public ViviendaView(NomencladoraService nomencladoraS,FichaService fichaS) {
        nomencladoraService = nomencladoraS;
        fichaService=fichaS;


        
        Integer fichaId;
        Boolean fichaEditable;
     try{        
            fichaId= (int) VaadinSession.getCurrent().getAttribute("fichaId");
            //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
            fichaEditable = (boolean) VaadinSession.getCurrent().getAttribute("editable");
            //buscar datos asociados a esta entidad mediante su servicio
            } catch (Exception e ){
                fichaId=0;
                fichaEditable=false;
                ventana = new Span(); //aviso de si no tiene ficha
                ventana.setVisible(false);
                ConfirmDialog dialog = new ConfirmDialog(); //ventana de dialogo
                dialog.setHeader("No existe una ficha asociada a la sesión");
                dialog.setText(
                "Asegúrate de elegir una en la pestaña de ''Fichas''");
                RouterLink link = new RouterLink("Ir a Fichas", FichasView.class); //se crea el link a fichas
        
                dialog.setConfirmText("Ir a ficha");
                dialog.addConfirmListener(event -> {
                   // setStatus("Saved");
                    UI.getCurrent().navigate(FichasView.class); //se agrega al boton "ir a ficha" el link creado
                });
                dialog.open(); //se agrega a la vista la ventana 
            }


        
        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        // Crear layout horizontal para mostrar el número de ficha
        HorizontalLayout layoutRow = new HorizontalLayout();
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        field.setEnabled(false);
        field.setValue(String.valueOf(fichaId));
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel(".");
        field.setWidth("min-content");
        field.setHeight("30px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        // Crear ComboBox para Tipo de Vivienda
        ComboBox<String> comboBoxTipovivienda = new ComboBox<>("Tipo Vivienda");
        setComboBoxTipovivienda(comboBoxTipovivienda);

        // Crear ComboBox para Condicion de la Vivienda
        ComboBox<String> comboBoxCondicionVivienda = new ComboBox<>("Condicion vivienda");
        setComboBoxCondicionVivienda(comboBoxCondicionVivienda);

        // Crear ComboBox para Condicion del Baño
        ComboBox<String> comboBoxCondicionBaño = new ComboBox<>("Condicion Baño");
        setComboBoxCondicionBaño(comboBoxCondicionBaño);

        // Crear ComboBox para Zona de la Vivienda
        ComboBox<String> comboBoxZonaVivienda = new ComboBox<>("Zona Vivienda");
        setComboBoxZonaVivienda(comboBoxZonaVivienda);

        // Crear ComboBox para Zona de la Vivienda
        ComboBox<String> comboBoxGas = new ComboBox<>("Gas");
        setComboBoxGas(comboBoxGas);

        // Crear ComboBox para Tipo de Agua
        ComboBox<String> comboBoxAgua = new ComboBox<>("Agua");
        setComboBoxAgua(comboBoxAgua);

        ComboBox<String> comboBoxLuz = new ComboBox<>("Luz");
        setComboBoxLuz(comboBoxLuz);

        // TextField para la opción "Otro" en ComboBox de Agua
        TextField otroTextField = new TextField("Otro");
        otroTextField.setVisible(false); // Ocultar por defecto

        MultiFileMemoryBuffer archivo = new MultiFileMemoryBuffer();
        Upload upload = new Upload(archivo);
        
        upload.setUploadButton(new Button("Subir Archivo"));
        //js para que cambie el label del drop
        upload.getElement().executeJs("setTimeout(() => {" +
        "const upload = document.querySelector('vaadin-upload');" +
        "if (upload) {" +
        "   const dropArea = upload.shadowRoot.querySelector('[part=drop-label]');" +
        "   if (dropArea) {" +
        "       dropArea.textContent = 'Soltar Archivo';" +
        "   }" +
        "}" +
        "}, 0);");
    

        Button  buttonPrimary = new Button("Primary");
        buttonPrimary.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buttonPrimary.setText("Actualizar Datos");

        // Listener para mostrar el TextField cuando se seleccione "Otro" en ComboBox de Agua
        comboBoxAgua.addValueChangeListener(event -> {
            if ("Otro".equals(event.getValue())) {
                otroTextField.setVisible(true);
            } else {
                otroTextField.setVisible(false);
            }
        });

        //accion de la subida del archivo va aca
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            InputStream inputStream = archivo.getInputStream(fileName);

            // Do something with the file data
            // processFile(inputStream, fileName);
        });


        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.CENTER);
        // Crear FormLayout para organizar los campos del formulario
        FormLayout formLayout = new FormLayout();
        formLayout.add(comboBoxTipovivienda, comboBoxCondicionVivienda, comboBoxCondicionBaño, comboBoxZonaVivienda, comboBoxAgua, otroTextField,comboBoxGas
        ,comboBoxLuz,upload);
        formLayout.setResponsiveSteps(
                // Use one column by default
                new ResponsiveStep("0", 1),
                // Use two columns, if the layout's width exceeds 320px
                new ResponsiveStep("320px", 2),
                // Use three columns, if the layout's width exceeds 500px
                new ResponsiveStep("500px", 3));

        // Crear SplitLayout para dividir el formulario
        SplitLayout splitLayout = new SplitLayout(formLayout, new Div());
        getContent().add(splitLayout,buttonPrimary);

    }

    // Métodos para establecer las opciones de los ComboBox
    private void setComboBoxTipovivienda(ComboBox<String> comboBox) {
        /*List<String> opciones = new ArrayList<>();
        opciones.add("Propia");
        opciones.add("Trabajo Formal");
        opciones.add("Trabajo Independiente");
        opciones.add("Cooperativa de trabajo");
        comboBox.setItems(opciones);*/
       
        List<Nomencladora> nomencladoras = nomencladoraService.obtenerPorTipo("TIPO_VIVIENDA");
        ArrayList<String> nombres = new ArrayList<String>();
        for (Nomencladora nomencladora : nomencladoras) {
            nombres.add(nomencladora.getDescripcion());
        }
        comboBox.setItems(nombres); 
    }

    private void setComboBoxCondicionBaño(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Propia");
        opciones.add("Trabajo Formal");
        opciones.add("Trabajo Independiente");
        opciones.add("Cooperativa de trabajo");
        comboBox.setItems(opciones);
    }

    private void setComboBoxCondicionVivienda(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Propia");
        opciones.add("Trabajo Formal");
        opciones.add("Trabajo Independiente");
        opciones.add("Cooperativa de trabajo");
        comboBox.setItems(opciones);
    }

    private void setComboBoxZonaVivienda(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("RURAL");
        opciones.add("URBANA");
        opciones.add("BARRIO PERIFERICO");
        comboBox.setItems(opciones);
    }

    private void setComboBoxAgua(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("CORRIENTE DE RED O TANQUE");
        opciones.add("CANILLA PUBLICA");
        opciones.add("AGUA DE VECINOS/AS/ES");
        opciones.add("Otro:"); // Agregar opción "Otro"
        comboBox.setItems(opciones);
    }

    private void setComboBoxGas(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("DE RED");
        opciones.add("GARRAFA");
        opciones.add("GARRAFA SOCIAL");
        comboBox.setItems(opciones);
    }

    private void setComboBoxLuz(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("SIN ENERGIA ELECTRICA");
        opciones.add("PROVISTA POR VECINOS/AS/ES");
        opciones.add("USUARIO/A/E DE LA EPE");
        comboBox.setItems(opciones);
    }

    private void setStatus(String value) {
        ventana.setText("Status: " + value);
        ventana.setVisible(true);
    }


}
