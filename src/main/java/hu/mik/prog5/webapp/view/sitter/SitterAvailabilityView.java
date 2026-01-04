package hu.mik.prog5.webapp.view.sitter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.AvailabilityDTO;
import hu.mik.prog5.webapp.dto.AvailabilitySaveDTO;
import hu.mik.prog5.webapp.service.SitterAvailabilityService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Route(value = "sitter/availability", layout = MainLayout.class)
@PageTitle("Elérhetőségem")
@RolesAllowed("SITTER")
public class SitterAvailabilityView extends VerticalLayout {

    private final SitterAvailabilityService sitterAvailabilityService;

    private final Grid<AvailabilityDTO> grid = new Grid<>(AvailabilityDTO.class, false);

    public SitterAvailabilityView(SitterAvailabilityService sitterAvailabilityService) {
        this.sitterAvailabilityService = sitterAvailabilityService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");

        H2 title = new H2("Időpontjaim -A kiválasztott napra érvényes minden héten ");

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(a ->a.getDayOfWeek() != null? a.getDayOfWeek()
                                .getDisplayName(TextStyle.FULL, new Locale("hu", "HU")): "—")
                .setHeader("Nap").setAutoWidth(true);

        grid.addColumn(a -> a.getFromTime() != null ? a.getFromTime().toString() : "—")
                .setHeader("Kezdés").setAutoWidth(true);

        grid.addColumn(a -> a.getToTime() != null ? a.getToTime().toString() : "—")
                .setHeader("Vége").setAutoWidth(true);

        grid.addComponentColumn(a -> {
            Button del = new Button("Törlés");
            del.addClickListener(e -> confirmDelete(a));
            return del;
        }).setHeader("Művelet").setAutoWidth(true);

        Div formCard = new Div();
        formCard.addClassName("ds-card");
        formCard.getStyle().set("margin-top", "14px");

        H2 formTitle = new H2("Új időpont felvétele");

        Binder<AvailabilitySaveDTO> binder = new Binder<>(AvailabilitySaveDTO.class);

        Select<DayOfWeek> day = new Select<>();
        day.setLabel("Nap");
        day.setItems(DayOfWeek.values());
        day.setWidthFull();
        day.setItemLabelGenerator(d ->
                d.getDisplayName(TextStyle.FULL, new Locale("hu", "HU"))
        );

        TimePicker from = new TimePicker("Kezdés");
        from.setStep(java.time.Duration.ofMinutes(30));
        from.setWidthFull();

        TimePicker to = new TimePicker("Vége");
        to.setStep(java.time.Duration.ofMinutes(30));
        to.setWidthFull();

        binder.forField(day).asRequired().bind(AvailabilitySaveDTO::getDayOfWeek, AvailabilitySaveDTO::setDayOfWeek);
        binder.forField(from).asRequired().bind(AvailabilitySaveDTO::getFromTime, AvailabilitySaveDTO::setFromTime);
        binder.forField(to).asRequired().bind(AvailabilitySaveDTO::getToTime, AvailabilitySaveDTO::setToTime);

        AvailabilitySaveDTO bean = new AvailabilitySaveDTO();
        bean.setFromTime(LocalTime.of(9, 0));
        bean.setToTime(LocalTime.of(12, 0));
        binder.setBean(bean);

        Button add = new Button("Hozzáad");
        add.addClassName("ds-primary");

        add.addClickListener(e -> {
            if (!binder.validate().isOk()) {
                Notification.show("Hiányzó/hibás mező!");
                return;
            }
            try {
                sitterAvailabilityService.addAvailability(currentUsername(), binder.getBean());
                Notification.show("Mentve!");
                refresh();
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        formCard.add(formTitle, day, from, to, add);

        HorizontalLayout header = new HorizontalLayout(title);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        card.add(header, grid);
        add(card, formCard);

        refresh();
    }

    private void refresh() {
        try {
            List<AvailabilityDTO> items = sitterAvailabilityService.listMyAvailability(currentUsername());
            grid.setItems(items);
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private void confirmDelete(AvailabilityDTO a) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Törlés");
        dialog.setText("Biztosan törlöd ezt az időpontot?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Törlés");

        dialog.addConfirmListener(e -> {
            try {
                sitterAvailabilityService.deleteAvailability(currentUsername(), a.getId());
                Notification.show("Törölve!");
                refresh();
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        dialog.open();
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }
}
