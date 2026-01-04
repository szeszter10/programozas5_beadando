package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.*;
import hu.mik.prog5.webapp.dto.CreateBookingDTO;
import hu.mik.prog5.webapp.dto.DogDTO;
import hu.mik.prog5.webapp.dto.TimeSlotDTO;
import hu.mik.prog5.webapp.service.AvailabilityService;
import hu.mik.prog5.webapp.service.BookingService;
import hu.mik.prog5.webapp.service.DogService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "owner/sitters/:sitterId/slots", layout = MainLayout.class)
@PageTitle("Időpontok")
@RolesAllowed("OWNER")
public class OwnerSitterSlotsView extends VerticalLayout implements BeforeEnterObserver {

    private final AvailabilityService availabilityService;
    private final BookingService bookingService;
    private final DogService dogService;

    private Long sitterId;

    private final DatePicker datePicker = new DatePicker("Dátum");
    private final Grid<TimeSlotDTO> grid = new Grid<>(TimeSlotDTO.class, false);

    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

    public OwnerSitterSlotsView(AvailabilityService availabilityService,
                                BookingService bookingService,
                                DogService dogService) {
        this.availabilityService = availabilityService;
        this.bookingService = bookingService;
        this.dogService = dogService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Időpontok");

        Paragraph info = new Paragraph("Kérlek add meg, hogy melyik napra szeretnél foglalni.");
        datePicker.setValue(LocalDate.now());
        datePicker.addValueChangeListener(e -> refresh());

        Button back = new Button("Vissza a sitterekhez", e -> UI.getCurrent().navigate("owner/sitters"));

        HorizontalLayout header = new HorizontalLayout(title, back);
        header.addClassName("ds-header-row");
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        HorizontalLayout controls = new HorizontalLayout(datePicker);
        controls.setWidthFull();

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(slot -> slot.getStartTime().toLocalTime().format(timeFmt))
                .setHeader("Kezdés")
                .setAutoWidth(true);

        grid.addColumn(slot -> slot.isAvailable() ? "Foglalható" : "Foglalt / nem elérhető")
                .setHeader("Állapot")
                .setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(slot -> {
            Button book = new Button("Foglalás");
            book.setEnabled(slot.isAvailable());
            book.addClickListener(e -> openBookingDialog(slot));
            return book;
        })).setHeader("Művelet").setAutoWidth(true);

        card.add(header,info, controls, grid);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String idStr = event.getRouteParameters().get("sitterId").orElse(null);
        if (idStr == null) {
            UI.getCurrent().navigate("owner/sitters");
            return;
        }
        try {
            sitterId = Long.parseLong(idStr);
        } catch (NumberFormatException ex) {
            UI.getCurrent().navigate("owner/sitters");
            return;
        }
        refresh();
    }

    private void refresh() {
        try {
            if (sitterId == null) return;

            LocalDate date = datePicker.getValue();
            if (date == null) date = LocalDate.now();

            List<TimeSlotDTO> slots = availabilityService.getSlotsForDate(sitterId, date);
            grid.setItems(slots);

        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private void openBookingDialog(TimeSlotDTO slot) {
        Dialog dialog = new Dialog();
        dialog.setWidth("520px");
        dialog.setHeaderTitle("Foglalás");

        List<DogDTO> myDogs;
        try {
            myDogs = dogService.listMyDogs(currentUsername());
        } catch (Exception ex) {
            Notification.show("Nem sikerült betölteni a kutyákat: " + ex.getMessage());
            return;
        }

        ComboBox<DogDTO> dogBox = new ComboBox<>("Kutya");
        dogBox.setItems(myDogs);
        dogBox.setItemLabelGenerator(d -> d.getName() + " (" + safe(d.getBreed()) + ")");
        dogBox.setWidthFull();
        dogBox.setRequired(true);

        IntegerField duration = new IntegerField("Időtartam (félórás slot)");
        duration.setMin(1);
        duration.setMax(8);
        duration.setStepButtonsVisible(true);
        duration.setValue(1);
        duration.setWidthFull();

        Div info = new Div();
        info.addClassName("ds-slot-info");
        info.setText("Kezdés: " + slot.getStartTime().toLocalTime().format(timeFmt));

        VerticalLayout content = new VerticalLayout(info, dogBox, duration);
        content.setPadding(false);
        content.setSpacing(false);
        dialog.add(content);

        Button cancel = new Button("Mégse", e -> dialog.close());
        Button save = new Button("Mentés");

        save.addClickListener(e -> {
            if (dogBox.getValue() == null) {
                Notification.show("Válassz kutyát!");
                return;
            }
            if (duration.getValue() == null || duration.getValue() < 1 || duration.getValue() > 8) {
                Notification.show("Időtartam 1..8 lehet.");
                return;
            }

            try {
                CreateBookingDTO dto = new CreateBookingDTO();
                dto.setSitterId(sitterId);
                dto.setDogId(dogBox.getValue().getId());
                dto.setStartTime(slot.getStartTime());
                dto.setDurationSlots(duration.getValue());

                bookingService.createBooking(currentUsername(), dto);

                Notification.show("Foglalás létrehozva!");
                dialog.close();
                refresh();

            } catch (IllegalStateException ex) {
                Notification.show("Nem foglalható: " + ex.getMessage());
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }

    private String safe(Object o) {
        return o == null ? "—" : o.toString();
    }
}
