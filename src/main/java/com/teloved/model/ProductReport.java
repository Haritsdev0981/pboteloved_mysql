package com.teloved.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProductReport implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ReasonType {
        PENIPUAN, PRODUK_PALSU, DESKRIPSI_TIDAK_SESUAI,
        HARGA_TIDAK_WAJAR, KONTEN_TIDAK_PANTAS, LAINNYA
    }
    public enum ReportStatus { MENUNGGU, SEDANG_DIPROSES, SELESAI, DITOLAK }

    private String reportId, productId, buyerId, description, createdAt, updatedAt;
    private ReasonType reason;
    private ReportStatus status;

    public ProductReport(String reportId, String productId, String buyerId,
                         ReasonType reason, String description) {
        this.reportId    = reportId;
        this.productId   = productId;
        this.buyerId     = buyerId;
        this.reason      = reason;
        this.description = description;
        this.status      = ReportStatus.MENUNGGU;
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.createdAt   = now;
        this.updatedAt   = now;
    }

    public String getReportId()        { return reportId; }
    public String getProductId()       { return productId; }
    public String getBuyerId()         { return buyerId; }
    public ReasonType getReason()      { return reason; }
    public String getDescription()     { return description; }
    public ReportStatus getStatus()    { return status; }
    public String getCreatedAt()       { return createdAt; }
    public String getUpdatedAt()       { return updatedAt; }

    public void setReason(ReasonType v)    { this.reason = v; }
    public void setDescription(String v)   { this.description = v; }
    public void setStatus(ReportStatus v) {
        this.status    = v;
        this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
