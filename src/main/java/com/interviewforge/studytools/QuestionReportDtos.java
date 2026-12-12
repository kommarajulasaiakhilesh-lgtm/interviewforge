package com.interviewforge.studytools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class QuestionReportDtos {
    private QuestionReportDtos() { }
    public record CreateRequest(@NotNull QuestionReportReason reasonType,
            @NotBlank @Size(max = 2000) String reason) { }
    public record ReviewRequest(@NotNull QuestionReportStatus status,
            @NotBlank @Size(max = 2000) String reviewNote, boolean unpublishQuestion) { }
    public record ReportResponse(UUID id, UUID questionId, String questionTitle, QuestionReportReason reasonType,
            String reason, QuestionReportStatus status, String reviewNote, Instant createdAt,
            Instant updatedAt, Instant reviewedAt) { }
    public record PageResponse<T>(java.util.List<T> content, int page, int size,
            long totalElements, int totalPages) { }
}
