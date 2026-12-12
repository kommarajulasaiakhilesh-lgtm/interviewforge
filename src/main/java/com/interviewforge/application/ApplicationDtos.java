package com.interviewforge.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ApplicationDtos {
    private ApplicationDtos() { }
    public record CreateRequest(@NotBlank @Size(max = 160) String companyName, UUID companyId,
            @NotBlank @Size(max = 200) String roleTitle, UUID roleId,
            @Size(max = 1000) String sourceUrl, LocalDate sourceRetrievedOn,
            ApplicationStage stage, LocalDate appliedOn, LocalDate interviewOn,
            @Size(max = 5000) String notes, @Size(max = 2000) String outcome) { }
    public record UpdateRequest(@NotBlank @Size(max = 160) String companyName, UUID companyId,
            @NotBlank @Size(max = 200) String roleTitle, UUID roleId,
            @Size(max = 1000) String sourceUrl, LocalDate sourceRetrievedOn,
            LocalDate appliedOn, LocalDate interviewOn, @Size(max = 5000) String notes,
            @Size(max = 2000) String outcome) { }
    public record Response(UUID id, String companyName, UUID companyId, String roleTitle, UUID roleId,
            String sourceUrl, LocalDate sourceRetrievedOn, String sourceFreshness,
            ApplicationStage stage, LocalDate appliedOn, LocalDate interviewOn,
            String notes, String outcome, Instant createdAt, Instant updatedAt) { }
    public record StageChangeRequest(@NotNull ApplicationStage stage, @Size(max = 1000) String note) { }
    public record StageHistoryResponse(UUID id, ApplicationStage fromStage, ApplicationStage toStage,
            String note, Instant changedAt) { }
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) { }
}
