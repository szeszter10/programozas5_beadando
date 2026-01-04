package hu.mik.prog5.webapp.view.admin;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.service.AdminSitterService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "admin/sitters", layout = MainLayout.class)
@PageTitle("Admin – Sitters")
@RolesAllowed("ADMIN")
public class AdminSitterView extends VerticalLayout {

    private final AdminSitterService adminSitterService;
    private final Grid<SitterDTO> grid = new Grid<>(SitterDTO.class, false);

    public AdminSitterView(AdminSitterService adminSitterService) {
        this.adminSitterService = adminSitterService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Sitters jóváhagyás");

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(new ComponentRenderer<>(s -> {
            Button link = new Button(s.getFullName());
            link.addClassName("ds-link-button");
            link.addClickListener(e -> {
                UI.getCurrent().navigate("admin/sitters/" + s.getId());
            });
            return link;
        })).setHeader("Sitter").setFlexGrow(1);

        grid.addColumn(SitterDTO::getCity).setHeader("Város").setAutoWidth(true);

        grid.addColumn(s -> Boolean.TRUE.equals(s.getApproved()) ? "IGEN" : "NEM")
                .setHeader("Approved").setAutoWidth(true);

        grid.addComponentColumn(s -> {
            boolean approved = Boolean.TRUE.equals(s.getApproved());
            Button toggle = new Button(approved ? "Revoke" : "Approve");

            toggle.addClickListener(e -> {
                try {
                    adminSitterService.setApproved(s.getId(), !approved);
                    Notification.show("Mentve!");
                    refresh();
                } catch (Exception ex) {
                    Notification.show("Hiba: " + ex.getMessage());
                }
            });

            return toggle;
        }).setHeader("Művelet").setAutoWidth(true);

        card.add(title, grid);
        add(card);

        refresh();
    }

    private void refresh() {
        try {
            List<SitterDTO> sitters = adminSitterService.listAllSitters();
            grid.setItems(sitters);
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }
}
