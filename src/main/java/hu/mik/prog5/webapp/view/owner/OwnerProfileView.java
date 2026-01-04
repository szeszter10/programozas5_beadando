package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.OwnerDTO;
import hu.mik.prog5.webapp.dto.OwnerSaveDTO;
import hu.mik.prog5.webapp.service.OwnerService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "owner/profile", layout = MainLayout.class)
@PageTitle("Adatlapom")
@RolesAllowed("OWNER")
public class OwnerProfileView extends VerticalLayout {

    private final OwnerService ownerService;

    private final Binder<OwnerSaveDTO> binder = new Binder<>(OwnerSaveDTO.class);

    public OwnerProfileView(OwnerService ownerService) {
        this.ownerService = ownerService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");

        H2 title = new H2("Gazdi Adatai");

        TextField fullName = new TextField("Név");
        TextField city = new TextField("Város");
        TextField address = new TextField("Cím");
        TextField phone = new TextField("Telefon");
        EmailField email = new EmailField("Email");

        fullName.setWidthFull();
        city.setWidthFull();
        address.setWidthFull();
        phone.setWidthFull();
        email.setWidthFull();

        binder.forField(fullName).asRequired().bind(OwnerSaveDTO::getFullName, OwnerSaveDTO::setFullName);
        binder.forField(city).asRequired().bind(OwnerSaveDTO::getCity, OwnerSaveDTO::setCity);
        binder.forField(address).asRequired().bind(OwnerSaveDTO::getAddress, OwnerSaveDTO::setAddress);
        binder.forField(phone).asRequired().bind(OwnerSaveDTO::getPhone, OwnerSaveDTO::setPhone);
        binder.forField(email).asRequired().bind(OwnerSaveDTO::getEmail, OwnerSaveDTO::setEmail);

        Button save = new Button("Mentés");
        save.addClassName("ds-primary");

        save.addClickListener(e -> {
            if (!binder.validate().isOk()) {
                Notification.show("Hiányzó/hibás mező!");
                return;
            }
            try {
                String username = currentUsername();
                OwnerSaveDTO dto = binder.getBean();
                ownerService.saveOrUpdateMyOwner(username, dto);
                Notification.show("Mentve!");
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        card.add(title, fullName, city, address, phone, email, save);
        add(card);

        loadData();
    }

    private void loadData() {
        try {
            String username = currentUsername();
            OwnerDTO owner = ownerService.loadMyOwner(username);
            OwnerSaveDTO bean = new OwnerSaveDTO(
                    owner.getFullName(),
                    owner.getCity(),
                    owner.getAddress(),
                    owner.getPhone(),
                    owner.getEmail()
            );
            binder.setBean(bean);
        } catch (Exception ex) {
            binder.setBean(new OwnerSaveDTO());
        }
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }
}
