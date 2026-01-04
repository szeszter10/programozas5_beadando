package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "owner/sitter-profile", layout = MainLayout.class)
@RolesAllowed("OWNER")
@PageTitle("Sitter adatlap")
 public class SitterProfileView extends VerticalLayout {

    public SitterProfileView() {

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        SitterDTO s = (SitterDTO) UI.getCurrent()
                .getSession()
                .getAttribute("selectedSitter");

        if (s == null) {
            Notification.show("Nincs kiválasztott sitter.");
            UI.getCurrent().navigate(SitterListView.class);
            return;
        }

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 name = new H2(s.getFullName());

        Span city = new Span("📍 Város: " + safe(s.getCity()));
        Span address = new Span("🏠 Cím: " + safe(s.getAddress()));

        VerticalLayout header = new VerticalLayout(name, city, address);
        header.setPadding(false);
        header.setSpacing(false);

        Div contact = new Div();
        contact.add(
                infoRow("📞 Telefon", s.getPhone()),
                infoRow("✉️ Email", s.getEmail())
        );
        contact.addClassName("ds-info-block");

        Div details = new Div();
        details.add(
                infoRow("💰 Ár / 30 perc", s.getPricePerHalfHour() + " Ft"),
                infoRow("✅ Jóváhagyva", Boolean.TRUE.equals(s.getApproved()) ? "Igen" : "Nem")
        );
        details.addClassName("ds-info-block");

        Div bio = new Div();
        bio.add(
                new Span("📝 Bemutatkozás"),
                new Div(new Span(safe(s.getBio())))
        );
        bio.addClassName("ds-bio-block");

        Button slots = new Button("Időpontok megtekintése",
                e -> UI.getCurrent().navigate("owner/sitters/" + s.getId() + "/slots"));

        HorizontalLayout actions = new HorizontalLayout(slots);

        card.add(header, contact, details, bio, actions);
        add(card);
    }

    private Div infoRow(String label, Object value) {
        Div row = new Div();
        row.add(
                new Span(label + ": "),
                new Span(value == null ? "—" : value.toString())
        );
        row.addClassName("ds-info-row");
        return row;
    }

    private String safe(Object o) {
        return o == null || o.toString().isBlank() ? "—" : o.toString();
    }
}
