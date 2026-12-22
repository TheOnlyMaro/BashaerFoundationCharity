package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.BeneficiaryDao;
import org.bashaer.bashaerfoundationcharity.model.Beneficiary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BeneficiaryDaoTest {

    @Test
    public void testDistributionsAndProgressAreTracked() {
        BeneficiaryDao.addBeneficiary("Family A", "0100000000", "Blankets");
        Beneficiary added = BeneficiaryDao.getAllBeneficiaries().getLast();
        assertEquals("Waiting", added.progress());

        BeneficiaryDao.recordDistribution(added.id(), "Blankets", 4);
        BeneficiaryDao.updateProgress(added.id(), "Needs met");
        Beneficiary updated = BeneficiaryDao.getAllBeneficiaries().getLast();
        assertEquals(4, updated.itemsReceived());
        assertEquals("Needs met", updated.progress());

        BeneficiaryDao.deleteBeneficiary(added.id());
        assertTrue(BeneficiaryDao.getAllBeneficiaries().stream().noneMatch(b -> b.id() == added.id()));
    }
}
