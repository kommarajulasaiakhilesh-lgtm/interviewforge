package com.interviewforge.goal;

import static com.interviewforge.goal.GoalDtos.*;

import com.interviewforge.auth.AppPrincipal;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/goals/weekly")
public class GoalController {
    private final GoalService service;
    public GoalController(GoalService service) { this.service = service; }

    @GetMapping
    public WeeklyGoalResponse get(@AuthenticationPrincipal AppPrincipal principal) {
        return service.weeklyGoal(principal.userId());
    }

    @PutMapping
    public WeeklyGoalResponse update(@AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody WeeklyGoalRequest request) {
        return service.updateWeeklyGoal(principal.userId(), request);
    }
}
