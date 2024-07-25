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
    private MenuItem selectedMenuItem = null; // Para llevar el control del ítem seleccionado

    /**
     * A simple navigation item component, based on RouterLink element.
     */
    public static class MenuItemInfo extends RouterLink {
        private final Class<? extends Component> view;

        public MenuItemInfo(String menuTitle, Component icon, Class<? extends Component> view) {
            this.view = view;
            setRoute(view);
            addClassNames(Display.FLEX, Gap.XSMALL, Height.MEDIUM, AlignItems.CENTER, Padding.Horizontal.SMALL, TextColor.BODY);

            Span text = new Span(menuTitle);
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

    private void applyStyles(MenuItem menuItem, String color) {
        menuItem.getElement().getStyle().set("color", color);

        menuItem.addClickListener(e -> {
            menuItem.getElement().getStyle().set("box-shadow", "0 4px 8px rgba(0, 0, 0, 0.3)");

            UI.getCurrent().getPage().executeJs(
                "setTimeout(() => { this.style.boxShadow = 'none'; }, 200);"
            );
        });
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

        MenuBar menuBar = new MenuBar();
        menuBar.addThemeVariants(MenuBarVariant.LUMO_ICON);

        // Agregar ítems al menú y aplicar estilo
        createAndAddMenuItem(menuBar, VaadinIcon.FILE_TEXT, "Ficha", FichasView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.USER, "Datos Personales", DatosPersonalesView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.CLIPBOARD_PULSE, "Salud", SaludView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.HOME, "Vivienda", ViviendaView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.PIGGY_BANK, "Beneficios", BeneficiosView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.OPEN_BOOK, "Educación", EducaciónView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.PAINT_ROLL, "Trabajo", TrabajoView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.USER_HEART, "Red Afectiva", RedAfectivaView.class);
        createAndAddMenuItem(menuBar, VaadinIcon.WARNING, "Situaciones", SituacionView.class);

        MenuItem reportes = createIconItem(menuBar, VaadinIcon.USER_CARD, "Reportes", null);
        reportes.getElement().getStyle().set("color", "#3d0057");  // Cambia el color del texto
        
        SubMenu reporteSubMenu = reportes.getSubMenu();
        reporteSubMenu.addItem(new RouterLink("Reporte de Fichas", ReportesView.class));
        reporteSubMenu.addItem(new RouterLink("Reporte de Situaciones", ReporteSituacionView.class));
        reporteSubMenu.getItems().forEach(item -> {
            item.getElement().getStyle().set("color", "#3d0057");  // Cambia el color del texto en los subelementos
        });

        MenuItem administracion = createIconItem(menuBar, VaadinIcon.TOOLS, "Administración", null);
        administracion.getElement().getStyle().set("color", "#3d0057");  // Cambia el color del texto

        SubMenu administracionSubMenu = administracion.getSubMenu();
        administracionSubMenu.addItem(new RouterLink("Nomencladora", AdministracionView.class));
        administracionSubMenu.addItem(new RouterLink("Equipos", EquipoView.class));
        administracionSubMenu.getItems().forEach(item -> {
            item.getElement().getStyle().set("color", "#3d0057");  // Cambia el color del texto en los subelementos
        });

        header.add(layout, menuBar);
        return header;
    }

    private void updateMenuSelection(String viewName) {
        if (selectedMenuItem != null) {
            selectedMenuItem.getElement().getStyle().remove("background-color");
            selectedMenuItem.getElement().getStyle().set("color", "#3d0057");  // Cambia el color del texto a gris oscuro para no seleccionado
        }

        if (viewName.equals("reportes")) {
            selectedMenuItem = getMenuItemById("reportes");
        } else if (viewName.equals("administracion")) {
            selectedMenuItem = getMenuItemById("administracion");
        }

        if (selectedMenuItem != null) {
            selectedMenuItem.getElement().getStyle().set("background-color", "#3d0057");  // Cambia el color de fondo
            selectedMenuItem.getElement().getStyle().set("color", "white");  // Cambia el color del texto a blanco para seleccionado
        }
    }

    private MenuItem getMenuItemById(String id) {
        // Implementa este método para obtener el MenuItem por su id
        return null;
    }

    private void createAndAddSubMenuItem(SubMenu subMenu, String label, Class<? extends Component> view) {
        MenuItem item = createIconItem(subMenu, null, label, null);
        if (item != null) {
            item.addClickListener(e -> {
                if (selectedMenuItem != null) {
                    selectedMenuItem.getElement().getStyle().remove("box-shadow");
                }
                item.getElement().getStyle().set("box-shadow", "0 4px 8px rgba(0, 0, 0, 0.3)");
                selectedMenuItem = item;
                UI.getCurrent().navigate(view);
            });
            applyStyles(item, "#3d0057"); // Color violeta
        }
    }

    private void createAndAddMenuItem(MenuBar menuBar, VaadinIcon iconName, String label, Class<? extends Component> view) {
        MenuItem item = createIconItem(menuBar, iconName, label, null);
        if (item != null) {
            item.addClickListener(e -> {
                if (selectedMenuItem != null) {
                    selectedMenuItem.getElement().getStyle().remove("box-shadow");
                }
                item.getElement().getStyle().set("box-shadow", "0 4px 8px rgba(0, 0, 0, 0.3)");
                selectedMenuItem = item;
                UI.getCurrent().navigate(view);
            });
            applyStyles(item, "#3d0057"); // Color violeta
        }
    }

    private MenuItem createIconItem(HasMenuItems menu, VaadinIcon iconName, String label, String ariaLabel) {
        Icon icon = new Icon(iconName);
        MenuItem item = menu.addItem(icon, (e) -> {});
        if (ariaLabel != null) {
            item.setAriaLabel(ariaLabel);
        }
        if (label != null) {
            item.add(new Text(label));
        }
        return item;
    }
}