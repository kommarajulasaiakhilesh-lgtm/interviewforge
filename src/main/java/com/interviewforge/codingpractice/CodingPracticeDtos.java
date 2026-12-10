package com.interviewforge.codingpractice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CodingPracticeDtos {
    private CodingPracticeDtos() { }

    public record ProblemSummary(UUID id, String slug, String title, String difficulty,
            int timeLimitMinutes, List<String> supportedLanguages) { }
    public record SampleCase(String input, String expectedOutput) { }
    public record ProblemDetail(UUID id, String slug, String title, String difficulty,
            String statement, String inputFormat, String outputFormat, int timeLimitMinutes,
            List<String> supportedLanguages, List<SampleCase> samples) { }
    public record CreateSessionRequest(@NotBlank @Size(max = 100) String problemSlug) { }
    public record SessionResponse(UUID sessionId, String problemSlug, String problemTitle,
            String status, Instant startedAt, Instant deadlineAt) { }
}
