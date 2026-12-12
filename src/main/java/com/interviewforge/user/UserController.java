package com.interviewforge.user;

import com.interviewforge.auth.AppPrincipal;
import com.interviewforge.auth.AuthDtos.UpdateProfileRequest;
import com.interviewforge.auth.AuthDtos.UserResponse;
import com.interviewforge.auth.AuthService;
import com.interviewforge.user.UserDataExportDtos.UserDataExportResponse;
import com.interviewforge.user.UserLifecycleDtos.DeleteAccountRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final AuthService authService;
    private final UserDataExportService exportService;
    private final AccountLifecycleService lifecycleService;

    public UserController(AuthService authService, UserDataExportService exportService,
            AccountLifecycleService lifecycleService) {
        this.authService = authService;
        this.exportService = exportService;
        this.lifecycleService = lifecycleService;
    }

    @GetMapping
    public UserResponse getProfile(@AuthenticationPrincipal AppPrincipal principal) {
        return authService.getProfile(principal);
    }

    @PatchMapping
    public UserResponse updateProfile(
            @AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(principal, request.displayName());
    }

    @GetMapping("/export")
    public UserDataExportResponse export(@AuthenticationPrincipal AppPrincipal principal) {
        return exportService.export(principal.userId());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody DeleteAccountRequest request) {
        lifecycleService.deleteAccount(principal, request.passwordConfirmation());
    }
}
