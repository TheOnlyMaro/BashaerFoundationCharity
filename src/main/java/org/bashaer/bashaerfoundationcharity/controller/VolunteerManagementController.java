package org.bashaer.bashaerfoundationcharity.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.dao.VolunteerDao;
import org.bashaer.bashaerfoundationcharity.model.Volunteer;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;

public class VolunteerManagementController {
    @FXML private TableView<Volunteer> volunteerTable;
    @FXML private TableColumn<Volunteer, String> nameCol;
    @FXML private TableColumn<Volunteer, String> contactCol;
    @FXML private TableColumn<Volunteer, String> skillsCol;
    @FXML private TableColumn<Volunteer, String> availabilityCol;
    @FXML private TableColumn<Volunteer, Double> hoursCol;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private TextField skillsField;
    @FXML private TextField availabilityField;
    @FXML private ComboBox<EventDao.EventRecord> eventCombo;
    @FXML private TextField hoursField;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        contactCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().contact()));
        skillsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().skills()));
        availabilityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().availability()));
        hoursCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().hours()));
        handleEventClick();
        handleSearch();
    }

    @FXML
    protected void handleEventClick() {
        eventCombo.getItems().setAll(EventDao.getAllEvents());
    }

    @FXML
    protected void handleSearch() {
        volunteerTable.getItems().setAll(VolunteerDao.findVolunteers(searchField.getText().trim()));
    }

    @FXML
    protected void handleAdd() {
        if (nameField.getText().isBlank()) {
            statusLabel.setText("Error: Enter the volunteer's name.");
            return;
        }
        String contact = contactField.getText().trim();
        if (!EmailStrategy.isValid(contact) && !SmsStrategy.isValid(contact)) {
            statusLabel.setText("Error: Enter a valid email or phone number.");
            return;
        }
        VolunteerDao.addVolunteer(nameField.getText().trim(), contact,
                skillsField.getText(), availabilityField.getText());
        nameField.clear();
        contactField.clear();
        skillsField.clear();
        availabilityField.clear();
        handleSearch();
        statusLabel.setText("Volunteer added.");
    }

    @FXML
    protected void handleDelete() {
        Volunteer volunteer = selectedVolunteer();
        if (volunteer == null) return;
        VolunteerDao.deleteVolunteer(volunteer.id());
        handleSearch();
        statusLabel.setText("Volunteer deleted.");
    }

    @FXML
    protected void handleAssign() {
        Volunteer volunteer = selectedVolunteer();
        EventDao.EventRecord event = eventCombo.getValue();
        if (volunteer == null || event == null) {
            statusLabel.setText("Error: Select a volunteer and an event.");
            return;
        }
        boolean assigned = VolunteerDao.assignToEvent(volunteer.id(), event.getId());
        statusLabel.setText(volunteer.name() + (assigned ? " assigned to " : " is already assigned to ") + event.getTitle());
    }

    @FXML
    protected void handleLogHours() {
        Volunteer volunteer = selectedVolunteer();
        EventDao.EventRecord event = eventCombo.getValue();
        if (volunteer == null || event == null || !hoursField.getText().matches("\\d+(\\.\\d+)?")) {
            statusLabel.setText("Error: Select a volunteer and an event, and enter the hours.");
            return;
        }
        boolean logged = VolunteerDao.logHours(volunteer.id(), event.getId(), Double.parseDouble(hoursField.getText()));
        handleSearch();
        statusLabel.setText(logged ? "Hours logged." : "Error: Assign " + volunteer.name() + " to this event first.");
    }

    @FXML
    protected void handleCertificate() {
        Volunteer volunteer = selectedVolunteer();
        if (volunteer == null) return;
        Alert certificate = new Alert(Alert.AlertType.INFORMATION, String.format(
                "This certifies that %s volunteered %.1f hours with Bashaer Foundation.", volunteer.name(), volunteer.hours()));
        certificate.setHeaderText("Certificate of Appreciation");
        certificate.show();
    }

    private Volunteer selectedVolunteer() {
        Volunteer volunteer = volunteerTable.getSelectionModel().getSelectedItem();
        if (volunteer == null) {
            statusLabel.setText("Error: Select a volunteer first.");
        }
        return volunteer;
    }
}
