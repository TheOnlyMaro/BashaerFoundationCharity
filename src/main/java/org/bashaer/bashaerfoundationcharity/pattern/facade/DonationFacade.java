package org.bashaer.bashaerfoundationcharity.pattern.facade;

import org.bashaer.bashaerfoundationcharity.dao.DonationDao;
import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.AnonymousDonorDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.LogisticsFeeDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.ProcessingFeeCoveredDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.factory.DonationFactory;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.ReceiptStrategy;

// Facade: one entry point that hides the factory, decorators, receipt strategy and DAO
public class DonationFacade {

    // Saves the donation and returns its new id (-1 if saving failed)
    public int submitDonation(String type, double amount, String donorName, String itemDescription, int quantity,
                              String category, boolean anonymous, boolean coverFee) {
        Donation donation = DonationFactory.createDonation(type, amount, donorName, itemDescription, quantity);

        if (anonymous) {
            donation = new AnonymousDonorDecorator(donation);
        }
        if (coverFee) {
            donation = "monetary".equalsIgnoreCase(type)
                    ? new ProcessingFeeCoveredDecorator(donation)
                    : new LogisticsFeeDecorator(donation);
        }
        return DonationDao.saveDonation(donation, amount, category);
    }

    // Works for new and old donations, returns null if the id does not exist
    public String getReceipt(int donationId, ReceiptStrategy strategy) {
        Donation donation = DonationDao.fetchById(donationId);
        return donation == null ? null : strategy.generateReceipt(donation);
    }
}
