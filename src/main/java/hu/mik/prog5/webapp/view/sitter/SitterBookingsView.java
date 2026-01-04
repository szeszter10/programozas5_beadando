package hu.mik.prog5.webapp.view.sitter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.BookingDTO;
import hu.mik.prog5.webapp.entity.BookingStatus;
import hu.mik.prog5.webapp.entity.Dog;
import hu.mik.prog5.webapp.entity.Owner;
import hu.mik.prog5.webapp.repository.DogRepository;
import hu.mik.prog5.webapp.repository.OwnerRepository;
import hu.mik.prog5.webapp.service.BookingService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Route(value = "sitter/bookings", layout = MainLayout.class)
@PageTitle("Bejövő foglalások")
@RolesAllowed("SITTER")
public class SitterBookingsView extends VerticalLayout {

    private final BookingService bookingService;
    private final OwnerRepository ownerRepository;
    private final DogRepository dogRepository;

    private final Grid<BookingDTO> grid = new Grid<>(BookingDTO.class, false);

    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public SitterBookingsView(BookingService bookingService,
                              OwnerRepository ownerRepository,
                              DogRepository dogRepository) {
        this.bookingService = bookingService;
        this.ownerRepository = ownerRepository;
        this.dogRepository = dogRepository;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Bejövő foglalások");

        Button refreshBtn = new Button("Frissítés", e -> refresh());

        HorizontalLayout header = new HorizontalLayout(title, refreshBtn);
        header.addClassName("ds-header-row");
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(b -> b.getStartTime() == null ? "—" : b.getStartTime().format(dtFmt))
                .setHeader("Időpont").setAutoWidth(true);

        grid.addColumn(b -> resolveOwnerName(b.getOwnerId()))
                .setHeader("Gazdi").setAutoWidth(true);

        grid.addColumn(b -> resolveDogName(b.getDogId()))
                .setHeader("Kutya").setAutoWidth(true);

        grid.addColumn(b -> b.getStatus() == null ? "—" : b.getStatus().name())
                .setHeader("Státusz").setAutoWidth(true);

        grid.addColumn(b -> b.getTotalPrice() == null ? "—" : (b.getTotalPrice() + " Ft"))
                .setHeader("Ár").setAutoWidth(true);

        grid.addComponentColumn(this::buildStatusEditor)
                .setHeader("Státusz váltás").setAutoWidth(true);

        grid.addComponentColumn(b -> {
            Button details = new Button("Részletek");
            details.addClickListener(e -> openDetailsDialog(b));
            return details;
        }).setHeader("Adatok").setAutoWidth(true);

        card.add(header, grid);
        add(card);

        refresh();
    }

    private HorizontalLayout buildStatusEditor(BookingDTO b) {
        ComboBox<BookingStatus> next = new ComboBox<>();
        next.setPlaceholder("Válassz…");
        next.setWidth("200px");

        BookingStatus current = b.getStatus();

        if (current == BookingStatus.REQUESTED) {
            next.setItems(BookingStatus.CONFIRMED);
        } else if (current == BookingStatus.CONFIRMED) {
            next.setItems(BookingStatus.COMPLETED);
        } else {
            next.setItems();
            next.setEnabled(false);
        }

        Button save = new Button("Mentés");
        save.setEnabled(next.isEnabled());

        save.addClickListener(e -> {
            if (next.getValue() == null) {
                Notification.show("Válassz új státuszt!");
                return;
            }
            try {
                bookingService.updateStatusAsSitter(currentUsername(), b.getId(), next.getValue());
                Notification.show("Mentve!");
                refresh();
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        HorizontalLayout row = new HorizontalLayout(next, save);
        row.setPadding(false);
        row.setSpacing(true);
        row.setAlignItems(Alignment.CENTER);
        return row;
    }

    private void refresh() {
        try {
            List<BookingDTO> items = bookingService.listBookingsForSitter(currentUsername());
            grid.setItems(items);
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private void openDetailsDialog(BookingDTO b) {
        Dialog dialog = new Dialog();
        dialog.setWidth("560px");
        dialog.setHeaderTitle("Foglalás részletek");

        Owner owner = ownerRepository.findById(b.getOwnerId()).orElse(null);
        Dog dog = dogRepository.findById(b.getDogId()).orElse(null);

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);

        content.add(
                sectionTitle("Foglalás"),
                row("Időpont", b.getStartTime() == null ? "—" : b.getStartTime().format(dtFmt)),
                row("Időtartam (slot)", b.getDurationSlots() == null ? "—" : b.getDurationSlots().toString()),
                row("Státusz", b.getStatus() == null ? "—" : b.getStatus().name()),
                row("Ár", b.getTotalPrice() == null ? "—" : b.getTotalPrice() + " Ft"),
                row("Létrehozva", b.getCreatedAt() == null ? "—" : b.getCreatedAt().format(dtFmt))
        );

        content.add(
                sectionTitle("Gazdi"),
                row("Név", owner != null ? safe(owner.getFullName()) : "Owner#" + safeId(b.getOwnerId())),
                row("Telefon", owner != null ? safe(owner.getPhone()) : "—"),
                row("Email", owner != null ? safe(owner.getEmail()) : "—")
        );

        content.add(
                sectionTitle("Kutya"),
                row("Név", dog != null ? safe(dog.getName()) : "Dog#" + safeId(b.getDogId())),
                row("Fajta", dog != null ? safe(dog.getBreed()) : "—"),
                row("Egészség", dog != null ? safe(dog.getHealth()) : "—"),
                row("Megjegyzés", dog != null ? safe(dog.getNotes()) : "—")
        );

        Button close = new Button("Bezár", e -> dialog.close());
        dialog.getFooter().add(close);

        dialog.add(content);
        dialog.open();
    }

    private Div sectionTitle(String text) {
        Div d = new Div(new Span(text));
        d.getStyle().set("font-weight", "800");
        d.getStyle().set("margin-top", "12px");
        d.getStyle().set("margin-bottom", "6px");
        return d;
    }

    private Div row(String label, String value) {
        Div d = new Div();
        Span l = new Span(label + ": ");
        l.getStyle().set("font-weight", "600");
        d.add(l, new Span(value));
        return d;
    }

    private String resolveOwnerName(Long ownerId) {
        if (ownerId == null) return "—";
        Optional<Owner> o = ownerRepository.findById(ownerId);
        if (o.isEmpty()) return "Owner#" + ownerId;
        return safe(o.get().getFullName());
    }

    private String resolveDogName(Long dogId) {
        if (dogId == null) return "—";
        Optional<Dog> d = dogRepository.findById(dogId);
        if (d.isEmpty()) return "Dog#" + dogId;
        return safe(d.get().getName());
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "—" : s;
    }

    private String safeId(Long id) {
        return id == null ? "—" : id.toString();
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }
}
