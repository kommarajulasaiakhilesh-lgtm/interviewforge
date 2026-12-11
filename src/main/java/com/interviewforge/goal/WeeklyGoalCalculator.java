package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

final class WeeklyGoalCalculator {
    private WeeklyGoalCalculator() { }
    static WeeklyGoalResponse calculate(int target, long answered, LocalDate weekStart) {
        long safeAnswered = Math.max(0, answered);
        BigDecimal percent = BigDecimal.valueOf(safeAnswered).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(target), 2, RoundingMode.HALF_UP);
        List<GoalMilestone> milestones = List.of(25, 50, 75, 100).stream()
                .map(threshold -> {
                    int required = (int) Math.ceil(target * threshold / 100.0);
                    return new GoalMilestone(threshold, required, safeAnswered >= required);
                }).toList();
        return new WeeklyGoalResponse(target, safeAnswered, Math.max(0, target - safeAnswered),
                percent.min(BigDecimal.valueOf(100)), weekStart, weekStart.plusDays(6), milestones);
    }
}
