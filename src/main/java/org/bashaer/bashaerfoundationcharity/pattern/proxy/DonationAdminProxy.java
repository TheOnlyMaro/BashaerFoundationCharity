package org.bashaer.bashaerfoundationcharity.pattern.proxy;

import org.bashaer.bashaerfoundationcharity.model.Donation;

import java.util.List;

// Protection Proxy: nothing reaches the real object until the admin logs in
public class DonationAdminProxy implements DonationAdmin {
    private static final String ADMIN_PASSWORD = "admin123"; // demo password

    private final DonationAdmin realAdmin = new RealDonationAdmin();
    private boolean loggedIn = false;

    public boolean login(String password) {
        loggedIn = ADMIN_PASSWORD.equals(password);
        return loggedIn;
    }

    public void logout() { loggedIn = false; }

    private void checkAccess() {
        if (!loggedIn) {
            throw new SecurityException("Admin login required.");
        }
    }

    @Override
    public List<Donation> getDonations() {
        checkAccess();
        return realAdmin.getDonations();
    }

    @Override
    public void updateDonation(int id, double baseAmount, String category) {
        checkAccess();
        realAdmin.updateDonation(id, baseAmount, category);
    }

    @Override
    public void deleteDonation(int id) {
        checkAccess();
        realAdmin.deleteDonation(id);
    }
}
