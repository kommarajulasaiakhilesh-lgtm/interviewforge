package com.interviewforge.codingpractice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coding_sessions")
public class CodingSession {
    @Id private UUID id;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(name = "problem_id", nullable = false) private UUID problemId;
    @Column(nullable = false, length = 16) private String status;
    @Column(name = "started_at", nullable = false) private Instant startedAt;
    @Column(name = "deadline_at", nullable = false) private Instant deadlineAt;
    @Column(name = "completed_at") private Instant completedAt;

    protected CodingSession() { }
    public CodingSession(UUID userId, UUID problemId, int timeLimitMinutes, Instant now) {
        this.id = UUID.randomUUID(); this.userId = userId; this.problemId = problemId;
        this.status = "IN_PROGRESS"; this.startedAt = now; this.deadlineAt = now.plusSeconds(timeLimitMinutes * 60L);
    }
    public void expireIfPastDeadline(Instant now) {
        if ("IN_PROGRESS".equals(status) && !now.isBefore(deadlineAt)) status = "EXPIRED";
    }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getProblemId() { return problemId; }
    public String getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getDeadlineAt() { return deadlineAt; }
    public Instant getCompletedAt() { return completedAt; }
}
