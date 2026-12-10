package com.interviewforge.codingpractice;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodingSessionRepository extends JpaRepository<CodingSession, UUID> {
    Optional<CodingSession> findByIdAndUserId(UUID id, UUID userId);
}
