package org.bashaer.bashaerfoundationcharity.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.BeneficiaryDao;
import org.bashaer.bashaerfoundationcharity.model.Beneficiary;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;

import java.util.List;

public class BeneficiaryController {
    @FXML private TableView<Beneficiary> beneficiaryTable;
    @FXML private TableColumn<Beneficiary, String> nameCol;
    @FXML private TableColumn<Beneficiary, String> contactCol;
    @FXML private TableColumn<Beneficiary, String> needsCol;
    @FXML private TableColumn<Beneficiary, String> progressCol;
    @FXML private TableColumn<Beneficiary, Integer> itemsCol;

    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private TextField needsField;
    @FXML private TextField itemField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> progressCombo;
    @FXML private Label impactLabel;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        contactCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().contact()));
        needsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().needs()));
        progressCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().progress()));
        itemsCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().itemsReceived()));
        progressCombo.getItems().addAll("Waiting", "Improving", "Needs met");
        loadBeneficiaries();
    }

    private void loadBeneficiaries() {
        List<Beneficiary> all = BeneficiaryDao.getAllBeneficiaries();
        beneficiaryTable.getItems().setAll(all);

        long met = all.stream().filter(b -> "Needs met".equals(b.progress())).count();
        int items = all.stream().mapToInt(Beneficiary::itemsReceived).sum();
        impactLabel.setText("Impact: " + met + " of " + all.size() + " beneficiaries have their needs met, "
                + items + " items distributed");
    }

    @FXML
    protected void handleAdd() {
        if (nameField.getText().isBlank()) {
            statusLabel.setText("Error: Enter the beneficiary's name.");
            return;
        }
        String contact = contactField.getText().trim();
        if (!EmailStrategy.isValid(contact) && !SmsStrategy.isValid(contact)) {
            statusLabel.setText("Error: Enter a valid email or phone number.");
            return;
        }
        BeneficiaryDao.addBeneficiary(nameField.getText().trim(), contact, needsField.getText());
        nameField.clear();
        contactField.clear();
        needsField.clear();
        loadBeneficiaries();
        statusLabel.setText("Beneficiary added.");
    }

    @FXML
    protected void handleDelete() {
        Beneficiary beneficiary = selectedBeneficiary();
        if (beneficiary == null) return;
        BeneficiaryDao.deleteBeneficiary(beneficiary.id());
        loadBeneficiaries();
        statusLabel.setText("Beneficiary deleted.");
    }

    @FXML
    protected void handleDistribute() {
        Beneficiary beneficiary = selectedBeneficiary();
        if (beneficiary == null) return;
        if (itemField.getText().isBlank() || !quantityField.getText().matches("[1-9]\\d{0,8}")) {
            statusLabel.setText("Error: Enter an item and a quantity.");
            return;
        }
        BeneficiaryDao.recordDistribution(beneficiary.id(), itemField.getText().trim(), Integer.parseInt(quantityField.getText()));
        itemField.clear();
        quantityField.clear();
        loadBeneficiaries();
        statusLabel.setText("Distribution recorded for " + beneficiary.name() + ".");
    }

    @FXML
    protected void handleUpdateProgress() {
        Beneficiary beneficiary = selectedBeneficiary();
        if (beneficiary == null) return;
        if (progressCombo.getValue() == null) {
            statusLabel.setText("Error: Select the progress.");
            return;
        }
        BeneficiaryDao.updateProgress(beneficiary.id(), progressCombo.getValue());
        loadBeneficiaries();
        statusLabel.setText("Progress updated.");
    }

    private Beneficiary selectedBeneficiary() {
        Beneficiary beneficiary = beneficiaryTable.getSelectionModel().getSelectedItem();
        if (beneficiary == null) {
            statusLabel.setText("Error: Select a beneficiary first.");
        }
        return beneficiary;
    }
}
