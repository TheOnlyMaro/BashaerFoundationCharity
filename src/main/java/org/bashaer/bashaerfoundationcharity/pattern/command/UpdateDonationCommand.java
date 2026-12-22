package org.bashaer.bashaerfoundationcharity.pattern.command;

import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdmin;

// Also used to approve in-kind donations by giving them a value
public class UpdateDonationCommand implements AdminCommand {
    private final DonationAdmin admin;
    private final int donationId;
    private final double baseAmount;
    private final String category;

    public UpdateDonationCommand(DonationAdmin admin, int donationId, double baseAmount, String category) {
        this.admin = admin;
        this.donationId = donationId;
        this.baseAmount = baseAmount;
        this.category = category;
    }

    @Override
    public void execute() { admin.updateDonation(donationId, baseAmount, category); }

    @Override
    public String getDescription() {
        return String.format("Set donation #%d to $%.2f in %s", donationId, baseAmount, category);
    }
}
