package com.interviewforge.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_weekly_goals")
public class UserWeeklyGoal {
    @Id @Column(name = "user_id") private UUID userId;
    @Column(name = "target_questions", nullable = false) private int targetQuestions;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected UserWeeklyGoal() { }
    public UserWeeklyGoal(UUID userId, int targetQuestions, Instant now) {
        this.userId = userId; this.targetQuestions = targetQuestions; this.updatedAt = now;
    }
    public void updateTarget(int targetQuestions, Instant now) { this.targetQuestions = targetQuestions; this.updatedAt = now; }
    public UUID getUserId() { return userId; }
    public int getTargetQuestions() { return targetQuestions; }
    public Instant getUpdatedAt() { return updatedAt; }
}
