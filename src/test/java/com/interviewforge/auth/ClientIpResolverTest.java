package com.interviewforge.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {

    @Test
    void ignoresForwardedAddressUnlessImmediateProxyIsConfiguredAsTrusted() {
        AuthThrottleProperties properties = new AuthThrottleProperties();
        ClientIpResolver resolver = new ClientIpResolver(properties);
        MockHttpServletRequest request = request("192.0.2.10");
        request.addHeader("X-Forwarded-For", "198.51.100.20");

        assertEquals("192.0.2.10", resolver.resolve(request));
    }

    @Test
    void usesForwardedAddressFromConfiguredTrustedProxy() {
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setTrustedProxyIps(java.util.List.of("127.0.0.1"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        MockHttpServletRequest request = request("127.0.0.1");
        request.addHeader("X-Forwarded-For", "198.51.100.20, 127.0.0.1");

        assertEquals("198.51.100.20", resolver.resolve(request));
    }

    @Test
    void malformedForwardedChainFallsBackToImmediatePeer() {
        AuthThrottleProperties properties = new AuthThrottleProperties();
        properties.setTrustedProxyIps(java.util.List.of("127.0.0.1"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        MockHttpServletRequest request = request("127.0.0.1");
        request.addHeader("X-Forwarded-For", "attacker.example");

        assertEquals("127.0.0.1", resolver.resolve(request));
    }

    private static MockHttpServletRequest request(String remoteAddress) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(remoteAddress);
        return request;
    }
}
