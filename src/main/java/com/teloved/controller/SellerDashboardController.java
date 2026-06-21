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
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controller untuk seller_dashboard.fxml
 * Seller: CRUD Product + lihat katalog + profil
 */
public class SellerDashboardController {

    @FXML
    private Label welcomeLabel;

    // ---- My Products tab ----
    @FXML
    private TableView<Product> productsTable;
    @FXML
    private TableColumn<Product, String> colPrdId;
    @FXML
    private TableColumn<Product, String> colPrdName;
    @FXML
    private TableColumn<Product, String> colPrdCat;
    @FXML
    private TableColumn<Product, String> colPrdCond;
    @FXML
    private TableColumn<Product, String> colPrdPrice;
    @FXML
    private TableColumn<Product, String> colPrdStatus;
    @FXML
    private TableColumn<Product, String> colPrdAksi;

    // ---- Add/Edit Product form ----
    @FXML
    private TextField formName;
    @FXML
    private TextField formPrice;
    @FXML
    private TextArea formDesc;
    @FXML
    private ComboBox<String> formCategory;
    @FXML
    private ComboBox<Product.Condition> formCondition;
    @FXML
    private ImageView formImagePreview;
    @FXML
    private Label formImageLabel;
    @FXML
    private Label formError;
    @FXML
    private Button formSaveBtn;

    // ---- Catalog tab ----
    @FXML
    private FlowPane catalogGrid;
    @FXML
    private TextField catalogSearch;

    // ---- Profile tab ----
    @FXML
    private TextField profileName;
    @FXML
    private TextField profileEmail;
    @FXML
    private TextField profileTelp;
    @FXML
    private TextField profileToko;
    @FXML
    private PasswordField profilePass;
    @FXML
    private Label profileError;

    private final ProductService productSvc = new ProductService();
    private final UserService userSvc = new UserService();
    private User currentUser;
    private Product editingProduct = null; // null = create mode
    private String selectedImagePath = null;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "! 🏪");

        formCategory.getItems().addAll("Elektronik", "Fashion", "Buku", "Perabot", "Olahraga", "Lainnya");
        formCondition.getItems().addAll(Product.Condition.values());

        setupProductsTable();
        loadProducts();
        loadCatalog();
        loadProfile();
        resetForm();
    }

    // ======================== PRODUCTS TABLE ========================
    private void setupProductsTable() {
        productsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colPrdId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductId()));
        colPrdName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductName()));
        colPrdCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));
        colPrdCond.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCondition().toString()));
        colPrdPrice.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedPrice()));
        colPrdStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().toString()));

        colPrdAksi.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = smallBtn("Edit", "#FF9800");
            final Button deleteBtn = smallBtn("Hapus", "#c0392b");
            {
                editBtn.setOnAction(e -> loadIntoForm(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> confirmDelete(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(6, editBtn, deleteBtn));
            }
        });
    }

    private void loadProducts() {
        List<Product> myProducts = productSvc.findBySeller(currentUser.getUserId()).stream()
                .filter(p -> p.getStatus() != Product.Status.DIHAPUS).toList();
        productsTable.setItems(FXCollections.observableArrayList(myProducts));
    }

    private void confirmDelete(Product p) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Hapus Produk");
        a.setHeaderText(null);
        a.setContentText("Hapus \"" + p.getProductName() + "\"?");
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                productSvc.delete(p.getProductId());
                loadProducts();
            }
        });
    }

    // ======================== FORM ========================
    private void loadIntoForm(Product p) {
        editingProduct = p;
        formName.setText(p.getProductName());
        formPrice.setText(String.valueOf((long) p.getPrice()));
        formDesc.setText(p.getDescription());
        formCategory.setValue(p.getCategory());
        formCondition.setValue(p.getCondition());
        formSaveBtn.setText("💾 Simpan Perubahan");
        formError.setText("");
        selectedImagePath = p.getImage();
        if (p.getImage() != null && !p.getImage().isBlank()) {
            File imgFile = new File(p.getImage());
            if (imgFile.exists()) {
                formImagePreview.setImage(new Image(imgFile.toURI().toString()));
                formImageLabel.setText(imgFile.getName());
            }
        } else {
            formImagePreview.setImage(null);
            formImageLabel.setText("Belum ada foto");
        }
    }

    @FXML
    private void handlePickImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Produk");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("File Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        File file = fileChooser.showOpenDialog(App.getStage());
        if (file != null) {
            try {
                // Salin file ke folder uploads/ di dalam project
                Path uploadsDir = Paths.get("uploads");
                Files.createDirectories(uploadsDir);
                Path dest = uploadsDir.resolve(file.getName());
                Files.copy(file.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

                selectedImagePath = dest.toString();

                // Tampilkan preview
                formImagePreview.setImage(new Image(dest.toUri().toString()));
                formImageLabel.setText(file.getName());

            } catch (IOException e) {
                formImageLabel.setText("Gagal menyimpan foto: " + e.getMessage());
            }
        }
    }

    @FXML
    private void resetForm() {
        editingProduct = null;
        formName.clear();
        formPrice.clear();
        formDesc.clear();
        formImagePreview.setImage(null);
        formImageLabel.setText("Belum ada foto");
        selectedImagePath = null;
        formCategory.setValue(null);
        formCondition.setValue(null);
        formSaveBtn.setText("➕ Tambah Produk");
        formError.setText("");
    }

    @FXML
    private void handleSaveProduct() {
        String name = formName.getText().trim();
        String priceS = formPrice.getText().trim();
        String desc = formDesc.getText().trim();
        String cat = formCategory.getValue();
        Product.Condition cond = formCondition.getValue();

        if (name.isBlank() || priceS.isBlank() || cat == null || cond == null) {
            formError.setText("Nama, harga, kategori, dan kondisi wajib diisi.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceS.replace(",", "").replace(".", ""));
            if (price <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            formError.setText("Harga harus angka positif.");
            return;
        }
        try {
            if (editingProduct != null) {
                editingProduct.setProductName(name);
                editingProduct.setPrice(price);
                editingProduct.setDescription(desc);
                editingProduct.setCategory(cat);
                editingProduct.setCondition(cond);
                if (selectedImagePath != null && !selectedImagePath.isBlank())
                    editingProduct.setImage(selectedImagePath);
                productSvc.update(editingProduct);
                showInfo("Berhasil", "Produk diperbarui!");
            } else {
                Product p = productSvc.tambahProduk(name, price, desc, cat, cond, currentUser.getUserId());
                if (selectedImagePath != null && !selectedImagePath.isBlank()){
                    p.setImage(selectedImagePath); 
                productSvc.update(p);
                }
                showInfo("Berhasil", "Produk ditambahkan!");
            }
            loadProducts();
            loadCatalog();
            resetForm();
        } catch (Exception e) {
            formError.setText(e.getMessage());
        }
    }

    // ======================== CATALOG ========================
    private void loadCatalog() {
        loadCatalogWith(productSvc.findAllAktif());
    }

    private void loadCatalogWith(List<Product> products) {
        catalogGrid.getChildren().clear();
        products.forEach(p -> catalogGrid.getChildren().add(buildCard(p)));
        if (products.isEmpty()) {
            Label empty = new Label("Tidak ada produk.");
            empty.setStyle("-fx-text-fill:#888888;");
            catalogGrid.getChildren().add(empty);
        }
    }

    @FXML
    private void handleCatalogSearch() {
        String kw = catalogSearch.getText().trim();
        loadCatalogWith(kw.isBlank() ? productSvc.findAllAktif() : productSvc.search(kw));
    }

    private VBox buildCard(Product p) {
        VBox card = new VBox(8);
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color:#16213e;-fx-background-radius:12;-fx-padding:14;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.3),8,0,0,2);");
        Label name = new Label(p.getProductName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        name.setTextFill(Color.WHITE);
        name.setWrapText(true);
        Label price = new Label(p.getFormattedPrice());
        price.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        price.setTextFill(Color.web("#FFD700"));
        Label cat = new Label("📁 " + p.getCategory());
        cat.setStyle("-fx-text-fill:#888899;-fx-font-size:11;");
        card.getChildren().addAll(name, cat, price);
        return card;
    }

    // ======================== PROFILE ========================
    private void loadProfile() {
        profileName.setText(currentUser.getName());
        profileEmail.setText(currentUser.getEmail());
        profileTelp.setText(currentUser.getNoTelp());
        if (currentUser instanceof Seller s)
            profileToko.setText(s.getNamaToko());
        if (profileError != null)
            profileError.setText("");
    }

    @FXML
    private void handleSaveProfile() {
        if (profileName.getText().isBlank() || profileEmail.getText().isBlank()) {
            profileError.setText("Nama dan email tidak boleh kosong.");
            return;
        }
        String pass = profilePass.getText().trim();
        if (!pass.isBlank() && pass.length() < 6) {
            profileError.setText("Password minimal 6 karakter.");
            return;
        }
        try {
            currentUser.setName(profileName.getText().trim());
            currentUser.setEmail(profileEmail.getText().trim());
            currentUser.setNoTelp(profileTelp.getText().trim());
            if (!pass.isBlank())
                currentUser.setPassword(pass);
            if (currentUser instanceof Seller s)
                s.setNamaToko(profileToko.getText().trim());
            userSvc.update(currentUser);
            SessionManager.setCurrentUser(currentUser);
            welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "! 🏪");
            profileError.setText("✅ Profil disimpan!");
            profilePass.clear();
        } catch (Exception e) {
            profileError.setText(e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        try {
            App.navigateTo("login");
        } catch (Exception ignored) {
        }
    }

    private Button smallBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;" +
                "-fx-background-radius:5;-fx-cursor:hand;-fx-padding:4 10;-fx-font-size:11;");
        return b;
    }

    private void showInfo(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }
}
