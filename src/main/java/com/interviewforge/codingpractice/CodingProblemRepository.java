package com.interviewforge.codingpractice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodingProblemRepository extends JpaRepository<CodingProblem, UUID> {
    List<CodingProblem> findAllByActiveTrueOrderByDifficultyAscTitleAsc();
    Optional<CodingProblem> findBySlugAndActiveTrue(String slug);
}
