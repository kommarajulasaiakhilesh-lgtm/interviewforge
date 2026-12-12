package com.interviewforge.auth;

import com.interviewforge.auth.AuthDtos.AuthResponse;
import com.interviewforge.auth.AuthDtos.LoginRequest;
import com.interviewforge.auth.AuthDtos.RegisterRequest;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthSessionService sessionService;
    private final AuthAttemptThrottle throttle;
    private final ClientIpResolver clientIpResolver;

    public AuthController(AuthService authService, AuthSessionService sessionService,
            AuthAttemptThrottle throttle, ClientIpResolver clientIpResolver) {
        this.authService = authService;
        this.sessionService = sessionService;
        this.throttle = throttle;
        this.clientIpResolver = clientIpResolver;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        throttle.registrationAttempt(clientIpResolver.resolve(httpRequest));
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String clientIp = clientIpResolver.resolve(httpRequest);
        AuthAttemptThrottle.LoginReservation reservation = throttle.beginLogin(request.email(), clientIp);
        AuthResponse response = authService.login(request);
        throttle.successfulLogin(reservation);
        return response;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AppPrincipal principal) {
        sessionService.revoke(principal.sessionId(), principal.userId());
    }
}
