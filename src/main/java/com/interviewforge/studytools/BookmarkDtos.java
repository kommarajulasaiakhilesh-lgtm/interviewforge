package com.interviewforge.studytools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class BookmarkDtos {
    private BookmarkDtos() { }
    public record NameRequest(@NotBlank @Size(max = 80) String name) { }
    public record AddQuestionRequest(@NotNull UUID questionId, @Size(max = 2000) String privateNote) { }
    public record NoteRequest(@Size(max = 2000) String privateNote) { }
    public record ListSummary(UUID id, String name, int questionCount, Instant createdAt, Instant updatedAt) { }
    public record BookmarkResponse(UUID questionId, String title, String questionText, String topicName,
            String difficulty, String type, String privateNote, Instant addedAt, Instant updatedAt) { }
}
