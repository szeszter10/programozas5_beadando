package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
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
import hu.mik.prog5.webapp.dto.DogDTO;
import hu.mik.prog5.webapp.dto.DogSaveDTO;
import hu.mik.prog5.webapp.service.DogService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route(value = "owner/dogs", layout = MainLayout.class)
@PageTitle("Kutyáim")
@RolesAllowed("OWNER")
public class MyDogsView extends VerticalLayout {

    private final DogService dogService;
    private final Grid<DogDTO> grid = new Grid<>(DogDTO.class, false);

    public MyDogsView(DogService dogService) {
        this.dogService = dogService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");
        card.setWidthFull();

        H2 title = new H2("Kutyáim");

        Button add = new Button("Új kutya");
        add.addClickListener(e -> openDogDialog(null));

        HorizontalLayout header = new HorizontalLayout(title, add);
        header.addClassName("ds-header-row");
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        grid.addClassName("ds-grid");
        grid.setWidthFull();

        grid.addColumn(DogDTO::getName).setHeader("Név").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(DogDTO::getAge).setHeader("Kor").setAutoWidth(true);
        grid.addColumn(DogDTO::getBreed).setHeader("Fajta").setAutoWidth(true);
        grid.addColumn(DogDTO::getHealth).setHeader("Egészség").setAutoWidth(true);

        grid.addComponentColumn(dog -> {
            Button details = new Button("Adatlap");
            details.addClickListener(e -> openDetailsDialog(dog));
            return details;
        }).setHeader("Adatlap").setAutoWidth(true);

        grid.addComponentColumn(dog -> {
            Button edit = new Button("Szerkeszt");
            edit.addClickListener(e -> openDogDialog(dog));
            return edit;
        }).setHeader("Szerkesztés").setAutoWidth(true);

        grid.addComponentColumn(dog -> {
            Button del = new Button("Törlés");
            del.addClickListener(e -> confirmDelete(dog));
            return del;
        }).setHeader("Törlés").setAutoWidth(true);

        card.add(header, grid);
        add(card);

        refresh();
    }

    private void refresh() {
        try {
            List<DogDTO> dogs = dogService.listMyDogs(currentUsername());
            grid.setItems(dogs);
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private void openDetailsDialog(DogDTO dog) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Kutya adatlap");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);

        content.add(
                new Div(new Span("Név: " + safe(dog.getName()))),
                new Div(new Span("Kor: " + safe(dog.getAge()))),
                new Div(new Span("Fajta: " + safe(dog.getBreed()))),
                new Div(new Span("Egészség: " + safe(dog.getHealth()))),
                new Div(new Span("Megjegyzés: " + safe(dog.getNotes())))
        );

        dialog.add(content);

        Button close = new Button("Bezár", e -> dialog.close());
        dialog.getFooter().add(close);

        dialog.open();
    }

    private void openDogDialog(DogDTO existing) {
        Dialog dialog = new Dialog();
        dialog.setWidth("520px");
        dialog.setHeaderTitle(existing == null ? "Új kutya" : "Kutya szerkesztése");

        DogLayout form = new DogLayout();

        DogSaveDTO bean = new DogSaveDTO();
        if (existing != null) {
            bean.setName(existing.getName());
            bean.setAge(existing.getAge());
            bean.setBreed(existing.getBreed());
            bean.setHealth(existing.getHealth());
            bean.setNotes(existing.getNotes());
        }
        form.getBinder().setBean(bean);

        form.getSaveButton().addClickListener(e -> {
            form.clearError();
            var status = form.getBinder().validate();
            if (!status.isOk()) {
                form.showError("Kérlek töltsd ki a kötelező mezőket!");
                return;
            }

            try {
                String username = currentUsername();
                DogSaveDTO dto = form.getBinder().getBean();

                if (existing == null) {
                    dogService.addDog(username, dto);
                    Notification.show("Kutya hozzáadva!");
                } else {
                    dogService.editMyDog(username, existing.getId(), dto);
                    Notification.show("Kutya mentve!");
                }

                dialog.close();
                refresh();
            } catch (Exception ex) {
                form.showError("Mentés sikertelen: " + ex.getMessage());
            }
        });

        Button cancel = new Button("Mégse", e -> dialog.close());
        dialog.getFooter().add(cancel);

        dialog.add(form);
        dialog.open();
    }

    private void confirmDelete(DogDTO dog) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Törlés");
        dialog.setText("Biztosan törlöd: " + dog.getName() + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Törlés");

        dialog.addConfirmListener(e -> {
            try {
                dogService.deleteMyDog(currentUsername(), dog.getId());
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

    private String safe(Object o) {
        return o == null ? "—" : o.toString();
    }
}
