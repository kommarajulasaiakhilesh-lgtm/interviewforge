package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import com.interviewforge.auth.AppPrincipal;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reminders")
public class ReminderController {
    private final ReminderService service;
    public ReminderController(ReminderService service) { this.service = service; }

    @GetMapping
    public ReminderFeed feed(@AuthenticationPrincipal AppPrincipal principal,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return service.feed(principal.userId(), unreadOnly);
    }

    @PatchMapping("/{reminderId}/read")
    public ReminderResponse read(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID reminderId) {
        return service.markRead(principal.userId(), reminderId);
    }
}
