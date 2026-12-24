package org.bashaer.bashaerfoundationcharity.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.AttendanceDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.model.Registration;
import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;

public class RegistrationController {
    @FXML private ComboBox<EventDao.EventRecord> eventCombo;
    @FXML private TableView<Registration> registrationTable;
    @FXML private TableColumn<Registration, String> nameCol;
    @FXML private TableColumn<Registration, String> contactCol;
    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private Label countLabel;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        contactCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().contact()));
        loadEvents();
    }

    // Reloads the events with their current status and keeps the selected one
    @FXML
    protected void loadEvents() {
        EventDao.EventRecord selected = eventCombo.getValue();
        eventCombo.getItems().setAll(EventDao.getAllEvents());
        if (selected != null) {
            eventCombo.getItems().stream().filter(e -> e.getId() == selected.getId())
                    .findFirst().ifPresent(eventCombo::setValue);
        }
    }

    @FXML
    protected void loadRegistrations() {
        if (eventCombo.getValue() == null) return;
        registrationTable.getItems().setAll(RegistrationDao.findByEvent(eventCombo.getValue().getId()));
        countLabel.setText("Registered: " + registrationTable.getItems().size());
    }

    @FXML
    protected void handleRegister() {
        loadEvents();
        EventDao.EventRecord event = eventCombo.getValue();
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        if (event == null || name.isEmpty() || contact.isEmpty()) {
            statusLabel.setText("Error: Select an event and enter your name and contact.");
            return;
        }
        if (!new EventLifecycle(event.getStatus()).isRegistrationOpen()) {
            statusLabel.setText("Error: Registration is closed, this event is " + event.getStatus() + ".");
            return;
        }
        if (!RegistrationDao.register(event.getId(), name, contact)) {
            statusLabel.setText("Error: " + contact + " is already registered for this event.");
            return;
        }
        nameField.clear();
        contactField.clear();
        loadRegistrations();
        statusLabel.setText(name + " is registered for " + event.getTitle() + ".");
    }

    @FXML
    protected void handleCancel() {
        Registration selected = registrationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Error: Select a registration first.");
            return;
        }
        if (AttendanceDao.getCheckIns().containsKey(selected.id())) {
            statusLabel.setText("Error: " + selected.name() + " has already attended.");
            return;
        }
        RegistrationDao.cancel(selected.id());
        loadRegistrations();
        statusLabel.setText("Registration of " + selected.name() + " cancelled.");
    }
}
