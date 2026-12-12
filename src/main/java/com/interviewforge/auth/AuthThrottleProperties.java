package com.interviewforge.auth;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.auth-throttle")
public class AuthThrottleProperties {
    private int loginEmailLimit = 5;
    private int loginIpLimit = 20;
    private int registerIpLimit = 5;
    private Duration loginWindow = Duration.ofMinutes(15);
    private Duration registerWindow = Duration.ofHours(1);
    private int maxEntries = 100_000;
    private List<String> trustedProxyIps = new ArrayList<>();

    public int getLoginEmailLimit() { return loginEmailLimit; }
    public void setLoginEmailLimit(int value) { this.loginEmailLimit = positive(value, "loginEmailLimit"); }
    public int getLoginIpLimit() { return loginIpLimit; }
    public void setLoginIpLimit(int value) { this.loginIpLimit = positive(value, "loginIpLimit"); }
    public int getRegisterIpLimit() { return registerIpLimit; }
    public void setRegisterIpLimit(int value) { this.registerIpLimit = positive(value, "registerIpLimit"); }
    public Duration getLoginWindow() { return loginWindow; }
    public void setLoginWindow(Duration value) { this.loginWindow = positive(value, "loginWindow"); }
    public Duration getRegisterWindow() { return registerWindow; }
    public void setRegisterWindow(Duration value) { this.registerWindow = positive(value, "registerWindow"); }
    public int getMaxEntries() { return maxEntries; }
    public void setMaxEntries(int value) {
        if (value < 2) throw new IllegalArgumentException("maxEntries must be at least two");
        this.maxEntries = value;
    }
    public List<String> getTrustedProxyIps() { return List.copyOf(trustedProxyIps); }
    public void setTrustedProxyIps(List<String> value) {
        this.trustedProxyIps = value == null ? new ArrayList<>() : value.stream()
                .filter(item -> item != null && !item.isBlank()).map(String::trim).toList();
    }

    private static int positive(int value, String name) {
        if (value < 1) throw new IllegalArgumentException(name + " must be greater than zero");
        return value;
    }

    private static Duration positive(Duration value, String name) {
        if (value == null || value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be a positive duration");
        }
        return value;
    }
}
