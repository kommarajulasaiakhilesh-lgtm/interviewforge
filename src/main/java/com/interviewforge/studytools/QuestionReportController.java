package com.interviewforge.studytools;

import com.interviewforge.auth.AppPrincipal;
import com.interviewforge.studytools.QuestionReportDtos.CreateRequest;
import com.interviewforge.studytools.QuestionReportDtos.PageResponse;
import com.interviewforge.studytools.QuestionReportDtos.ReportResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class QuestionReportController {
    private final QuestionReportService service;
    public QuestionReportController(QuestionReportService service) { this.service = service; }

    @PostMapping("/questions/{questionId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse submit(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID questionId,
            @Valid @RequestBody CreateRequest request) {
        return service.submit(principal.userId(), questionId, request.reasonType(), request.reason());
    }

    @GetMapping("/users/me/question-reports")
    public PageResponse<ReportResponse> ownReports(@AuthenticationPrincipal AppPrincipal principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        validatePage(page, size);
        return service.listOwned(principal.userId(), page, size);
    }

    @GetMapping("/users/me/question-reports/{reportId}")
    public ReportResponse ownReport(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID reportId) {
        return service.getOwned(principal.userId(), reportId);
    }

    static void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("page must be non-negative and size must be between 1 and 100.");
    }
}
