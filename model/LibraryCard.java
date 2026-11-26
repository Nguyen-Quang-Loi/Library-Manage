package model;

import java.time.LocalDate;

public class LibraryCard {
    private String cardId;
    private String readerId;
    private LocalDate issuedAt;
    private LocalDate expiresAt;
    private String status;

    public LibraryCard() {
    }

    public LibraryCard(String cardId, String readerId, LocalDate issuedAt,
                       LocalDate expiresAt, String status) {
        this.cardId = cardId;
        this.readerId = readerId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.status = status;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getReaderId() {
        return readerId;
    }

    public void setReaderId(String readerId) {
        this.readerId = readerId;
    }

    public LocalDate getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDate issuedAt) {
        this.issuedAt = issuedAt;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDate expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
