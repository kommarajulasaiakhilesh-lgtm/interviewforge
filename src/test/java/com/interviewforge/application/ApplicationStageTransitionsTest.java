package com.interviewforge.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ApplicationStageTransitionsTest {
    @Test
    void allowsForwardProgressAndTerminalOutcomesButRejectsBacktracking() {
        assertTrue(ApplicationStageTransitions.allows(ApplicationStage.APPLIED, ApplicationStage.TECHNICAL));
        assertTrue(ApplicationStageTransitions.allows(ApplicationStage.OFFER, ApplicationStage.WITHDRAWN));
        assertFalse(ApplicationStageTransitions.allows(ApplicationStage.TECHNICAL, ApplicationStage.SCREEN));
        assertFalse(ApplicationStageTransitions.allows(ApplicationStage.REJECTED, ApplicationStage.SCREEN));
        assertFalse(ApplicationStageTransitions.allows(ApplicationStage.OFFER, ApplicationStage.OFFER));
    }
}
