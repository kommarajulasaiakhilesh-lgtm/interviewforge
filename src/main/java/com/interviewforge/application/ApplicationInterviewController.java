package com.interviewforge.application;

import com.interviewforge.application.ApplicationInterviewDtos.InterviewRequest;
import com.interviewforge.application.ApplicationInterviewDtos.InterviewResponse;
import com.interviewforge.auth.AppPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/interviews")
public class ApplicationInterviewController {
    private final ApplicationInterviewService service;
    public ApplicationInterviewController(ApplicationInterviewService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse create(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID applicationId,
            @Valid @RequestBody InterviewRequest request) {
        return service.create(principal.userId(), applicationId, request);
    }

    @GetMapping
    public List<InterviewResponse> list(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID applicationId) {
        return service.list(principal.userId(), applicationId);
    }

    @GetMapping("/{interviewId}")
    public InterviewResponse get(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID applicationId,
            @PathVariable UUID interviewId) {
        return service.get(principal.userId(), applicationId, interviewId);
    }

    @PutMapping("/{interviewId}")
    public InterviewResponse update(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID applicationId,
            @PathVariable UUID interviewId, @Valid @RequestBody InterviewRequest request) {
        return service.update(principal.userId(), applicationId, interviewId, request);
    }

    @DeleteMapping("/{interviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID applicationId,
            @PathVariable UUID interviewId) {
        service.delete(principal.userId(), applicationId, interviewId);
    }
}
