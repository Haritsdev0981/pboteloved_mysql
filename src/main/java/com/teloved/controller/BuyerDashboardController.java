package com.teloved.controller;

import com.teloved.App;
import com.teloved.model.*;
import com.teloved.service.*;
import com.teloved.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;

/**
 * Controller untuk buyer_dashboard.fxml
 * Buyer: lihat katalog, laporkan produk, kelola laporan sendiri
 */
public class BuyerDashboardController {

    // ---- Header ----
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;

    // ---- Catalog tab ----
    @FXML private TextField        searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private FlowPane         productGrid;

    // ---- My Reports tab ----
    @FXML private TableView<ProductReport>         reportsTable;
    @FXML private TableColumn<ProductReport,String> colRptId;
    @FXML private TableColumn<ProductReport,String> colRptProd;
    @FXML private TableColumn<ProductReport,String> colRptReason;
    @FXML private TableColumn<ProductReport,String> colRptStatus;
    @FXML private TableColumn<ProductReport,String> colRptDate;
    @FXML private TableColumn<ProductReport,String> colRptAksi;

    // ---- Profile tab ----
    @FXML private TextField profileName;
    @FXML private TextField profileEmail;
    @FXML private TextField profileTelp;
    @FXML private TextField profileAlamat;
    @FXML private PasswordField profilePass;
    @FXML private Label profileError;

    private final ProductService       productSvc = new ProductService();
    private final ProductReportService reportSvc  = new ProductReportService();
    private final UserService          userSvc    = new UserService();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "! 👋");
        roleLabel.setText("Role: BUYER");

        // Category filter
        categoryFilter.getItems().addAll("Semua","Elektronik","Fashion","Buku","Perabot","Olahraga","Lainnya");
        categoryFilter.setValue("Semua");

        loadCatalog(productSvc.findAllAktif());
        setupReportsTable();
        loadReports();
        loadProfile();
    }

    // ===================== CATALOG =====================
    private void loadCatalog(List<Product> products) {
        productGrid.getChildren().clear();
        if (products.isEmpty()) {
            Label empty = new Label("Tidak ada produk tersedia.");
            empty.setStyle("-fx-text-fill: #888888;");
            productGrid.getChildren().add(empty);
            return;
        }
        products.forEach(p -> productGrid.getChildren().add(buildProductCard(p)));
    }

    private VBox buildProductCard(Product p) {
        VBox card = new VBox(8);
        card.setPrefWidth(210);
        card.setStyle(
            "-fx-background-color: #16213e; -fx-background-radius: 12;" +
            "-fx-padding: 14; -fx-effect: dropshadow(gaussian,rgba(0,0,0,.3),8,0,0,2);"
        );

        if (p.getImage() != null && !p.getImage().isBlank()) {
        File imgFile = new File(p.getImage());
        if (imgFile.exists()) {
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(182);
            iv.setFitHeight(120);
            iv.setPreserveRatio(true);
            iv.setStyle("-fx-background-radius: 8;");
            card.getChildren().add(iv);
        }
    }

        Label name  = new Label(p.getProductName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        name.setTextFill(Color.WHITE); name.setWrapText(true);

        Label cat   = new Label("📁 " + p.getCategory());
        cat.setStyle("-fx-text-fill: #888899; -fx-font-size: 11;");

        Label cond  = new Label("✅ " + p.getCondition().toString().replace("_"," "));
        cond.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 11;");

        Label price = new Label(p.getFormattedPrice());
        price.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        price.setTextFill(Color.web("#FFD700"));

        Button detailBtn  = btn("Detail",    "#2196F3");
        Button reportBtn  = btn("Laporkan",  "#FF5252");

        detailBtn.setOnAction(e  -> showDetail(p));
        reportBtn.setOnAction(e  -> showReportDialog(p));

        HBox actions = new HBox(8, detailBtn, reportBtn);
        card.getChildren().addAll(name, cat, cond, price, actions);
        return card;
    }

    @FXML private void handleSearch() {
        String kw  = searchField.getText().trim();
        String cat = categoryFilter.getValue();
        List<Product> result;
        if (!kw.isBlank())          result = productSvc.search(kw);
        else if (!"Semua".equals(cat)) result = productSvc.findByCategory(cat);
        else                        result = productSvc.findAllAktif();
        loadCatalog(result);
    }

    @FXML private void handleFilterChange() { handleSearch(); }

    private void showDetail(Product p) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Detail Produk");
        a.setHeaderText(p.getProductName());
        a.setContentText(
            "Kategori  : " + p.getCategory() + "\n" +
            "Kondisi   : " + p.getCondition().toString().replace("_"," ") + "\n" +
            "Harga     : " + p.getFormattedPrice() + "\n" +
            "Ditambah  : " + p.getCreatedAt() + "\n\n" +
            "Deskripsi :\n" + p.getDescription()
        );
        a.showAndWait();
    }

    private void showReportDialog(Product p) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Laporkan Produk: " + p.getProductName());

        ComboBox<ProductReport.ReasonType> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll(ProductReport.ReasonType.values());
        reasonBox.setValue(ProductReport.ReasonType.PENIPUAN);
        reasonBox.setPrefWidth(340);

        TextArea descArea = new TextArea();
        descArea.setPromptText("Jelaskan masalahnya...");
        descArea.setPrefHeight(80);

        VBox content = new VBox(8,
            new Label("Alasan:"), reasonBox,
            new Label("Deskripsi:"), descArea
        );
        content.setStyle("-fx-padding: 12;");

        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    reportSvc.buatLaporan(p.getProductId(), currentUser.getUserId(),
                            reasonBox.getValue(), descArea.getText().trim());
                    showInfo("Berhasil","Laporan terkirim ke admin.");
                    loadReports();
                } catch (Exception ex) {
                    showErr(ex.getMessage());
                }
            }
        });
    }

    // ===================== REPORTS =====================
    private void setupReportsTable() {
        reportsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colRptId.setCellValueFactory(    d -> new SimpleStringProperty(d.getValue().getReportId()));
        colRptProd.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getProductId()));
        colRptReason.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReason().toString()));
        colRptStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().toString()));
        colRptDate.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getCreatedAt()));

        colRptAksi.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = btn("Edit",  "#FF9800");
            final Button deleteBtn = btn("Hapus", "#c0392b");
            {
                editBtn.setOnAction(e -> {
                    ProductReport r = getTableView().getItems().get(getIndex());
                    showEditReportDialog(r);
                });
                deleteBtn.setOnAction(e -> {
                    ProductReport r = getTableView().getItems().get(getIndex());
                    confirmDeleteReport(r);
                });
            }
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                ProductReport r = getTableView().getItems().get(getIndex());
                boolean editable = r.getStatus() == ProductReport.ReportStatus.MENUNGGU;
                editBtn.setDisable(!editable);
                deleteBtn.setDisable(!editable);
                setGraphic(new HBox(6, editBtn, deleteBtn));
            }
        });
    }

    private void loadReports() {
        reportsTable.setItems(FXCollections.observableArrayList(
                reportSvc.findByBuyer(currentUser.getUserId())));
    }

    private void showEditReportDialog(ProductReport r) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Edit Laporan: " + r.getReportId());

        ComboBox<ProductReport.ReasonType> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll(ProductReport.ReasonType.values());
        reasonBox.setValue(r.getReason());
        reasonBox.setPrefWidth(340);

        TextArea descArea = new TextArea(r.getDescription());
        descArea.setPrefHeight(80);

        d.getDialogPane().setContent(new VBox(8,
                new Label("Alasan:"), reasonBox, new Label("Deskripsi:"), descArea));
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    r.setReason(reasonBox.getValue());
                    r.setDescription(descArea.getText().trim());
                    reportSvc.update(r);
                    loadReports();
                } catch (Exception ex) { showErr(ex.getMessage()); }
            }
        });
    }

    private void confirmDeleteReport(ProductReport r) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Hapus Laporan"); a.setHeaderText(null);
        a.setContentText("Hapus laporan " + r.getReportId() + "?");
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try { reportSvc.delete(r.getReportId()); loadReports(); }
                catch (Exception ex) { showErr(ex.getMessage()); }
            }
        });
    }

    // ===================== PROFILE =====================
    private void loadProfile() {
        profileName.setText(currentUser.getName());
        profileEmail.setText(currentUser.getEmail());
        profileTelp.setText(currentUser.getNoTelp());
        profileAlamat.setText(currentUser.getAlamat());
        if (profileError != null) profileError.setText("");
    }

    @FXML private void handleSaveProfile() {
        if (profileName.getText().isBlank() || profileEmail.getText().isBlank()) {
            profileError.setText("Nama dan email tidak boleh kosong."); return;
        }
        String pass = profilePass.getText().trim();
        if (!pass.isBlank() && pass.length() < 6) {
            profileError.setText("Password minimal 6 karakter."); return;
        }
        try {
            currentUser.setName(profileName.getText().trim());
            currentUser.setEmail(profileEmail.getText().trim());
            currentUser.setNoTelp(profileTelp.getText().trim());
            currentUser.setAlamat(profileAlamat.getText().trim());
            if (!pass.isBlank()) currentUser.setPassword(pass);
            userSvc.update(currentUser);
            SessionManager.setCurrentUser(currentUser);
            welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "! 👋");
            profileError.setText("✅ Profil berhasil disimpan!");
            profilePass.clear();
        } catch (Exception e) { profileError.setText(e.getMessage()); }
    }

    @FXML private void handleDeleteAccount() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Hapus Akun"); a.setHeaderText(null);
        a.setContentText("Yakin hapus akun? Tindakan ini tidak dapat dibatalkan.");
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                userSvc.delete(currentUser.getUserId());
                SessionManager.logout();
                try { App.navigateTo("login"); } catch (Exception ignored) {}
            }
        });
    }

    @FXML private void handleLogout() {
        SessionManager.logout();
        try { App.navigateTo("login"); } catch (Exception ignored) {}
    }

    // ---- Helpers ----
    private Button btn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;" +
                   "-fx-background-radius:5;-fx-cursor:hand;-fx-padding:4 10;-fx-font-size:11;");
        return b;
    }
    private void showInfo(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
    private void showErr(String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error"); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}
