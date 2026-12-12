package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import com.interviewforge.user.UserProfile;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReminderService {
    private final InAppReminderRepository reminders;
    private final GoalService goals;
    private final ApplicationInterviewReminderCoordinator applicationInterviewReminders;

    public ReminderService(InAppReminderRepository reminders, GoalService goals,
            ApplicationInterviewReminderCoordinator applicationInterviewReminders) {
        this.reminders = reminders; this.goals = goals; this.applicationInterviewReminders = applicationInterviewReminders;
    }

    public ReminderFeed feed(UUID userId, boolean unreadOnly) {
        UserReminderPreferences pref = goals.preference(userId);
        if (pref.isEnabled()) createDueReminders(userId, pref);
        applicationInterviewReminders.reconcile(userId);
        Instant now = goals.now();
        List<InAppReminder> rows = unreadOnly
                ? reminders.findTop50ByUserIdAndReadAtIsNullAndScheduledAtLessThanEqualOrderByScheduledAtDesc(userId, now)
                : reminders.findTop50ByUserIdAndScheduledAtLessThanEqualOrderByScheduledAtDesc(userId, now);
        List<ReminderResponse> result = rows.stream().map(r -> new ReminderResponse(r.getId(), r.getReminderType(),
                r.getTitle(), r.getMessage(), r.getScheduledAt(), r.getCreatedAt(), r.getReadAt())).toList();
        return new ReminderFeed(result, reminders.countByUserIdAndReadAtIsNullAndScheduledAtLessThanEqual(userId, now));
    }

    public ReminderResponse markRead(UUID userId, UUID reminderId) {
        InAppReminder reminder = reminders.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> new com.interviewforge.questionbank.ResourceNotFoundException("Reminder", reminderId));
        reminder.markRead(goals.now());
        return new ReminderResponse(reminder.getId(), reminder.getReminderType(), reminder.getTitle(), reminder.getMessage(),
                reminder.getScheduledAt(), reminder.getCreatedAt(), reminder.getReadAt());
    }

    private void createDueReminders(UUID userId, UserReminderPreferences pref) {
        ZoneId zone = ZoneId.of(pref.getTimeZone());
        LocalDate today = goals.now().atZone(zone).toLocalDate();
        WeeklyGoalResponse progress = goals.weeklyGoal(userId);
        int week = today.get(WeekFields.ISO.weekOfWeekBasedYear());
        int year = today.get(WeekFields.ISO.weekBasedYear());
        String weekKey = year + "-W" + String.format(Locale.ROOT, "%02d", week);

        if (pref.isWeeklyGoalReminders()) {
            if (progress.questionsAnswered() >= progress.questionsPerWeek()) {
                add(userId, "WEEKLY_GOAL_REACHED", "Weekly goal reached",
                        "You answered " + progress.questionsAnswered() + " practice/interview questions this week and met your goal.",
                        "goal-reached:" + weekKey, pref, zone);
            } else if (today.getDayOfWeek().getValue() >= 3) {
                add(userId, "WEEKLY_GOAL_NUDGE", "Your weekly practice goal",
                        progress.questionsRemaining() + " more answered questions will complete this week's goal.",
                        "goal-nudge:" + weekKey, pref, zone);
            }
        }

        UserProfile profile = goals.profile(userId);
        LocalDate interviewDate = profile == null ? null : profile.getInterviewDate();
        if (pref.isInterviewDateReminders() && interviewDate != null) {
            long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(today, interviewDate);
            if (daysUntil >= 0 && daysUntil <= pref.getInterviewDaysBefore()) {
                add(userId, "INTERVIEW_DATE", "Interview coming up",
                        daysUntil == 0 ? "Your target interview date is today. Review your plan and take a short practice session."
                                : "Your target interview date is in " + daysUntil + " day" + (daysUntil == 1 ? "" : "s") + ".",
                        "interview-date:" + interviewDate, pref, zone);
            }
        }
    }

    private void add(UUID userId, String type, String title, String message, String key,
            UserReminderPreferences pref, ZoneId zone) {
        if (reminders.existsByUserIdAndDedupeKey(userId, key)) return;
        if (type.equals("INTERVIEW_DATE")) {
            LocalDate interviewDate = LocalDate.parse(key.substring("interview-date:".length()));
            if (applicationInterviewReminders.hasApplicationReminderOnDate(userId, interviewDate)) return;
        }
        Instant now = goals.now();
        Instant delivery = afterQuietHours(now, pref, zone);
        reminders.save(new InAppReminder(userId, type, title, message, key, delivery, now));
    }

    static Instant afterQuietHours(Instant candidate, UserReminderPreferences pref, ZoneId zone) {
        LocalTime start = pref.getQuietHoursStart();
        LocalTime end = pref.getQuietHoursEnd();
        if (start == null || end == null || start.equals(end)) return candidate;
        LocalDateTime local = LocalDateTime.ofInstant(candidate, zone);
        LocalTime time = local.toLocalTime();
        boolean inQuiet = start.isBefore(end) ? !time.isBefore(start) && time.isBefore(end)
                : !time.isBefore(start) || time.isBefore(end);
        if (!inQuiet) return candidate;
        LocalDate targetDate = !start.isBefore(end) && !time.isBefore(start) ? local.toLocalDate().plusDays(1) : local.toLocalDate();
        return LocalDateTime.of(targetDate, end).atZone(zone).toInstant();
    }
}
