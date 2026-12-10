package com.interviewforge.codingpractice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CodingSessionTest {
    private static final Instant START = Instant.parse("2026-12-10T10:00:00Z");

    @Test
    void createsSessionWithConfiguredDeadline() {
        CodingSession session = new CodingSession(UUID.randomUUID(), UUID.randomUUID(), 35, START);

        assertEquals(START, session.getStartedAt());
        assertEquals(START.plusSeconds(35 * 60L), session.getDeadlineAt());
        assertEquals("IN_PROGRESS", session.getStatus());
    }

    @Test
    void expiresSessionAtDeadlineButNotBefore() {
        CodingSession session = new CodingSession(UUID.randomUUID(), UUID.randomUUID(), 20, START);

        session.expireIfPastDeadline(START.plusSeconds(20 * 60L - 1));
        assertEquals("IN_PROGRESS", session.getStatus());

        session.expireIfPastDeadline(START.plusSeconds(20 * 60L));
        assertEquals("EXPIRED", session.getStatus());
    }

    @Test
    void expirationIsIdempotent() {
        CodingSession session = new CodingSession(UUID.randomUUID(), UUID.randomUUID(), 5, START);
        Instant afterDeadline = START.plusSeconds(5 * 60L);

        session.expireIfPastDeadline(afterDeadline);
        session.expireIfPastDeadline(afterDeadline.plusSeconds(60));

        assertEquals("EXPIRED", session.getStatus());
    }
}
