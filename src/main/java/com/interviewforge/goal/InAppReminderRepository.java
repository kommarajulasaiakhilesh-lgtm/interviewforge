package com.interviewforge.goal;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InAppReminderRepository extends JpaRepository<InAppReminder, UUID> {
    List<InAppReminder> findTop50ByUserIdAndScheduledAtLessThanEqualOrderByScheduledAtDesc(UUID userId, Instant now);
    List<InAppReminder> findTop50ByUserIdAndReadAtIsNullAndScheduledAtLessThanEqualOrderByScheduledAtDesc(UUID userId, Instant now);
    Optional<InAppReminder> findByIdAndUserId(UUID id, UUID userId);
    boolean existsByUserIdAndDedupeKey(UUID userId, String dedupeKey);
    long countByUserIdAndReadAtIsNullAndScheduledAtLessThanEqual(UUID userId, Instant now);
}
