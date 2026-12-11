package com.interviewforge.goal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public final class GoalDtos {
    private GoalDtos() { }
    public record WeeklyGoalRequest(@NotNull @Min(1) @Max(500) Integer questionsPerWeek) { }
    public record GoalMilestone(int percent, int questionsRequired, boolean achieved) { }
    public record WeeklyGoalResponse(int questionsPerWeek, long questionsAnswered, long questionsRemaining,
            BigDecimal progressPercent, LocalDate weekStart, LocalDate weekEnd, List<GoalMilestone> milestones) { }
    public record ReminderPreferencesRequest(boolean enabled, @NotBlank @Size(max = 64) String timeZone,
            LocalTime quietHoursStart, LocalTime quietHoursEnd, boolean weeklyGoalReminders,
            boolean interviewDateReminders, @Min(1) @Max(30) int interviewDaysBefore) { }
    public record ReminderPreferencesResponse(boolean enabled, String timeZone, LocalTime quietHoursStart,
            LocalTime quietHoursEnd, boolean weeklyGoalReminders, boolean interviewDateReminders,
            int interviewDaysBefore, Instant updatedAt) { }
    public record ReminderResponse(UUID reminderId, String type, String title, String message,
            Instant scheduledAt, Instant createdAt, Instant readAt) { }
    public record ReminderFeed(List<ReminderResponse> reminders, long unreadCount) { }
}
