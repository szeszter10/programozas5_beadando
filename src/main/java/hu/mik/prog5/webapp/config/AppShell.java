package hu.mik.prog5.webapp.config;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;

@Theme(value = "dogsitter", variant = Lumo.LIGHT)
public class AppShell implements AppShellConfigurator {
}