# Roadmap

This roadmap reflects the current repository state. “Implemented” describes backend code, not production deployment. Lovable UI work is tracked separately where noted.

| Phase | Scope | Current status |
|---|---|---|
| 1–8 | API foundation, accounts, question bank, practice, progress, company/role catalog, readiness planning, written mock interviews | Implemented |
| 9 | Production security review, deployment, and monitoring | Deployment guidance exists; production deployment and full review remain open |
| 10 | Explainable learning: source provenance, MCQ teaching, confidence calibration, spaced review, and mock-interview rubrics | Implemented across the learning features |
| 11 | Branching workplace cases with trade-off feedback and transfer practice | Implemented |
| 12 | Target-role selection and core topic practice content | Implemented |
| 13 | Job requirement evidence map and source-posting provenance | Implemented |
| 14 | Private STAR story bank mapped to competencies | Implemented |
| 15 | Expanded market-aligned role and topic catalog | Implemented; content can continue to grow |
| 16 | Adaptive practice planning | Implemented |
| 17 | Written-answer coaching | Implemented; heuristic feedback, not semantic grading |
| 18 | Sourced company and job guidance with freshness context | Implemented; local runtime should be rechecked with PostgreSQL |
| 19 | Voice mock interviews | Backend and frontend flows implemented; speech recognition runs in the browser and only consented transcript text is sent to the API |
| 20 | Coding practice | Challenge catalog and timed sessions implemented. Submission, isolated execution, and results are not implemented; deferred until a safe external runner is selected |
| 21 | Weekly goals and in-app reminders | Backend implemented. Focused unit tests pass and PostgreSQL integration tests are added. Fresh live migration/schema/API verification is pending PostgreSQL availability; Lovable UI is pending |
| 22 | Account security and data lifecycle | In progress: login/register throttling and export/password-confirmed deletion implemented; session cleanup, password change, admin bootstrap, and live PostgreSQL checks remain. Detailed checklist in `PLANS.md` |
| 23 | Learner study tools | Implemented in backend code: bookmark lists, learner question reports, and admin review queue. Live PostgreSQL verification remains pending. |
| 24 | Interview and application tracker | In progress: owner-scoped application CRUD and append-only stage history/transitions are implemented in code. Interview logs and deduplicated Phase 21 reminders remain; PostgreSQL verification is pending. |
| 25 | Admin content tooling | Planned: validated bulk question imports and privacy-preserving aggregated content analytics |
| 26a | STAR coverage and interviewer questions | Planned: owner-scoped story coverage map, curated questions, and personal shortlists |
| 26b | Trade-off journal and constraint drills | Planned: private case reflections and authored constraint variations |
| 27 | Security-focused tracks | Planned: original SOC triage, AppSec, and IAM question/case content |
| 28 | Progress summary | Planned: owner-only read-only summary of existing readiness, practice, goals, and application data |

## Phase 21 closeout checklist

- [x] Add tests for auth, owner isolation, and reminder endpoints against PostgreSQL without Docker.
- [x] Document the separate PostgreSQL test profile and update this roadmap, the README, and progress notes.
- [ ] Start PostgreSQL and run the three integration tests, then verify Flyway migrations, Hibernate schema validation, and the authenticated goals/reminders smoke flow end to end.
- [x] Commit and push the documentation and integration-test implementation increment.
- [ ] Push any follow-up fixes after the live database verification.

The integration tests use `IT_DB_URL`, `IT_DB_USERNAME`, and `IT_DB_PASSWORD` and should target a dedicated test database. See the README for the command. Phase 22 is now in progress; the live Phase 21 closeout remains pending and must still be verified when PostgreSQL is available.
