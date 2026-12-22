package org.bashaer.bashaerfoundationcharity.pattern.proxy;

import org.bashaer.bashaerfoundationcharity.dao.DonationDao;
import org.bashaer.bashaerfoundationcharity.dao.PaymentDao;
import org.bashaer.bashaerfoundationcharity.model.Donation;

import java.util.List;

public class RealDonationAdmin implements DonationAdmin {
    @Override
    public List<Donation> getDonations() { return DonationDao.getAllDonations(); }

    @Override
    public void updateDonation(int id, double baseAmount, String category) {
        DonationDao.updateDonation(id, baseAmount, category);
    }

    @Override
    public void deleteDonation(int id) {
        PaymentDao.deleteByDonation(id);
        DonationDao.deleteDonation(id);
    }
}
