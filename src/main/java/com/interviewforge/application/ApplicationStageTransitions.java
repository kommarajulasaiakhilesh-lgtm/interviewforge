package com.interviewforge.application;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Forward-only application stage policy; REJECTED and WITHDRAWN are terminal. */
public final class ApplicationStageTransitions {
    private static final Map<ApplicationStage, Set<ApplicationStage>> ALLOWED = new EnumMap<>(ApplicationStage.class);
    static {
        ALLOWED.put(ApplicationStage.APPLIED, Set.of(ApplicationStage.SCREEN, ApplicationStage.TECHNICAL,
                ApplicationStage.ONSITE, ApplicationStage.REJECTED, ApplicationStage.WITHDRAWN));
        ALLOWED.put(ApplicationStage.SCREEN, Set.of(ApplicationStage.TECHNICAL, ApplicationStage.ONSITE,
                ApplicationStage.OFFER, ApplicationStage.REJECTED, ApplicationStage.WITHDRAWN));
        ALLOWED.put(ApplicationStage.TECHNICAL, Set.of(ApplicationStage.ONSITE, ApplicationStage.OFFER,
                ApplicationStage.REJECTED, ApplicationStage.WITHDRAWN));
        ALLOWED.put(ApplicationStage.ONSITE, Set.of(ApplicationStage.OFFER, ApplicationStage.REJECTED,
                ApplicationStage.WITHDRAWN));
        ALLOWED.put(ApplicationStage.OFFER, Set.of(ApplicationStage.REJECTED, ApplicationStage.WITHDRAWN));
        ALLOWED.put(ApplicationStage.REJECTED, Set.of());
        ALLOWED.put(ApplicationStage.WITHDRAWN, Set.of());
    }
    private ApplicationStageTransitions() { }
    public static boolean allows(ApplicationStage from, ApplicationStage to) {
        return from != null && to != null && ALLOWED.get(from).contains(to);
    }
}
