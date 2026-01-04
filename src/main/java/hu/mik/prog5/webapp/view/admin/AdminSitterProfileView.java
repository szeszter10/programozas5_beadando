package hu.mik.prog5.webapp.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.service.AdminSitterService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "admin/sitters/:id", layout = MainLayout.class)
@PageTitle("Admin – Sitter adatlap")
@RolesAllowed("ADMIN")
public class AdminSitterProfileView extends VerticalLayout implements BeforeEnterObserver {

    private final AdminSitterService adminSitterService;

    public AdminSitterProfileView(AdminSitterService adminSitterService) {
        this.adminSitterService = adminSitterService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().get("id")
                .map(Long::valueOf)
                .orElse(null);

        if (id == null) {
            event.forwardTo("admin/sitters");
            return;
        }

        removeAll();

        try {
            SitterDTO s = adminSitterService.loadSitter(id);

            Div card = new Div();
            card.addClassName("ds-card");
            card.setWidthFull();

            card.add(
                    new H2(safe(s.getFullName())),
                    new Div() {{
                        getStyle().set("height", "16px");
                    }},
                    row("Felhasználónév", safe(s.getUsername())),
                    row("Név", safe(s.getFullName())),
                    row("Város", safe(s.getCity())),
                    row("Cím", safe(s.getAddress())),
                    row("Telefon", safe(s.getPhone())),
                    row("Email", safe(s.getEmail())),
                    row("Ár / 30p", s.getPricePerHalfHour() == null ? "—" : s.getPricePerHalfHour() + " Ft"),
                    row("Approved", Boolean.TRUE.equals(s.getApproved()) ? "IGEN" : "NEM"),
                    row("Bio", safe(s.getBio())),
                    new Div() {{
                        getStyle().set("height", "16px");
                    }}
            );

            Button back = new Button("Vissza", e -> getUI().ifPresent(ui -> ui.navigate("admin/sitters")));
            card.add(new Div(back));

            add(card);

        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
            event.forwardTo("admin/sitters");
        }
    }

    private Div row(String label, String value) {
        Div d = new Div();
        Span l = new Span(label + ": ");
        l.getStyle().set("font-weight", "700");
        d.add(l, new Span(value));
        return d;
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "—" : s;
    }
}
