package ar.gov.santafe.miydh.smgyd.views.datospersonales;

import ar.gov.santafe.miydh.smgyd.views.MainLayout;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.theme.lumo.LumoUtility.Padding;
import jakarta.annotation.security.RolesAllowed;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@PageTitle("Datos Personales")
@Route(value = "datos-personales", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class DatosPersonalesView extends Composite<VerticalLayout> {

    public DatosPersonalesView() {
        

        HorizontalLayout layoutRow = new HorizontalLayout();
        layoutRow.setAlignItems(FlexComponent.Alignment.CENTER);
        H5 h5 = new H5();
        h5.setText("Ficha número:");
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        TextField field = new TextField();
        field.setEnabled(false);
        field.setLabel("Ficha número");
        layoutRow.setWidthFull();
        layoutRow.setHeight("min-content");
        layoutRow.setAlignItems(Alignment.CENTER);
        layoutRow.setJustifyContentMode(JustifyContentMode.END);
        layoutRow.setAlignSelf(FlexComponent.Alignment.END, h5);
        h5.setWidth("max-content");
        field.setLabel("");
        field.setWidth("min-content");
        field.setHeight("30px");
        layoutRow.add(h5, field);
        getContent().add(layoutRow);

        //formulario
        FormLayout formLayout = new FormLayout();
        getContent().setWidth("80%");
        getContent().getStyle().set("flex-grow", "1");
        getContent().setAlignItems(Alignment.CENTER);
        
        TextField nombreT = new TextField("Nombre");
        TextField apellidoT = new TextField("Apellido");
        DatePicker fechaNacT = new DatePicker("Fecha de nacimiento");
        TextField cuilT = new TextField("CUIL");
        NumberField dniT = new NumberField();
        dniT.setLabel("DNI");
        EmailField correoET = new EmailField("Correo Electrónico");

        ComboBox<String> comboBoxGenero = new ComboBox<>("Género"); //hacer la opcion de otro
        setComboBoxGenero(comboBoxGenero);
        TextField otroGeneroT = new TextField("");
        otroGeneroT.setVisible(false);

        ComboBox<String> comboBoxOrientacion = new ComboBox<>("Orientación sexual");//hacer la opcion de otro
        setOrientacion(comboBoxOrientacion);
        TextField otroOrientacionSexT = new TextField("");
        otroOrientacionSexT.setVisible(false);
        
        ToggleButton cambioRegistral = new ToggleButton();
        cambioRegistral.setLabel("Cambio registral?");
        ComboBox<String> comboBoxEstadocivil = new ComboBox<>("Estado civil");

        ComboBox<String> comboBoxLocalidadDoc = new ComboBox<>("Localidad documento"); //localidad solo
        TextField calleLegalT = new TextField("Calle del documento");
        NumberField alturaLegalT = new NumberField();
        alturaLegalT.setLabel("Altura");
        TextField departamentoLegalT = new TextField("Departamento/interno documento");

        ComboBox<String> comboBoxLocalidadReal = new ComboBox<>("Localidad real"); //es el de residencia
        TextField calleResidenciaT = new TextField("Calle real");
        NumberField alturaResidenciaT = new NumberField();
        alturaResidenciaT.setLabel("Altura real");
        TextField departamentoRealT = new TextField("Departamento/interno real");

        NumberField codigoAreaT = new NumberField();
        codigoAreaT.setLabel("Código de Area");
        codigoAreaT.setHelperText("sin 0");
        NumberField telefonoT = new NumberField();
        telefonoT.setLabel("Teléfono");
        
        NumberField codigoAreaAlT = new NumberField();
        codigoAreaAlT.setLabel("Código de Area - alternativo");
        codigoAreaAlT.setHelperText("sin 0");
        NumberField telefonoAlT = new NumberField();
        telefonoAlT.setLabel("Teléfono - alternativo");

        NumberField edadContacto = new NumberField();
        edadContacto.setLabel("Edad en el primer contacto");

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

        // Listener para mostrar el TextField cuando se seleccione "Otro"
        comboBoxOrientacion.addValueChangeListener(event -> {
            if ("Otro".equals(event.getValue())) {
                otroOrientacionSexT.setVisible(true);
            } else {
                otroOrientacionSexT.setVisible(false);
            }
        });

        comboBoxGenero.addValueChangeListener(event -> {
            if ("Otro".equals(event.getValue())) {
                otroGeneroT.setVisible(true);
            } else {
                otroGeneroT.setVisible(false);
            }
        });
        
        //accion de la subida del archivo va aca
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            InputStream inputStream = archivo.getInputStream(fileName);

            // Do something with the file data
            // processFile(inputStream, fileName);
        });
        
        //centro los elementos
        getContent().setAlignItems(Alignment.CENTER);
        formLayout.add(apellidoT,nombreT,fechaNacT,cuilT,dniT,correoET,comboBoxGenero,otroGeneroT,comboBoxOrientacion,otroOrientacionSexT, cambioRegistral,
        comboBoxEstadocivil,comboBoxLocalidadDoc,calleLegalT,alturaLegalT,departamentoLegalT,comboBoxLocalidadReal,
        calleResidenciaT,alturaResidenciaT,departamentoRealT,codigoAreaT,telefonoT,codigoAreaAlT,telefonoAlT,edadContacto,upload);
        formLayout.setResponsiveSteps(
                // Use one column by default
                new ResponsiveStep("0", 1),
                // Use two columns, if the layout's width exceeds 320px
                new ResponsiveStep("320px", 2),
                // Use three columns, if the layout's width exceeds 500px
                new ResponsiveStep("300px", 3));

        SplitLayout splitLayout = new SplitLayout(formLayout, new Div());
        getContent().add(splitLayout,buttonPrimary);
    }

    record SampleItem(String value, String label, Boolean disabled) {
    }

    private void setComboBoxGenero(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Travesti");
        opciones.add("Mujer trans");
        opciones.add("Varón trans");
        opciones.add("No binarie");
        opciones.add("Género fluido");
        opciones.add("Otro:");
        comboBox.setItems(opciones);
    }

    private void setOrientacion(ComboBox<String> comboBox) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Bixesual");
        opciones.add("Heterosexual");
        opciones.add("Lesbiana");
        opciones.add("Varon gay");
        opciones.add("Otro:");
        comboBox.setItems(opciones);
    }
}
