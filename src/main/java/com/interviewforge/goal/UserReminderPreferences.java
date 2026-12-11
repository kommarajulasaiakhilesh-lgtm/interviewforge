package com.interviewforge.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "user_reminder_preferences")
public class UserReminderPreferences {
    @Id @Column(name = "user_id") private UUID userId;
    @Column(nullable = false) private boolean enabled;
    @Column(name = "time_zone", nullable = false, length = 64) private String timeZone;
    @Column(name = "quiet_hours_start") private LocalTime quietHoursStart;
    @Column(name = "quiet_hours_end") private LocalTime quietHoursEnd;
    @Column(name = "weekly_goal_reminders", nullable = false) private boolean weeklyGoalReminders;
    @Column(name = "interview_date_reminders", nullable = false) private boolean interviewDateReminders;
    @Column(name = "interview_days_before", nullable = false) private short interviewDaysBefore;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected UserReminderPreferences() { }
    public UserReminderPreferences(UUID userId, Instant now) {
        this.userId = userId; this.enabled = false; this.timeZone = "UTC"; this.weeklyGoalReminders = true;
        this.interviewDateReminders = true; this.interviewDaysBefore = 7; this.updatedAt = now;
    }
    public void update(boolean enabled, String timeZone, LocalTime quietHoursStart, LocalTime quietHoursEnd,
            boolean weeklyGoalReminders, boolean interviewDateReminders, int interviewDaysBefore, Instant now) {
        this.enabled = enabled; this.timeZone = timeZone; this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd; this.weeklyGoalReminders = weeklyGoalReminders;
        this.interviewDateReminders = interviewDateReminders; this.interviewDaysBefore = (short) interviewDaysBefore;
        this.updatedAt = now;
    }
    public UUID getUserId() { return userId; }
    public boolean isEnabled() { return enabled; }
    public String getTimeZone() { return timeZone; }
    public LocalTime getQuietHoursStart() { return quietHoursStart; }
    public LocalTime getQuietHoursEnd() { return quietHoursEnd; }
    public boolean isWeeklyGoalReminders() { return weeklyGoalReminders; }
    public boolean isInterviewDateReminders() { return interviewDateReminders; }
    public int getInterviewDaysBefore() { return interviewDaysBefore; }
    public Instant getUpdatedAt() { return updatedAt; }
}
