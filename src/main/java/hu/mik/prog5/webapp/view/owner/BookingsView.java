package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.BookingDTO;
import hu.mik.prog5.webapp.dto.DogDTO;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.entity.BookingStatus;
import hu.mik.prog5.webapp.service.BookingService;
import hu.mik.prog5.webapp.service.DogService;
import hu.mik.prog5.webapp.service.SitterService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Route(value = "owner/bookings", layout = MainLayout.class)
@PageTitle("Foglalásaim")
@RolesAllowed("OWNER")
public class BookingsView extends VerticalLayout {

    private final BookingService bookingService;
    private final DogService dogService;
    private final SitterService sitterService;

    private final Grid<BookingDTO> grid = new Grid<>(BookingDTO.class, false);

    private Map<Long, String> dogNames = new HashMap<>();
    private Map<Long, String> sitterNames = new HashMap<>();

    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public BookingsView(BookingService bookingService,
                        DogService dogService,
                        SitterService sitterService) {
        this.bookingService = bookingService;
        this.dogService = dogService;
        this.sitterService = sitterService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Foglalásaim");
        Button refreshBtn = new Button("Frissítés", e -> refresh());

        HorizontalLayout header = new HorizontalLayout(title, refreshBtn);
        header.addClassName("ds-header-row");
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(b -> b.getStartTime() == null ? "—" : b.getStartTime().format(dtFmt))
                .setHeader("Kezdés")
                .setAutoWidth(true);

        grid.addColumn(b ->
                        sitterNames.getOrDefault(b.getSitterId(), "Sitter #" + safeId(b.getSitterId())))
                .setHeader("Sitter")
                .setFlexGrow(1);

        grid.addColumn(b -> b.getStatus() == null ? "—" : b.getStatus().name())
                .setHeader("Státusz")
                .setAutoWidth(true);

        grid.addColumn(b ->
                        b.getTotalPrice() == null ? "—" : (b.getTotalPrice() + " Ft"))
                .setHeader("Ár")
                .setAutoWidth(true);

        grid.addColumn(b ->
                        dogNames.getOrDefault(b.getDogId(), "Kutya #" + safeId(b.getDogId())))
                .setHeader("Kutya")
                .setFlexGrow(1);

        grid.addComponentColumn(b -> {
            Button cancelBtn = new Button("Lemondás");
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            boolean cancellable =
                    b.getStatus() == BookingStatus.REQUESTED
                            || b.getStatus() == BookingStatus.CONFIRMED;

            cancelBtn.setVisible(cancellable);
            cancelBtn.setEnabled(cancellable);

            cancelBtn.addClickListener(e -> {
                try {
                    String username = currentUsername();
                    bookingService.deleteMyBooking(username, b.getId());
                    Notification.show("Foglalás lemondva.");
                    refresh();
                } catch (Exception ex) {
                    Notification.show("Hiba: " + ex.getMessage());
                }
            });

            return cancelBtn;
        }).setHeader("Művelet").setAutoWidth(true);

        card.add(header, grid);
        add(card);

        refresh();
    }

    private void refresh() {
        try {
            String username = currentUsername();

            dogNames = loadDogNames(username);
            sitterNames = loadApprovedSitterNames();

            List<BookingDTO> bookings = bookingService.listMyBookings(username);
            grid.setItems(bookings);

        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private Map<Long, String> loadDogNames(String username) {
        Map<Long, String> map = new HashMap<>();
        List<DogDTO> dogs = dogService.listMyDogs(username);
        for (DogDTO d : dogs) {
            map.put(d.getId(), d.getName());
        }
        return map;
    }

    private Map<Long, String> loadApprovedSitterNames() {
        Map<Long, String> map = new HashMap<>();
        List<SitterDTO> sitters = sitterService.listApprovedSitters();
        for (SitterDTO s : sitters) {
            map.put(s.getId(), s.getFullName());
        }
        return map;
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }

    private String safeId(Long id) {
        return id == null ? "—" : String.valueOf(id);
    }
}
