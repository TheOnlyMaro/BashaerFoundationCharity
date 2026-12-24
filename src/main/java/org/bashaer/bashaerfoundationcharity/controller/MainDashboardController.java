package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import org.bashaer.bashaerfoundationcharity.dao.RoleDao;
import org.bashaer.bashaerfoundationcharity.model.Role;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdminProxy;

import java.io.IOException;
import java.util.List;

public class MainDashboardController {
    @FXML
    private TabPane portalTabPane;
    @FXML
    private AdminController adminViewController;
    @FXML
    private VolunteerController volunteerViewController;
    @FXML
    private RegistrationController registrationViewController;

    private DonationAdminProxy admin;

    @FXML
    public void initialize() {
        System.out.println("Main Dashboard initialized successfully with multi-role tabs.");
    }

    // Keeps only the tabs that the role_tabs table gives to this role
    public void open(Role role, DonationAdminProxy admin) {
        List<String> tabs = RoleDao.getTabs(role.id());
        portalTabPane.getTabs().removeIf(tab -> !tabs.contains(tab.getText()));
        registrationViewController.allowCancel(role.needsPassword()); // only for admins
        this.admin = admin;
        adminViewController.open(admin);
    }

    @FXML
    protected void handleSwitchRole() throws IOException {
        admin.logout();
        volunteerViewController.unsubscribeAll();
        portalTabPane.getScene().setRoot(FXMLLoader.load(getClass().getResource("/org/bashaer/bashaerfoundationcharity/views/login_view.fxml")));
    }

    @FXML
    protected void handleOpenEventManager() {
        openNewWindow("/org/bashaer/bashaerfoundationcharity/views/event_manager.fxml", "Events Manager Portal");
    }

    @FXML
    protected void handleOpenVolunteerPortal() {
        openNewWindow("/org/bashaer/bashaerfoundationcharity/views/volunteer_ui.fxml", "Volunteer Observer Window");
    }

    private void openNewWindow(String absoluteFxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(absoluteFxmlPath));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            if (loader.getController() instanceof VolunteerController volunteer) {
                stage.setOnHidden(e -> volunteer.unsubscribeAll());
            }
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to open window [" + absoluteFxmlPath + "]: " + e.getMessage());
            e.printStackTrace();
        }
    }
}