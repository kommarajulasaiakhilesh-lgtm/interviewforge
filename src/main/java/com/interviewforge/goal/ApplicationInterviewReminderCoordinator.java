package com.interviewforge.goal;

import com.interviewforge.application.ApplicationStage;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps application interview reminders in sync with applications and Phase 21 notification preferences. */
@Service
public class ApplicationInterviewReminderCoordinator {
    private final JdbcTemplate jdbc;
    private final UserReminderPreferencesRepository preferences;
    private final Clock clock;

    public ApplicationInterviewReminderCoordinator(JdbcTemplate jdbc,
            UserReminderPreferencesRepository preferences, Clock clock) {
        this.jdbc = jdbc;
        this.preferences = preferences;
        this.clock = clock;
    }

    @Transactional
    public void reconcile(UUID userId) {
        UserReminderPreferences pref = preferences.findById(userId).orElse(null);
        Instant now = Instant.now(clock);
        boolean enabled = pref != null && pref.isEnabled() && pref.isInterviewDateReminders();
        ZoneId zone = enabled ? ZoneId.of(pref.getTimeZone()) : ZoneId.of("UTC");
        LocalDate today = LocalDate.now(clock.withZone(zone));

        List<ApplicationSchedule> schedules = jdbc.query("SELECT id,interview_on,stage,company_name,role_title "
                        + "FROM job_applications WHERE user_id=?", (rs, row) -> new ApplicationSchedule(
                        rs.getObject("id", UUID.class), rs.getObject("interview_on", LocalDate.class),
                        ApplicationStage.valueOf(rs.getString("stage")), rs.getString("company_name"), rs.getString("role_title")),
                userId);
        Map<UUID, ApplicationSchedule> byId = new HashMap<>();
        schedules.forEach(schedule -> byId.put(schedule.id(), schedule));
        List<ExistingReminder> existing = jdbc.query("SELECT id,application_id,application_interview_date FROM in_app_reminders "
                        + "WHERE user_id=? AND reminder_type='APPLICATION_INTERVIEW'",
                (rs, row) -> new ExistingReminder(rs.getObject("id", UUID.class),
                        rs.getObject("application_id", UUID.class), rs.getObject("application_interview_date", LocalDate.class)),
                userId);
        Map<UUID, ExistingReminder> byApplication = new HashMap<>();
        for (ExistingReminder reminder : existing) {
            ApplicationSchedule schedule = byId.get(reminder.applicationId());
            if (!enabled || !eligible(schedule, pref, today) || !schedule.interviewOn().equals(reminder.interviewDate())
                    || hasProfileReminder(userId, reminder.interviewDate())) {
                jdbc.update("DELETE FROM in_app_reminders WHERE id=? AND user_id=?", reminder.id(), userId);
            } else {
                byApplication.put(reminder.applicationId(), reminder);
            }
        }

        if (!enabled) return;
        for (ApplicationSchedule schedule : schedules) {
            if (!eligible(schedule, pref, today) || byApplication.containsKey(schedule.id())
                    || hasProfileReminder(userId, schedule.interviewOn())
                    || hasApplicationReminderOnDate(userId, schedule.interviewOn())) continue;
            Instant scheduledAt = ReminderService.afterQuietHours(now, pref, zone);
            String dedupeKey = "application-interview:" + schedule.id() + ":" + schedule.interviewOn();
            String message = "An interview for " + schedule.roleTitle() + " at " + schedule.companyName()
                    + " is scheduled on " + schedule.interviewOn() + ".";
            try {
                jdbc.update("INSERT INTO in_app_reminders(id,user_id,reminder_type,title,message,dedupe_key,scheduled_at,"
                                + "created_at,application_id,application_interview_date) VALUES (?,?,'APPLICATION_INTERVIEW',?,?,?,?,?,?,?)",
                        UUID.randomUUID(), userId, "Application interview coming up", message, dedupeKey,
                        scheduledAt, now, schedule.id(), schedule.interviewOn());
            } catch (DuplicateKeyException ignored) {
                // The unique owner/date and owner/dedupe constraints make concurrent feed reads idempotent.
            }
        }
    }

    public boolean hasApplicationReminderOnDate(UUID userId, LocalDate date) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM in_app_reminders "
                + "WHERE user_id=? AND reminder_type='APPLICATION_INTERVIEW' AND application_interview_date=?)",
                Boolean.class, userId, date));
    }

    private boolean hasProfileReminder(UUID userId, LocalDate date) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM in_app_reminders "
                + "WHERE user_id=? AND dedupe_key=?)", Boolean.class, userId, "interview-date:" + date));
    }

    private boolean eligible(ApplicationSchedule schedule, UserReminderPreferences pref, LocalDate today) {
        if (schedule == null || schedule.interviewOn() == null || pref == null || !pref.isEnabled()
                || !pref.isInterviewDateReminders() || schedule.stage() == ApplicationStage.REJECTED
                || schedule.stage() == ApplicationStage.WITHDRAWN) return false;
        long days = ChronoUnit.DAYS.between(today, schedule.interviewOn());
        return days >= 0 && days <= pref.getInterviewDaysBefore();
    }

    private record ApplicationSchedule(UUID id, LocalDate interviewOn, ApplicationStage stage,
            String companyName, String roleTitle) { }
    private record ExistingReminder(UUID id, UUID applicationId, LocalDate interviewDate) { }
}
