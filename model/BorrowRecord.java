package model;

import java.time.LocalDate;

public class BorrowRecord {
    private String borrowId;
    private String readerId;
    private String librarianAccountId;
    private LocalDate borrowedAt;
    private LocalDate dueAt; // đến hạn
    private String status;

    public BorrowRecord() {
    }

    public BorrowRecord(String borrowId, String readerId, String librarianAccountId,
                        LocalDate borrowedAt, LocalDate dueAt, String status) {
        this.borrowId = borrowId;
        this.readerId = readerId;
        this.librarianAccountId = librarianAccountId;
        this.borrowedAt = borrowedAt;
        this.dueAt = dueAt;
        this.status = status;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(String borrowId) {
        this.borrowId = borrowId;
    }

    public String getReaderId() {
        return readerId;
    }

    public void setReaderId(String readerId) {
        this.readerId = readerId;
    }

    public String getLibrarianAccountId() {
        return librarianAccountId;
    }

    public void setLibrarianAccountId(String librarianAccountId) {
        this.librarianAccountId = librarianAccountId;
    }

    public LocalDate getBorrowedAt() {
        return borrowedAt;
    }

    public void setBorrowedAt(LocalDate borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    public LocalDate getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDate dueAt) {
        this.dueAt = dueAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
