package org.bashaer.bashaerfoundationcharity.pattern.command;

import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdmin;

public class DeleteDonationCommand implements AdminCommand {
    private final DonationAdmin admin;
    private final int donationId;

    public DeleteDonationCommand(DonationAdmin admin, int donationId) {
        this.admin = admin;
        this.donationId = donationId;
    }

    @Override
    public void execute() { admin.deleteDonation(donationId); }

    @Override
    public String getDescription() { return "Deleted donation #" + donationId; }
}
