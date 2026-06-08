package com.teloved.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Condition { BARU, SEPERTI_BARU, BEKAS_LAYAK, BEKAS }
    public enum Status    { AKTIF, TERJUAL, DIHAPUS, DILAPORKAN }

    private String productId, productName, description, image, category, sellerId, createdAt;
    private double price;
    private Condition condition;
    private Status status;

    public Product(String productId, String productName, double price,
                   String description, String category, Condition condition, String sellerId) {
        this.productId   = productId;
        this.productName = productName;
        this.price       = price;
        this.description = description;
        this.category    = category;
        this.condition   = condition;
        this.sellerId    = sellerId;
        this.status      = Status.AKTIF;
        this.image       = "";
        this.createdAt   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getProductId()     { return productId; }
    public String getProductName()   { return productName; }
    public double getPrice()         { return price; }
    public String getDescription()   { return description; }
    public String getImage()         { return image; }
    public String getCategory()      { return category; }
    public Condition getCondition()  { return condition; }
    public Status getStatus()        { return status; }
    public String getSellerId()      { return sellerId; }
    public String getCreatedAt()     { return createdAt; }

    public void setProductName(String v) { this.productName = v; }
    public void setPrice(double v)       { this.price = v; }
    public void setDescription(String v) { this.description = v; }
    public void setImage(String v)       { this.image = v; }
    public void setCategory(String v)    { this.category = v; }
    public void setCondition(Condition v){ this.condition = v; }
    public void setStatus(Status v)      { this.status = v; }

    public String getFormattedPrice() {
        return String.format("Rp %,.0f", price);
    }

    @Override public String toString() { return productName + " - " + getFormattedPrice(); }
}
