package org.bashaer.bashaerfoundationcharity.pattern.command;

import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdmin;

// Also used to approve in-kind donations by giving them a value
public class UpdateDonationCommand implements AdminCommand {
    private final DonationAdmin admin;
    private final int donationId;
    private final double baseAmount;
    private final String category;
    private final double previousAmount;
    private final String previousCategory;

    public UpdateDonationCommand(DonationAdmin admin, Donation donation, double baseAmount, String category) {
        this.admin = admin;
        this.donationId = donation.getId();
        this.baseAmount = baseAmount;
        this.category = category;
        this.previousAmount = donation.getBaseDonation().getAmount();
        this.previousCategory = donation.getCategory();
    }

    @Override
    public void execute() { admin.updateDonation(donationId, baseAmount, category); }

    @Override
    public boolean undo() {
        admin.updateDonation(donationId, previousAmount, previousCategory);
        return true;
    }

    @Override
    public String getDescription() {
        return String.format("Set donation #%d to $%.2f in %s", donationId, baseAmount, category);
    }
}
