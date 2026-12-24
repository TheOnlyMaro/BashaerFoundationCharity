package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.DonationDao;
import org.bashaer.bashaerfoundationcharity.model.InKindDonation;
import org.bashaer.bashaerfoundationcharity.pattern.command.AdminCommand;
import org.bashaer.bashaerfoundationcharity.pattern.command.DeleteDonationCommand;
import org.bashaer.bashaerfoundationcharity.pattern.command.UpdateDonationCommand;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdmin;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.RealDonationAdmin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DonationCommandTest {

    @Test
    public void testUndoRestoresTheDonation() {
        DonationAdmin admin = new RealDonationAdmin();
        int id = DonationDao.saveDonation(new InKindDonation(0, "Omar", "Blankets", 5), 0, "Other");

        AdminCommand approve = new UpdateDonationCommand(admin, DonationDao.fetchById(id), 80, "Any/All");
        approve.execute();
        assertEquals(80, DonationDao.fetchById(id).getAmount());

        assertTrue(approve.undo());
        assertEquals(0, DonationDao.fetchById(id).getAmount()); // waiting for approval again
        assertEquals("Other", DonationDao.fetchById(id).getCategory());

        AdminCommand delete = new DeleteDonationCommand(admin, id);
        delete.execute();
        assertFalse(delete.undo());
        assertNull(DonationDao.fetchById(id));
    }
}
