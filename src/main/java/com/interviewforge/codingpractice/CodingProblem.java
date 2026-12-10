package com.interviewforge.codingpractice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "coding_problems")
public class CodingProblem {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 100) private String slug;
    @Column(nullable = false, length = 160) private String title;
    @Column(nullable = false, length = 12) private String difficulty;
    @Column(nullable = false, columnDefinition = "text") private String statement;
    @Column(name = "input_format", nullable = false, columnDefinition = "text") private String inputFormat;
    @Column(name = "output_format", nullable = false, columnDefinition = "text") private String outputFormat;
    @Column(name = "time_limit_minutes", nullable = false) private int timeLimitMinutes;
    @Column(name = "supported_languages", nullable = false, columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON) private List<String> supportedLanguages;
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected CodingProblem() { }
    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDifficulty() { return difficulty; }
    public String getStatement() { return statement; }
    public String getInputFormat() { return inputFormat; }
    public String getOutputFormat() { return outputFormat; }
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public List<String> getSupportedLanguages() { return supportedLanguages; }
    public boolean isActive() { return active; }
}
