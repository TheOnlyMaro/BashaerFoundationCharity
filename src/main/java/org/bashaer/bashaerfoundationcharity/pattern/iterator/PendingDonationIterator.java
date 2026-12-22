package org.bashaer.bashaerfoundationcharity.pattern.iterator;

import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.model.InKindDonation;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class PendingDonationIterator implements Iterator<Donation> {
    private final List<Donation> donations;
    private int position = 0;

    public PendingDonationIterator(List<Donation> donations) {
        this.donations = donations;
    }

    @Override
    public boolean hasNext() {
        while (position < donations.size() && !isPending(donations.get(position))) {
            position++;
        }
        return position < donations.size();
    }

    @Override
    public Donation next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return donations.get(position++);
    }

    private boolean isPending(Donation donation) {
        Donation base = donation.getBaseDonation();
        return base instanceof InKindDonation && base.getAmount() == 0;
    }
}
