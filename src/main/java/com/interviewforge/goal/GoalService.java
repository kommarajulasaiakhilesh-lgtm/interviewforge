package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import com.interviewforge.user.UserProfile;
import com.interviewforge.user.UserProfileRepository;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GoalService {
    private final UserWeeklyGoalRepository goals;
    private final UserReminderPreferencesRepository preferences;
    private final WeeklyActivityRepository activity;
    private final UserProfileRepository profiles;
    private final Clock clock;

    @Autowired
    public GoalService(UserWeeklyGoalRepository goals, UserReminderPreferencesRepository preferences,
            WeeklyActivityRepository activity, UserProfileRepository profiles) {
        this(goals, preferences, activity, profiles, Clock.systemUTC());
    }

    GoalService(UserWeeklyGoalRepository goals, UserReminderPreferencesRepository preferences,
            WeeklyActivityRepository activity, UserProfileRepository profiles, Clock clock) {
        this.goals = goals; this.preferences = preferences; this.activity = activity;
        this.profiles = profiles; this.clock = clock;
    }

    public WeeklyGoalResponse weeklyGoal(UUID userId) {
        UserReminderPreferences pref = preference(userId);
        ZoneId zone = ZoneId.of(pref.getTimeZone());
        LocalDate weekStart = LocalDate.now(clock.withZone(zone)).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Instant from = weekStart.atStartOfDay(zone).toInstant();
        Instant until = weekStart.plusDays(7).atStartOfDay(zone).toInstant();
        int target = goal(userId).getTargetQuestions();
        long answered = activity.answeredQuestions(userId, from, until);
        return WeeklyGoalCalculator.calculate(target, answered, weekStart);
    }

    public WeeklyGoalResponse updateWeeklyGoal(UUID userId, WeeklyGoalRequest request) {
        if (request.questionsPerWeek() == null) throw new IllegalArgumentException("questionsPerWeek is required.");
        UserWeeklyGoal current = goal(userId);
        current.updateTarget(request.questionsPerWeek(), Instant.now(clock));
        return weeklyGoal(userId);
    }

    public ReminderPreferencesResponse getPreferences(UUID userId) { return response(preference(userId)); }

    public ReminderPreferencesResponse updatePreferences(UUID userId, ReminderPreferencesRequest request) {
        if ((request.quietHoursStart() == null) != (request.quietHoursEnd() == null)) {
            throw new IllegalArgumentException("quietHoursStart and quietHoursEnd must both be set or both be null.");
        }
        ZoneId zone;
        try { zone = ZoneId.of(request.timeZone()); }
        catch (DateTimeException exception) { throw new IllegalArgumentException("timeZone must be a valid IANA time zone."); }
        UserReminderPreferences current = preference(userId);
        current.update(request.enabled(), zone.getId(), request.quietHoursStart(), request.quietHoursEnd(),
                request.weeklyGoalReminders(), request.interviewDateReminders(), request.interviewDaysBefore(), Instant.now(clock));
        return response(current);
    }

    UserReminderPreferences preference(UUID userId) {
        return preferences.findById(userId).orElseGet(() -> preferences.save(new UserReminderPreferences(userId, Instant.now(clock))));
    }

    UserWeeklyGoal goal(UUID userId) {
        return goals.findById(userId).orElseGet(() -> goals.save(new UserWeeklyGoal(userId, 20, Instant.now(clock))));
    }

    UserProfile profile(UUID userId) { return profiles.findById(userId).orElse(null); }
    Instant now() { return Instant.now(clock); }

    private ReminderPreferencesResponse response(UserReminderPreferences p) {
        return new ReminderPreferencesResponse(p.isEnabled(), p.getTimeZone(), p.getQuietHoursStart(), p.getQuietHoursEnd(),
                p.isWeeklyGoalReminders(), p.isInterviewDateReminders(), p.getInterviewDaysBefore(), p.getUpdatedAt());
    }
}
