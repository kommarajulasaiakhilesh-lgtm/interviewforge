# Roadmap

1. Foundation and local development setup
2. Accounts, roles, and profiles
3. Topic and question bank
4. Practice sessions and scoring
5. Learning progress and analytics
6. Companies, roles, and preparation sets
7. Readiness scoring and study plans
8. Mock interviews
9. Production polish, security review, deployment, and monitoring (provider-neutral JAR deployment guidance)
10. Explainable learning loop: source provenance, option-level teaching, confidence calibration, spaced review, learner goals, and structured mock-interview rubrics
11. Branching workplace cases: authored decision paths, evolving constraints, trade-off feedback, misconception explanations, and transfer practice
12. Learner role selection and core interview-topic MCQs: alphabetized target-role choices, role-specific dashboard guidance, core concept practice, and starter question content
13. Job-requirement evidence map: connect saved job-description statements to role skills, practice topics, and learner-owned MCQ history
14. Personal experience bank: save private STAR stories from work, projects, education, or volunteering and map them to competencies
15. Market-aligned practice catalog: AI and machine learning, generative AI, data engineering, cloud platform engineering, cybersecurity, quality engineering, additional original MCQs, and company-associated role-preparation tracks

Phases 1–18 are implemented. Phase 18's job requirement map now also records the source posting URL and retrieval date so users can revisit the source and judge freshness. Phase 19 now includes role-page voice/text selection, browser speech capture with editable transcripts and typed fallback, consent-gated transcript submission, spoken prompts where supported, follow-up answers, privacy disclosures, interview deletion, and V18 seed prompts (five per active topic) so mapped roles have interview questions. The browser may use its speech provider to transcribe audio; InterviewForge sends and stores only the reviewed transcript, never audio. Backend tests, TypeScript check, frontend production build, Flyway migrations through V18, schema validation, and local health/registration-page smoke checks pass. The AI Engineer role reported in the local preview now has 20 eligible text prompts. Remaining add-on phases:

18. Sourced job and company guidance: implementation and local database migration verified.
19. Voice mock interviews: backend and frontend integration implemented; role prompt inventory and local migration verified. Full signed-in interview flow can be exercised from the running preview.
20. Isolated coding practice: timed exercises and test results using a restricted execution service outside the main API.
21. Goals and reminders: weekly goals, owner-scoped milestones, and opt-in in-app reminders.

Phase 20 is underway: the backend challenge catalog and timed-session API are implemented and locally migrated. Submission execution and frontend work remain pending; code must go only to a configured isolated runner and stays disabled until its security, cost, and privacy settings are established. Phase 21 backend work is now underway: owner-scoped weekly question goals, activity-derived milestones, opt-in in-app reminders, time-zone and quiet-hour preferences. Lovable UI work follows backend completion.
