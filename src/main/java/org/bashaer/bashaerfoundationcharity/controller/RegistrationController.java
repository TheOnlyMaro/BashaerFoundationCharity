package org.bashaer.bashaerfoundationcharity.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.AttendanceDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.dao.TicketDao;
import org.bashaer.bashaerfoundationcharity.model.Payment;
import org.bashaer.bashaerfoundationcharity.model.Registration;
import org.bashaer.bashaerfoundationcharity.model.TicketType;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.ChequePaymentAdapter;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.OnlinePaymentAdapter;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.PaymentProcessor;
import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;

import java.util.Map;

public class RegistrationController {
    @FXML private ComboBox<EventDao.EventRecord> eventCombo;
    @FXML private TableView<Registration> registrationTable;
    @FXML private TableColumn<Registration, String> nameCol;
    @FXML private TableColumn<Registration, String> contactCol;
    @FXML private TableColumn<Registration, String> ticketCol;
    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private ComboBox<TicketType> ticketTypeCombo;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private TextField paymentDetailsField;
    @FXML private Button cancelButton;
    @FXML private Label countLabel;
    @FXML private Label statusLabel;

    private Map<Integer, String> tickets = Map.of();

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        contactCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().contact()));
        ticketCol.setCellValueFactory(c -> new SimpleStringProperty(tickets.getOrDefault(c.getValue().id(), "")));
        ticketTypeCombo.getItems().addAll(TicketDao.getTicketTypes());
        paymentMethodCombo.getItems().addAll("Online", "Cheque");
        paymentMethodCombo.getSelectionModel().selectFirst();
        loadEvents();
    }

    public void allowCancel(boolean allowed) {
        cancelButton.setVisible(allowed);
        cancelButton.setManaged(allowed); // no empty gap when hidden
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
        Registration selected = registrationTable.getSelectionModel().getSelectedItem();
        tickets = TicketDao.getTickets();
        registrationTable.getItems().setAll(RegistrationDao.findByEvent(eventCombo.getValue().getId()));
        if (registrationTable.getItems().contains(selected)) {
            registrationTable.getSelectionModel().select(selected);
        }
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
        if (!EmailStrategy.isValid(contact) && !SmsStrategy.isValid(contact)) {
            statusLabel.setText("Error: Enter a valid email or phone number.");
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
        if (tickets.containsKey(selected.id())) {
            statusLabel.setText("Error: " + selected.name() + " already has a ticket.");
            return;
        }
        RegistrationDao.cancel(selected.id());
        loadRegistrations();
        statusLabel.setText("Registration of " + selected.name() + " cancelled.");
    }

    @FXML
    protected void handleBuyTicket() {
        Registration selected = registrationTable.getSelectionModel().getSelectedItem();
        TicketType type = ticketTypeCombo.getValue();
        if (selected == null || type == null) {
            statusLabel.setText("Error: Select a registration and a ticket type.");
            return;
        }
        loadEvents();
        if (!new EventLifecycle(eventCombo.getValue().getStatus()).isRegistrationOpen()) {
            statusLabel.setText("Error: Tickets are closed, this event is " + eventCombo.getValue().getStatus() + ".");
            return;
        }
        loadRegistrations();
        if (tickets.containsKey(selected.id())) {
            statusLabel.setText("Error: " + selected.name() + " already has a ticket.");
            return;
        }

        Payment payment = null;
        if (type.price() > 0) {
            PaymentProcessor processor = "Cheque".equals(paymentMethodCombo.getValue()) ? new ChequePaymentAdapter() : new OnlinePaymentAdapter();
            try {
                payment = processor.pay(type.price(), paymentDetailsField.getText());
            } catch (IllegalArgumentException e) {
                statusLabel.setText("Error: " + e.getMessage());
                return;
            }
        }
        TicketDao.saveTicket(selected.id(), type, payment);
        paymentDetailsField.clear();
        loadRegistrations();
        statusLabel.setText(selected.name() + " has ticket " + tickets.get(selected.id()) + ".");
    }
}
