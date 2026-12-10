package com.interviewforge.codingpractice;

import static com.interviewforge.codingpractice.CodingPracticeDtos.*;

import com.interviewforge.auth.AppPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coding")
public class CodingPracticeController {
    private final CodingPracticeService service;

    public CodingPracticeController(CodingPracticeService service) { this.service = service; }

    @GetMapping("/problems")
    public List<ProblemSummary> problems() { return service.listProblems(); }

    @GetMapping("/problems/{slug}")
    public ProblemDetail problem(@PathVariable String slug) { return service.problem(slug); }

    @PostMapping("/sessions")
    public SessionResponse start(@AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody CreateSessionRequest request) {
        return service.start(principal.userId(), request);
    }

    @GetMapping("/sessions/{sessionId}")
    public SessionResponse session(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID sessionId) {
        return service.session(principal.userId(), sessionId);
    }
}
