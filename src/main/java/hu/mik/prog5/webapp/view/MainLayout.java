package hu.mik.prog5.webapp.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;
import hu.mik.prog5.webapp.view.admin.AdminRevenueView;
import hu.mik.prog5.webapp.view.admin.AdminSitterView;
import hu.mik.prog5.webapp.view.owner.BookingsView;
import hu.mik.prog5.webapp.view.owner.MyDogsView;
import hu.mik.prog5.webapp.view.owner.OwnerProfileView;
import hu.mik.prog5.webapp.view.owner.SitterListView;
import hu.mik.prog5.webapp.view.sitter.MySitterProfileView;
import hu.mik.prog5.webapp.view.sitter.SitterAvailabilityView;
import hu.mik.prog5.webapp.view.sitter.SitterBookingsView;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public class MainLayout extends AppLayout {

    public MainLayout() {
        addToNavbar(buildHeader());
    }

    private Component buildHeader() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "Felhasználó";

        Set<String> roles = (auth == null || auth.getAuthorities() == null)
                ? Collections.emptySet()
                : auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .collect(Collectors.toSet());

        Image logo = new Image("/images/logo.png", "DogSitter");
        logo.addClassName("ds-logo");

        Span hello = new Span("Üdvözöllek, " + username + "!");
        hello.addClassName("ds-hello");

        HorizontalLayout left = new HorizontalLayout(logo, hello);
        left.addClassName("ds-header-left");
        left.setAlignItems(HorizontalLayout.Alignment.CENTER);

        HorizontalLayout menu = new HorizontalLayout();
        menu.addClassName("ds-menu");

        menu.add(new RouterLink("Kezdőlap", HomeView.class));

        if (roles.contains("OWNER")) {
            menu.add(new RouterLink("Adatlapom", OwnerProfileView.class));
            menu.add(new RouterLink("Kutyáim", MyDogsView.class));
            menu.add(new RouterLink("Sitterek", SitterListView.class));
            menu.add(new RouterLink("Foglalásaim", BookingsView.class));
        }

        if (roles.contains("SITTER")) {
            menu.add(new RouterLink("Adatlapom", MySitterProfileView.class));
            menu.add(new RouterLink("Időpontjaim", SitterAvailabilityView.class));
            menu.add(new RouterLink("Bejövő foglalások", SitterBookingsView.class));
        }

        if (roles.contains("ADMIN")) {
            menu.add(new RouterLink("Összesített sitter bevétel", AdminRevenueView.class));
            menu.add(new RouterLink("Sitter jóváhagyás", AdminSitterView.class));
        }

        Button logoutBtn = new Button("Kijelentkezés");
        logoutBtn.addClassName("ds-logout");

        Html logoutForm = new Html("<form id='logoutForm' method='post' action='/logout'></form>");

        logoutBtn.addClickListener(e ->
                logoutBtn.getUI().ifPresent(ui ->
                        ui.getPage().executeJs("document.getElementById('logoutForm').submit();")
                )
        );

        Div spacer = new Div();
        spacer.getStyle().set("flex-grow", "1");

        HorizontalLayout header = new HorizontalLayout(left, spacer, menu, logoutBtn, logoutForm);
        header.addClassName("ds-header");
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);

        return header;
    }
}
