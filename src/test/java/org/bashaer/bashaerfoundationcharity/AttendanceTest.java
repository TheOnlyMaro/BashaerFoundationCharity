package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.AttendanceDao;
import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceTest {

    @Test
    public void testAttendeeChecksInOnce() {
        RegistrationDao.register(1, "Sara", "sara" + System.nanoTime() + "@mail.com");
        int id = RegistrationDao.findByEvent(1).getLast().id();
        assertFalse(AttendanceDao.getCheckIns().containsKey(id));
        assertTrue(AttendanceDao.checkIn(id));
        assertFalse(AttendanceDao.checkIn(id));
        assertTrue(AttendanceDao.getCheckIns().containsKey(id));
    }

    @Test
    public void testCheckInOnlyWhileActive() {
        assertTrue(new EventLifecycle("Active").isCheckInOpen());
        assertFalse(new EventLifecycle("Upcoming").isCheckInOpen());
        assertFalse(new EventLifecycle("Completed").isCheckInOpen());
    }
}
