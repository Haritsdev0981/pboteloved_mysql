package com.teloved.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportHandling implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Action {
        PERINGATAN_SELLER, HAPUS_PRODUK, BAN_SELLER,
        LAPORAN_DITOLAK, SEDANG_INVESTIGASI, SELESAI
    }

    private String handlingId, reportId, adminId, catatanPenindakan, handledAt;
    private Action action;

    public ReportHandling(String handlingId, String reportId,
                          String adminId, Action action, String catatan) {
        this.handlingId        = handlingId;
        this.reportId          = reportId;
        this.adminId           = adminId;
        this.action            = action;
        this.catatanPenindakan = catatan;
        this.handledAt         = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getHandlingId()         { return handlingId; }
    public String getReportId()           { return reportId; }
    public String getAdminId()            { return adminId; }
    public Action getAction()             { return action; }
    public String getCatatanPenindakan()  { return catatanPenindakan; }
    public String getHandledAt()          { return handledAt; }

    public void setAction(Action v)             { this.action = v; }
    public void setCatatanPenindakan(String v)  { this.catatanPenindakan = v; }
}
