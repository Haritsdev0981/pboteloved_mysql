package com.teloved.controller;

import com.teloved.App;
import com.teloved.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField     nameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     tokoField;
    @FXML private Label         tokoLabel;
    @FXML private RadioButton   buyerRadio;
    @FXML private RadioButton   sellerRadio;
    @FXML private Label         errorLabel;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        errorLabel.setText("");
        tokoField.setVisible(false);
        tokoLabel.setVisible(false);
        tokoField.setManaged(false);
        tokoLabel.setManaged(false);
    }

    @FXML
    private void onRoleChanged() {
        boolean isSeller = sellerRadio.isSelected();
        tokoField.setVisible(isSeller);
        tokoLabel.setVisible(isSeller);
        tokoField.setManaged(isSeller);
        tokoLabel.setManaged(isSeller);
    }

    @FXML
    private void handleRegister() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass  = passwordField.getText().trim();

        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            errorLabel.setText("Semua field wajib diisi."); return;
        }
        if (pass.length() < 6) {
            errorLabel.setText("Password minimal 6 karakter."); return;
        }
        try {
            if (sellerRadio.isSelected()) {
                userService.registerSeller(name, email, pass, tokoField.getText().trim());
            } else {
                userService.registerBuyer(name, email, pass);
            }
            showInfo("Berhasil", "Akun berhasil dibuat! Silakan login.");
            App.navigateTo("login");
        } catch (Exception ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    @FXML
    private void goToLogin() {
        try { App.navigateTo("login"); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }
}
