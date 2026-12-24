package org.bashaer.bashaerfoundationcharity.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.AttendanceDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.model.Registration;
import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;

import java.util.Map;

public class AttendanceController {
    @FXML private ComboBox<EventDao.EventRecord> eventCombo;
    @FXML private TableView<Registration> attendeeTable;
    @FXML private TableColumn<Registration, String> nameCol;
    @FXML private TableColumn<Registration, String> contactCol;
    @FXML private TableColumn<Registration, String> checkInCol;
    @FXML private Label countLabel;
    @FXML private Label statusLabel;

    private Map<Integer, String> checkIns = Map.of();

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        contactCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().contact()));
        checkInCol.setCellValueFactory(c -> new SimpleStringProperty(checkIns.getOrDefault(c.getValue().id(), "")));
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
    protected void loadAttendees() {
        if (eventCombo.getValue() == null) return;
        checkIns = AttendanceDao.getCheckIns();
        attendeeTable.getItems().setAll(RegistrationDao.findByEvent(eventCombo.getValue().getId()));
        long present = attendeeTable.getItems().stream().filter(r -> checkIns.containsKey(r.id())).count();
        countLabel.setText("Attended: " + present + " of " + attendeeTable.getItems().size());
    }

    @FXML
    protected void handleCheckIn() {
        Registration attendee = attendeeTable.getSelectionModel().getSelectedItem();
        if (attendee == null) {
            statusLabel.setText("Error: Select an attendee first.");
            return;
        }
        loadEvents();
        EventDao.EventRecord event = eventCombo.getValue();
        if (!new EventLifecycle(event.getStatus()).isCheckInOpen()) {
            statusLabel.setText("Error: Check-in is only open while the event is Active.");
            return;
        }
        boolean checkedIn = AttendanceDao.checkIn(attendee.id());
        loadAttendees();
        statusLabel.setText(attendee.name() + (checkedIn ? " checked in." : " is already checked in."));
    }
}
