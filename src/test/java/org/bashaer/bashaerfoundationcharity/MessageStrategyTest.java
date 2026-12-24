package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.pattern.strategy.EmailStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SmsStrategy;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.SocialMediaStrategy;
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

    @Test
    public void testSocialMediaLimits() {
        SocialMediaStrategy page = new SocialMediaStrategy();
        assertDoesNotThrow(() -> page.send("bashaer.foundation_1", "a".repeat(280)));
        assertThrows(IllegalArgumentException.class, () -> page.send("bashaer foundation!", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> page.send("bashaer", "a".repeat(281)));
    }

    @Test
    public void testFormsUseTheSameContactRules() {
        assertTrue(EmailStrategy.isValid("mariam@mail.com"));
        assertTrue(SmsStrategy.isValid("+201000000000"));
        assertFalse(EmailStrategy.isValid("mariam") || SmsStrategy.isValid("mariam"));
        assertFalse(EmailStrategy.isValid("") || SmsStrategy.isValid(""));
    }
}
