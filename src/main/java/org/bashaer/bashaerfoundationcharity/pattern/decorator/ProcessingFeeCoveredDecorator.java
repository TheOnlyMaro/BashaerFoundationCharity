package org.bashaer.bashaerfoundationcharity.pattern.decorator;

import org.bashaer.bashaerfoundationcharity.model.Donation;

public class ProcessingFeeCoveredDecorator extends DonationDecorator {
    public ProcessingFeeCoveredDecorator(Donation decoratedDonation) {
        super(decoratedDonation);
    }

    @Override
    public double getAmount() {
        // Adds a 3% processing fee coverage to the total donation amount, rounded to cents
        return Math.round(decoratedDonation.getAmount() * 103) / 100.0;
    }

    @Override
    public String getDonationType() {
        return decoratedDonation.getDonationType();
    }
}