package com.interviewforge.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ClientIpResolver {
    private static final int MAX_FORWARDED_HEADER_LENGTH = 1024;
    private static final int MAX_PROXY_HOPS = 16;
    private final Set<String> trustedProxyIps;

    public ClientIpResolver(AuthThrottleProperties properties) {
        Set<String> configured = new HashSet<>();
        for (String address : properties.getTrustedProxyIps()) {
            String normalized = normalize(address);
            if (normalized == null) throw new IllegalArgumentException("Trusted proxy addresses must be IP literals");
            configured.add(normalized);
        }
        this.trustedProxyIps = Set.copyOf(configured);
    }

    public String resolve(HttpServletRequest request) {
        String remote = normalize(request.getRemoteAddr());
        if (remote == null) remote = "unknown";
        if (!trustedProxyIps.contains(remote)) return remote;

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor == null || forwardedFor.isBlank() || forwardedFor.length() > MAX_FORWARDED_HEADER_LENGTH) return remote;
        String[] hops = forwardedFor.split(",", -1);
        if (hops.length > MAX_PROXY_HOPS) return remote;

        for (int i = hops.length - 1; i >= 0; i--) {
            String address = normalize(hops[i].trim());
            if (address == null) return remote;
            if (!trustedProxyIps.contains(address)) return address;
        }
        return remote;
    }

    private static String normalize(String value) {
        if (value == null || value.length() > 45 || !value.matches("[0-9a-fA-F:.]+")) return null;
        try {
            return InetAddress.getByName(value).getHostAddress();
        } catch (UnknownHostException exception) {
            return null;
        }
    }
}
