package hu.mik.prog5.webapp.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.service.AdminService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;

@Route(value = "admin/revenue", layout = MainLayout.class)
@PageTitle("Admin – Bevétel")
@RolesAllowed("ADMIN")
public class AdminRevenueView extends VerticalLayout {

    private final AdminService adminService;

    private final DatePicker from = new DatePicker("Ettől");
    private final DatePicker to = new DatePicker("Eddig");
    private final Span result = new Span("Bevétel: — Ft");

    public AdminRevenueView(AdminService adminService) {
        this.adminService = adminService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Bevétel megadott időszakra");

        Paragraph description = new Paragraph("Kérlek add meg, hogy milyen időszakra szeretnéd lekérdezni a bevételt.");

        from.setValue(LocalDate.now().minusMonths(1));
        to.setValue(LocalDate.now());

        Button query = new Button("Lekérdez");
        query.addClickListener(e -> loadRevenue());

        HorizontalLayout controls = new HorizontalLayout(from, to, query);
        controls.setAlignItems(Alignment.END);

        result.getStyle().set("font-weight", "800");
        result.getStyle().set("font-size", "1.2rem");
        result.getStyle().set("margin-top", "12px");

        card.add(title,description, controls, result);
        add(card);

        loadRevenue();
    }

    private void loadRevenue() {
        try {
            Long sum = adminService.revenueCompleted(from.getValue(), to.getValue());
            result.setText("Bevétel: " + (sum == null ? 0 : sum) + " Ft");
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }
}
