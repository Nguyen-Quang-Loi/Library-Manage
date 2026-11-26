package model;

import java.time.LocalDate;

public class BorrowDetail {
    public enum BookCondition {
        GOOD,
        DAMAGED,
        LOST
    }

    private String detailId; // thay đổi tên
    private String borrowId;
    private String copyId;
    private LocalDate returnedAt; // trả
    private BookCondition condition; // tình trạng

    public BorrowDetail() {
    }

    public BorrowDetail(String detailId, String borrowId, String copyId,
                        LocalDate returnedAt, BookCondition condition) {
        this.detailId = detailId;
        this.borrowId = borrowId;
        this.copyId = copyId;
        this.returnedAt = returnedAt;
        this.condition = condition;
    }

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(String borrowId) {
        this.borrowId = borrowId;
    }

    public String getCopyId() {
        return copyId;
    }

    public void setCopyId(String copyId) {
        this.copyId = copyId;
    }

    public LocalDate getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDate returnedAt) {
        this.returnedAt = returnedAt;
    }

    public BookCondition getCondition() {
        return condition;
    }

    public void setCondition(BookCondition condition) {
        this.condition = condition;
    }
}
