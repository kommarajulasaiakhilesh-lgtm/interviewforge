package com.interviewforge.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "in_app_reminders")
public class InAppReminder {
    @Id private UUID id;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(name = "reminder_type", nullable = false, length = 32) private String reminderType;
    @Column(nullable = false, length = 160) private String title;
    @Column(nullable = false, length = 500) private String message;
    @Column(name = "dedupe_key", nullable = false, length = 140) private String dedupeKey;
    @Column(name = "scheduled_at", nullable = false) private Instant scheduledAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "read_at") private Instant readAt;

    protected InAppReminder() { }
    public InAppReminder(UUID userId, String reminderType, String title, String message,
            String dedupeKey, Instant scheduledAt, Instant now) {
        this.id = UUID.randomUUID(); this.userId = userId; this.reminderType = reminderType;
        this.title = title; this.message = message; this.dedupeKey = dedupeKey;
        this.scheduledAt = scheduledAt; this.createdAt = now;
    }
    public void markRead(Instant now) { if (readAt == null) readAt = now; }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getReminderType() { return reminderType; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getDedupeKey() { return dedupeKey; }
    public Instant getScheduledAt() { return scheduledAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
}
