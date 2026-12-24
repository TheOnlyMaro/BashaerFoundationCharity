package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.RegistrationDao;
import org.bashaer.bashaerfoundationcharity.dao.TicketDao;
import org.bashaer.bashaerfoundationcharity.model.Payment;
import org.bashaer.bashaerfoundationcharity.model.TicketType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TicketTest {

    @Test
    public void testTicketIsSavedWithItsTypeAndPayment() {
        List<TicketType> types = TicketDao.getTicketTypes();
        assertEquals(0, types.getFirst().price());

        RegistrationDao.register(1, "Ali", "ali" + System.nanoTime() + "@mail.com");
        int id = RegistrationDao.findByEvent(1).getLast().id();
        TicketType paid = types.getLast();
        TicketDao.saveTicket(id, paid, new Payment("Cheque", paid.price(), "CHQ-1", "PENDING"));
        assertTrue(TicketDao.getTickets().get(id).endsWith(paid.name() + " (PENDING)"));
    }
}
