package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.BeneficiaryDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.dao.MessageDao;
import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.dao.VolunteerDao;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.MessageStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SocialMediaStrategy;

public class MessageController {
    @FXML private ComboBox<String> channelCombo;
    @FXML private ComboBox<String> recipientCombo;
    @FXML private TextArea messageArea;
    @FXML private ListView<String> historyList;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        channelCombo.getItems().addAll("Email", "SMS", "Social Media");
        channelCombo.getSelectionModel().selectFirst();
        loadRecipients();
        loadHistory();
    }

    // Saved contacts are suggestions, any other contact (e.g. a donor's) can be typed in
    @FXML
    protected void loadRecipients() {
        String typed = recipientCombo.getEditor().getText();
        recipientCombo.getItems().clear();
        VolunteerDao.findVolunteers("").forEach(v -> addRecipient(v.contact()));
        BeneficiaryDao.getAllBeneficiaries().forEach(b -> addRecipient(b.contact()));
        EventDao.getAllEvents().forEach(e -> RegistrationDao.findByEvent(e.getId()).forEach(r -> addRecipient(r.contact())));
        recipientCombo.getEditor().setText(typed);
    }

    private void addRecipient(String contact) {
        if (contact != null && !contact.isBlank() && !recipientCombo.getItems().contains(contact)) {
            recipientCombo.getItems().add(contact);
        }
    }

    private void loadHistory() {
        historyList.getItems().setAll(MessageDao.getHistory());
    }

    @FXML
    protected void handleSend() {
        String channel = channelCombo.getValue();
        String recipient = recipientCombo.getEditor().getText().trim();
        String text = messageArea.getText().trim();
        if (recipient.isEmpty() || text.isEmpty()) {
            statusLabel.setText("Error: Enter a recipient and a message.");
            return;
        }

        MessageStrategy strategy = switch (channel) {
            case "SMS" -> new SmsStrategy();
            case "Social Media" -> new SocialMediaStrategy();
            default -> new EmailStrategy();
        };
        try {
            strategy.send(recipient, text);
        } catch (IllegalArgumentException e) {
            statusLabel.setText("Error: " + e.getMessage());
            return;
        }

        MessageDao.saveMessage(channel, recipient, text);
        messageArea.clear();
        loadHistory();
        statusLabel.setText(channel + " sent to " + recipient + ".");
    }
}
