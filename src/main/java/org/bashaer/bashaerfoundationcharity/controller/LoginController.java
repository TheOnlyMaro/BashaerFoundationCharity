package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.bashaer.bashaerfoundationcharity.dao.RoleDao;
import org.bashaer.bashaerfoundationcharity.model.Role;
import org.bashaer.bashaerfoundationcharity.pattern.proxy.DonationAdminProxy;

import java.io.IOException;

public class LoginController {
    @FXML private VBox root;
    @FXML private HBox roleBox;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final DonationAdminProxy admin = new DonationAdminProxy();

    @FXML
    public void initialize() {
        for (Role role : RoleDao.getAllRoles()) {
            Button button = new Button(role.name());
            button.setStyle("-fx-background-color: #2b7a78; -fx-text-fill: white;");
            button.setDefaultButton(role.needsPassword()); // Enter in the password field
            button.setOnAction(e -> login(role));
            roleBox.getChildren().add(button);
        }
    }

    private void login(Role role) {
        if (role.needsPassword() && !admin.login(passwordField.getText())) {
            passwordField.clear();
            statusLabel.setText("Error: Wrong password.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/bashaer/bashaerfoundationcharity/views/main_dashboard.fxml"));
            Parent dashboard = loader.load();
            loader.<MainDashboardController>getController().open(role, admin);
            root.getScene().setRoot(dashboard);
        } catch (IOException e) {
            System.err.println("Failed to open the dashboard: " + e.getMessage());
        }
    }
}
