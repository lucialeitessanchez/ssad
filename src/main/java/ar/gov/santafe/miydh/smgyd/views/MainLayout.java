package ar.gov.santafe.miydh.smgyd.views;

import ar.gov.santafe.miydh.smgyd.data.Salud;
import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.security.AuthenticatedUser;
import ar.gov.santafe.miydh.smgyd.views.administracion.AdministracionView;
import ar.gov.santafe.miydh.smgyd.views.beneficios.BeneficiosView;
import ar.gov.santafe.miydh.smgyd.views.datospersonales.DatosPersonalesView;
import ar.gov.santafe.miydh.smgyd.views.educación.EducaciónView;
import ar.gov.santafe.miydh.smgyd.views.fichas.FichasView;
import ar.gov.santafe.miydh.smgyd.views.intervenir.IntervenirView;
import ar.gov.santafe.miydh.smgyd.views.redafectiva.RedAfectivaView;
import ar.gov.santafe.miydh.smgyd.views.reportes.ReportesView;
import ar.gov.santafe.miydh.smgyd.views.reportes.ReporteSituacionView;

import ar.gov.santafe.miydh.smgyd.views.salud.SaludView;
import ar.gov.santafe.miydh.smgyd.views.situacion.SituacionView;
import ar.gov.santafe.miydh.smgyd.views.trabajo.TrabajoView;
import ar.gov.santafe.miydh.smgyd.views.vivienda.ViviendaView;
import ar.gov.santafe.miydh.smgyd.views.equipo.EquipoView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.HasMenuItems;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AccessAnnotationChecker;
import com.vaadin.flow.theme.lumo.LumoUtility.AlignItems;
import com.vaadin.flow.theme.lumo.LumoUtility.BoxSizing;
import com.vaadin.flow.theme.lumo.LumoUtility.Display;
import com.vaadin.flow.theme.lumo.LumoUtility.FlexDirection;
import com.vaadin.flow.theme.lumo.LumoUtility.FontSize;
import com.vaadin.flow.theme.lumo.LumoUtility.FontWeight;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import com.vaadin.flow.theme.lumo.LumoUtility.Height;
import com.vaadin.flow.theme.lumo.LumoUtility.ListStyleType;
import com.vaadin.flow.theme.lumo.LumoUtility.Margin;
import com.vaadin.flow.theme.lumo.LumoUtility.Padding;
import com.vaadin.flow.theme.lumo.LumoUtility.TextColor;
import com.vaadin.flow.theme.lumo.LumoUtility.Whitespace;
import com.vaadin.flow.theme.lumo.LumoUtility.Width;
import com.vaadin.flow.theme.lumo.LumoUtility.Overflow;
import java.util.Optional;

import javax.swing.border.LineBorder;

import org.vaadin.lineawesome.LineAwesomeIcon;

/**
 * The main view is a top-level placeholder for other views.
 */
public class MainLayout extends AppLayout {

    /**
     * A simple navigation item component, based on RouterLink element.
     */
    public static class MenuItemInfo extends RouterLink {

        private final Class<? extends Component> view;

        public MenuItemInfo(String menuTitle, Component icon, Class<? extends Component> view) {
            this.view = view;
            setRoute(view);
            // Use Lumo classnames for various styling
            addClassNames(Display.FLEX, Gap.XSMALL, Height.MEDIUM, AlignItems.CENTER, Padding.Horizontal.SMALL,
                    TextColor.BODY);

            Span text = new Span(menuTitle);
            // Use Lumo classnames for various styling
            text.addClassNames(FontWeight.MEDIUM, FontSize.MEDIUM, Whitespace.NOWRAP);

            if (icon != null) {
                add(icon);
            }
            add(text);
            
        }

        public Class<? extends Component> getView() {
            return view;
        }
    }

    private final AuthenticatedUser authenticatedUser;
    private final AccessAnnotationChecker accessChecker;

    public MainLayout(AuthenticatedUser authenticatedUser, AccessAnnotationChecker accessChecker) {
        this.authenticatedUser = authenticatedUser;
        this.accessChecker = accessChecker;

        addToNavbar(createHeaderContent());
        setDrawerOpened(false);
    }

    private Component createHeaderContent() {
        Header header = new Header();
        header.addClassNames(BoxSizing.BORDER, Display.FLEX, FlexDirection.COLUMN, Width.FULL);

        Div layout = new Div();
        layout.addClassNames(Display.FLEX, AlignItems.CENTER, Padding.Horizontal.LARGE);

        H1 appName = new H1("SSAD - Sistema de Seguimiento y Atención a Diversidades");
        appName.addClassNames(Margin.Vertical.MEDIUM, Margin.End.AUTO, FontSize.LARGE);
        layout.add(appName);

        Optional<User> maybeUser = authenticatedUser.get();
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();

            Avatar avatar = new Avatar(user.getName());
            avatar.setThemeName("xsmall");
            avatar.getElement().setAttribute("tabindex", "-1");

            MenuBar userMenu = new MenuBar();
            userMenu.setThemeName("tertiary-inline contrast");

            MenuItem userName = userMenu.addItem("");
            Div div = new Div();
            div.add(avatar);
            div.add(user.getName());
            div.add(new Icon("lumo", "dropdown"));
            div.getElement().getStyle().set("display", "flex");
            div.getElement().getStyle().set("align-items", "center");
            div.getElement().getStyle().set("gap", "var(--lumo-space-s)");
            userName.add(div);
            userName.getSubMenu().addItem("Salir", e -> authenticatedUser.logout());

            layout.add(userMenu);
        } else {
            Anchor loginLink = new Anchor("login", "Sign in");
            layout.add(loginLink);
        }

        Nav nav = new Nav();
        nav.addClassNames(Display.FLEX, Overflow.AUTO, Padding.Horizontal.MEDIUM, Padding.Vertical.XSMALL);

        // Wrap the links in a list; improves accessibility
        UnorderedList list = new UnorderedList();
        list.addClassNames(Display.FLEX, Gap.SMALL, ListStyleType.NONE, Margin.NONE, Padding.NONE);
        nav.add(list);

        for (Component menuItem : createMenuItems()) {
            if (menuItem instanceof MenuItemInfo) {
                MenuItemInfo menuItemInfo = (MenuItemInfo) menuItem;
                if (accessChecker.hasAccess(menuItemInfo.getView())) {
                    list.add(menuItemInfo);
                }
            } else {
                list.add(menuItem);
            }
        }

        //header.add(layout, nav);
        MenuBar menuBar = new MenuBar();
            menuBar.addThemeVariants(MenuBarVariant.LUMO_ICON);
            // Creación del ítem "Ficha" y agregar un click listener para navegación
            MenuItem fichaItem = createIconItem(menuBar, VaadinIcon.FILE, "Ficha", null);
            fichaItem.addClickListener(e -> {
                // Navega a la vista "FichaView"
                UI.getCurrent().navigate(FichasView.class);
            });
            MenuItem datosPItem = createIconItem(menuBar, VaadinIcon.USER, "Datos Personales", null);
            datosPItem.addClickListener(e -> {
                // Navega a la vista "FichaView"
                UI.getCurrent().navigate(DatosPersonalesView.class);
            });
            MenuItem saludItem = createIconItem(menuBar, VaadinIcon.HEART, "Salud", null);
            saludItem.addClickListener(e -> {
                // Navega a la vista "FichaView"
                UI.getCurrent().navigate(SaludView.class);
            });
            MenuItem share = createIconItem(menuBar, VaadinIcon.SHARE, "Share",
                    null);
            SubMenu shareSubMenu = share.getSubMenu();
            createIconItem(shareSubMenu, VaadinIcon.SHARE, "By Email", null, true);
            createIconItem(shareSubMenu, VaadinIcon.LINK, "Get link", null, true);
            
            header.add(layout,menuBar);
        return header;

    }

    private Component[] createMenuItems() {

        Icon icon = new Icon(VaadinIcon.CLIPBOARD_TEXT);
        icon.setSize("16px");  // Ajustar el tamaño del icono
        Icon icon2 = new Icon(VaadinIcon.TOOLS);
        icon2.setSize("16px");  // Ajustar el tamaño del icono

        MenuBar administracionMenu = new MenuBar();
        administracionMenu.addThemeVariants(MenuBarVariant.LUMO_ICON);

        administracionMenu.setThemeName("tertiary-inline contrast");
        MenuItem administracionItem = administracionMenu.addItem("Administracion");

        administracionItem.getSubMenu().addItem(new RouterLink("Nomencladora", AdministracionView.class));
        administracionItem.getSubMenu().addItem(new RouterLink("Equipos", EquipoView.class));

        MenuBar reporteMenu = new MenuBar();
        reporteMenu.setThemeName("tertiary-inline contrast");
        MenuItem reporteItem = reporteMenu.addItem("Reportes");

        reporteItem.getSubMenu().addItem(new RouterLink("Reporte de Fichas", ReportesView.class));
        reporteItem.getSubMenu().addItem(new RouterLink("Reporte de Situaciones", ReporteSituacionView.class));

        HorizontalLayout menuLayout = new HorizontalLayout();
    
        menuLayout.addClassName(Gap.MEDIUM);
        menuLayout.setWidth("100%");
        menuLayout.setHeight("min-content");
        menuLayout.setAlignItems(Alignment.CENTER);
        //menuLayout.setJustifyContentMode(JustifyContentMode.END);

        menuLayout.add(icon,reporteMenu,icon2,administracionMenu);
        return new Component[] {
                new MenuItemInfo("Fichas", LineAwesomeIcon.FILE_ALT.create(), FichasView.class),
                new MenuItemInfo("Datos Personales", LineAwesomeIcon.USER.create(), DatosPersonalesView.class),
                new MenuItemInfo("Salud", LineAwesomeIcon.HEARTBEAT_SOLID.create(), SaludView.class),
                new MenuItemInfo("Vivienda", LineAwesomeIcon.HOME_SOLID.create(), ViviendaView.class),
                new MenuItemInfo("Beneficios", LineAwesomeIcon.PIGGY_BANK_SOLID.create(), BeneficiosView.class),
                new MenuItemInfo("Educación", LineAwesomeIcon.SCHOOL_SOLID.create(), EducaciónView.class),
                new MenuItemInfo("Trabajo", LineAwesomeIcon.BRUSH_SOLID.create(), TrabajoView.class),
                new MenuItemInfo("Red Afectiva", LineAwesomeIcon.HAND_HOLDING_HEART_SOLID.create(),
                        RedAfectivaView.class),
                new MenuItemInfo("Situaciones", LineAwesomeIcon.EXCLAMATION_TRIANGLE_SOLID.create(),
                        SituacionView.class),
                icon,
                reporteMenu,
                icon2,
                administracionMenu,
        };
    }
    private MenuItem createIconItem(HasMenuItems menu, VaadinIcon iconName,
            String label, String ariaLabel) {
        return createIconItem(menu, iconName, label, ariaLabel, false);
    }

    private MenuItem createIconItem(HasMenuItems menu, VaadinIcon iconName,
            String label, String ariaLabel, boolean isChild) {
        Icon icon = new Icon(iconName);

        if (isChild) {
            icon.getStyle().set("width", "var(--lumo-icon-size-s)");
            icon.getStyle().set("height", "var(--lumo-icon-size-s)");
            icon.getStyle().set("marginRight", "var(--lumo-space-s)");
        }

        MenuItem item = menu.addItem(icon, e -> {
        });

        if (ariaLabel != null) {
            item.setAriaLabel(ariaLabel);
        }

        if (label != null) {
            item.add(new Text(label));
        }

        return item;
    }

}
