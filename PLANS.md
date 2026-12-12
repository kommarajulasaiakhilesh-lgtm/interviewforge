# Delivery plan

Build one reviewable vertical slice at a time. Each phase should define its API contract, data migration, implementation, and focused verification before moving on.

1. Foundation: Spring Boot API, PostgreSQL, Flyway, configuration, health endpoint, conventions.
2. Accounts: registration, login/logout, roles, profile, authorization.
3. Question bank: topics, tags, questions, filters, admin management.
4. Practice: session creation, answers, scoring, history.
5. Progress: accuracy, topic strengths and weaknesses, attempt history.
6. Company preparation: companies, roles, skills, topic mappings and curated sets.
7. Readiness and study planning: explainable scores and rule-based plans.
8. Mock interviews: sessions, answers and skill-area results.
9. Production polish: security review, deployment, monitoring and integration fixes.

Phases 16–21 extend the stable core with adaptive practice, written-answer coaching, sourced job/company guidance, voice interviews, isolated coding exercises, and learner reminders. Keep external-provider usage optional, disclose data sent to providers, and never execute user code inside the main API process.

## Phase 18 acceptance checklist

- Each company can expose employer-authored career/search/interview guidance through attributable outbound links; optionally associate a resource with one of that company's roles.
- Each resource records source type/label and publication, last-verified, and optional validity dates. Reads derive recently-verified, review-due, or expired state.
- Admins can create, update, list, and soft-deactivate guidance. Invalid URLs, dates, and cross-company role references are rejected.
- Seed only official source destinations; do not scrape or claim live job availability, and keep editorial InterviewForge content distinctly labeled.
- Document endpoints, migration, freshness thresholds, and limitations. Add focused tests for freshness rules.

## Phase 1 acceptance checklist

- Maven project uses the agreed Java/Spring stack.
- Local PostgreSQL is configured through environment variables (Docker is not required).
- Flyway owns schema changes; Hibernate validates rather than creates schema.
- Health endpoint is exposed with details hidden.
- CORS is configurable for the separate Lovable UI.
- README and architecture/API docs explain how to run and integrate the service.

## Phase 2 acceptance checklist

- Registration normalizes email, validates input, hashes passwords, and always assigns STUDENT.
- Login returns a random opaque bearer token; only its SHA-256 digest is stored in PostgreSQL.
- Authenticated API requests require a valid, unexpired, unrevoked token.
- Logout revokes the caller's current token; replay is rejected.
- A student can read and update only their own profile.
- ADMIN is represented as a role and is never self-selected during public registration.
- Authentication and validation errors avoid exposing credentials or internal details.
- Document request/response shapes for the later Lovable integration.

## Phase 3 acceptance checklist

- Admins can create and update topics and tags, and deactivate them without breaking existing references.
- Admins can create, view, update, publish, unpublish, and archive questions.
- Question types are validated and MCQ options/correct answers are persisted with database constraints.
- Authenticated users can browse only published questions under active topics with topic, tag, difficulty, search, and pagination filters.
- Student-facing question responses never include the answer key or explanation.
- API and schema changes are documented for Lovable integration.

## Phase 4 acceptance checklist

- A user can start a 1–20 question session with optional topic and difficulty filters.
- Sessions snapshot published prompts and answer keys so later edits do not change history.
- Users can submit one answer per session question; MCQs are auto-graded and TEXT answers are saved without auto-grading.
- Answer feedback reveals the answer and explanation only after submission; sessions and history are owner-only.
- Completed MCQ sessions persist a score and all sessions appear in the user's paginated history.
- API and schema changes are documented for Lovable integration.

## Phase 5 acceptance checklist

- Authenticated users can read their own overall completed/in-progress session counts and MCQ accuracy.
- Per-topic answered/correct totals and accuracy use stable topic attribution from practice attempts.
- Topic ratings have explainable thresholds and require a minimum sample size.
- Users can page through their own attempt summaries; no user's metrics can include another user's attempts.
- Free-text attempts are excluded from MCQ accuracy until manual grading exists.

## Phase 6 acceptance checklist

- Admins can manage companies, company roles, and skills with reversible deactivation.
- Admins can replace role-to-skill and skill-to-topic mappings with validated 1–5 weights.
- Admins can curate, publish, update, and archive role preparation sets using published questions.
- Authenticated users can browse active companies/roles and published sets with student-safe question responses.
- API and data model are documented for later frontend integration.

## Phase 7 acceptance checklist

- Authenticated users can calculate readiness for an active role using only their own graded MCQ history.
- Readiness combines active role-skill importance and skill-topic relevance weights; unattempted topics score zero and the response exposes data coverage.
- Per-skill and per-topic results show their weights, answer counts, accuracy, and sample reliability.
- Users receive a prioritized rule-based plan for unattempted, under-sampled, or below-target topics with reasons and estimated practice effort.
- API formulas, thresholds, and response fields are documented; no new persistence is needed.

## Phase 8 acceptance checklist

- Authenticated users can start a role-specific mock interview with 1–20 published TEXT questions drawn from active mapped topics.
- Prompts and role/skill attribution are snapshotted; questions and answers belong only to the session owner.
- Users submit one written answer and a 1–5 self-rating per prompt; sessions complete after all answers are submitted.
- Session detail/history report completion and per-skill weighted self-ratings without claiming automated answer grading.
- Flyway migration and API contract are documented for the later web frontend.

## Phase 9 acceptance checklist

- Runtime exposes safe liveness/readiness health probes and build metadata without secrets or component details.
- Production profile requires explicit database and frontend-origin configuration; proxy HTTPS headers and graceful shutdown are configured.
- Security response headers and route access rules are reviewed and documented, including operational controls still required at the hosting edge.
- A CI workflow packages the Java 21 backend on pushes and pull requests.
- Deployment and operational guidance covers managed PostgreSQL, migrations, HTTPS, backups, monitoring, and Lovable CORS configuration without requiring Docker.

## Phase 10 acceptance checklist

- Question authors can provide per-option explanations, theory, workplace examples, misconception labels, scenario context, interview stage, source provenance, and verification dates.
- Student-facing prompts expose provenance/context while answer keys and teaching content remain hidden until answer submission.
- Practice captures optional confidence, returns detailed learning feedback, and schedules missed or low-confidence MCQs for review.
- Users can start sessions from due review items and inspect confidence calibration and recurring misconception insights.
- Users can save their target role, interview date, weekly study time, and private job description; the existing readiness and study plan APIs support that target role.
- Mock interview questions can include a curated evaluation rubric and follow-up prompt, revealed only after the answer; the API clearly states these are not automatic AI grading.
- Flyway migrations, API contract, privacy behavior, and frontend integration types/endpoints are documented for Lovable.

## Phase 11 acceptance checklist

- Admins can author, replace, publish, unpublish, and archive role/topic-specific workplace case graphs with provenance.
- Graph validation requires exactly one initial step, 2–6 choices at each decision step, valid references, full reachability, no cycles, and terminal outcome steps with lessons.
- Learners see only the current situation and choices before answering; after choosing they see feedback for each option, trade-offs, misconceptions, and the next situation on their chosen branch.
- Sessions snapshot the full graph and keep owner-only decision history even if the source case is edited or archived later.
- Rule-based rubric points distinguish strong, viable, and risky choices without claiming to predict hiring outcomes.
- Flyway schema, API examples, validation behavior, and typed frontend endpoints are documented for Lovable.

## Phase 12 acceptance checklist

- Learners can select a target role from alphabetically sorted active roles on the dashboard; the selection persists through the preparation-goal API.
- The Companies role list allows learners to set a role as their target role without making an admin-only catalog change.
- Practice highlights common interview concepts and starts MCQ sessions from published questions for the selected topic.
- MCQ review presents option-level explanations, theory notes, workplace examples, and misconception guidance when available.
- Flyway provides an original starter question bank and clearly labeled generic role tracks for a new local installation.

## Phase 13 acceptance checklist

- Authenticated learners can map their saved job description against their selected target role without sending it to an external service.
- Requirement statements map transparently to active role skills and topics; unmatched statements remain visible for manual review.
- Each match shows role importance, published practice-question availability, and only the learner's own MCQ history.
- The role page lets learners save a job description, review the map, and start practice directly for mapped topics.
- The API documents deterministic phrase matching and clearly distinguishes practice activity from professional experience evidence.
- Focused tests cover requirement extraction and phrase matching; frontend and backend verification instructions are documented.

## Phase 14 acceptance checklist

- A learner can create, list, read, edit, and delete private experience stories, with every read/write scoped to the authenticated owner.
- Each story records experience type, optional context, Situation, Task, Actions, Result, and optional reflection.
- Learners can map a story to up to ten active competencies; IDs are validated and duplicate competency links are rejected.
- The UI provides a STAR editor, a private story list, edit/delete controls, and clear guidance to omit confidential information.
- Flyway owns the story and competency-link schema; API and privacy behavior are documented.
- Focused tests cover owner isolation; Maven tests, frontend build, and TypeScript checking pass.

## Phase 15 acceptance checklist

- Active practice topics include AI/ML, generative AI applications, data engineering, cloud/platform engineering, cybersecurity, and quality engineering.
- Each added topic has at least three original MCQs with correct-answer explanations, theory notes, workplace examples, and misconception guidance.
- Expanded role tracks are alphabetically listed and mapped to role-relevant skills; company association is labeled as preparation content, not a live job listing or official question bank.
- Flyway owns repeatable seeded catalog content; API response contracts remain unchanged.

## Phase 16 acceptance checklist — Adaptive practice planning

- The role study plan recommends a question difficulty from the learner's topic attempt count and accuracy using an explainable rule.
- Recommendations use the actual published MCQ inventory, fall back to an available difficulty when needed, and never request more questions than exist.
- When all mapped topics meet the target with a reliable sample, the plan offers one higher-difficulty challenge when content exists.
- The frontend displays the difficulty and rationale and starts a matching session; no content or history is shared with an AI provider.
- Focused advisor tests cover beginner, struggling, advancing, fallback, and empty-content cases. API behavior is documented.

## Phase 17 acceptance checklist — Written-answer coaching

- A learner receives structured rubric feedback on a written mock answer, including evidence, completeness, clarity, and actionable next steps.
- Feedback distinguishes rubric evidence from inferred suggestions and does not claim to predict hiring outcomes.
- Any external model integration is optional, uses server-side secret configuration, discloses what answer data is sent, and has a no-provider fallback.
- Owner-only answers and feedback remain private; response limits and abuse controls are documented.

## Phase 18 acceptance checklist — Sourced job and company guidance

- Learners can attach a specific job posting link or enter its requirements; the source URL and retrieval date are retained with their selected target role.
- Company role tracks, employer-authored hiring guidance, and InterviewForge original questions have distinct provenance labels.
- Stale or inaccessible data is visibly marked; the product does not imply an open vacancy or employer endorsement without evidence.
- Provider/API terms, refresh policy, attribution, and user privacy behavior are documented.

The authenticated preparation-goal API owns this private source metadata. No page scraping or vacancy-status claims are made.

## Phase 19 acceptance checklist — Voice mock interviews

- Learners can conduct a spoken interview with a text fallback and review their transcript before saving or sharing it with any provider.
- The interviewer asks role-relevant questions and follow-ups; transcript, recording, retention, and deletion behavior are explicit.
- Browser speech capability and external AI provider availability are handled gracefully; no audio is retained by default without consent.
- Voice feedback is clearly a coaching aid, not an employment prediction.

## Phase 20 acceptance checklist — Isolated coding practice

- Learners solve timed role/topic coding prompts with examples, hidden tests, and explanatory review.
- Submitted code runs only in a dedicated, restricted execution environment isolated from the main API and database credentials.
- Time, memory, network, filesystem, concurrency, and retention limits are enforced and documented before enabling execution.
- A non-execution editor/review mode remains available when the runner is unavailable.

The first Phase 20 increment is the Flyway-backed exercise catalog and owner-scoped timed-session API. Source-code submissions and runner integration are not enabled in this increment.

## Phase 21 acceptance checklist — Goals and reminders

- Learners can set a weekly practice goal and optional interview-date reminders, control notification preferences, and disable reminders.
- Progress milestones are calculated from owner-scoped history and explain their criteria.
- In-app reminders work without a paid email/SMS provider; external delivery is an optional later integration.
- Time zone, quiet-hour, deletion, and notification privacy behavior are documented.

## Phase 22 acceptance checklist — Account security and data lifecycle (in progress)

Planning defaults in this checklist follow the user's recommendations. Implement one security item at a time, run `mvn test`, update relevant docs/progress, and push reviewable increments to `main`.

- [x] **Application-level login and registration throttling**
  - API contract: Keep `POST /api/v1/auth/login` and `POST /api/v1/auth/register`. Limit failed login attempts to 5 per 15 minutes per normalized email and 20 per 15 minutes per client IP; limit registration to 5 per hour per IP. Return `429 Too Many Requests`, a generic message, and `Retry-After` when limited. Login errors never reveal whether the email exists. Wrong-current-password attempts from password changes count against login throttling and return a generic error.
  - Client IP: Use the socket's remote address by default. Honor forwarded client-IP headers only when the immediate proxy's exact IP is explicitly listed in `APP_SECURITY_TRUSTED_PROXY_IPS`; reject/ignore untrusted forwarded values.
  - Configuration: Make limits/windows configurable via environment-backed application properties, with no secrets or credentials in source. Use in-memory counters for the planned single-instance deployment. Document restart resets and that state is not shared across instances; continue recommending edge rate limits.
  - Flyway: No migration for in-memory counters. If implementation changes to shared/persistent counters, add a Flyway migration before enabling it; Hibernate stays `validate`.
  - Tests: Verify email/IP limits, registration IP limit, window expiry, `Retry-After`, generic responses, wrong-password accounting, trusted/untrusted proxy behavior, and configurable values. Do not log credentials or tokens.
  - Documentation: Update `docs/api.md` and `docs/security.md` with limits, configuration, error contract, trusted-proxy behavior, single-instance limits, and edge-throttling recommendation.

- [ ] **Expired and revoked session cleanup**
  - API contract: No public cleanup endpoint. A scheduled internal job deletes expired or revoked sessions only after the configured retention period; default retention is 7 days. Authentication continues to reject any expired or revoked token immediately, regardless of cleanup timing.
  - Flyway: Add a Flyway index on session expiry/revocation columns if needed for bounded cleanup. Do not change schema outside migrations or Hibernate `validate`.
  - Tests: Use a controllable clock and PostgreSQL to test the exact retention boundary, idempotent repeated runs, deletion of expired/revoked sessions after retention, and preservation of active sessions.
  - Documentation: Record retention, cleanup schedule, operational behavior, and that logs include counts only and never raw tokens or token digests.

- [ ] **Password change and session revocation**
  - API contract: Add authenticated `POST /api/v1/users/me/password` with `currentPassword` and `newPassword`; require current-password confirmation and existing rules (at least 12 characters and no more than BCrypt's 72-byte input limit). Return `204` on success and sanitized errors. On success revoke every other session and keep the caller's current session. Wrong current password returns a generic error and counts toward login throttling.
  - Flyway: No migration expected if existing password and session fields suffice. Any new persisted security metadata must be added via Flyway.
  - Tests: Cover correct/wrong current password, too-short and over-limit passwords, old-password rejection/new-password success, current-session validity, revocation of other sessions, and throttle accounting for failed current-password checks.
  - Documentation: Update `docs/api.md` and `docs/security.md` with request/response, validation, generic errors, and session behavior.

- [ ] **Account deletion and user-owned data export**
  - API contract: Add authenticated `GET /api/v1/users/me/export` returning only the caller's data as versioned JSON; export does not require password re-authentication. Include profile, weekly goals, reminder preferences/reminders, practice and mock-interview history, STAR stories, and any bookmarks/reports once those domains exist. Exclude password hashes, raw tokens, token digests, and other users' records. Add authenticated `DELETE /api/v1/users/me` requiring password confirmation; return a documented success status, hard-delete the account and all owner-scoped rows, and revoke all its sessions.
  - Ownership registry: Maintain a registry/checklist for every table with a foreign key to `user_accounts`. Every such table must declare deletion behavior and export disposition (included, or explicitly excluded as sensitive/internal, such as auth sessions). A completeness test must fail when a user-owned table is absent from the registry or a required owned-data table is missing from deletion/export coverage.
  - Shared data: Preserve shared admin-authored/catalog content. Delete owner-authored reports and notes with the account; any anonymization exception must be explicitly justified and documented per table.
  - Flyway: Audit all current owner-scoped tables, add/repair cascade foreign keys and supporting indexes through Flyway, and keep Hibernate `ddl-auto=validate`. Update schema/migrations as required by the export/deletion design.
  - Tests: PostgreSQL integration tests cover password confirmation, full cascade/deletion completeness, export completeness and secret exclusion, owner isolation, preservation of another user's data and shared content, session invalidation, and the registry/completeness rule.
  - Documentation: Update `docs/api.md`, `docs/security.md`, and `docs/database.md` with JSON schema/version, owned-table inventory, deletion/cascade behavior, shared-content rules, and backup/retention limitations.

- [ ] **Trusted administrator provisioning (not a public endpoint)**
  - API contract: No public endpoint can create or promote an admin; registration always assigns `STUDENT`. Use a one-time startup bootstrap controlled by environment variables. It is disabled by default and creates the initial admin only when no admin exists; once an admin exists, subsequent startups do nothing even if bootstrap variables remain configured.
  - Flyway: No migration expected with the existing role model. Add audit/provisioning schema only via Flyway if required by the final security design.
  - Tests: Verify normal registration cannot select/promote `ADMIN`, bootstrap creates an admin only when enabled and none exists, repeated startup is a no-op once an admin exists, and authorization tests continue to pass. Verify secrets are never logged.
  - Documentation: Update `docs/security.md` with the one-time bootstrap procedure, required environment variables, safe removal of bootstrap variables, admin rotation/removal, and recovery guidance. Do not store bootstrap secrets in source or committed example values.

- [ ] **Ongoing deletion/export coverage rule**
  - API contract: Every later phase that adds user-owned data must register it in account deletion and JSON export, or explicitly classify it as sensitive/internal and exclude it from export with a documented reason.
  - Flyway: New owner-scoped tables must identify their owner foreign key and deletion behavior in the migration; update the export/deletion registry whenever the schema changes.
  - Tests: Every phase adding owner data updates the registry/completeness test and verifies its new tables participate in deletion and export.
  - Documentation: Update `docs/database.md`, `docs/api.md`, and `docs/security.md` with ownership/export/deletion changes in the same phase.

### Planning defaults and remaining decisions

- Adopt the proposed throttle defaults (5 failed logins/15 minutes/email, 20/15 minutes/IP, 5 registrations/hour/IP), 7-day dead-session retention, hourly session cleanup, exact-IP trusted-proxy allowlist, in-memory single-instance counters, hard deletion, JSON export, and password confirmation for deletion/password change but not export.
- Use one-time environment-backed admin bootstrap, disabled by default and inert once an admin exists; no public admin provisioning endpoint.
- Before account-deletion implementation, document the configured backup retention/erasure limitation. User-authored reports/notes default to deletion; any per-table anonymization exception must be explicitly justified.

## Later-phase ownership rule

Phases 23, 24, and 26 add learner-owned records. Do not implement their persistence until Phase 22 has implemented the account deletion/export registry. Every new user-owned table must be registered in the same phase with its deletion behavior and JSON export inclusion/exclusion. Keep shared admin-authored content outside account deletion.

## Phase 23 acceptance checklist — Learner study tools (in progress)

Implement one numbered item per commit, run `mvn test` after each item, update API/database/progress docs in the same commit, and push each completed commit to `main`.

- [ ] **Bookmark lists** (implementation in progress)
  - API contract: Authenticated owner-only API to create, rename, list, read, and delete named lists; add/remove published questions; keep an optional private note per list/question bookmark. Return DTOs only. Enforce a maximum number of lists per owner and a maximum note length. Reject attempts to add unpublished or archived questions; never leak private notes to another owner or admin report views.
  - Flyway: Add list and bookmark tables, owner/question foreign keys, uniqueness constraints for a question within a list, and feed indexes. User-owned tables use account cascades and are registered with Phase 22 export/deletion.
  - Tests: Cover owner isolation, list and note limits, duplicate handling, add/remove behavior, and unpublished/archived question handling.
  - Documentation: Document endpoint shapes, limits, private-note behavior, migrations, and ownership/export/deletion registration in `docs/api.md`, `docs/database.md`, and `docs/progress.md`.

- [ ] **Question reports** (learner submit/history and report-state persistence implemented; live PostgreSQL checks pending)
  - API contract: Authenticated learners can report a published question as `WRONG`, `UNCLEAR`, `OUTDATED`, or `OTHER`, with a validated reason. An owner can list and read only their own reports. Allow at most one open report per user/question; reject a second open report with a conflict response. Admin review can transition `OPEN` to `RESOLVED` or `DISMISSED`, add a review note, and optionally unpublish the question as an explicit action.
  - Flyway: Add the report table, owner/question/reviewer references, status and reason constraints, indexes, and a database-enforced uniqueness rule for open reports per owner/question. Register user-owned report data with Phase 22 deletion/export; admin-authored review notes need a documented deletion/anonymization disposition.
  - Tests: Cover owner isolation, duplicate-open-report rejection, report state transitions, admin-only review, and reports against unpublished/archived questions.
  - Documentation: Document learner/admin APIs, state transitions, optional unpublish behavior, report privacy, migration, and data ownership in `docs/api.md`, `docs/database.md`, and `docs/progress.md`.

- [ ] **Admin review queue** (implementation complete; live PostgreSQL check pending)
  - API contract: Admin-only paginated queue with status/reason filters and deterministic ordering. Admins resolve or dismiss reports with a note; unpublishing is optional and explicit. Learners never read the admin queue or another learner's report.
  - Flyway: Reuse the report table unless a separately audited review-history table is required; any schema change uses Flyway. If review history is persisted, define account deletion/export treatment for user-authored notes.
  - Tests: Verify admin-only access, filters/pagination, valid and invalid transitions, notes, explicit unpublish action, and that unrelated published questions remain unchanged.
  - Documentation: Explain permissions, filters, transition responses, and unpublish semantics in the same docs updated for reports.

## Phase 24 acceptance checklist — Interview and application tracker (implementation complete; live PostgreSQL check pending)

Implement each numbered item as a separate commit, run `mvn test` after each, update `docs/api.md`, `docs/database.md`, and `docs/progress.md` in the same commits, then push to `main`.

- [x] **Applications** (implementation complete; live PostgreSQL check pending)
  - API contract: Owner-only CRUD for applications with free-text company and role title, optional links to catalog company/role, optional source URL plus retrieval date under Phase 18 validation rules, stage (`APPLIED`, `SCREEN`, `TECHNICAL`, `ONSITE`, `OFFER`, `REJECTED`, `WITHDRAWN`), dates, notes, and outcome. Never claim a vacancy is open.
  - Flyway: Add the application table, owner and optional catalog references, stage/date constraints, and owner/stage indexes. Register the owner table with Phase 22 export/deletion.
  - Tests: Cover owner isolation, field and source pairing/validation, bounds, allowed catalog associations, and input limits.
  - Documentation: Document CRUD DTOs, source freshness, stage values, migration, and privacy.

- [x] **Stage history and transitions** (implementation complete; live PostgreSQL check pending)
  - API contract: Stage changes create immutable timestamped history entries and follow a documented transition policy; clients cannot rewrite history directly.
  - Flyway: Add stage-history table and constraints/indexes with owner/application references; register it with Phase 22 export/deletion.
  - Tests: Cover valid/invalid transitions, timestamp ordering, owner scoping, and history immutability.
  - Documentation: Specify transition rules, history response shape, and migration.

- [x] **Interview log per application** (implementation complete; live PostgreSQL check pending)
  - API contract: Owner-only interview records include date, round type, free-text questions asked optionally linked to question-bank entries, and a self-reflection note.
  - Flyway: Add interview-log and asked-question tables or an equivalent normalized structure, with cascades and indexes; register all user-owned rows with Phase 22 export/deletion.
  - Tests: Cover owner isolation, date/type/note limits, optional question links, and export/deletion registration.
  - Documentation: Describe interview log contract, private text handling, and relationships.

- [x] **Application interview reminders** (implementation complete; live PostgreSQL check pending)
  - API contract: Link scheduled application interview dates to the Phase 21 in-app reminder system and avoid duplicate reminders. Changes/cancellation must not leave an incorrect active reminder.
  - Flyway: Reuse `in_app_reminders` and its dedupe key where possible; add schema only through Flyway when a stable application/interview reference is needed. Register any new owner-owned tables with Phase 22.
  - Tests: Cover reminder generation, date changes, cancellation, owner isolation, and deduplication against existing Phase 21 reminders.
  - Documentation: Document reminder lifecycle and how it composes with Phase 21 preferences/quiet hours.

## Phase 25 acceptance checklist — Admin content tooling (planned)

Implement one item per commit; run `mvn test`, update `docs/api.md`, `docs/database.md`, and `docs/progress.md`, then push each completed commit to `main`.

- [ ] **Bulk question import**
  - API contract: Admin-only JSON import first and CSV second. Validate topic, tags, difficulty, MCQ options/correct answer, explanation, and provenance. Dry-run returns row-level results and saves nothing. A real import is all-or-nothing in one transaction. Enforce request-size and row-count limits.
  - Flyway: No schema change if imports create existing question records only; add any import audit schema with Flyway. Keep catalog content constraints and idempotency behavior documented.
  - Tests: Cover validation errors, dry-run non-persistence, full rollback on one invalid row, size/row limits, and admin-only access.
  - Documentation: Provide JSON/CSV formats, row error schema, limits, transaction behavior, and provenance rules.

- [ ] **Aggregated content analytics**
  - API contract: Admin-only aggregate reports for most-missed questions, accuracy by labeled difficulty, topics with thin published inventory, and roles with too few published TEXT prompts or MCQs. Return aggregates only; do not include learner identity or personal data.
  - Flyway: No migration unless measured query needs justify indexes/materialized data; use Flyway for any changes.
  - Tests: Validate aggregates on known seeded/fixture data, zero-attempt handling, absence of personal fields, and admin-only access.
  - Documentation: Define metric formulas, thresholds for “thin” inventory, data freshness, privacy boundaries, and response fields.

## Phase 26a acceptance checklist — STAR coverage and interviewer questions (planned)

Implement one item per commit, run `mvn test` after each, update API/database/progress docs in the same commit, and push each completed commit to `main`.

- [ ] **STAR coverage map**
  - API contract: Owner-scoped, read-only summary from the learner's own stories: competencies with no linked story and stories linked to multiple competencies.
  - Flyway: No new table expected; any new user-owned persistence must be registered with Phase 22 via Flyway and added to deletion/export.
  - Tests: Cover mapping calculations, empty story/competency cases, and owner isolation.
  - Documentation: Explain coverage criteria, response DTO, and that story presence is not a skill/hiring assessment.

- [ ] **Curated questions to ask the interviewer**
  - API contract: Admin-managed per-role/per-stage questions support draft, published, and archived states. Learners maintain an owner-only personal shortlist with validated limits.
  - Flyway: Add curated question and shortlist tables/links with role/stage constraints. Register learner-owned shortlist rows with Phase 22 export/deletion; shared admin-authored catalog data is preserved.
  - Tests: Cover admin-only curation, publication/archive visibility, shortlist limits, role/stage filtering, and owner isolation.
  - Documentation: Document authoring/read/shortlist APIs, lifecycle, limits, migration, and shared-versus-owner data behavior.

## Phase 26b acceptance checklist — Trade-off journal and constraint drills (planned)

Implement one item per commit, run `mvn test` after each, update API/database/progress docs in the same commit, and push each completed commit to `main`.

- [ ] **Decision trade-off journal**
  - API contract: After a workplace-case session, the learner can save and review their assumptions, priorities, and evidence that would change their decision. Journal records are private and linked to an owned session.
  - Flyway: Add journal schema with an owner/session foreign key and indexes; register it with Phase 22 export/deletion.
  - Tests: Cover owner isolation, session ownership/linkage, validation limits, create/read/update/delete behavior, and export/deletion registration.
  - Documentation: Describe private reflection content, ownership, API, and migration.

- [ ] **Authored constraint-change drills**
  - API contract: Let a learner replay an authored workplace case with validated labeled variations such as scale, cost, security, team size, or time. Variations are authored content, not generated. Reuse the case engine and immutable session graph/snapshot behavior.
  - Flyway: Add variation schema or snapshots only through Flyway. Register any learner-owned variant/session data with Phase 22; shared authored variations are not deleted with a learner.
  - Tests: Cover variation validation with existing graph rules, session snapshot behavior, and owner scoping.
  - Documentation: Explain variation authoring, labels, graph validation, and how replay changes are stored.

## Phase 27 acceptance checklist — Security-focused tracks (planned)

Implement as original authored catalog content through Flyway migrations, validate the content, and run `mvn test` after each commit. Update the relevant docs, report passed/skipped test counts honestly, push completed commits to `main`, and report hashes.

- [ ] Add SOC triage, AppSec code review, and IAM design topics/skills mapped to existing security roles through original, editorially attributed Flyway seed migrations.
- [ ] Add original MCQs for each track with explanations, theory, workplace examples, and misconception notes; add at least five TEXT prompts per new topic with criteria and follow-ups.
- [ ] Add at least two original branching workplace cases per track and validate them with the existing graph rules.
- [ ] Tests verify each security role has adequate published prompts and every new case passes graph validation; do not copy question or case text from other sites.

## Phase 28 acceptance checklist — Progress summary (planned)

After implementation, run `mvn test`, update `docs/api.md` and `docs/progress.md`, report passed/skipped counts, push to `main`, and report the commit hash.

- [ ] **Read-only learner progress summary**
  - API contract: Add `GET /api/v1/users/me/progress-summary`, aggregating only the caller's existing readiness, strengths/gaps, weekly activity and goal progress, and application-stage counts. Explain the calculation criteria in the DTO. Return JSON; printing is a frontend concern.
  - Flyway: No new tables expected. If persistence is added, use Flyway and register every user-owned table with Phase 22 export/deletion.
  - Tests: Cover owner isolation, empty-history behavior, aggregation correctness, and that no cross-user values are included.
  - Documentation: Update `docs/api.md` and `docs/progress.md` with formulas, field meanings, and data-coverage limitations.
