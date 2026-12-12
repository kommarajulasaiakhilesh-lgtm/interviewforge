package com.interviewforge.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ApplicationInterviewDtos {
    private ApplicationInterviewDtos() { }
    public record AskedQuestionRequest(@NotBlank @Size(max = 2000) String questionText, UUID questionId) { }
    public record InterviewRequest(@NotNull Instant interviewAt, @NotBlank @Size(max = 40) String roundType,
            @Size(max = 5000) String reflectionNote,
            @Size(max = 30) List<@Valid AskedQuestionRequest> questions) { }
    public record AskedQuestionResponse(UUID id, int position, String questionText, UUID questionId,
            Instant createdAt) { }
    public record InterviewResponse(UUID id, UUID applicationId, Instant interviewAt, String roundType,
            String reflectionNote, List<AskedQuestionResponse> questions, Instant createdAt, Instant updatedAt) { }
}
