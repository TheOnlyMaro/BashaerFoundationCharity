package org.bashaer.bashaerfoundationcharity.pattern.adapter;

import org.bashaer.bashaerfoundationcharity.model.Payment;

// Target: the only payment interface the rest of the system knows about
public interface PaymentProcessor {
    Payment pay(double amount, String details);
}
