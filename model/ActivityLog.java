package model;

import java.time.LocalDateTime;

public class ActivityLog {
    private String logId;
    private String accountId;
    private String action;
    private String entityType; // loại đối tượng
    private String entityId;
    private LocalDateTime occurredAt; // thời đieemr xảy ra

    public ActivityLog() {
    }

    public ActivityLog(String logId, String accountId, String action, String entityType,
                       String entityId, LocalDateTime occurredAt) {
        this.logId = logId;
        this.accountId = accountId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.occurredAt = occurredAt;
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
