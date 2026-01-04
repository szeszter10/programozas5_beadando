package hu.mik.prog5.webapp.view.owner;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import hu.mik.prog5.webapp.dto.DogSaveDTO;

public class DogLayout extends VerticalLayout {

    private final Binder<DogSaveDTO> binder = new Binder<>(DogSaveDTO.class);

    private final TextField name = new TextField("Név");
    private final IntegerField age = new IntegerField("Kor");
    private final TextField breed = new TextField("Fajta");
    private final TextField health = new TextField("Egészség");
    private final TextArea notes = new TextArea("Megjegyzés");

    private final Button saveButton = new Button("Mentés");
    private final Span error = new Span();

    public DogLayout() {
        setPadding(false);
        setSpacing(false);

        name.setWidthFull();
        age.setWidthFull();
        breed.setWidthFull();
        health.setWidthFull();
        notes.setWidthFull();

        error.getStyle().set("color", "var(--lumo-error-text-color)");
        error.getStyle().set("font-weight", "600");
        error.setVisible(false);

        binder.forField(name).asRequired("Kötelező").bind(DogSaveDTO::getName, DogSaveDTO::setName);
        binder.forField(age).asRequired("Kötelező").bind(DogSaveDTO::getAge, DogSaveDTO::setAge);
        binder.forField(breed).asRequired("Kötelező").bind(DogSaveDTO::getBreed, DogSaveDTO::setBreed);
        binder.forField(health).bind(DogSaveDTO::getHealth, DogSaveDTO::setHealth);
        binder.forField(notes).bind(DogSaveDTO::getNotes, DogSaveDTO::setNotes);

        add(name, age, breed, health, notes, error, saveButton);
    }

    public Binder<DogSaveDTO> getBinder() {
        return binder;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public void showError(String msg) {
        error.setText(msg);
        error.setVisible(true);
    }

    public void clearError() {
        error.setVisible(false);
        error.setText("");
    }
}
