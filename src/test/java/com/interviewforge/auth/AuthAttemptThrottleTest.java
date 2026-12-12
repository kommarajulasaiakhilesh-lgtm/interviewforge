package com.interviewforge.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class AuthAttemptThrottleTest {

    @Test
    void failedLoginThresholdIsPerNormalizedEmailAndReturnsRetryAfter() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        AuthThrottleProperties properties = new AuthThrottleProperties();
        AuthAttemptThrottle throttle = new AuthAttemptThrottle(properties, clock);

        for (int attempt = 0; attempt < 5; attempt++) {
            throttle.beginLogin(" Learner@Example.test ", "192.0.2.10");
        }
        TooManyRequestsException exception = assertThrows(TooManyRequestsException.class,
                () -> throttle.beginLogin("learner@example.test", "192.0.2.11"));

        assertEquals(900, exception.getRetryAfterSeconds());
    }

    @Test
    void loginThresholdAlsoAppliesAcrossAccountsPerClientIp() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setLoginIpLimit(2);
        AuthAttemptThrottle throttle = new AuthAttemptThrottle(properties, clock);

        throttle.beginLogin("one@example.test", "192.0.2.10");
        throttle.beginLogin("two@example.test", "192.0.2.10");

        assertThrows(TooManyRequestsException.class,
                () -> throttle.beginLogin("three@example.test", "192.0.2.10"));
    }

    @Test
    void successfulLoginReleasesItsReservedAttemptAndExpiredWindowResets() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setLoginEmailLimit(1);
        properties.setLoginIpLimit(1);
        AuthAttemptThrottle throttle = new AuthAttemptThrottle(properties, clock);

        AuthAttemptThrottle.LoginReservation reservation = throttle.beginLogin("one@example.test", "192.0.2.10");
        throttle.successfulLogin(reservation);
        throttle.beginLogin("one@example.test", "192.0.2.10");
        clock.advance(Duration.ofMinutes(15));
        throttle.beginLogin("one@example.test", "192.0.2.10");
    }

    @Test
    void registrationLimitIsPerIpAndResetsAfterItsHourWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setRegisterIpLimit(2);
        AuthAttemptThrottle throttle = new AuthAttemptThrottle(properties, clock);

        throttle.registrationAttempt("192.0.2.10");
        throttle.registrationAttempt("192.0.2.10");
        assertThrows(TooManyRequestsException.class, () -> throttle.registrationAttempt("192.0.2.10"));
        clock.advance(Duration.ofHours(1));
        throttle.registrationAttempt("192.0.2.10");
    }

    @Test
    void registrationAndLoginIpWindowsAreIndependent() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setRegisterIpLimit(1);
        AuthAttemptThrottle throttle = new AuthAttemptThrottle(properties, clock);

        throttle.registrationAttempt("192.0.2.10");
        throttle.beginLogin("one@example.test", "192.0.2.10");
    }

    private static final class MutableClock extends Clock {
        private Instant instant;
        private MutableClock(Instant instant) { this.instant = instant; }
        void advance(Duration duration) { instant = instant.plus(duration); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return instant; }
    }
}
