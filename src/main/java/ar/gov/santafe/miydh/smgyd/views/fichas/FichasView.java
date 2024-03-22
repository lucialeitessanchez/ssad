package ar.gov.santafe.miydh.smgyd.views.fichas;

import ar.gov.santafe.miydh.smgyd.data.Ficha;
import ar.gov.santafe.miydh.smgyd.services.FichaService;
import ar.gov.santafe.miydh.smgyd.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@PageTitle("Fichas")
@Route(value = "fichas", layout = MainLayout.class)
@RolesAllowed("USER")
@Uses(Icon.class)
public class FichasView extends Composite<VerticalLayout> {
    @Autowired
    private FichaService fs;
    private final RadioButtonGroup tipoBusquedaRBG;
    private final Button buscarButton, crearNuevaButton;
    private final TextField textoBusquedaField;
    public FichasView() {
        
        HorizontalLayout horiz1=new HorizontalLayout();
        HorizontalLayout horiz2=new HorizontalLayout();
        VerticalLayout nuevaFichaVerticalLayout=new VerticalLayout();
        tipoBusquedaRBG=new RadioButtonGroup<String>("Tipo de búsqueda");
        tipoBusquedaRBG.setItems(List.of("Documento","Apellidos","ID de ficha"));
        tipoBusquedaRBG.setValue("Documento");
        tipoBusquedaRBG.setWidth("1000px");
        Grid<Ficha> gridFichas = new Grid<>();
        crearNuevaButton=new Button("Crear nueva ficha");
        crearNuevaButton.addClickListener(e ->{//si lo mostaba lo oculta y viceversa. siempre oculta la grilla, para que quede ordenada la interfaz
            nuevaFichaVerticalLayout.setVisible(!nuevaFichaVerticalLayout.isVisible());
            gridFichas.setVisible(false);
        });

        horiz1.add(tipoBusquedaRBG,crearNuevaButton);
        textoBusquedaField=new TextField();
        buscarButton=new Button("Buscar");
        horiz2.add(textoBusquedaField,buscarButton);


        //busqueda de fichas preexistentes
        gridFichas.addColumn(Ficha::getFichaId).setHeader("ID");
        gridFichas.addColumn(ficha -> ficha.getPersonaPersona().getNrodoc()).setHeader("DNI");
        gridFichas.addComponentColumn(ficha -> {
            Button selectButton = new Button("Seleccionar");
            selectButton.addClickListener(e -> {
                // Ficha seleccionada
                Integer fichaId = ficha.getFichaId();
                VaadinSession.getCurrent().setAttribute("fichaId", fichaId);

                //LLAMAR A SERVICIO DE EQUIPOS PARA VER QUE PERMISOS TIENE
                Boolean editable = true;
                VaadinSession.getCurrent().setAttribute("editable", editable);

                

            });
            return selectButton;
        }).setHeader(" ");
        gridFichas.setVisible(false);//se oculta hasta que se efectue búsqueda

        buscarButton.addClickListener(e ->{
            nuevaFichaVerticalLayout.setVisible(false);//oculta el del crear
            List<Ficha> fichasObtenidas;
            if(tipoBusquedaRBG.getValue().equals("Documento")){// buscar por documento
                fichasObtenidas= fs.buscarPorDNI(textoBusquedaField.getValue());
                if(fichasObtenidas.size()<=0){//no se encontraron
                    gridFichas.setVisible(false);//se vuelve a ocultar la grilla
                    Notification.show("No se encontraron fichas.");
                }else{
                    gridFichas.setVisible(true);
                    gridFichas.setItems(fichasObtenidas);
                }
            } else if (tipoBusquedaRBG.getValue().equals("Apellido")){//por ID de ficha
                Notification.show("Funcionalidad aún no implementada, pendiente a creacion personas");
            } else {//por id de ficha
                int idFichaBuscar;
                try{
                    idFichaBuscar=Integer.parseInt(textoBusquedaField.getValue());
                } catch (Exception f){
                    Notification.show("Los ID de ficha solo pueden ser números");
                    idFichaBuscar=0;
                }
                fichasObtenidas= fs.buscarPorId(idFichaBuscar);
                if(fichasObtenidas.size()<=0){//no se encontraron
                    gridFichas.setVisible(false);//se vuelve a ocultar la grilla
                    Notification.show("No se encontraron fichas.");
                }else{
                    gridFichas.setVisible(true);
                    gridFichas.setItems(fichasObtenidas);
                }
            }
        });

        //creación de nueva ficha
        TextField dniTextField=new TextField("DNI persona");
        dniTextField.setValue("");
        Button crearFichaButton=new Button("Crear");
        crearFichaButton.addClickListener(e ->{
            //llamar al servicio donde se validara cada uno de los campos. y desarmar los errores en notificaciones como se muestra a cont. si todo ok llamar a crear
            
            if(dniTextField.getValue().equals("")){
                Notification.show("Debe ingresar un DNI de persona");
            }else {
                fs.crearFicha(dniTextField.getValue());
            }
        });

        nuevaFichaVerticalLayout.add(dniTextField,crearFichaButton);
        nuevaFichaVerticalLayout.setVisible(false);
        getContent().add(horiz1,horiz2,gridFichas,nuevaFichaVerticalLayout);

        
    }
}
