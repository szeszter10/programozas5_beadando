package hu.mik.prog5.webapp.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Bejelentkezés")
@AnonymousAllowed
public class LoginView extends Div implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        addClassName("ds-login-bg");

        Div card = new Div();
        card.addClassNames("ds-card", "ds-login-card");

        Image logo = new Image("/images/logo.png", "DogSitter");

        Span title = new Span("DogSitter");
        title.addClassName("ds-brand-title");

        Span sub = new Span("Gazdik és dogsitterek foglaló rendszere");
        sub.addClassName("ds-brand-sub");

        VerticalLayout titles = new VerticalLayout(title, sub);
        titles.setPadding(false);
        titles.setSpacing(false);

        HorizontalLayout brand = new HorizontalLayout(logo, titles);
        brand.addClassName("ds-brand");
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setWidthFull();

        loginForm.setAction("login");
        loginForm.setForgotPasswordButtonVisible(false);


        Div formWrap = new Div(loginForm);
        formWrap.getStyle()
                .set("max-width", "360px")
                .set("width", "100%")
                .set("margin", "0 auto");

        Button register = new Button("Nincs fiókod? Regisztrálok",
                e -> getUI().ifPresent(ui -> ui.navigate("register")));
        register.setWidthFull();
        register.getStyle()
                .set("width", "360px")
                .set("max-width", "100%");

        Div registerWrap = new Div(register);
        registerWrap.getStyle()
                .set("max-width", "420px")
                .set("margin", "0.75rem auto 0 auto")
                .set("display", "flex")
                .set("justify-content", "center");

        card.add(brand, formWrap, registerWrap);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean hasError = event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error");
        loginForm.setError(hasError);
    }
}
