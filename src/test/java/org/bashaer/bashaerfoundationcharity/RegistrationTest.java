package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RegistrationTest {

    @Test
    public void testContactRegistersOncePerEvent() {
        String contact = "omar" + System.nanoTime() + "@mail.com";
        assertTrue(RegistrationDao.register(1, "Omar", contact));
        assertFalse(RegistrationDao.register(1, "Omar", contact.toUpperCase()));
        assertTrue(RegistrationDao.register(2, "Omar", contact));
        assertEquals(1, RegistrationDao.findByEvent(1).stream().filter(r -> r.contact().equals(contact)).count());
    }

    @Test
    public void testRegistrationClosesWithTheEvent() {
        assertTrue(new EventLifecycle("Upcoming").isRegistrationOpen());
        assertTrue(new EventLifecycle("Active").isRegistrationOpen());
        assertFalse(new EventLifecycle("Completed").isRegistrationOpen());
        assertFalse(new EventLifecycle("Cancelled").isRegistrationOpen());
    }
}
