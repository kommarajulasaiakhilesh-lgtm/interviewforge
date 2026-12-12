# Project progress and working agreement

## Current state — 2026-12-12

- Phase 21 backend endpoints and V23 migration are implemented. Latest `mvn test` (2026-12-12): 52 tests run, 39 passed, 0 failed, 0 errored, and 13 PostgreSQL integration tests skipped. `IT_DB_URL` is unset and local PostgreSQL returned no response on port 5432, so integration tests did not connect. No health check was run during this verification.
- Docker-free PostgreSQL integration coverage includes registration/login, reminders/goals, account export/deletion, registry completeness, bookmarks, reports, admin review, and applications. These tests use the `postgres-test` profile with a dedicated database configured through `IT_DB_URL`, `IT_DB_USERNAME`, and `IT_DB_PASSWORD`; see the README.
- Phase 21 live closeout remains pending: with PostgreSQL available, apply/check Flyway through V23, confirm Hibernate schema validation, and run the authenticated goal/reminder flow. Do not describe the live check as passed until those steps run.
- Phase 20 remains partial: challenge catalog and timed sessions exist; isolated submissions/results are deferred. Phase 21's Lovable UI is also pending, consistent with the backend-first plan.
- Phase 22 is in progress. Login/register throttling and the account export/password-confirmed deletion endpoints are implemented. Session cleanup, password change, trusted admin bootstrap, and the live PostgreSQL verification of export/deletion remain.
- Phase 22 item 1 (throttling) is pushed as `648a40d`. Export/deletion API and registry are implemented in this work, but the gated PostgreSQL completeness and cascade checks remain unverified. Session cleanup, password change, and trusted admin bootstrap are not implemented.
- Phase 23 backend items are implemented and pushed; live PostgreSQL integration verification remains pending.
- Phase 24 backend items are implemented and being pushed item-by-item; live PostgreSQL integration verification remains pending.
- Later phases queued: Phase 25 admin bulk question import and aggregate content analytics; Phases 26a/26b STAR coverage/interviewer shortlists and case trade-off journals/constraint drills; Phase 27 original security-role content; Phase 28 owner-scoped progress summary.
- Keep the unrelated untracked files named “Copy” untouched. Commit and push only intentional project files after verification.

## Product and ownership

- InterviewForge is an adaptive interview preparation platform.
- This repository contains the Java backend and the Lovable-synced frontend under `frontend/`.
- Keep the API-first separation: the frontend calls documented `/api/v1` endpoints and never accesses persistence entities directly.

## Development setup

- Develop in this repository at `C:\Users\vysh1\OneDrive\ドキュメント\ChatGPT\ipa 2`.
- Use Java 21-compatible Spring Boot, Maven, PostgreSQL, Spring Data JPA, and Flyway.
- Docker is not supported on the user's system; use locally installed PostgreSQL.
- Keep credentials in the ignored `.env` file. Never commit it.

## Delivery agreement

- Work in the phases listed in `PLANS.md`.
- Commit and push each completed phase to `https://github.com/kommarajulasaiakhilesh-lgtm/interviewforge.git` on `main`.
- The user builds the frontend in Lovable; commits pushed to the connected GitHub branch sync to Lovable.

## Completed phases

- Phase 1: backend foundation, PostgreSQL configuration, Flyway, health endpoint, CORS, and API documentation. Commit `a4fb93e`.
- Phase 2: student registration, login/logout, opaque bearer sessions, profile management, and authorization. Commit `33bd270`.
- Phase 3: topic/tag catalog, searchable question bank, admin management, student-safe reads, migration, and integration docs. Commit `fb37c40`, pushed to `main`.
- Phase 4: practice session creation, answer submission, MCQ scoring, TEXT response capture, answer review, owner-only history, migration, and API docs. Completed in this phase delivery.
- Phase 5: overall accuracy, per-topic ratings with minimum-sample thresholds, and paginated attempt summaries. Completed and documented in this phase delivery.
- Phase 6: company and role catalogs, skill/topic relevance mappings, curated preparation sets, admin publishing, student-safe reads, migration, and API documentation. Completed in this phase delivery.
- Phase 7: authenticated role readiness assessments with explainable weighted scores, sample coverage, and a prioritized rule-based study plan. Completed in this phase delivery.
- Phase 8: role-specific mock interview sessions, answer capture, self-ratings, and per-skill completion/results. Completed in this phase delivery.
- Phase 9: security headers and route review, sanitized health probes/build info, production configuration, Java JAR deployment guidance, and GitHub Actions packaging workflow. Completed in this phase delivery.
- Phase 10: provenance-aware question content, per-option coaching, theory and workplace examples, misconception labels, interview scenarios and stages, confidence capture, spaced review, learning insights, learner goals, and mock-interview rubrics/follow-ups. API contracts and migrations V8–V10 are documented.
- Phase 10 was committed and pushed to `main` as `16720f3` (`feat: add adaptive interview coaching loop`). Java source compilation and frontend TypeScript checking passed. The runnable JAR packaging attempt was blocked because Windows denied Maven's rename of the existing JAR under `target`; backend startup and the V8–V10 Flyway application were not verified. The user asked to pause and continue later.
- Phase 11: role/topic-linked branching workplace cases with admin graph authoring, strict graph validation, evolving decision paths, post-choice feedback for every option, trade-off/misconception explanations, outcome lessons, rubric points, owner-only history, and session graph snapshots. Flyway migration V11 and Lovable API types/endpoints are documented.
- Phase 11 frontend integration: signed-in learners can browse published cases, start and resume sessions, submit branching choices, review selected and alternative-option coaching, inspect outcomes, and open recent case history.
- Phase 12: dashboard role selection uses alphabetically sorted roles and persists the chosen target role to the learner profile; Companies role cards can set a target role; Practice includes quick MCQ sessions for core concepts and shows per-option explanations, theory, examples, and misconceptions. Migration V12 seeds seven core topics, 21 original MCQs, and eight generic role tracks with skill mappings.
- Phase 13: authenticated job-requirement evidence map connects the learner's saved job description to active role skills, topics, MCQ availability, and their own practice history. Role details can save the JD and start topic practice from matches. Matching is transparent and deterministic; there is no new schema or external AI dependency.
- Phase 14: private owner-scoped STAR story bank for work, project, education, volunteer, or other experiences, with optional mapped competencies and reflection. Flyway V13 creates the story and competency-link tables. Commit `9826935` is pushed to `main`.

## Current status

- The Lovable frontend was pushed under `frontend/` in commit `af36cb3` and fast-forwarded into the local checkout. Its API client uses the backend's documented `/api/v1` endpoints.
- Local integration is configured with ignored `frontend/.env` pointing to `http://localhost:8080`; backend CORS allows `http://localhost:5173`.
- Frontend verification: TypeScript check passed, production build passed, and the existing routing test passed. Local HTTP smoke check returned frontend `200`, backend readiness `UP`, and CORS preflight `200`.
- The frontend, backend, and PostgreSQL were stopped at the user's request on 2026-10-09. Start them manually when the user wants to preview locally.
- Phase 11 frontend calls use the existing authenticated API client, which attaches the current bearer token and handles unauthorized responses consistently with the rest of the app.
- Phase 11 Java compilation and Phase 12 frontend TypeScript checking passed; ESLint passed on the new shared frontend components. Maven packaged the backend with tests skipped. Local Flyway V12 applied successfully and seeded 7 topics, 21 published MCQs, and 8 generic roles. The backend health endpoint was `UP`, and the dashboard route returned HTTP 200. The production frontend build had previously hit `EPERM` clearing the OneDrive-synced `frontend/.output`; the current Phase 13 production build passed.
- Phase 13 verification: `mvn test` passed (2 focused matcher tests), frontend `npm run build` passed, frontend `tsc --noEmit` passed, and `git diff --check` passed. The endpoint and matching privacy/limits are documented. No database migration is required.
- Phase 14 verification: `mvn test` passed (4 backend tests total), frontend `npm test` passed (2 routing tests), frontend `npm run build` passed, frontend `tsc --noEmit` passed, and `git diff --check` passed. PostgreSQL remained stopped, so Flyway V13 has not yet been applied to the local database.
- Phase 9 does not provision cloud resources or perform a deployment; choose a host and complete the listed launch controls when deployment is planned.
- Voice interview assistant remains a later feature discussion.

## Phase 11 product direction (backend and frontend wired)

The user wants InterviewForge to feel distinct from Google Interview Warmup and Yoodli, with a focus on teaching job-related reasoning rather than centering speech analytics. Phase 11 implements **Branching Workplace Cases**. A learner chooses an action in a realistic case, receives new facts or constraints, makes a follow-up decision, and reviews trade-offs, misconception-specific feedback, all-option explanations, and an outcome lesson.

Related candidate features to consider for future phases:

- Explain why each wrong choice seemed plausible, identify its misconception, and show when that choice could be appropriate.
- Constraint-change drills that vary scale, cost, security, team size, or time limits to test transfer beyond memorized answers.
- A traceable job-requirement evidence map connecting job-description requirements to skills, questions, and demonstrated readiness (implemented in Phase 13).
- A private personal-experience bank mapping project/work/school examples to competencies and STAR structure (implemented in Phase 14).
- A decision trade-off journal that captures the learner's assumptions, priorities, and evidence that would change their decision.
- Source trust/freshness labels, with clear separation between official, original/editorial, and community-reported questions.
- Two-way interview preparation for questions the candidate should ask about success measures, team challenges, and early role expectations.

Keep the agreed API-first Java backend and separate Lovable frontend. The first case release uses authored, rule-based paths and does not require paid AI. Phases 13 and 14 implement the job-requirement evidence map and private personal-experience bank. Voice AI remains deferred.

## Phase 13 complete — Job-requirement evidence map

- Added an authenticated endpoint at `GET /api/v1/users/me/preparation/evidence-map` that uses the learner's saved job description and target role.
- The deterministic matcher extracts short requirement statements and maps curated role skill phrases to active role skills and their topics. Unmatched requirements are returned for manual review.
- Results include published MCQ availability and the requesting learner's topic attempts and accuracy. The JD is not sent to an AI or external service; practice history is not presented as proof of professional experience.
- Added a role-page form to save a JD and show its map, with direct practice actions for mapped topics.
- Added focused matcher tests and API/roadmap documentation. `mvn test`, frontend production build, TypeScript check, and diff whitespace check passed.

## Pause point — 2026-10-26 (resumed 2026-10-27)

- Phase 13 is committed and pushed as `24f6f08` on `main`; the pause-note update is `724d16f`.
- Frontend, backend, and PostgreSQL were stopped at the last pause. They have not been started during the current implementation work.
- Voice interview assistance remains deferred.
- Several unrelated untracked files with `Copy` in their names are present in the workspace. Preserve them and exclude them from project commits unless the user later asks otherwise.

## Phase 14 complete — Personal experience story bank

- Building a private, owner-scoped CRUD experience bank with Situation, Task, Actions, Result, optional reflection, source type, and competency links.
- Adding a signed-in Story bank page with editing, deletion, and reminders not to store confidential employer/customer information.
- Added Flyway V13 and focused service tests for owner isolation. Maven tests, frontend production build, TypeScript check, and diff whitespace check passed. Migration application awaits the next time local PostgreSQL is started.

## Phase 15 — Market-aligned roles and topic coverage

- Selecting market-aligned topics from the World Economic Forum Future of Jobs Report 2025, U.S. Bureau of Labor Statistics 2024–2034 projections, and India-focused LinkedIn/NASSCOM trend reporting: AI/data, cybersecurity, cloud/platform operations, and software quality.
- Adding six technical topics and eighteen original MCQs (three per topic) with answer explanations, theory, examples, and misconception guidance.
- Adding alphabetically sortable role tracks (AI Engineer, Cloud Engineer, Cybersecurity Analyst, Data Analyst, Data Engineer, Data Scientist, DevOps Engineer, Frontend Engineer, Generative AI Engineer, Machine Learning Engineer, MLOps Engineer, Platform Engineer, QA Engineer, Security Engineer, Site Reliability Engineer, Software Engineer) across eight company preparation catalogs.
- Company-role data is preparation guidance only; it does not claim current openings or verified company questions.
- Updated Practice topic priorities, role skill mappings, database/roadmap/phase documentation.
- Build verification: frontend production build and direct TypeScript compiler check passed; Maven Java compilation passed. Packaging could not complete because the Spring Boot Maven plugin failed while renaming the existing JAR during repackaging. The Flyway migration has not yet been applied to PostgreSQL, so a running backend will not show the new catalog until it is restarted after migration packaging.

## Phase 16 — Adaptive practice planning

- Extended the role study plan to select Easy, Medium, or Hard from the learner's topic attempt history and accuracy using a transparent rule.
- Matched recommendations to published MCQs actually available at each difficulty and capped session size to the inventory; the role page shows the rationale.
- The plan offers a harder challenge for one mastered topic when the learner meets the accuracy/sample target.
- No new schema or external AI provider is required. API documentation describes the new response fields and decision rules.
- Added focused advisor tests. `mvn -DskipTests test-compile`, frontend TypeScript check, and production build passed. The tests were compiled but not executed in this turn.

## Phase 17 — Written-answer coaching

- Added deterministic, answer-specific coaching to owner-only mock-interview details, based on word count and explicit action, result, and concrete-detail cues.
- Added literal overlap notes for author-provided rubric lines. The UI calls this possible text overlap, not a criterion score.
- Feedback is derived from the snapshotted rubric and the learner's private answer; there is no separate persistence or external AI request.
- Added focused coach tests. Maven Java/test-source compilation passed with mvn -DskipTests test-compile; frontend TypeScript check and production build passed. Tests were compiled but not executed in this turn.
- Commit 70d8420 is pushed to origin/main.

## Pause point — 2026-10-27

- Phases 16 and 17 are implemented and pushed: adaptive practice planning (aa359fb) and written-answer coaching (70d8420).
- Phase 17 feedback is heuristic writing guidance and literal rubric-term overlap, not semantic grading; answer text stays within the private application and is not sent to an AI provider.
- Phase 17 Java/test-source compilation, frontend TypeScript check, and production build passed. Focused JUnit tests were added and compiled but not executed.
- The local backend JAR repackage has previously failed while renaming the existing JAR. Restart/package verification and local runtime preview remain unresolved; Phase 15 Flyway V14 has not been confirmed on local PostgreSQL.
- Next planned work is Phase 18: sourced job and company guidance with freshness and provenance labels. Phase 19: voice interviews. Phase 20: isolated coding practice. Phase 21: goals and reminders.
- Preserve the unrelated untracked files with “Copy” in their names; do not include them in project commits.

## Phase 18 — Sourced company and job guidance (implementation, 2026-10-30)

- Added company/optional-role guidance records with employer/editorial source type, source label and URL, publication date, last verification date, optional validity date, and soft deactivation.
- Added authenticated company guidance reads and admin CRUD endpoints. Company-role association is checked, source URLs must be HTTP(S), and future or inconsistent dates are rejected.
- Freshness is derived as recently verified (within 90 days), review due (older), or expired (validity date passed). Employer pages are outbound links; no scraped postings or vacancy availability claims are made.
- Flyway V15 seeds official career/search/interview links for Amazon, Google, Infosys, Microsoft, and TCS, verified on 2026-10-30. API and schema docs updated.
- `mvn test` passes all 14 tests, including three focused freshness tests; `git diff --check` passes. Local PostgreSQL/backend remain stopped; V14/V15 application should be checked at next startup.
- Corrected the existing Phase 16 fallback explanation to display difficulty names in title case; this resolved a pre-existing failing assertion.

## Phase 19 — Voice mock interviews (backend underway, 2026-11-10)

- Extended mock interviews with optional `VOICE` mode while keeping omitted mode compatible with existing typed sessions.
- API accepts reviewed transcript text only. Every saved voice answer and follow-up requires explicit transcript consent and records its timestamp. Audio is never accepted or stored; the privacy endpoint explains browser speech-processing limits and typed fallback.
- Added owner-scoped follow-up answer and whole-session deletion endpoints. Existing authored follow-up prompts and deterministic written coaching are reused.
- Added Flyway V16 for mode, enforced no-audio storage, transcript-consent timestamps, and follow-up text. Focused consent tests and API/database docs were added.
- `mvn test` passes all 16 tests, including two focused transcript-consent tests. Local migration/runtime and preview remain pending because Windows denied access to start the installed PostgreSQL service and its protected data directory.
- Preserve unrelated untracked `Copy` files and keep Lovable frontend code unchanged until the backend phases are complete.

## Phase 18 — Sourced company and job guidance (implementation underway, 2026-10-30)

- Added company/optional-role guidance records with employer/editorial source type, source label and URL, publication date, last verification date, optional validity date, and soft deactivation.
- Added authenticated company guidance reads and admin CRUD endpoints. Company-role association is checked, source URLs must be HTTP(S), and future or inconsistent dates are rejected.
- Freshness is derived as recently verified (within 90 days), review due (older), or expired (validity date passed). Employer pages are outbound links; no scraped postings or vacancy availability claims are made.
- Flyway V15 seeds official career/search/interview links for Amazon, Google, Infosys, Microsoft, and TCS, checked on 2026-10-30. API and schema docs updated.
- Verification and delivery remain pending: focused JUnit tests, Maven build, git review, commit/push. Local PostgreSQL/backend remain stopped; V14/V15 application should be checked at next startup.

## Phase 18 gap and Phase 19 frontend integration — 2026-12-10

- Phase 18 gap closed: saved preparation goals now retain the job posting URL and the date it was retrieved. Both values must be supplied together; only HTTP(S) URLs and non-future dates are accepted. Changing target roles clears the previous source. The evidence map returns this provenance, and the role page can save a source link and displays freshness context without claiming a live vacancy.
- Added Flyway V17 and four focused validation/role-change tests. `mvn test` passes all 20 tests; frontend TypeScript check passes.
- Phase 19 frontend integration: role pages offer text or voice interview mode; voice uses browser speech recognition when available with editable transcript and typed fallback. Users explicitly consent before a reviewed transcript is submitted. Browser speech synthesis can read prompts aloud. Follow-up prompts can be answered, privacy policy is displayed, and users can delete a session and its saved transcripts.
- Voice audio is not uploaded or stored. The browser's speech recognition provider may process microphone input according to browser/provider behavior; InterviewForge backend receives only the reviewed transcript. No external AI scoring was added.
- Runtime verification: Flyway V14–V17 applied successfully to the local PostgreSQL 18.6 database; Hibernate schema validation passed; `/actuator/health` returned `UP`; frontend `/register` returned HTTP 200 at `http://127.0.0.1:5173/register`. The voice privacy endpoint requires authentication, so the full interview screen still needs an interactive signed-in check. No production hosting provider has been configured.
- Fixed Spring constructor selection in `CompanyGuidanceService` after the runtime startup check exposed that its test-clock overload prevented automatic constructor injection. `mvn test` passes all 20 tests after the fix.

## Phase 19 interview prompt pool fix — 2026-12-10

- The AI Engineer role shown in the local preview had 12 published MCQs across its mapped topics but zero published `TEXT` prompts. The interview service correctly filters for `TEXT`, so every requested question was unavailable.
- Added Flyway V18 with five original interview prompts per active topic, including criteria and author-provided follow-ups. This supplies at least five prompts to each role mapped to any active topic.
- Applied V18 locally and verified the selected AI Engineer role now has 20 published text prompts. The backend remains healthy and the frontend preview remains running on port 5173. `mvn test` passes all 20 tests.

## Phase 20 — Isolated coding practice foundation (2026-12-10)

- Added the API-first backend foundation for coding challenges: an original seed catalog, sample and hidden test cases, authenticated problem reads, owner-scoped timed sessions, and server-calculated expiration.
- Hidden test cases are omitted from problem responses. The initial increment does not accept or execute submitted code; all execution remains deferred until an isolated runner is configured and explicitly enabled.
- Next work: add runner settings outside source code, consent and request bounds, asynchronous sandbox submission/result polling, persisted result summaries, and the Lovable UI after backend completion.
- `mvn test` passes all 23 tests, including three timed-session tests. Flyway V19–V22 applied locally; Hibernate validates the new schema; seeded catalog query shows three challenges with two sample and one hidden case each; local API health is `UP` and frontend dashboard returns HTTP 200. V20 corrects a Two Sum sample expected-output typo; V21–V22 ensure all multiline sample/hidden inputs and expected output contain actual line breaks.
- Phase 20 remains in progress until a restricted runner adapter, submission/result APIs, hidden-test execution, and frontend integration are added.

## Phase 21 — Weekly goals and in-app reminders (backend implemented; live closeout pending, 2026-12-11)

- Added per-user weekly question targets based on actual answered practice questions and mock-interview answers. The reporting week is Monday–Sunday in the user's configured IANA time zone, with 25%, 50%, 75%, and 100% milestones.
- Added opt-in in-app reminders for weekly goal nudges/completion and saved interview dates; preferences include time zone, optional quiet hours, reminder kinds, and lead time. Reminder feed is owner-scoped, deduplicated, and supports marking reminders read. No push/email/SMS provider is used.
- Flyway V23 adds goal, preference, and reminder tables. Focused unit tests cover milestone rounding and quiet-hour handling. The latest `mvn test` run passes all 27 unit tests; three Docker-free PostgreSQL integration tests compile but were skipped because `IT_DB_URL` is unset. Fixed servlet auto-registration of the bearer filter and PostgreSQL timestamp parameter binding in the weekly activity query. The earlier local run applied V23 and passed Hibernate schema validation; this resumed verification could not reconnect because the PostgreSQL service is currently unavailable from this shell. Frontend remains for Lovable after backend completion.
## Phase 23 start — export/deletion prerequisite

- Added an owner-data registry covering current direct account-owned tables, export queries for owned records and child rows, and an explicit exclusion for credential/session material. Added `GET /api/v1/users/me/export` and password-confirmed hard deletion at `DELETE /api/v1/users/me`.
- Added a static registry test and PostgreSQL integration coverage for schema-to-registry equality, export owner/secret isolation, and account-delete cascades that preserve another account. These database checks require `IT_DB_*`; no live database verification has been performed in this environment.
- This foundation still needs to pass its PostgreSQL integration checks before Phase 22's deletion/export acceptance item can be marked complete. Every new Phase 23 table is registered in its implementation commit.

## Phase 23 item 1 — bookmark lists (implementation complete; live PostgreSQL check pending)

- Added owner-scoped named lists with create/list/rename/delete, add/remove published question, and private-note edit/read endpoints. List creation is serialized by locking the account row to enforce the 20-list limit; list and note names/lengths are validated. A list/question uniqueness constraint returns `409` on duplicates, while missing or unpublished/archived questions are not exposed.
- Flyway V24 adds `bookmark_lists` and `bookmarked_questions` with owner cascades, composite owner consistency, uniqueness, and indexes. Both tables are registered in the account JSON export/deletion registry.
- Updated API, database, and roadmap/progress documentation. `mvn test`: 46 tests, 38 passed, 0 failed, 0 errored, 8 PostgreSQL integration tests skipped because `IT_DB_URL` is unset. V24 and the owner isolation/cascade behavior have not been checked against a live PostgreSQL instance.

## Phase 23 item 2 — question reports (implementation complete; live PostgreSQL check pending)

- Learners can report active published questions as WRONG, UNCLEAR, OUTDATED, or OTHER with a required reason; they can page through and read only their own reports. A duplicate open report for the same question returns `409`; unpublished, archived, or inactive-topic questions return `404`.
- Flyway V25 adds the report table, database check constraints, one-open-report partial unique index, owner/question cascades, reviewer anonymization on reviewer deletion, and queue/history indexes. Reports and learner-written reasons are registered for export/deletion; export omits the reviewer account ID.
- Updated API/database/roadmap documentation. `mvn test`: 47 tests, 38 passed, 0 failed, 0 errored, 9 PostgreSQL integration tests skipped because `IT_DB_URL` is unset. V25, ownership isolation, and duplicate enforcement remain unverified against live PostgreSQL.

## Phase 23 item 3 — admin report review queue (implementation complete; live PostgreSQL check pending)

- Added admin-only paginated report queue with status/reason filters and stable ordering. Admins can resolve or dismiss an OPEN report with a required note; a repeated or invalid transition returns `409`. Unpublishing is an explicit request flag and affects only the reported question.
- Added PostgreSQL integration coverage for student denial, filters, owner history, resolve/dismiss, transition rejection, and explicit unpublish behavior. API/database/progress docs describe the queue and privacy boundaries.
- `mvn test`: 48 tests run, 38 passed, 0 failed, 0 errored, 10 PostgreSQL integration tests skipped because `IT_DB_URL` is unset. V25 and the queue transitions have not been exercised against live PostgreSQL.

## Phase 24 item 1 — applications (implementation complete; live PostgreSQL check pending)

- Added owner-scoped application create/list/read/update/delete endpoints with free-text company and role, optional active catalog links, stage, dates, notes, outcome, and paired posting source metadata. Source URLs are checked as HTTP(S), retrieval dates cannot be in the future, and response freshness is derived after 30 days without claiming the vacancy is open. Stage changes are reserved for the next history/transition item.
- Flyway V26 adds `job_applications` with owner cascade, optional catalog references, stage/date/source constraints, and owner indexes. The table is registered in the Phase 22 data export/deletion inventory.
- Updated API/database/progress documentation. `mvn test`: 49 tests run, 38 passed, 0 failed, 0 errored, 11 PostgreSQL integration tests skipped because `IT_DB_URL` is unset. V26 and application ownership/source rules are not verified against live PostgreSQL.

## Phase 24 item 2 — stage history and transitions (implementation complete; live PostgreSQL check pending)

- Added an initial history event for each application, owner-scoped immutable history reads, and a transactional stage-change endpoint. The documented policy permits forward progression/skipped rounds and terminal rejection/withdrawal only; backward, repeated, and post-terminal transitions return `409`.
- Flyway V27 adds the history table, composite owner/application cascade, indexes, and initial history backfill for applications created under V26. Stage history is included in account export/deletion coverage.
- `mvn test`: 50 tests run, 39 passed, 0 failed, 0 errored, 11 PostgreSQL integration tests skipped. The pure stage-policy unit test passed; migration/backfill/history ownership remains unverified against PostgreSQL.

## Phase 24 item 3 — interview logs (implementation complete; live PostgreSQL check pending)

- Added owner-only interview log create/list/read/update/delete endpoints per application. Logs store the interview timestamp, round type, self-reflection, and up to 30 asked-question text snapshots; each can optionally link to a currently published bank question.
- Flyway V28 adds interview and ordered asked-question tables with application/owner cascades and `ON DELETE SET NULL` for deleted catalog-question links. Both tables are registered for export and deletion.
- `mvn test`: 51 tests run, 39 passed, 0 failed, 0 errored, 12 PostgreSQL integration tests skipped. Log privacy, export, and migration checks remain unverified against live PostgreSQL.

## Phase 24 item 4 — application interview reminders (implementation complete; live PostgreSQL check pending)

- Application `interviewOn` dates now reconcile with Phase 21 in-app reminder preferences, quiet hours, time zone, and lead days. Reminder creation is idempotent, app/profile reminders for the same date suppress duplication, and date changes, cancellation, terminal application stages, preference disablement, and application deletion remove/update stale application reminders.
- Flyway V29 extends `in_app_reminders` with application/date linkage, matching-owner cascade, the new reminder kind, and deduplication indexes. The existing in-app reminder data export includes these columns; no separate reminder table was added.
- `mvn test`: 52 tests run, 39 passed, 0 failed, 0 errored, 13 PostgreSQL integration tests skipped. Reminder lifecycle behavior and V29 remain unverified against live PostgreSQL.
