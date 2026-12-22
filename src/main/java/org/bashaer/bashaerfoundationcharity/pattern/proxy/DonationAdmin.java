package org.bashaer.bashaerfoundationcharity.pattern.proxy;

import org.bashaer.bashaerfoundationcharity.model.Donation;

import java.util.List;

public interface DonationAdmin {
    List<Donation> getDonations();
    void updateDonation(int id, double baseAmount, String category);
    void deleteDonation(int id);
}
