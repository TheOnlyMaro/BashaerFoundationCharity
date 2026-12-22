package org.bashaer.bashaerfoundationcharity.pattern.facade;

import org.bashaer.bashaerfoundationcharity.dao.DonationDao;
import org.bashaer.bashaerfoundationcharity.dao.PaymentDao;
import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.model.Payment;
import org.bashaer.bashaerfoundationcharity.pattern.adapter.PaymentProcessor;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.AnonymousDonorDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.LogisticsFeeDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.ProcessingFeeCoveredDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.factory.DonationFactory;
import org.bashaer.bashaerfoundationcharity.pattern.strategy.ReceiptStrategy;

// Facade: one entry point that hides the factory, decorators, payment, receipt strategy and DAOs
public class DonationFacade {

    // Charges monetary donations (processor is null for in-kind), then saves and returns its new id (-1 if saving failed)
    public int submitDonation(String type, double amount, String donorName, String itemDescription, int quantity,
                              String category, boolean anonymous, boolean coverFee,
                              PaymentProcessor processor, String paymentDetails) {
        Donation donation = DonationFactory.createDonation(type, amount, donorName, itemDescription, quantity);

        if (anonymous) {
            donation = new AnonymousDonorDecorator(donation);
        }
        if (coverFee) {
            donation = "monetary".equalsIgnoreCase(type)
                    ? new ProcessingFeeCoveredDecorator(donation)
                    : new LogisticsFeeDecorator(donation);
        }

        Payment payment = processor == null ? null : processor.pay(donation.getAmount(), paymentDetails);
        int donationId = DonationDao.saveDonation(donation, amount, category);
        if (payment != null && donationId != -1) {
            PaymentDao.savePayment(donationId, payment);
        }
        return donationId;
    }

    // Works for new and old donations, returns null if the id does not exist
    public String getReceipt(int donationId, ReceiptStrategy strategy) {
        Donation donation = DonationDao.fetchById(donationId);
        if (donation == null) return null;

        String receipt = strategy.generateReceipt(donation);
        Payment payment = PaymentDao.findByDonation(donationId);
        return payment == null ? receipt
                : receipt + "Payment: " + payment.method() + " " + payment.reference() + " (" + payment.status() + ")\n";
    }
}
