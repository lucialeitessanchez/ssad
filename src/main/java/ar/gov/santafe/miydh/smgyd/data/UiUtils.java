package ar.gov.santafe.miydh.smgyd.data;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;


    public class UiUtils {

    public static void setReadOnlyRecursively(Component component) {
        if (component instanceof HasValue<?, ?> field) {
            field.setReadOnly(true);
        } else if (component instanceof Button boton) {
            boton.setEnabled(false);
        } else if (component instanceof HasComponents container) {
            ((Component) container).getChildren().forEach(UiUtils::setReadOnlyRecursively);
        }
    }
}


