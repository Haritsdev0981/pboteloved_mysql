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

/**
 * Controller untuk admin_dashboard.fxml
 * Admin: kelola laporan, user, produk
 */
public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label statProducts;
    @FXML private Label statUsers;
    @FXML private Label statReports;

    // ---- Reports tab ----
    @FXML private TableView<ProductReport>         reportsTable;
    @FXML private TableColumn<ProductReport,String> colRId, colRProd, colRBuyer, colRReason, colRStatus, colRDate;
    @FXML private TableColumn<ProductReport,String> colRAksi;
    @FXML private ComboBox<String>                 reportFilter;

    // ---- Users tab ----
    @FXML private TableView<User>         usersTable;
    @FXML private TableColumn<User,String> colUId, colUName, colUEmail, colURole, colUStatus;
    @FXML private TableColumn<User,String> colUAksi;

    // ---- Products tab ----
    @FXML private TableView<Product>         productsTable;
    @FXML private TableColumn<Product,String> colPId, colPName, colPSeller, colPCat, colPPrice, colPStatus;
    @FXML private TableColumn<Product,String> colPAksi;

    private final ProductReportService  reportSvc   = new ProductReportService();
    private final ReportHandlingService handlingSvc = new ReportHandlingService();
    private final UserService           userSvc     = new UserService();
    private final ProductService        productSvc  = new ProductService();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        welcomeLabel.setText("Selamat datang, Admin " + currentUser.getName() + "! 🛡️");

        reportFilter.getItems().addAll("Semua","MENUNGGU","SEDANG_DIPROSES","SELESAI","DITOLAK");
        reportFilter.setValue("Semua");

        updateStats();
        setupReportsTable();
        setupUsersTable();
        setupProductsTable();
        loadAll();
    }

    private void updateStats() {
        statProducts.setText(String.valueOf(productSvc.countAktif()));
        statUsers.setText(String.valueOf(userSvc.countActive()));
        statReports.setText(String.valueOf(reportSvc.countAll()));
    }

    // ======================== REPORTS ========================
    private void setupReportsTable() {
        reportsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colRId.setCellValueFactory(    d -> new SimpleStringProperty(d.getValue().getReportId()));
        colRProd.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getProductId()));
        colRBuyer.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getBuyerId()));
        colRReason.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReason().toString()));
        colRStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().toString()));
        colRDate.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getCreatedAt()));

        colRAksi.setCellFactory(col -> new TableCell<>() {
            final Button handleBtn = sBtn("Tangani", "#FF9800");
            final Button doneBtn   = sBtn("Selesai", "#4CAF50");
            {
                handleBtn.setOnAction(e -> showHandleDialog(getTableView().getItems().get(getIndex())));
                doneBtn.setOnAction(e -> finishReport(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                ProductReport r = getTableView().getItems().get(getIndex());
                boolean done = r.getStatus() == ProductReport.ReportStatus.SELESAI
                            || r.getStatus() == ProductReport.ReportStatus.DITOLAK;
                handleBtn.setDisable(done); doneBtn.setDisable(done);
                setGraphic(new HBox(6, handleBtn, doneBtn));
            }
        });
    }

    @FXML private void handleFilterChange() { loadReports(); }

    private void loadReports() {
        String f = reportFilter.getValue();
        var list = "Semua".equals(f) ? reportSvc.findAll()
                : reportSvc.findByStatus(ProductReport.ReportStatus.valueOf(f));
        reportsTable.setItems(FXCollections.observableArrayList(list));
    }

    private void showHandleDialog(ProductReport r) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Tangani Laporan: " + r.getReportId());

        ComboBox<ReportHandling.Action> actionBox = new ComboBox<>();
        actionBox.getItems().addAll(ReportHandling.Action.values());
        actionBox.setValue(ReportHandling.Action.SEDANG_INVESTIGASI);
        actionBox.setPrefWidth(360);

        TextArea catatanArea = new TextArea();
        catatanArea.setPromptText("Catatan penindakan...");
        catatanArea.setPrefHeight(80);

        VBox content = new VBox(8,
            new Label("Produk: " + r.getProductId()),
            new Label("Alasan: " + r.getReason()),
            new Separator(),
            new Label("Tindakan:"), actionBox,
            new Label("Catatan:"), catatanArea
        );
        content.setStyle("-fx-padding:12;");

        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    handlingSvc.tanganiLaporan(r.getReportId(), currentUser.getUserId(),
                            actionBox.getValue(), catatanArea.getText().trim());
                    loadAll();
                } catch (Exception ex) { showErr(ex.getMessage()); }
            }
        });
    }

    private void finishReport(ProductReport r) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Selesaikan"); a.setHeaderText(null);
        a.setContentText("Tandai laporan " + r.getReportId() + " sebagai selesai?");
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) { handlingSvc.selesaikanLaporan(r.getReportId()); loadAll(); }
        });
    }

    // ======================== USERS ========================
    private void setupUsersTable() {
        usersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colUId.setCellValueFactory(    d -> new SimpleStringProperty(d.getValue().getUserId()));
        colUName.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getName()));
        colUEmail.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getEmail()));
        colURole.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getRole()));
        colUStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatusAkun()));

        colUAksi.setCellFactory(col -> new TableCell<>() {
            final Button suspendBtn = sBtn("Suspend", "#FF9800");
            final Button deleteBtn  = sBtn("Hapus",   "#c0392b");
            {
                suspendBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    userSvc.suspendUser(u.getUserId()); loadUsers();
                });
                deleteBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    if (u.getUserId().equals(currentUser.getUserId())) {
                        showErr("Admin tidak bisa menghapus diri sendiri."); return;
                    }
                    Alert c = new Alert(Alert.AlertType.CONFIRMATION);
                    c.setTitle("Hapus User"); c.setHeaderText(null);
                    c.setContentText("Hapus user \"" + u.getName() + "\"?");
                    c.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.OK) { userSvc.delete(u.getUserId()); loadUsers(); }
                    });
                });
            }
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(6, suspendBtn, deleteBtn));
            }
        });
    }

    private void loadUsers() {
        var list = userSvc.findAll().stream()
                .filter(u -> !"DELETED".equals(u.getStatusAkun())).toList();
        usersTable.setItems(FXCollections.observableArrayList(list));
        updateStats();
    }

    // ======================== PRODUCTS ========================
    private void setupProductsTable() {
        productsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colPId.setCellValueFactory(    d -> new SimpleStringProperty(d.getValue().getProductId()));
        colPName.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getProductName()));
        colPSeller.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSellerId()));
        colPCat.setCellValueFactory(   d -> new SimpleStringProperty(d.getValue().getCategory()));
        colPPrice.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getFormattedPrice()));
        colPStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().toString()));

        colPAksi.setCellFactory(col -> new TableCell<>() {
            final Button delBtn = sBtn("Hapus", "#c0392b");
            { delBtn.setOnAction(e -> {
                Product p = getTableView().getItems().get(getIndex());
                Alert c = new Alert(Alert.AlertType.CONFIRMATION);
                c.setTitle("Hapus Produk"); c.setHeaderText(null);
                c.setContentText("Hapus \"" + p.getProductName() + "\"?");
                c.showAndWait().ifPresent(btn -> {
                    if (btn == ButtonType.OK) { productSvc.delete(p.getProductId()); loadProducts(); }
                });
            }); }
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(delBtn));
            }
        });
    }

    private void loadProducts() {
        var list = productSvc.findAll().stream()
                .filter(p -> p.getStatus() != Product.Status.DIHAPUS).toList();
        productsTable.setItems(FXCollections.observableArrayList(list));
        updateStats();
    }

    private void loadAll() {
        loadReports(); loadUsers(); loadProducts(); updateStats();
    }

    @FXML private void handleLogout() {
        SessionManager.logout();
        try { App.navigateTo("login"); } catch (Exception ignored) {}
    }

    private Button sBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;" +
                   "-fx-background-radius:5;-fx-cursor:hand;-fx-padding:4 10;-fx-font-size:11;");
        return b;
    }
    private void showErr(String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error"); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}
