package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.model.Payment;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.ChequePaymentAdapter;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.OnlinePaymentAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentAdapterTest {

    @Test
    public void testOnlinePaymentCompletes() {
        Payment payment = new OnlinePaymentAdapter().pay(103.0, "4111 1111 1111 1111");
        assertEquals("COMPLETED", payment.status());
        assertTrue(payment.reference().startsWith("TXN-"));
    }

    @Test
    public void testChequeWaitsForClearing() {
        Payment payment = new ChequePaymentAdapter().pay(50.0, "1024");
        assertEquals("PENDING", payment.status());
        assertEquals("CHQ-1024", payment.reference());
    }

    @Test
    public void testInvalidDetailsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new OnlinePaymentAdapter().pay(10.0, "123"));
        assertThrows(IllegalArgumentException.class, () -> new ChequePaymentAdapter().pay(10.0, "abc"));
    }
}
