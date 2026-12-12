package com.interviewforge.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class AuthAttemptThrottle {
    private final AuthThrottleProperties properties;
    private final Clock clock;
    private final LinkedHashMap<String, Window> attempts = new LinkedHashMap<>();

    public AuthAttemptThrottle(AuthThrottleProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public synchronized LoginReservation beginLogin(String email, String clientIp) {
        String normalizedEmailKey = emailKey(email);
        String ipAttemptKey = loginIpKey(clientIp);
        enforce(normalizedEmailKey, properties.getLoginEmailLimit());
        enforce(ipAttemptKey, properties.getLoginIpLimit());
        ensureCapacity(normalizedEmailKey, ipAttemptKey);
        Window emailWindow = increment(normalizedEmailKey, properties.getLoginWindow());
        Window ipWindow = increment(ipAttemptKey, properties.getLoginWindow());
        return new LoginReservation(normalizedEmailKey, ipAttemptKey, emailWindow, ipWindow);
    }

    public synchronized void successfulLogin(LoginReservation reservation) {
        decrement(reservation.emailKey, reservation.emailWindow);
        decrement(reservation.ipKey, reservation.ipWindow);
    }

    public synchronized void registrationAttempt(String clientIp) {
        String key = registrationIpKey(clientIp);
        enforce(key, properties.getRegisterIpLimit());
        ensureCapacity(key);
        increment(key, properties.getRegisterWindow());
    }

    private void enforce(String key, int limit) {
        Instant now = clock.instant();
        Window window = attempts.get(key);
        if (window == null) return;
        if (!window.expiresAt.isAfter(now)) {
            attempts.remove(key);
            return;
        }
        if (window.count >= limit) {
            long seconds = Math.max(1, (Duration.between(now, window.expiresAt).toMillis() + 999) / 1000);
            throw new TooManyRequestsException(seconds);
        }
    }

    private Window increment(String key, Duration duration) {
        Instant now = clock.instant();
        Window window = attempts.get(key);
        if (window == null || !window.expiresAt.isAfter(now)) {
            window = new Window(now.plus(duration));
            attempts.put(key, window);
        }
        window.count++;
        return window;
    }

    private void ensureCapacity(String... keys) {
        Instant now = clock.instant();
        pruneExpired(now);
        long newKeys = java.util.Arrays.stream(keys).distinct().filter(key -> !attempts.containsKey(key)).count();
        if (attempts.size() + newKeys <= properties.getMaxEntries()) return;
        Instant nextReset = attempts.values().stream().map(window -> window.expiresAt).min(Instant::compareTo)
                .orElse(now.plusSeconds(1));
        long seconds = Math.max(1, (Duration.between(now, nextReset).toMillis() + 999) / 1000);
        throw new TooManyRequestsException(seconds);
    }

    private void decrement(String key, Window reservationWindow) {
        Window window = attempts.get(key);
        if (window == null || window != reservationWindow) return;
        if (window.count <= 1) attempts.remove(key);
        else window.count--;
    }

    private void pruneExpired(Instant now) {
        attempts.entrySet().removeIf(entry -> !entry.getValue().expiresAt.isAfter(now));
    }

    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String emailKey(String email) { return "email:" + normalizeEmail(email); }
    private static String loginIpKey(String clientIp) { return "login-ip:" + clientIp; }
    private static String registrationIpKey(String clientIp) { return "registration-ip:" + clientIp; }

    private static final class Window {
        private final Instant expiresAt;
        private int count;
        private Window(Instant expiresAt) { this.expiresAt = expiresAt; }
    }

    public static final class LoginReservation {
        private final String emailKey;
        private final String ipKey;
        private final Window emailWindow;
        private final Window ipWindow;

        private LoginReservation(String emailKey, String ipKey, Window emailWindow, Window ipWindow) {
            this.emailKey = emailKey;
            this.ipKey = ipKey;
            this.emailWindow = emailWindow;
            this.ipWindow = ipWindow;
        }
    }
}
