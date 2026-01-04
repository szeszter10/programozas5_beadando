package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.dto.TimeSlotDTO;
import hu.mik.prog5.webapp.service.AvailabilityService;
import hu.mik.prog5.webapp.service.SitterService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.util.List;

@Route(value = "owner/sitters", layout = MainLayout.class)
@PageTitle("Sitters")
@RolesAllowed("OWNER")
public class SitterListView extends VerticalLayout {

    private final SitterService sitterService;
    private final AvailabilityService availabilityService;

    private final TextField cityFilter = new TextField("Város");
    private final DatePicker dateFilter = new DatePicker("Nap");

    private final Grid<SitterDTO> grid = new Grid<>(SitterDTO.class, false);

    public SitterListView(SitterService sitterService,
                          AvailabilityService availabilityService) {
        this.sitterService = sitterService;
        this.availabilityService = availabilityService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Dogsitterek");

        cityFilter.setPlaceholder("pl. Budapest");
        cityFilter.setClearButtonVisible(true);
        dateFilter.setClearButtonVisible(true);

        Button search = new Button("Keresés", e -> refresh());
        Button reset = new Button("Összes", e -> {
            cityFilter.clear();
            dateFilter.clear();
            refresh();
        });

        HorizontalLayout filters = new HorizontalLayout(
                cityFilter, dateFilter, search, reset
        );
        filters.setWidthFull();
        filters.expand(cityFilter);
        filters.setAlignItems(Alignment.END);

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(new ComponentRenderer<>(sitter -> {
            Button link = new Button(sitter.getFullName());
            link.addClassName("ds-link-button");
            link.addClickListener(e -> {
                UI.getCurrent().getSession().setAttribute("selectedSitter", sitter);
                UI.getCurrent().navigate("owner/sitter-profile");
            });
            return link;
        })).setHeader("Név").setFlexGrow(1);

        grid.addColumn(SitterDTO::getCity)
                .setHeader("Város")
                .setAutoWidth(true);

        grid.addColumn(SitterDTO::getPricePerHalfHour)
                .setHeader("Ár / 30p")
                .setAutoWidth(true);

        grid.addComponentColumn(sitter -> {
            Button slots = new Button("Időpontok");
            slots.addClickListener(e ->
                    UI.getCurrent().navigate("owner/sitters/" + sitter.getId() + "/slots")
            );
            return slots;
        }).setHeader("Művelet").setAutoWidth(true);

        card.add(title, filters, grid);
        add(card);

        refresh();
    }

    private void refresh() {
        try {
            String city = cityFilter.getValue() == null
                    ? ""
                    : cityFilter.getValue().trim();

            List<SitterDTO> sitters = city.isBlank()
                    ? sitterService.listApprovedSitters()
                    : sitterService.listApprovedSittersByCity(city);

            LocalDate selectedDate = dateFilter.getValue();
            if (selectedDate != null) {
                sitters = sitters.stream()
                        .filter(s -> hasAnyAvailableSlot(s.getId(), selectedDate))
                        .toList();
            }

            grid.setItems(sitters);

        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private boolean hasAnyAvailableSlot(Long sitterId, LocalDate date) {
        try {
            return availabilityService.getSlotsForDate(sitterId, date)
                    .stream()
                    .anyMatch(TimeSlotDTO::isAvailable);
        } catch (Exception ex) {
            return false;
        }
    }
}