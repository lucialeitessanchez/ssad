package ar.gov.santafe.miydh.smgyd.views.login;

import ar.gov.santafe.miydh.smgyd.security.AuthenticatedUser;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;

import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.login.LoginOverlay;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.internal.RouteUtil;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
@PageTitle("Login")
@Route(value = "login")
public class LoginView extends LoginOverlay implements BeforeEnterObserver {

    private final AuthenticatedUser authenticatedUser;

    public LoginView(AuthenticatedUser authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
        setAction(RouteUtil.getRoutePath(VaadinService.getCurrent().getContext(), getClass()));

        LoginI18n i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Ingrese sus datos");
        i18n.getForm().setUsername("Identificación");
        i18n.getForm().setPassword("Contraseña");
        i18n.getForm().setSubmit("Ingresar");
        i18n.setHeader(new LoginI18n.Header());
        i18n.getHeader().setTitle("SSAD - Sistema de Seguimiento y Atención a Diversidades");
        i18n.getHeader().setDescription("Log utilizando user/user o admin/admin");
        i18n.setAdditionalInformation(null);
        setI18n(i18n);

        setForgotPasswordButtonVisible(false);
        setOpened(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authenticatedUser.get().isPresent()) {
            // Already logged in
            setOpened(false);
            event.forwardTo(FichasView.class);
        }

        setError(event.getLocation().getQueryParameters().getParameters().containsKey("error"));
    }
}
