package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Fine {
    
    private String fineId;
    private String borrowId;
    private String detailId;
    private String reason; // lý do
    private BigDecimal amount;
    private String status;
    private LocalDate assessedAt;
    private LocalDate paidAt;

    public Fine() {
    }

    public Fine(String fineId, String borrowId, String detailId, String reason,
                BigDecimal amount, String status, LocalDate assessedAt, LocalDate paidAt) {
        this.fineId = fineId;
        this.borrowId = borrowId;
        this.detailId = detailId;
        this.reason = reason;
        this.amount = amount;
        this.status = status;
        this.assessedAt = assessedAt;
        this.paidAt = paidAt;
    }

    public String getFineId() {
        return fineId;
    }

    public void setFineId(String fineId) {
        this.fineId = fineId;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(String borrowId) {
        this.borrowId = borrowId;
    }

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getAssessedAt() {
        return assessedAt;
    }

    public void setAssessedAt(LocalDate assessedAt) {
        this.assessedAt = assessedAt;
    }

    public LocalDate getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDate paidAt) {
        this.paidAt = paidAt;
    }
}
