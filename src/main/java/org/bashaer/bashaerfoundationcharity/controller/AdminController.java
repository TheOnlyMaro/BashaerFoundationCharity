package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;
import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.pattern.command.AdminCommand;
import org.bashaer.bashaerfoundationcharity.pattern.command.DeleteDonationCommand;
import org.bashaer.bashaerfoundationcharity.pattern.command.UpdateDonationCommand;
import org.bashaer.bashaerfoundationcharity.pattern.iterator.DonationCollection;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdminProxy;

import java.util.Iterator;

public class AdminController {
    @FXML private PasswordField passwordField;
    @FXML private VBox adminBox;
    @FXML private TableView<Donation> donationTable;
    @FXML private TableColumn<Donation, Integer> idCol;
    @FXML private TableColumn<Donation, String> dateCol;
    @FXML private TableColumn<Donation, String> donorCol;
    @FXML private TableColumn<Donation, String> typeCol;
    @FXML private TableColumn<Donation, String> categoryCol;
    @FXML private TableColumn<Donation, Double> amountCol;
    @FXML private CheckBox pendingOnlyCheckBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Label statusLabel;
    @FXML private TextArea logArea;

    private final DonationAdminProxy admin = new DonationAdminProxy();
    private AdminCommand lastCommand;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        donorCol.setCellValueFactory(new PropertyValueFactory<>("donorName"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("donationType"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        // Fill the edit fields with the selected donation
        donationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                amountField.setText(String.valueOf(newVal.getBaseDonation().getAmount()));
                categoryCombo.setValue(newVal.getCategory());
            }
        });
    }

    @FXML
    protected void handleLogin() {
        boolean success = admin.login(passwordField.getText());
        passwordField.clear();
        adminBox.setDisable(!success);
        statusLabel.setText(success ? "Logged in as admin." : "Error: Wrong password.");
        if (success) {
            loadDonations();
        } else {
            donationTable.getItems().clear();
        }
    }

    @FXML
    protected void loadDonations() {
        categoryCombo.getItems().setAll(CategoryDao.getAllCategories().stream().map(CategoryItem::getName).toList());

        DonationCollection donations = new DonationCollection(admin.getDonations());
        Iterator<Donation> iterator = pendingOnlyCheckBox.isSelected() ? donations.pendingIterator() : donations.iterator();
        donationTable.getItems().clear();
        while (iterator.hasNext()) {
            donationTable.getItems().add(iterator.next());
        }
    }

    @FXML
    protected void handleUpdate() {
        Donation selected = donationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Error: Select a donation first.");
            return;
        }
        try {
            double amount = Double.parseDouble(amountField.getText());
            if (!(amount > 0) || Double.isInfinite(amount)) {
                statusLabel.setText("Error: Value must be more than 0 and not infinite.");
                return;
            }
            run(new UpdateDonationCommand(admin, selected, amount, categoryCombo.getValue()));
        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Value must be a valid number.");
        }
    }

    @FXML
    protected void handleDelete() {
        Donation selected = donationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Error: Select a donation first.");
            return;
        }
        run(new DeleteDonationCommand(admin, selected.getId()));
    }

    @FXML
    protected void handleUndo() {
        if (lastCommand == null || !lastCommand.undo()) {
            statusLabel.setText("Error: There is no update to undo.");
            return;
        }
        logArea.appendText("Undone: " + lastCommand.getDescription() + "\n");
        statusLabel.setText("Last update undone.");
        lastCommand = null;
        loadDonations();
    }

    private void run(AdminCommand command) {
        command.execute();
        lastCommand = command;
        logArea.appendText(command.getDescription() + "\n");
        statusLabel.setText("Done.");
        loadDonations();
    }
}
