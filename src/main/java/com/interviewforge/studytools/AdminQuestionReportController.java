package com.interviewforge.studytools;

import com.interviewforge.auth.AppPrincipal;
import com.interviewforge.studytools.QuestionReportDtos.PageResponse;
import com.interviewforge.studytools.QuestionReportDtos.ReportResponse;
import com.interviewforge.studytools.QuestionReportDtos.ReviewRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/question-reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminQuestionReportController {
    private final QuestionReportService service;
    public AdminQuestionReportController(QuestionReportService service) { this.service = service; }

    @GetMapping
    public PageResponse<ReportResponse> queue(@RequestParam(required = false) QuestionReportStatus status,
            @RequestParam(required = false) QuestionReportReason reason,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        QuestionReportController.validatePage(page, size);
        return service.listQueue(status, reason, page, size);
    }

    @PatchMapping("/{reportId}")
    public ReportResponse review(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID reportId,
            @Valid @RequestBody ReviewRequest request) {
        return service.review(principal.userId(), reportId, request.status(), request.reviewNote(), request.unpublishQuestion());
    }
}
