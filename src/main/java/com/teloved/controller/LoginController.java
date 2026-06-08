package com.teloved.controller;

import com.teloved.App;
import com.teloved.model.User;
import com.teloved.service.UserService;
import com.teloved.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controller untuk login.fxml
 */
public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Button        loginButton;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        errorLabel.setText("");
        // Hint default untuk demo
        emailField.setPromptText("buyer@teloved.com / seller@teloved.com / admin@teloved.com");
        passwordField.setPromptText("[role]123  contoh: buyer123");
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String pass  = passwordField.getText().trim();

        if (email.isBlank() || pass.isBlank()) {
            errorLabel.setText("Email dan password tidak boleh kosong.");
            return;
        }

        userService.login(email, pass).ifPresentOrElse(user -> {
            SessionManager.setCurrentUser(user);
            try {
                String fxml = switch (user.getRole()) {
                    case "BUYER"  -> "buyer_dashboard";
                    case "SELLER" -> "seller_dashboard";
                    case "ADMIN"  -> "admin_dashboard";
                    default       -> "login";
                };
                App.navigateTo(fxml);
            } catch (Exception e) {
    e.printStackTrace();
    errorLabel.setText("Error navigasi: " + e.getMessage());
}
        }, () -> errorLabel.setText("Email atau password salah."));
    }

    @FXML
    private void goToRegister() {
        try { App.navigateTo("register"); }
        catch (Exception e) { errorLabel.setText("Error: " + e.getMessage()); }
    }
}
