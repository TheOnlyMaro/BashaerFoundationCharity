package org.bashaer.bashaerfoundationcharity.pattern.adapter;

import org.bashaer.bashaerfoundationcharity.model.Payment;

public class OnlinePaymentAdapter implements PaymentProcessor {
    private final OnlineGateway gateway = new OnlineGateway();

    @Override
    public Payment pay(double amount, String cardNumber) {
        String transactionId = gateway.chargeCard(cardNumber.replace(" ", ""), Math.round(amount * 100));
        return new Payment("Online", amount, transactionId, "COMPLETED");
    }
}
