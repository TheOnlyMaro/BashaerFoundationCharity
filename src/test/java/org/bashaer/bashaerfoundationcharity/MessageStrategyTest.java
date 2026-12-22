package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MessageStrategyTest {

    @Test
    public void testEachChannelChecksItsRecipient() {
        assertDoesNotThrow(() -> new EmailStrategy().send("mariam@mail.com", "Hello"));
        assertDoesNotThrow(() -> new SmsStrategy().send("01000000000", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> new EmailStrategy().send("01000000000", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> new SmsStrategy().send("mariam@mail.com", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> new SmsStrategy().send("01000000000", "a".repeat(161)));
    }
}
