package hu.mik.prog5.webapp.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import hu.mik.prog5.webapp.security.UserRole;
import hu.mik.prog5.webapp.service.RegService;


@Route("register")
@PageTitle("Regisztráció")
@AnonymousAllowed
public class RegisterView extends Div {

    private final RegService regService;

    public RegisterView(RegService regService) {
        this.regService = regService;

        addClassName("ds-login-bg");

        Div card = new Div();
        card.addClassNames("ds-card", "ds-login-card");

        H2 title = new H2("Regisztráció");

        TextField username = new TextField("Felhasználónév");
        username.setWidthFull();
        username.setRequired(true);

        EmailField email = new EmailField("Email");
        email.setWidthFull();
        email.setRequiredIndicatorVisible(true);

        PasswordField password = new PasswordField("Jelszó");
        password.setWidthFull();
        password.setRequired(true);

        PasswordField password2 = new PasswordField("Jelszó újra");
        password2.setWidthFull();
        password2.setRequired(true);

        ComboBox<UserRole> role = new ComboBox<>("Fiók típusa");
        role.setItems(UserRole.OWNER, UserRole.SITTER);
        role.setValue(UserRole.OWNER);
        role.setWidthFull();

        Div info = new Div();
        info.setText("Sikeres regisztráció után az adatlap kitöltése kötelező a szolgáltatás használatához.");
        info.getStyle()
                .set("font-size", "0.9rem")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("margin-top", "0.5rem")
                .set("margin-bottom", "0.5rem");

        Button registerBtn = new Button("Regisztrálok");
        registerBtn.setWidthFull();

        Button backBtn = new Button("Vissza a belépéshez", e ->
                getUI().ifPresent(ui -> ui.navigate("login"))
        );
        backBtn.setWidthFull();

        registerBtn.addClickListener(e -> {
            String u = username.getValue() != null ? username.getValue().trim() : "";
            String em = email.getValue() != null ? email.getValue().trim() : "";
            String p1 = password.getValue() != null ? password.getValue() : "";
            String p2 = password2.getValue() != null ? password2.getValue() : "";

            if (u.isBlank()) {
                Notification.show("A felhasználónév kötelező.");
                return;
            }
            if (em.isBlank()) {
                Notification.show("Az email kötelező.");
                return;
            }
            if (!email.isInvalid() && !em.contains("@")) {
                Notification.show("Adj meg érvényes email címet.");
                return;
            }
            if (p1.isBlank() || p2.isBlank()) {
                Notification.show("A jelszó kötelező.");
                return;
            }
            if (!p1.equals(p2)) {
                Notification.show("A két jelszó nem egyezik.");
                return;
            }
            if (p1.length() < 6) {
                Notification.show("A jelszó legyen legalább 6 karakter.");
                return;
            }

            try {
                regService.register(u, em, p1, role.getValue());
                Notification.show("Sikeres regisztráció! Most be tudsz jelentkezni.");
                getUI().ifPresent(ui -> ui.navigate("login"));
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage());
            } catch (Exception ex) {
                Notification.show("Hiba történt regisztráció közben.");
            }
        });

        VerticalLayout layout = new VerticalLayout(
                title,
                username,
                email,
                role,
                password,
                password2,
                info,
                registerBtn,
                backBtn
        );
        layout.setPadding(false);
        layout.setSpacing(true);

        card.add(layout);
        add(card);
    }
}