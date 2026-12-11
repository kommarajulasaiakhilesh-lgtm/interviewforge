package com.interviewforge.goal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class WeeklyGoalCalculatorTest {
    @Test
    void calculatesQuestionProgressAndRoundedMilestones() {
        LocalDate monday = LocalDate.parse("2026-12-07");

        var result = WeeklyGoalCalculator.calculate(10, 5, monday);

        assertEquals(5, result.questionsRemaining());
        assertEquals("50.00", result.progressPercent().toPlainString());
        assertEquals(monday, result.weekStart());
        assertEquals(monday.plusDays(6), result.weekEnd());
        assertEquals(3, result.milestones().getFirst().questionsRequired());
        assertTrue(result.milestones().get(0).achieved());
        assertTrue(result.milestones().get(1).achieved());
        assertFalse(result.milestones().get(2).achieved());
    }

    @Test
    void capsProgressAtOneHundredPercent() {
        var result = WeeklyGoalCalculator.calculate(5, 8, LocalDate.parse("2026-12-07"));

        assertEquals("100", result.progressPercent().stripTrailingZeros().toPlainString());
        assertEquals(0, result.questionsRemaining());
    }
}
