package org.bashaer.bashaerfoundationcharity.pattern.adapter;

import java.util.UUID;

// Adaptee: simulated card gateway that charges in cents
public class OnlineGateway {
    public String chargeCard(String cardNumber, long amountInCents) {
        if (!cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be 16 digits.");
        }
        if (amountInCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
