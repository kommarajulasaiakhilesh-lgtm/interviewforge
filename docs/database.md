# Database strategy

PostgreSQL is the primary database. Flyway SQL migrations under `src/main/resources/db/migration` are the source of truth for schema changes. Hibernate uses `ddl-auto: validate` and must not create or update tables automatically. Store timestamps in UTC. Add tables only as their owning product phase is implemented.

Phase 22 login/registration throttles are process-local memory and do not persist attempt data, so this item adds no table or Flyway migration. They are not part of user export/deletion. Session cleanup indexes and account deletion/export schema changes will be documented in their corresponding Phase 22 migration entries.

Phase 1 added no domain tables. Phase 2 adds `user_accounts`, `user_profiles`, and `auth_sessions`. Session tokens are stored as SHA-256 hashes. Accounts and their profiles/sessions use UUID keys and cascading foreign keys for account-owned data.

Phase 3 adds `topics`, `question_tags`, `questions`, and `question_tag_assignments`. Catalog entries are deactivated instead of deleted so existing question references remain valid. Question deletion is archival. MCQ choices are JSONB and the correct option is an index constrained to the stored choices; student responses omit the answer key and explanation.

Phase 4 adds `practice_sessions` and `practice_session_items`. Session items snapshot the prompt, options, and key at start so later question edits do not alter reviews. Items store submitted answers and grading timestamps. MCQ sessions store a percentage score; TEXT sessions remain unscored.

Phase 5 adds a `topic_id` snapshot to practice items. The migration backfills existing attempt items from their linked question, then requires the topic reference. New sessions persist the question's topic at the time of session creation so subsequent question retagging does not move historical accuracy between topics.

Phase 6 adds `companies`, `company_roles`, `skills`, `role_skills`, `skill_topics`, `preparation_sets`, and `preparation_set_questions`. Link weights are integers from 1 to 5. Catalogs and sets are deactivated/archived rather than hard-deleted; curated set questions reference the existing question bank and are exposed only while published.

Phase 8 adds `mock_interview_sessions` and `mock_interview_items`. Each session snapshots the selected role name; each item snapshots its prompt, topic/skill attribution, and mapping weights. Answer text and required 1–5 self-rating are saved once per question. Session ownership cascades on account deletion; referenced role, question, topic, and skill records are retained by foreign keys.

Phase 10 expands question authoring with per-choice explanations, theory notes, workplace examples, misconception labels, real-world scenario context, interview stage, source provenance, verification timestamp, and written-interview evaluation criteria/follow-up prompts. Practice and mock interview attempts snapshot the teaching and rubric content so edits do not rewrite previous learning sessions. Practice items also store optional confidence ratings.

Phase 10 adds `user_question_reviews`, keyed by user and question, to schedule spaced MCQ retries from the learner's correctness and confidence history. Entries cascade with account/question deletion. `user_profiles` gains an optional target role, interview date, weekly study minutes, and private job description. These preferences are owner-only; the job description is not sent to an external provider.

Phase 11 adds `workplace_cases`, ordered `workplace_case_nodes`, and `workplace_case_choices` to author a validated acyclic decision graph. Each edge has curated decision-quality, explanation, trade-off, and misconception metadata. `workplace_case_sessions` stores an immutable JSONB snapshot of the graph and the current step; `workplace_case_decisions` stores the selected choice and the feedback snapshot for owner-only history. Case authoring replaces a graph transactionally, and archive is soft-delete so existing sessions remain reviewable.

Phase 12 seeds an original starter question bank for seven core interview topics, with three published MCQs per topic and option-level teaching. It also adds a clearly labeled generic role library with eight common role tracks and broad skill/topic mappings so a fresh installation can demonstrate role selection, readiness, and targeted practice. The seeded roles are not employer-specific job postings.

Phase 13 adds no schema. It computes the job-requirement evidence map from the learner's saved target role, job description, role-skill/topic catalog, and owner-scoped MCQ history.

Phase 14 adds `experience_stories`, owned by a `user_accounts` row and deleted with that account. It stores private STAR fields, optional context and reflection, source type, and timestamps. `experience_story_skills` maps each story to up to ten active competencies. Deleting a story cascades only its competency links; competency rows are retained.

Phase 15 seeds six market-aligned technical topics and eighteen original MCQs, with answer explanations, theory notes, workplace examples, and misconception guidance. It adds six role skills, maps skills to topics, and provides sixteen alphabetically sortable role tracks under eight company preparation catalogs. Company listings are practice catalogs only, not live vacancies or employer-verified interview questions. No schema changes are made.

Phase 18 adds `company_guidance`, an administrator-curated source directory linked to a company and optionally to a role. Records store a resource category, explicit source type and label, HTTP(S) URL, publication/verification/validity dates, and soft-active state. V15 seeds employer career and interview guidance links only; these are outbound pointers, not scraped or asserted job openings. Freshness is derived at read time so links age into review rather than being represented as permanently current.

Phase 19 migration V16 adds a `TEXT`/`VOICE` mode and an invariant false `audio_stored` flag to mock-interview sessions. Mock-interview items gain consent timestamps for primary and follow-up voice transcripts plus an optional follow-up transcript and timestamp. Only reviewed transcript text is stored after explicit consent; there is no audio payload or media table. Deleting an owned interview cascades to its answer and transcript rows.

Phase 18 completion adds `job_posting_url` and `job_posting_retrieved_on` to `user_profiles` in V17. The fields are owner-scoped with that user's existing target role and job description. Both are null together or set together; changing the selected target role clears the old posting source so it cannot be attributed to a different job.

Phase 19 completion adds V18 interview prompt content: five original published `TEXT` prompts per active topic, with evaluation criteria and follow-ups. This fills the role-based mock-interview pool; the earlier catalog migrations only seeded MCQs, while the interview service selects text prompts.

Phase 20 foundation adds V19 `coding_problems`, `coding_test_cases`, and owner-scoped `coding_sessions`. Sample cases may be returned in problem details; hidden cases stay server-side for a future sandbox adapter. Sessions carry a backend-calculated deadline. V20 corrects a seeded Two Sum example's expected indices; V21 and V22 correct line breaks in multiline inputs and expected output. No source code is accepted or executed in this initial increment.

Phase 21 migration V23 adds per-user weekly question targets, opt-in reminder preferences (IANA time zone and optional quiet-hour bounds), and deduplicated in-app reminder records. Reminders and goals cascade with the account. No external notification provider is connected.

Account lifecycle (Phase 22) uses the direct-user-FK inventory in `OwnedDataRegistry`. Every direct `user_accounts` foreign key must appear there with an export query or explicit sensitive/internal exclusion. Existing direct-owner tables use `ON DELETE CASCADE`; session/token hashes are intentionally excluded from JSON export. Child rows are exported by joining through their owner root. `GET /api/v1/users/me/export` includes the caller's account identity and registered owned rows. `DELETE /api/v1/users/me` verifies the password then hard-deletes the account, relying on those cascades. A PostgreSQL integration test compares the registry to the live schema and checks that direct account foreign keys cascade. Shared catalogs are not included or deleted.

Phase 23 V24 adds `bookmark_lists` and `bookmarked_questions`. Both directly reference the account with `ON DELETE CASCADE`; the bookmark's composite foreign key requires its `user_id` to match the owning list. `(list_id, question_id)` prevents duplicates. List names are unique per owner, list creation is serialized on the account row to enforce the 20-list limit, and the question primary key/foreign key ties each saved question to published catalog records (visibility is rechecked by the API on insertion). Lists and bookmarks are registered for JSON export; deletion cascades through both tables.

Phase 23 V25 adds `question_reports`, owner- and question-cascaded, with constrained reason/status values, a partial unique index for one open report per learner/question, an owner-history index, and an admin-queue index. Reviewer references use `ON DELETE SET NULL`; review notes remain on the report and are deleted if the reporting account is deleted. The reports table is included in `OwnedDataRegistry`; the export omits the reviewer account ID.

Phase 24 V26 adds `job_applications`, directly owned by an account with `ON DELETE CASCADE`. Optional links to `companies` and `company_roles` become null if catalog records are removed. The table constrains stage values, keeps source URL/retrieval date paired, and indexes owner/stage and owner/creation order. The API validates active company-role association and HTTP(S) source URLs. `job_applications` is registered for account JSON export and deletion; future interview and stage-history tables must also be registered.

Phase 24 V27 adds append-only `application_stage_history`, directly owner-scoped and linked to its application through a composite `(application_id,user_id)` foreign key with cascade deletion. The migration records the current stage of any V26 applications as their initial history entry. New application creation inserts the initial event, and each permitted stage transition appends a row in the same transaction as the application update. History has no edit/delete API and is included in account export/deletion coverage.

Phase 24 V28 adds `application_interviews` and ordered `application_interview_questions`. Both have direct account ownership and cascade through account/application/interview deletion. Asked-question text is retained as a snapshot; its optional question-bank FK uses `ON DELETE SET NULL`. Both tables are registered for account export/deletion.
