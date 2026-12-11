package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import com.interviewforge.auth.AppPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reminders/preferences")
public class ReminderPreferencesController {
    private final GoalService service;
    public ReminderPreferencesController(GoalService service) { this.service = service; }

    @GetMapping
    public ReminderPreferencesResponse get(@AuthenticationPrincipal AppPrincipal principal) {
        return service.getPreferences(principal.userId());
    }

    @PutMapping
    public ReminderPreferencesResponse update(@AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody ReminderPreferencesRequest request) {
        return service.updatePreferences(principal.userId(), request);
    }
}
