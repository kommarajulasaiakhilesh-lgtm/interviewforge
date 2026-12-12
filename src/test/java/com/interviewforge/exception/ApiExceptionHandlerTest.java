package com.interviewforge.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.interviewforge.auth.InvalidCredentialsException;
import com.interviewforge.auth.TooManyRequestsException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void throttledResponseHasRetryAfterAndGenericProblemDetail() {
        var response = handler.handleTooManyRequests(new TooManyRequestsException(42), request("/api/v1/auth/login"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertEquals("42", response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
        assertEquals("Too many requests. Try again later.", response.getBody().getDetail());
    }

    @Test
    void failedLoginResponseDoesNotIncludeSubmittedEmail() {
        String email = "private@example.test";
        var response = handler.handleInvalidCredentials(new InvalidCredentialsException(), request("/api/v1/auth/login"));

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertFalse(response.getDetail().contains(email));
        assertEquals("The email or password is incorrect.", response.getDetail());
    }

    private static HttpServletRequest request(String path) {
        return new MockHttpServletRequest("POST", path);
    }
}
