package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.model.*;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.ChequePaymentAdapter;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.OnlinePaymentAdapter;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.PaymentProcessor;
import org.bashaer.bashaerfoundationcharity.pattern.facade.DonationFacade;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.ReceiptStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.StandardReceiptStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.TaxExemptReceiptStrategy;

public class UserDashboardController {
    @FXML private TextField donorNameField;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> donationTypeCombo;
    @FXML private ComboBox<String> categoryCombo;

    @FXML private VBox paymentBox;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private TextField paymentDetailsField;

    @FXML private VBox inKindBox;
    @FXML private TextField itemDescriptionField;
    @FXML private TextField quantityField;

    @FXML private CheckBox anonymousCheckBox;
    @FXML private CheckBox processingFeeCheckBox;
    @FXML private CheckBox logisticsFeeCheckBox;

    @FXML private ComboBox<String> receiptStrategyCombo;
    @FXML private Label statusLabel;
    @FXML private TextArea receiptArea;
    @FXML private TextField donationIdField;

    private final DonationFacade donationFacade = new DonationFacade();

    @FXML
    public void initialize() {
        donationTypeCombo.getItems().addAll("Monetary", "InKind");
        receiptStrategyCombo.getItems().addAll("Standard Receipt", "Tax-Exempt Official Receipt");
        receiptStrategyCombo.getSelectionModel().selectFirst();

        paymentMethodCombo.getItems().addAll("Online", "Cheque");
        paymentMethodCombo.getSelectionModel().selectFirst();

        // Load open categories from the DB Lookup DAO
        loadCategories();

        // Default state: Hide type-specific and value fields initially
        amountField.setVisible(false);
        amountField.setManaged(false);
        anonymousCheckBox.setVisible(false);
        anonymousCheckBox.setManaged(false);
        processingFeeCheckBox.setVisible(false);
        processingFeeCheckBox.setManaged(false);
        logisticsFeeCheckBox.setVisible(false);
        logisticsFeeCheckBox.setManaged(false);

        // Dynamic UI listener
        donationTypeCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isMonetary = "Monetary".equals(newVal);
            boolean isInKind = "InKind".equals(newVal);
            boolean isSelected = newVal != null;

            inKindBox.setVisible(isInKind);
            inKindBox.setManaged(isInKind);

            // Show amount field ONLY when Monetary is chosen
            amountField.setVisible(isMonetary);
            amountField.setManaged(isMonetary);
            paymentBox.setVisible(isMonetary);
            paymentBox.setManaged(isMonetary);

            anonymousCheckBox.setVisible(isSelected);
            anonymousCheckBox.setManaged(isSelected);

            processingFeeCheckBox.setVisible(isMonetary);
            processingFeeCheckBox.setManaged(isMonetary);

            logisticsFeeCheckBox.setVisible(isInKind);
            logisticsFeeCheckBox.setManaged(isInKind);
        });
    }

    private void loadCategories() {
        categoryCombo.getItems().clear();
        for (CategoryItem item : CategoryDao.getAllCategories()) {
            categoryCombo.getItems().add(item.getName());
        }
    }

    @FXML
    protected void handleCategoryClick(){
        loadCategories();
    }

    @FXML
    protected void handleSubmitDonation() {
        try {
            String name = donorNameField.getText();
            String type = donationTypeCombo.getValue();
            String category = categoryCombo.getValue();

              if (type == null || category == null || (!anonymousCheckBox.isSelected() && (name == null || name.trim().isEmpty()))) {
                statusLabel.setText("Error: Please fill in all required fields (including Category).");
                return;
            }

            double baseAmount = 0.0;
            String desc = null;
            int qty = 1;
            boolean coverFee;
            PaymentProcessor processor = null;

            if ("InKind".equals(type)) {
                desc = itemDescriptionField.getText();
                if (desc.isBlank() || !quantityField.getText().matches("[1-9]\\d{0,8}")) {
                    statusLabel.setText("Error: Enter an item description and a quantity.");
                    return;
                }
                qty = Integer.parseInt(quantityField.getText());
                coverFee = logisticsFeeCheckBox.isSelected();
            } else {
                baseAmount = Double.parseDouble(amountField.getText());
                if (Double.isInfinite(baseAmount)) throw new NumberFormatException();
                coverFee = processingFeeCheckBox.isSelected();
                processor = "Cheque".equals(paymentMethodCombo.getValue()) ? new ChequePaymentAdapter() : new OnlinePaymentAdapter();
            }

            int donationId = donationFacade.submitDonation(type, baseAmount, name, desc, qty, category,
                    anonymousCheckBox.isSelected(), coverFee, processor, paymentDetailsField.getText());
            if (donationId == -1) {
                statusLabel.setText("Error: Donation could not be saved.");
                return;
            }

            statusLabel.setText("Success! Saved as donation #" + donationId + " under category: " + category);
            receiptArea.setText(donationFacade.getReceipt(donationId, selectedReceiptStrategy()));

            // A second click must not save (and charge) the same donation again
            amountField.clear();
            paymentDetailsField.clear();
            itemDescriptionField.clear();
            quantityField.clear();

        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Monetary amount must be a valid number.");
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Regenerates the receipt of any stored donation in the selected format
    @FXML
    protected void handleFetchReceipt() {
        try {
            int id = Integer.parseInt(donationIdField.getText().trim());
            String receipt = donationFacade.getReceipt(id, selectedReceiptStrategy());
            receiptArea.setText(receipt == null ? "" : receipt);
            statusLabel.setText(receipt == null ? "No donation found with ID " + id : "Receipt for donation #" + id);
        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Donation ID must be a number.");
        }
    }

    private ReceiptStrategy selectedReceiptStrategy() {
        return "Tax-Exempt Official Receipt".equals(receiptStrategyCombo.getValue())
                ? new TaxExemptReceiptStrategy()
                : new StandardReceiptStrategy();
    }
}
