package com.interviewforge.user;

import com.interviewforge.auth.AppPrincipal;
import com.interviewforge.preparation.CompanyRoleRepository;
import com.interviewforge.questionbank.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.net.URI;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me/preparation")
public class PreparationGoalController {
    private final UserProfileRepository profiles;
    private final CompanyRoleRepository roles;

    public PreparationGoalController(UserProfileRepository profiles, CompanyRoleRepository roles) {
        this.profiles = profiles;
        this.roles = roles;
    }

    @GetMapping
    public GoalResponse get(@AuthenticationPrincipal AppPrincipal principal) {
        return response(profile(principal.userId()));
    }

    @PatchMapping
    public GoalResponse update(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody GoalRequest request) {
        validatePostingSource(request.jobPostingUrl(), request.jobPostingRetrievedOn());
        UserProfile profile = profile(principal.userId());
        if (request.targetRoleId() != null && !roles.existsActiveRole(request.targetRoleId())) {
            throw new ResourceNotFoundException("Active role", request.targetRoleId());
        }
        profile.updatePreparation(request.targetRoleId(), request.interviewDate(), request.weeklyStudyMinutes(), request.jobDescription(),
                request.jobPostingUrl(), request.jobPostingRetrievedOn());
        return response(profile);
    }

    private UserProfile profile(UUID userId) {
        return profiles.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User profile", userId));
    }
    private GoalResponse response(UserProfile p) {
        return new GoalResponse(p.getTargetRoleId(), p.getInterviewDate(), p.getWeeklyStudyMinutes(), p.getJobDescription(),
                p.getJobPostingUrl(), p.getJobPostingRetrievedOn());
    }

    static void validatePostingSource(String url, LocalDate retrievedOn) {
        boolean hasUrl = url != null && !url.isBlank();
        if (hasUrl != (retrievedOn != null))
            throw new IllegalArgumentException("Provide both jobPostingUrl and jobPostingRetrievedOn, or leave both empty.");
        if (hasUrl) {
            URI parsed;
            try { parsed = URI.create(url.trim()); }
            catch (IllegalArgumentException exception) { throw new IllegalArgumentException("Job posting URL must be a valid HTTP or HTTPS URL."); }
            String scheme = parsed.getScheme();
            if (parsed.getHost() == null || scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https")))
                throw new IllegalArgumentException("Job posting URL must be a valid HTTP or HTTPS URL.");
        }
        if (retrievedOn != null && retrievedOn.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Job posting retrieval date cannot be in the future.");
    }

    public record GoalRequest(UUID targetRoleId, LocalDate interviewDate,
            @Min(15) @Max(1200) Integer weeklyStudyMinutes, @Size(max = 12000) String jobDescription,
            @Size(max = 1000) @Pattern(regexp = "(?i)^https?://\\S+$", message = "must be an HTTP or HTTPS URL") String jobPostingUrl,
            LocalDate jobPostingRetrievedOn) { }
    public record GoalResponse(UUID targetRoleId, LocalDate interviewDate, Integer weeklyStudyMinutes, String jobDescription,
            String jobPostingUrl, LocalDate jobPostingRetrievedOn) { }
}
