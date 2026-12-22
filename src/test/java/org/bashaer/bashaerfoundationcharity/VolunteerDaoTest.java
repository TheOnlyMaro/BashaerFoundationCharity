package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.VolunteerDao;
import org.bashaer.bashaerfoundationcharity.model.Volunteer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VolunteerDaoTest {

    @Test
    public void testHoursNeedAnAssignment() {
        String skill = "First aid " + System.nanoTime();
        VolunteerDao.addVolunteer("Mariam", "mariam@mail.com", skill, "Fridays");
        Volunteer volunteer = VolunteerDao.findVolunteers(skill).getFirst();

        assertFalse(VolunteerDao.logHours(volunteer.id(), 1, 3));
        assertTrue(VolunteerDao.assignToEvent(volunteer.id(), 1));
        assertTrue(VolunteerDao.logHours(volunteer.id(), 1, 3));
        assertEquals(3, VolunteerDao.findVolunteers(skill).getFirst().hours());

        VolunteerDao.deleteVolunteer(volunteer.id());
        assertTrue(VolunteerDao.findVolunteers(skill).isEmpty());
    }
}
