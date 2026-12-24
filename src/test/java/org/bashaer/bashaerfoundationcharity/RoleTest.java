package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.RoleDao;
import org.bashaer.bashaerfoundationcharity.model.Role;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdminProxy;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RoleTest {

    private Role role(String name) {
        return RoleDao.getAllRoles().stream().filter(r -> r.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    public void testOnlyAdminNeedsAPassword() {
        assertFalse(role("Guest").needsPassword());
        assertFalse(role("Volunteer").needsPassword());
        assertTrue(role("Admin").needsPassword());
    }

    @Test
    public void testAdminTabIsOnlyForAdmins() {
        assertFalse(RoleDao.getTabs(role("Guest").id()).contains("Admin"));
        assertFalse(RoleDao.getTabs(role("Volunteer").id()).contains("Admin"));
        assertTrue(RoleDao.getTabs(role("Admin").id()).contains("Admin"));
    }

    @Test
    public void testProxyLocksAgainAfterLogout() {
        DonationAdminProxy admin = new DonationAdminProxy();
        assertThrows(SecurityException.class, admin::getDonations);
        assertTrue(admin.login("admin123"));
        assertDoesNotThrow(admin::getDonations);
        admin.logout();
        assertThrows(SecurityException.class, admin::getDonations);
    }

    @Test
    public void testTabNamesMatchTheDashboard() throws IOException {
        String dashboard = new String(Main.class.getResourceAsStream("views/main_dashboard.fxml").readAllBytes());
        List<String> tabs = RoleDao.getTabs(role("Admin").id());
        assertTrue(tabs.stream().allMatch(tab -> dashboard.contains("<Tab text=\"" + tab + "\">")));
    }
}
