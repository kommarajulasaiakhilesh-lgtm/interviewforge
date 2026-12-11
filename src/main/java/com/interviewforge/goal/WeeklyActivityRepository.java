package com.interviewforge.goal;

import java.time.Instant;
import java.sql.Timestamp;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class WeeklyActivityRepository {
    private final JdbcTemplate jdbc;
    public WeeklyActivityRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public long answeredQuestions(UUID userId, Instant from, Instant until) {
        Long count = jdbc.queryForObject("""
                SELECT
                    (SELECT COUNT(*) FROM practice_session_items i
                     JOIN practice_sessions s ON s.id=i.session_id
                     WHERE s.user_id=? AND i.answered_at>=? AND i.answered_at<?)
                    +
                    (SELECT COUNT(*) FROM mock_interview_items i
                     JOIN mock_interview_sessions s ON s.id=i.session_id
                     WHERE s.user_id=? AND i.answered_at>=? AND i.answered_at<?)
                """, Long.class, userId, Timestamp.from(from), Timestamp.from(until),
                userId, Timestamp.from(from), Timestamp.from(until));
        return count == null ? 0L : count;
    }
}
