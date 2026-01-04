package hu.mik.prog5.webapp.view.sitter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.dto.SitterSaveDTO;
import hu.mik.prog5.webapp.service.SitterService;
import hu.mik.prog5.webapp.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "sitter/profile", layout = MainLayout.class)
@PageTitle("Adatlapom)")
@RolesAllowed("SITTER")
public class MySitterProfileView extends VerticalLayout {

    private final SitterService sitterService;

    private final Binder<SitterSaveDTO> binder = new Binder<>(SitterSaveDTO.class);

    public MySitterProfileView(SitterService sitterService) {
        this.sitterService = sitterService;

        addClassName("ds-container");
        setPadding(false);
        setSpacing(false);

        Div card = new Div();
        card.addClassName("ds-card");

        H2 title = new H2("Adatlapom (Sitter)");

        TextField fullName = new TextField("Név");
        TextField city = new TextField("Város");
        TextField address = new TextField("Cím");
        TextField phone = new TextField("Telefon");
        EmailField email = new EmailField("Email");
        TextArea bio = new TextArea("Bemutatkozás");
        IntegerField price = new IntegerField("Ár / fél óra (Ft)");

        fullName.setWidthFull();
        city.setWidthFull();
        address.setWidthFull();
        phone.setWidthFull();
        email.setWidthFull();
        bio.setWidthFull();
        price.setWidthFull();

        bio.setMinHeight("140px");

        binder.forField(fullName).asRequired().bind(SitterSaveDTO::getFullName, SitterSaveDTO::setFullName);
        binder.forField(city).asRequired().bind(SitterSaveDTO::getCity, SitterSaveDTO::setCity);
        binder.forField(address).asRequired().bind(SitterSaveDTO::getAddress, SitterSaveDTO::setAddress);
        binder.forField(phone).asRequired().bind(SitterSaveDTO::getPhone, SitterSaveDTO::setPhone);
        binder.forField(email).asRequired().bind(SitterSaveDTO::getEmail, SitterSaveDTO::setEmail);
        binder.forField(bio).bind(SitterSaveDTO::getBio, SitterSaveDTO::setBio);
        binder.forField(price).asRequired().bind(SitterSaveDTO::getPricePerHalfHour, SitterSaveDTO::setPricePerHalfHour);

        Button save = new Button("Mentés");
        save.addClassName("ds-primary");

        save.addClickListener(e -> {
            if (!binder.validate().isOk()) {
                Notification.show("Hiányzó/hibás mező!");
                return;
            }
            try {
                sitterService.saveOrUpdateMySitter(currentUsername(), binder.getBean());
                Notification.show("Mentve!");
            } catch (Exception ex) {
                Notification.show("Hiba: " + ex.getMessage());
            }
        });

        card.add(title, fullName, city, address, phone, email, bio, price, save);
        add(card);

        loadData();
    }

    private void loadData() {
        try {
            SitterDTO dto = sitterService.loadOrEmptyMySitter(currentUsername());

            SitterSaveDTO bean = new SitterSaveDTO();
            bean.setFullName(dto.getFullName());
            bean.setCity(dto.getCity());
            bean.setAddress(dto.getAddress());
            bean.setPhone(dto.getPhone());
            bean.setEmail(dto.getEmail());
            bean.setBio(dto.getBio());
            bean.setPricePerHalfHour(dto.getPricePerHalfHour());

            binder.setBean(bean);
        } catch (Exception ex) {
            Notification.show("Hiba: " + ex.getMessage());
        }
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }
}
