package com.interviewforge.codingpractice;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodingTestCaseRepository extends JpaRepository<CodingTestCase, UUID> {
    List<CodingTestCase> findAllByProblemIdAndSampleTrueOrderByPositionAsc(UUID problemId);
}
