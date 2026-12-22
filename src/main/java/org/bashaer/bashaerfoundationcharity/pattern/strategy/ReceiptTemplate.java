package org.bashaer.bashaerfoundationcharity.pattern.strategy;

import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.model.InKindDonation;

// Template Method: fixed receipt layout, subclasses only supply the header and footer
public abstract class ReceiptTemplate implements ReceiptStrategy {

    @Override
    public final String generateReceipt(Donation donation) {
        StringBuilder receipt = new StringBuilder(header());

        addLine(receipt, "Donation ID", donation.getId() == 0 ? null : String.valueOf(donation.getId()));
        addLine(receipt, "Date", donation.getDate());
        addLine(receipt, "Donor Name", donation.getDonorName());
        addLine(receipt, "Donation Type", donation.getDonationType());
        addLine(receipt, "Category", donation.getCategory());
        if (donation.getBaseDonation() instanceof InKindDonation inKind) {
            addLine(receipt, "Item Description", inKind.getItemDescription());
            addLine(receipt, "Quantity", String.valueOf(inKind.getQuantity()));
        }
        // In-kind goods have no value until an admin approves them
        boolean pending = donation.getBaseDonation().getAmount() == 0;
        addLine(receipt, "Total Amount", pending ? "Pending valuation" : String.format("$%.2f", donation.getAmount()));

        receipt.append(footer());
        System.out.println(receipt); // Printed to console as requested
        return receipt.toString();
    }

    protected abstract String header();
    protected abstract String footer();

    // Empty fields are left out of the receipt
    private void addLine(StringBuilder receipt, String label, String value) {
        if (value != null && !value.isBlank()) {
            receipt.append(String.format("%-17s: %s\n", label, value));
        }
    }
}
