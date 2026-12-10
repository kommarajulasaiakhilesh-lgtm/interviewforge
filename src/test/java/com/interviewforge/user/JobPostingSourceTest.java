package com.interviewforge.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobPostingSourceTest {
    @Test
    void sourceUrlAndRetrievalDateMustBeProvidedTogether() {
        assertDoesNotThrow(() -> PreparationGoalController.validatePostingSource(null, null));
        assertDoesNotThrow(() -> PreparationGoalController.validatePostingSource("https://jobs.example/role", LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> PreparationGoalController.validatePostingSource("https://jobs.example/role", null));
        assertThrows(IllegalArgumentException.class,
                () -> PreparationGoalController.validatePostingSource(null, LocalDate.now()));
    }

    @Test
    void retrievalDateCannotBeInTheFuture() {
        assertThrows(IllegalArgumentException.class,
                () -> PreparationGoalController.validatePostingSource("https://jobs.example/role", LocalDate.now().plusDays(1)));
    }

    @Test
    void postingUrlMustHaveAnHttpOrHttpsHost() {
        assertThrows(IllegalArgumentException.class,
                () -> PreparationGoalController.validatePostingSource("javascript:alert(1)", LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> PreparationGoalController.validatePostingSource("https://", LocalDate.now()));
    }

    @Test
    void changingTargetRoleClearsThePreviouslyAssociatedPostingSource() {
        UserProfile profile = new UserProfile(new UserAccount("learner@example.com", "hash"), "Learner");
        UUID firstRole = UUID.randomUUID();
        UUID nextRole = UUID.randomUUID();
        LocalDate retrievedOn = LocalDate.now().minusDays(1);
        profile.updatePreparation(firstRole, null, null, "Responsibilities", "https://jobs.example/role", retrievedOn);

        profile.updatePreparation(nextRole, null, null, "Responsibilities", "https://jobs.example/role", retrievedOn);

        assertNull(profile.getJobPostingUrl());
        assertNull(profile.getJobPostingRetrievedOn());
        assertEquals(nextRole, profile.getTargetRoleId());
    }
}
