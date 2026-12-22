package org.bashaer.bashaerfoundationcharity.pattern.iterator;

import org.bashaer.bashaerfoundationcharity.model.Donation;

import java.util.Iterator;
import java.util.List;

public class DonationCollection implements Iterable<Donation> {
    private final List<Donation> donations;

    public DonationCollection(List<Donation> donations) {
        this.donations = donations;
    }

    @Override
    public Iterator<Donation> iterator() { return donations.iterator(); }

    // Goes only through in-kind donations that still need an approved value
    public Iterator<Donation> pendingIterator() { return new PendingDonationIterator(donations); }
}
