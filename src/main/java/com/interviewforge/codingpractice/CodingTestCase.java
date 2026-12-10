package com.interviewforge.codingpractice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "coding_test_cases")
public class CodingTestCase {
    @Id private UUID id;
    @Column(name = "problem_id", nullable = false) private UUID problemId;
    @Column(nullable = false) private int position;
    @Column(name = "input_text", nullable = false, columnDefinition = "text") private String inputText;
    @Column(name = "expected_output", nullable = false, columnDefinition = "text") private String expectedOutput;
    @Column(nullable = false) private boolean sample;

    protected CodingTestCase() { }
    public UUID getId() { return id; }
    public UUID getProblemId() { return problemId; }
    public int getPosition() { return position; }
    public String getInputText() { return inputText; }
    public String getExpectedOutput() { return expectedOutput; }
    public boolean isSample() { return sample; }
}
