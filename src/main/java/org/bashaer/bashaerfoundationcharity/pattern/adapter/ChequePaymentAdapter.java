package org.bashaer.bashaerfoundationcharity.pattern.adapter;

import org.bashaer.bashaerfoundationcharity.model.Payment;

public class ChequePaymentAdapter implements PaymentProcessor {
    private final ChequeRegistry registry = new ChequeRegistry();

    @Override
    public Payment pay(double amount, String chequeNumber) {
        if (!chequeNumber.matches("\\d{1,9}") || !registry.registerCheque(Integer.parseInt(chequeNumber), amount)) {
            throw new IllegalArgumentException("Invalid cheque number.");
        }
        return new Payment("Cheque", amount, "CHQ-" + chequeNumber, "PENDING");
    }
}
