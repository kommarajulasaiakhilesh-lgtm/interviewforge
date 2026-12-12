# API integration contract

The API is designed for the separate Lovable frontend.

- Base URL in local development: `http://localhost:8080`
- Business routes: `/api/v1/...`
- Payload format: JSON (`application/json`)
- CORS origins: configured with `APP_CORS_ALLOWED_ORIGINS` as a comma-separated list of exact origins
- Health check: `GET /actuator/health`

## Accounts (Phase 2)

### Register

`POST /api/v1/auth/register` creates an account with the `STUDENT` role. The password must contain 12–72 characters and no more than 72 UTF-8 bytes. Email addresses are trimmed and normalized to lowercase.

Request:

```json
{
  "email": "student@example.com",
  "password": "a-long-example-password",
  "displayName": "A Student"
}
```

Response (`201 Created`):

```json
{
  "accessToken": "<opaque-token>",
  "tokenType": "Bearer",
  "expiresAt": "2026-10-04T12:00:00Z",
  "user": {
    "id": "<uuid>",
    "email": "student@example.com",
    "role": "STUDENT",
    "displayName": "A Student",
    "createdAt": "2026-10-04T00:00:00Z"
  }
}
```

Duplicate email returns `409 Conflict`; invalid input returns `400 Bad Request`. Registration is throttled per client IP. A limited request returns `429 Too Many Requests`, a generic problem detail, and a `Retry-After` header in seconds.

### Login

`POST /api/v1/auth/login` accepts `{ "email": "...", "password": "..." }` and returns the same response shape as registration. Invalid credentials return `401 Unauthorized` with a generic message that does not reveal whether the email exists. Failed attempts are limited per normalized email and client IP. A limited request returns `429 Too Many Requests`, a generic problem detail, and `Retry-After` seconds.

Default in-memory limits are 5 failed login attempts per 15 minutes per normalized email, 20 per 15 minutes per client IP, and 5 registration attempts per hour per IP. Limits/windows are configurable; see `.env.example`. The counters are process-local and reset on restart, so configure edge rate limiting before multi-instance/public deployment.

### Logout

`POST /api/v1/auth/logout` requires a bearer token and returns `204 No Content`. The token becomes unusable immediately.

### Current profile

- `GET /api/v1/users/me` requires a bearer token and returns the `user` object shown above.
- `PATCH /api/v1/users/me` requires a bearer token and accepts `{ "displayName": "New name" }`; it returns the updated user object.
- `GET /api/v1/users/me/export` returns a versioned JSON snapshot of the authenticated user's profile and owned learning data. Password hashes, token material, and other users' rows are excluded; export needs no password confirmation.
- `DELETE /api/v1/users/me` requires `{ "passwordConfirmation": "..." }`, hard-deletes the account and cascading owner rows, and returns `204 No Content`. A wrong password returns a generic `401`. The current bearer session is deleted with the account.

The export response contains `schemaVersion: 1`, `exportedAt`, a minimal `account` object (ID, email, role, creation time), and `data` keyed by owned-data domain. The server registry in `OwnedDataRegistry` defines each account-owned table's export query or explicit exclusion. Exported row fields use camelCase. This is a snapshot of the user's data, not a backup of shared catalog content.

Send the token in `Authorization: Bearer <accessToken>`. Tokens expire after 12 hours. Protected routes return `401 Unauthorized` when the token is missing, invalid, expired, or revoked. Error bodies use `application/problem+json`.

## Question bank (Phase 3)

All routes below require a bearer token. Admin routes also require the `ADMIN` role and return `403 Forbidden` for students.

### Catalog reads

- `GET /api/v1/topics` — active topics, alphabetically ordered.
- `GET /api/v1/tags` — active tags, alphabetically ordered.

### Browse questions

`GET /api/v1/questions?topicId=<uuid>&tagId=<uuid>&difficulty=MEDIUM&search=hash&page=0&size=20`
accepts optional filters. `difficulty` is `EASY`, `MEDIUM`, or `HARD`; page is zero-based and size is 1–100. Results contain `content`, `page`, `size`, `totalElements`, and `totalPages`. Only published, non-archived questions under active topics are returned. `GET /api/v1/questions/{id}` returns the same student-safe question shape.

Student question objects include `id`, `title`, `questionText`, `difficulty`, `type`, `options`, `topic`, `tags`, and `createdAt`. They never include `correctOptionIndex`, `answerText`, or `explanation`.

### Admin catalog management

- `POST /api/v1/admin/topics` and `PUT /api/v1/admin/topics/{id}`
- `POST /api/v1/admin/tags` and `PUT /api/v1/admin/tags/{id}`
- `GET /api/v1/admin/topics` and `GET /api/v1/admin/tags` — include active and inactive entries for admin management.

Catalog input is `{ "name": "Data Structures", "slug": "data-structures", "description": "...", "active": true }`. `slug` may be omitted to derive it from the name. Set `active` to false to hide a catalog item from student browsing while preserving references.

### Admin question management

- `GET /api/v1/admin/questions?page=0&size=20` — list drafts and published questions.
- `GET /api/v1/admin/questions/{id}` — retrieve the full admin representation.
- `POST /api/v1/admin/questions` — create a question.
- `PUT /api/v1/admin/questions/{id}` — replace editable question fields.
- `DELETE /api/v1/admin/questions/{id}` — archive (soft-delete) a question.

Example MCQ request:

```json
{
  "topicId": "<topic-uuid>",
  "title": "Hash map lookup",
  "questionText": "What is the average lookup complexity?",
  "difficulty": "EASY",
  "type": "MCQ",
  "options": ["O(1)", "O(n)"],
  "correctOptionIndex": 0,
  "answerText": "O(1) on average",
  "explanation": "Hashing provides constant-time average lookup.",
  "optionExplanations": ["Correct on average; collisions can still occur.", "This is the worst-case behavior with many collisions."],
  "theoryNotes": "A hash table maps keys to buckets. Average lookup is constant time under a suitable hash distribution.",
  "workplaceExample": "Use a map for request ID to request metadata lookups.",
  "misconceptionLabel": "Confusing average and worst-case complexity",
  "scenarioContext": "A service needs to look up a user's session by token.",
  "interviewStage": "TECHNICAL_SCREEN",
  "sourceType": "ORIGINAL",
  "sourceLabel": "InterviewForge editorial",
  "sourceUrl": null,
  "sourceVerifiedAt": null,
  "evaluationCriteria": "State average and worst-case complexity; mention collisions.",
  "followUpPrompt": "How would your answer change if the hash function had many collisions?",
  "tagIds": [],
  "published": false
}
```

For `TEXT`, send no `options` and no `correctOptionIndex`; `answerText` may hold the expected answer. Question creation defaults to draft unless `published` is true. `PUT` replaces the question, including its tag list and publication state. Duplicate catalog names/slugs return `409`; missing IDs return `404`; invalid request data returns `400`.

Question authoring also accepts `optionExplanations` (one reason per MCQ option), `theoryNotes`, `workplaceExample`, `misconceptionLabel`, `scenarioContext`, `interviewStage`, provenance fields `sourceType`, `sourceLabel`, `sourceUrl`, and `sourceVerifiedAt`, plus written-interview `evaluationCriteria` and `followUpPrompt`. Source types are `ORIGINAL`, `OFFICIAL`, `COMMUNITY_REPORTED`, `EDITORIAL`, or `UNKNOWN`. The student browse and practice prompt expose context, stage, and provenance but never the answer key or teaching notes. After an answer is submitted, practice feedback exposes the answer key, general explanation, per-option explanations, theory, workplace example, and misconception label. Do not represent community reports as verified employer questions.

## Practice (Phase 4)

All routes require a bearer token and return data for the authenticated user's sessions only.

- `POST /api/v1/practice/sessions` — create a random session. Request: `{ "topicId": "<uuid>", "difficulty": "MEDIUM", "type": "MCQ", "questionCount": 10 }`. `topicId`, `difficulty`, and `type` are optional; type defaults to MCQ. Count is required from 1 to 20. If too few matching published questions exist, response is `422`.
- `POST /api/v1/practice/sessions/{sessionId}/answers` — submit one answer for a question in the session. MCQ: `{ "questionId": "<uuid>", "selectedOptionIndex": 1, "confidenceRating": 3 }`. TEXT: `{ "questionId": "<uuid>", "answerText": "My response", "confidenceRating": 2 }`. Confidence is optional and ranges from 1 (guessing) to 5 (very confident).
- `GET /api/v1/practice/sessions/{sessionId}` — review prompts and submitted answers. Correct answers/explanations are hidden until that question is answered.
- `GET /api/v1/practice/sessions?page=0&size=20` — paged personal history, newest first (size 1–100).
- `GET /api/v1/practice/review-queue?limit=20` — due MCQs missed or answered with low confidence, ordered by due date. Limit is 1–50.
- `POST /api/v1/practice/review-queue/sessions?questionCount=10` — start a practice session using due MCQs. Count is 1–20; returns `422` when fewer due questions are available.

Sessions complete when each question is answered once. MCQs are graded immediately; the answer response includes correctness, key, and explanation. `scorePercent` is available on completion and equals correct answers divided by session question count. TEXT sessions are stored for review but have no automatic score (`scorePercent` is null). Prompts and keys are snapshotted at session creation. Another user's/nonexistent session returns `404`; repeated submissions or submissions after completion return `400`.

MCQ attempts create or update a personal spaced-review entry. Wrong answers and confidence ratings of 1–2 become due after one day. Correct, high-confidence answers lengthen the interval up to one year. The queue is per user and excludes archived/unpublished questions.

## Learner preparation goals

- `GET /api/v1/users/me/preparation` — read the authenticated user's target role, interview date, weekly study minutes, and optional job description.
- `PATCH /api/v1/users/me/preparation` — replace those goal fields with `{ "targetRoleId": "<uuid>", "interviewDate": "2026-11-15", "weeklyStudyMinutes": 180, "jobDescription": "...", "jobPostingUrl": "https://careers.example.com/jobs/123", "jobPostingRetrievedOn": "2026-12-10" }`. Fields may be null to clear them. Posting URL and retrieval date must be provided together; URL must be HTTP/HTTPS, retrieval date cannot be in the future, and changing the target role clears the previous posting source. Weekly study time must be 15–1200 minutes; job description is limited to 12,000 characters. The target role must be active. Job description text and posting source metadata are private preparation data and are not sent to an external AI service.
- `GET /api/v1/users/me/preparation/evidence-map` — analyze the authenticated user's saved job description and target role. Returns extracted requirement statements, deterministic phrase matches to active role skills, mapped topics, published MCQ counts, and only that user's MCQ practice history. A target role and non-empty job description must be saved first. The operation is local and rule-based; it does not call an AI or external service.

The evidence map response also returns the saved `jobPostingUrl` and `jobPostingRetrievedOn` fields for source attribution. These are user-entered source metadata; InterviewForge does not fetch or guarantee availability of the linked posting.

The evidence map is a suggestion aid, not a complete job-description parser. It extracts up to 100 distinct sentence-like statements, matches a curated set of skill phrases and aliases, and marks unmatched statements for manual review. Practice history reflects activity in InterviewForge and is not evidence of professional experience. This endpoint does not expose answer keys or other users' data.

## Personal experience story bank (Phase 14)

All routes require authentication and are scoped to the signed-in learner. Stories are private STAR examples and are never included in public catalogs or another learner's responses.

- `GET /api/v1/experience-stories` — list the caller's saved stories, most recently updated first.
- `GET /api/v1/experience-stories/{storyId}` — read one of the caller's stories; another user's story returns 404.
- `POST /api/v1/experience-stories` — create a story using `{ "title": "Improved API latency", "experienceType": "PROJECT", "context": "Course capstone", "situation": "...", "task": "...", "actions": "...", "result": "...", "learning": "...", "skillIds": [] }`.
- `PUT /api/v1/experience-stories/{storyId}` — replace the caller's story fields and competencies.
- `DELETE /api/v1/experience-stories/{storyId}` — permanently delete the caller's story.
- `GET /api/v1/experience-stories/competencies` — list active competencies that can be attached to a story.

`experienceType` is `WORK`, `PROJECT`, `EDUCATION`, `VOLUNTEER`, or `OTHER`. Situation, task, actions, and result are required (up to 6,000 characters each); learning is optional (up to 4,000 characters). A story can map to at most ten active competency IDs. Do not save confidential employer, customer, or personal data. Story text remains in the local InterviewForge database and is not sent to AI or external services.

## Progress (Phase 5)

All progress endpoints require a bearer token and report only the authenticated user's data.

- `GET /api/v1/progress/overview` — total completed and in-progress sessions, MCQ questions answered/correct, overall accuracy, and the five most recent attempts. Accuracy is correct MCQ answers divided by answered MCQ questions; it is `null` before any MCQ answer.
- `GET /api/v1/progress/topics` — answered/correct MCQ counts, accuracy, most recent answer time, and a topic rating for each topic with graded answers.
- `GET /api/v1/progress/learning-insights` — accuracy by self-reported confidence and recurring misconception labels. Confidence data is grouped by rating; a minimum sample of three is suggested before treating calibration as meaningful. A misconception is listed after two misses.
- `GET /api/v1/progress/attempts?page=0&size=20` — paginated personal session history, newest first.

Topic ratings use at least five answered MCQs: `STRONG` is 80% or above; `DEVELOPING` is 60% to below 80%; `NEEDS_WORK` is below 60%. Topics with fewer attempts are `NOT_ENOUGH_DATA`. Text answers do not affect accuracy because they are not automatically graded. Existing attempt topic IDs are backfilled from their linked question during the Phase 5 migration; new attempts snapshot the topic when they start.

## Company preparation (Phase 6)

All routes require a bearer token. Public-facing catalog reads are authenticated; all `/api/v1/admin/...` routes require `ADMIN`.

### Student reads

- `GET /api/v1/companies` — active companies.
- `GET /api/v1/companies/{companyId}/roles` — active roles for an active company.
- `GET /api/v1/roles/{roleId}` — active role details with its mapped skills and each skill's active related topics.
- `GET /api/v1/preparation-sets?roleId=<uuid>` — published sets for an active role.
- `GET /api/v1/preparation-sets/{setId}` — set details and currently published questions in curated order. Student question objects omit answer keys and explanations.

### Admin catalogs and mappings

- `GET/POST /api/v1/admin/companies`; `PUT /api/v1/admin/companies/{id}`
- `GET/POST /api/v1/admin/roles`; `PUT /api/v1/admin/roles/{id}`; `GET /api/v1/admin/roles/{id}`
- `GET/POST /api/v1/admin/skills`; `PUT /api/v1/admin/skills/{id}`
- `PUT /api/v1/admin/roles/{id}/skills` with `{ "mappings": [{ "skillId": "<uuid>", "importance": 4 }] }` replaces the role's skill links. Send an empty list to clear them.
- `GET/PUT /api/v1/admin/skills/{id}/topics` with `{ "mappings": [{ "topicId": "<uuid>", "relevance": 3 }] }` reads/replaces a skill's topic links. Link weights must be 1–5.

Catalog create/update bodies use `{ "name": "Acme", "slug": "acme", "description": "...", "active": true }`. Slugs are optional and derived from the name. On update, omitting `active` preserves its current value; setting it false hides the catalog entry from student reads while retaining mappings.

### Curated sets

- `GET /api/v1/admin/preparation-sets` and `GET /api/v1/admin/preparation-sets/{id}` include drafts/archived entries for management.
- `POST /api/v1/admin/preparation-sets` and `PUT /api/v1/admin/preparation-sets/{id}` accept `{ "roleId": "<uuid>", "title": "Backend interview", "description": "...", "published": false, "questionIds": ["<published-question-uuid>"] }`. Updates replace the ordered question list; the list must contain 1–50 distinct published questions.
- `DELETE /api/v1/admin/preparation-sets/{id}` archives the set.

Only active companies/roles and published, non-archived sets are visible to users. Sets never expose question answer keys. Missing resources return `404`, duplicate names/slugs return `409`, and invalid mappings or question lists return `400`.

## Readiness and study planning (Phase 7)

Both endpoints require a bearer token and use only the authenticated user's graded MCQ history. The role, company, skill, and topic must be active. An unknown or inactive role returns `404`.

- `GET /api/v1/readiness/roles/{roleId}` — readiness score, weighted skill/topic breakdown, and data coverage.
- `GET /api/v1/readiness/roles/{roleId}/study-plan?maxTasks=10` — prioritized practice recommendations; `maxTasks` defaults to 10 and must be 1–20.

Each topic's accuracy is correct answers divided by answered MCQs (unattempted topics have a score of zero in aggregate calculations). A topic weight is `role skill importance × skill topic relevance`; both source weights are 1–5. Overall readiness is the weighted mean of topic accuracy percentages across active mappings. Each skill score is the relevance-weighted mean of its topic accuracies. `dataCoveragePercent` is the fraction of total topic weight with at least five answers; five answers are required for `reliableSample: true`. With no active mappings, readiness is `null` and coverage is zero.

The study plan includes topics with fewer than five MCQ attempts or below 80% accuracy. Each task includes the recommended difficulty, a rationale, current accuracy/count, and priority (`topic weight × (100 − accuracy)`, rounded to the nearest integer). Difficulty is deterministic: no history or accuracy below 60% prefers Easy; otherwise a reliable sample (at least five answers) at 80% or higher prefers Hard; other topics prefer Medium. If no questions exist at the preferred difficulty, the plan chooses an available difficulty and explains the fallback. Recommended session size is capped at five and at the number of published MCQs available for that topic/difficulty; estimated time is six minutes per question. When every mapped topic meets the 80% target with at least five answers, the plan selects one highest-weight topic as a harder challenge. If the role has no available MCQs for a task, its recommended question count is zero. Text answers are not counted because they are not automatically graded.

Learner goal preferences can be stored at `/api/v1/users/me/preparation`; select that target role for these existing readiness and study-plan endpoints. The job description is retained as private preparation input and is not parsed or sent to an AI provider. The frontend can compose the dashboard daily brief from goal, readiness/study-plan, progress, and review-queue APIs.

## Mock interviews (Phase 8)

All routes require a bearer token and operate only on the authenticated user's interview sessions. Interviews use published `TEXT` questions from active topics mapped to an active role. The role and company must also be active. Questions are selected at random and their prompt and skill attribution are snapshotted into the session. If fewer questions are available than requested, the API returns `422`.

- `POST /api/v1/mock-interviews` — start a session. Request: `{ "roleId": "<uuid>", "questionCount": 5 }`, with question count 1–20. The response contains the session and prompts (no expected answers).
- `POST /api/v1/mock-interviews/{sessionId}/answers` — submit one answer: `{ "questionId": "<uuid>", "answerText": "...", "selfRating": 4 }`. Answer text is required (maximum 10,000 characters); self-rating is required from 1 to 5. A question can be answered only once.
- `GET /api/v1/mock-interviews/{sessionId}` — retrieve owned prompts, submitted answers, status, and per-skill results.
- `GET /api/v1/mock-interviews?page=0&size=20` — paginated personal history, newest first (size 1–100).

A session completes when every question is answered. Skill results report answered count, completion percentage, and the weighted mean of the user's self-ratings (`role skill importance × topic relevance`). These self-ratings are reflection aids, not a score of answer quality. After submission, the owner-only session detail includes deterministic writing cues: approximate word count, strengths and improvements based on explicit action/outcome/detail signals, and literal term overlap against rubric lines. The coach does not interpret meaning, score semantic answer quality, or call an external AI provider. Each rubric cue is labeled possible text overlap and asks the learner to check it manually. Non-owned or missing sessions return `404`; duplicate answers and answers after completion return `400`.

Authors may provide an evaluation rubric and follow-up prompt for a question. These are snapshotted into an interview and returned in owned session detail after the primary answer. Follow-up prompts are curated and fixed, not AI-generated or adaptive. Feedback is derived from the owner-scoped answer and snapshot; it is not stored separately or sent to a third-party provider.

## Branching workplace cases (Phase 11)

All learner routes require a bearer token. Session reads and decisions are limited to the authenticated owner. Admin routes require the `ADMIN` role.

### Learner routes

- `GET /api/v1/workplace-cases?roleId=<uuid>&topicId=<uuid>&difficulty=MEDIUM&page=0&size=20` — published cases for active roles, companies, and topics; all filters are optional.
- `GET /api/v1/workplace-cases/{caseId}` — student-safe case catalog details. This does not expose the decision graph or feedback.
- `POST /api/v1/workplace-cases/{caseId}/sessions` — start a case and receive its introduction, source provenance, and first step. No request body is required.
- `POST /api/v1/workplace-cases/sessions/{sessionId}/decisions` — submit `{ "nodeKey": "INITIAL", "choiceKey": "INVESTIGATE" }`. The response explains the chosen action, its trade-offs, any misconception, and the next step.
- `GET /api/v1/workplace-cases/sessions/{sessionId}` — resume or review an owned session, showing prior feedback and the current step.
- `GET /api/v1/workplace-cases/sessions?page=0&size=20` — paginated personal case history, newest first.

Each START/DECISION node offers 2–6 choices. The chosen path changes which situation appears next. OUTCOME nodes show the lesson and end the session. Before answering, the user sees only choice text; after choosing, feedback explains every option, including why alternatives may be risky and when they could be appropriate. Case graphs are snapshotted at session start; later admin edits do not alter active or historical sessions.

Decision quality is author-curated: `STRONG` contributes 2 points, `VIABLE` 1, and `RISKY` 0. Multiple choices may be strong or viable when the scenario supports more than one defensible trade-off. The session's decision score summarizes this case rubric only; it is not a prediction of hiring outcome or general role readiness. Avoid presenting one choice as universally correct when its quality depends on context. A case must have one START node, reachable steps, no cycles, and every path must terminate at an OUTCOME.

### Admin authoring routes

- `GET /api/v1/admin/workplace-cases?page=0&size=20` and `GET /api/v1/admin/workplace-cases/{caseId}` — include unpublished and archived cases for authoring.
- `POST /api/v1/admin/workplace-cases` — create a case.
- `PUT /api/v1/admin/workplace-cases/{caseId}` — replace the case and its complete graph; updates do not affect existing sessions because their graph is snapshotted.
- `DELETE /api/v1/admin/workplace-cases/{caseId}` — archive the case without deleting session history.

Create/update input contains case metadata (`title`, optional `slug`, `description`, `roleId`, `topicId`, `difficulty`, `estimatedMinutes`, `scenarioIntro`, `learningObjective`, source fields, `published`) and an ordered `nodes` array. Each node includes `nodeKey`, `nodeType` (`START`, `DECISION`, `OUTCOME`), `heading`, `situationText`, optional `lessonText`, and `choices`. Each choice includes `choiceKey`, `choiceLabel`, `choiceText`, `decisionQuality`, `explanation`, optional `whenAppropriate`, `tradeoffSummary`, and `misconceptionLabel`, plus `nextNodeKey`. Source types match question authoring: `ORIGINAL`, `OFFICIAL`, `COMMUNITY_REPORTED`, `EDITORIAL`, or `UNKNOWN`. Every choice must explain its consequences and point to another node in the same case. Invalid or cyclic graphs return `400`; duplicate slugs return `409`; insufficient pagination bounds return `400`.

Example graph shape (IDs are existing active role/topic IDs):

```json
{
  "title": "Investigate a latency spike",
  "roleId": "<role-uuid>",
  "topicId": "<topic-uuid>",
  "difficulty": "MEDIUM",
  "estimatedMinutes": 10,
  "scenarioIntro": "A production API's p95 latency doubled after a release.",
  "learningObjective": "Choose safe first steps and adapt as evidence arrives.",
  "sourceType": "ORIGINAL",
  "sourceLabel": "InterviewForge scenario",
  "published": true,
  "nodes": [
    {
      "nodeKey": "INITIAL", "nodeType": "START", "heading": "Choose the first move",
      "situationText": "Errors are flat, but the latency alert is still active.",
      "choices": [
        { "choiceKey": "CHECK", "choiceLabel": "Inspect traces", "choiceText": "Compare traces and recent changes.", "decisionQuality": "STRONG", "explanation": "This gathers evidence while limiting risk.", "nextNodeKey": "TRACE_RESULT" },
        { "choiceKey": "ROLLBACK", "choiceLabel": "Rollback now", "choiceText": "Immediately revert the latest release.", "decisionQuality": "VIABLE", "explanation": "Rollback can be right if user impact is severe or the release is clearly causal.", "whenAppropriate": "Use this when impact is high and a safe rollback is available.", "nextNodeKey": "ROLLBACK_OUTCOME" }
      ]
    },
    {
      "nodeKey": "TRACE_RESULT", "nodeType": "DECISION", "heading": "New evidence changes the decision",
      "situationText": "Traces show a connection-pool wait after a query change. The error rate is now rising.",
      "choices": [
        { "choiceKey": "MITIGATE", "choiceLabel": "Reduce pool pressure", "choiceText": "Limit the affected traffic while validating the query change.", "decisionQuality": "STRONG", "explanation": "It reduces immediate impact and keeps the cause under investigation.", "tradeoffSummary": "Traffic is temporarily constrained while the issue is isolated.", "nextNodeKey": "MITIGATION_OUTCOME" },
        { "choiceKey": "WAIT", "choiceLabel": "Wait for more data", "choiceText": "Avoid changing anything until the metrics stabilize.", "decisionQuality": "RISKY", "explanation": "The rising error rate makes waiting costly; collect more evidence while taking a reversible mitigation.", "misconceptionLabel": "Treating observation and mitigation as mutually exclusive", "nextNodeKey": "WAIT_OUTCOME" }
      ]
    },
    { "nodeKey": "MITIGATION_OUTCOME", "nodeType": "OUTCOME", "heading": "Mitigation outcome", "situationText": "The error rate stops rising while the team checks the query change.", "lessonText": "During an incident, pair evidence gathering with reversible steps that reduce user impact." },
    { "nodeKey": "WAIT_OUTCOME", "nodeType": "OUTCOME", "heading": "Delay outcome", "situationText": "The error rate continues to rise while the team waits.", "lessonText": "When impact worsens, observation alone may be insufficient; choose a reversible mitigation and keep collecting evidence." },
    { "nodeKey": "ROLLBACK_OUTCOME", "nodeType": "OUTCOME", "heading": "Rollback result", "situationText": "The rollback restores latency, but hides the exact source of the regression.", "lessonText": "When impact warrants a fast rollback, follow it with evidence collection and a safe regression analysis." }
  ]
}
```
## Sourced company and job guidance (Phase 18)

All routes require authentication. Employer links are pointers to source pages; InterviewForge does not scrape job postings, claim a vacancy is open, or represent original practice questions as employer-authored.

- `GET /api/v1/companies/{companyId}/guidance` returns active guidance for an active company. Optional `roleId` must be an active role belonging to that company; when supplied, company-wide resources and resources for that role are returned.
- `GET /api/v1/admin/company-guidance` lists all records, including inactive records.
- `POST /api/v1/admin/company-guidance` creates a guidance record; `PUT /api/v1/admin/company-guidance/{id}` updates it; `DELETE /api/v1/admin/company-guidance/{id}` soft-deactivates it.

Input fields are `companyId`, optional `roleId`, `title`, `summary`, `resourceType` (`CAREERS_PAGE`, `JOB_SEARCH`, `INTERVIEW_GUIDANCE`), `sourceType` (`EMPLOYER_OFFICIAL`, `INTERVIEWFORGE_EDITORIAL`), `sourceLabel`, `sourceUrl` (HTTP/HTTPS only), optional `publishedOn`, required `lastVerifiedOn`, optional `validUntil`, and optional `active`. Dates use ISO `YYYY-MM-DD`. A role must belong to the selected company. Publication/verification dates cannot be in the future, publication cannot postdate verification, and validity cannot predate verification.

Responses include company/role names, source attribution, dates, active state, and `freshness`: `RECENTLY_VERIFIED` through 90 days after the last verification, `REVIEW_DUE` after 90 days, or `EXPIRED` when `validUntil` is before today (which takes precedence). These dates are editorial review metadata, not guarantees that the external page or a vacancy remains available. V15 seeds verified employer career/interview links for Amazon, Google, Infosys, Microsoft, and TCS; no individual vacancy is seeded.

## Voice mock interviews (Phase 19)

All routes require a bearer token and are scoped to the authenticated learner. Voice mode reuses the role-specific mock interview question bank and authored follow-up prompts. Speech recognition happens in the client browser; InterviewForge accepts transcript text only and has no audio upload endpoint. Browser speech recognition may be processed under the browser/provider's own policies; the frontend displays this before microphone use.

- `GET /api/v1/mock-interviews/privacy` — returns the API audio/transcript policy for the frontend to display before starting a voice session.
- `POST /api/v1/mock-interviews` accepts the existing `{ "roleId": "<uuid>", "questionCount": 5 }` with optional `"mode": "VOICE"`; omitted mode remains `TEXT`. Voice sessions return `audioStored: false` in the session summary.
- `POST /api/v1/mock-interviews/{sessionId}/answers` accepts the existing answer plus `"transcriptConsent": true`. Voice answers are rejected unless the learner explicitly consents after reviewing the transcript. The API stores the transcript and consent timestamp, never audio.
- `POST /api/v1/mock-interviews/{sessionId}/questions/{questionId}/follow-up` accepts `{ "answerText": "...", "transcriptConsent": true }` after the primary answer. It returns the stored answer timestamp; a follow-up can be answered once.
- `DELETE /api/v1/mock-interviews/{sessionId}` permanently deletes the owner's session and all its answer/follow-up transcripts. Other users receive `404`.

The existing typed-answer flow remains available as a fallback. Voice answer transcripts are editable in the browser before save and are limited to 10,000 characters; follow-up transcripts are limited to 5,000. Transcript consent timestamps are retained with saved voice answers; audio upload is rejected by absence of any audio endpoint and the database enforces `audio_stored = false`. The UI uses browser speech synthesis to speak prompts where available. V18 seeds five published text interview prompts for each active topic because the interview API deliberately selects `TEXT` prompts, while earlier catalog migrations seeded MCQs only. This provides at least five prompts for every role mapped to an active topic. This feature does not call an AI service or provide semantic voice/emotion scoring. It returns existing deterministic writing cues and author-provided follow-ups as coaching aids.

## Coding practice foundation (Phase 20)

All routes require authentication. V19 adds a seeded challenge catalog, sample-only test-case reads, and owner-scoped timed sessions. Hidden test inputs and expected outputs are never returned from problem detail.

- `GET /api/v1/coding/problems` — list active coding exercises and supported language labels.
- `GET /api/v1/coding/problems/{slug}` — read a problem statement, I/O format, and sample cases.
- `POST /api/v1/coding/sessions` — start a timed session with `{ "problemSlug": "two-sum" }`; the deadline is calculated by the backend.
- `GET /api/v1/coding/sessions/{sessionId}` — read only the authenticated owner's session; after the deadline, its status becomes `EXPIRED`.

This first backend increment does not accept or execute submitted code. The code-runner adapter, submission endpoints, result persistence, and frontend remain future Phase 20 work until an isolated provider is configured and explicitly enabled. The main API process will never execute learner code.

## Weekly goals and in-app reminders (Phase 21)

All endpoints require authentication and use the authenticated account's records.

- `GET /api/v1/goals/weekly` — return this ISO week’s target, answered questions, remaining questions, progress percentage, and 25/50/75/100% milestones.
- `PUT /api/v1/goals/weekly` — set `{ "questionsPerWeek": 20 }` (1–500). Progress counts answered practice questions and mock-interview answers from Monday through Sunday in the user's configured time zone.
- `GET /api/v1/reminders/preferences` and `PUT /api/v1/reminders/preferences` — read/update opt-in, IANA time zone, optional paired quiet-hour bounds, weekly-goal reminders, interview-date reminders, and days-before target (1–30). Reminders are disabled by default.
- `GET /api/v1/reminders?unreadOnly=false` — fetch up to 50 due in-app reminders and unread count. Opening this feed creates deduplicated weekly-goal or interview-date reminders when due.
- `PATCH /api/v1/reminders/{reminderId}/read` — mark an owned reminder read.

No email/SMS/push provider is used. Quiet hours delay the in-app reminder's scheduled visibility; reminders are surfaced when the authenticated client next reads the feed.

The same feed may include `APPLICATION_INTERVIEW` reminders for an application with `interviewOn` within the configured interview reminder window. They respect the existing enabled, time zone, quiet-hours, and interview-date preferences. A unique user/application-date constraint and stable reconciliation prevent duplicates. Changing or clearing an application's interview date updates/removes its application reminder; moving an application to `REJECTED` or `WITHDRAWN` removes it. If a profile interview-date reminder already covers that same date, the application-specific duplicate is suppressed. Deleting the application cascades its linked reminder.

## Bookmark lists (Phase 23)

All endpoints require authentication and scope list and bookmark reads/writes to the bearer-token owner. List names are required, trimmed, and limited to 80 characters; each user may create up to 20 lists. Each question can appear once in a list. A private note is optional and limited to 2,000 characters.

- `GET /api/v1/bookmark-lists` — list the caller's lists and bookmark counts.
- `POST /api/v1/bookmark-lists` — create `{ "name": "Revise before interview" }` (201).
- `PATCH /api/v1/bookmark-lists/{listId}` — rename a list with `{ "name": "..." }`.
- `DELETE /api/v1/bookmark-lists/{listId}` — delete the list and its bookmarks (204).
- `GET /api/v1/bookmark-lists/{listId}/questions` — list saved published-question summaries and private notes.
- `POST /api/v1/bookmark-lists/{listId}/questions` — add `{ "questionId": "<uuid>", "privateNote": "..." }` (201).
- `PATCH /api/v1/bookmark-lists/{listId}/questions/{questionId}` — replace/clear the private note using `{ "privateNote": "..." }`.
- `DELETE /api/v1/bookmark-lists/{listId}/questions/{questionId}` — remove a bookmark (204).

Missing or non-visible questions return `404`; a duplicate bookmark or list-count limit returns `409`. Another owner's list is indistinguishable from a missing list. Notes are visible only to their owner and are included in that user's JSON export. Account deletion cascades to lists and bookmarks.

## Question reports (Phase 23)

- `POST /api/v1/questions/{questionId}/reports` — submit `{ "reasonType": "WRONG", "reason": "..." }` for a currently published question. `reasonType` is `WRONG`, `UNCLEAR`, `OUTDATED`, or `OTHER`; the required reason is limited to 2,000 characters. Returns the report with status `OPEN` (201).
- `GET /api/v1/users/me/question-reports?page=0&size=20` — page through only the caller's reports.
- `GET /api/v1/users/me/question-reports/{reportId}` — read one of the caller's reports, including its status and any review note.

Only active, published, non-archived questions can be reported; otherwise the API returns `404`. A partial unique database index allows at most one `OPEN` report per user/question; a second open report returns `409`. Resolved or dismissed reports remain in the owner's history and JSON export. Reports and review notes are deleted with the reporting account; removing a reviewer sets the reviewer reference to null. Admin transitions are restricted to the admin-only review endpoint.

### Admin review queue

- `GET /api/v1/admin/question-reports?status=OPEN&reason=WRONG&page=0&size=20` — admin-only, deterministic pagination; either filter may be omitted. Page size is 1–100. Open reports sort before closed reports, then oldest first.
- `PATCH /api/v1/admin/question-reports/{reportId}` — admin-only body `{ "status": "RESOLVED", "reviewNote": "Corrected the explanation.", "unpublishQuestion": false }`. Status must be `RESOLVED` or `DISMISSED`, and a review note (1–2,000 characters) is required. Only `OPEN` reports can transition; a second transition returns `409`. `unpublishQuestion` defaults to false and must be explicitly true to set that question's `published` flag false.

The queue omits reporter identity and is inaccessible to students (`403`). It does not expose bookmark private notes. A resolved report's note/status is visible to its owner in report history.

## Application tracker (Phase 24)

All application routes require authentication and are scoped to the caller. Company and role names remain free text even when catalog links are also selected. A catalog role link must be active and belong to the selected active company. An application never represents a live or open vacancy.

- `POST /api/v1/applications` — create an application with `companyName`, `roleTitle`, optional `companyId`/`roleId`, optional paired `sourceUrl`/`sourceRetrievedOn`, optional `stage`, `appliedOn`, `interviewOn`, `notes`, and `outcome`. Stage defaults to `APPLIED` and accepts `APPLIED`, `SCREEN`, `TECHNICAL`, `ONSITE`, `OFFER`, `REJECTED`, or `WITHDRAWN`.
- `GET /api/v1/applications?stage=TECHNICAL&page=0&size=20` — list the caller's applications, optionally filtered by stage. Page size is 1–100.
- `GET /api/v1/applications/{id}` — read one application.
- `PUT /api/v1/applications/{id}` — replace editable company/role/source/date/note/outcome fields. Stage changes are performed through the stage-history endpoint described in the next Phase 24 increment.
- `GET /api/v1/applications/{id}/stage-history` — read the caller's immutable timestamped stage history, including the initial stage event.
- `PATCH /api/v1/applications/{id}/stage` — transition stage with `{ "stage": "ONSITE", "note": "Panel round scheduled" }`. Notes are optional and limited to 1,000 characters. Invalid or backward transitions return `409`.
- `DELETE /api/v1/applications/{id}` — delete an application and its owner-scoped child data (204).

Company name is limited to 160 characters, role title to 200, notes to 5,000, and outcome to 2,000. Source URL/date must be provided together; URL must be a valid HTTP(S) URL and retrieval date cannot be in the future. Applied date cannot be in the future. When source metadata exists, `sourceFreshness` is `RECENTLY_RETRIEVED` for the last 30 days and `REVIEW_DUE` afterwards; this does not assert that a job is still open.

Stage history is append-only; there is no endpoint to edit or delete individual entries. The initial stage creates an entry with no `fromStage`. Allowed transitions are forward-only: `APPLIED` → `SCREEN`, `TECHNICAL`, `ONSITE`, `REJECTED`, or `WITHDRAWN`; `SCREEN` → `TECHNICAL`, `ONSITE`, `OFFER`, `REJECTED`, or `WITHDRAWN`; `TECHNICAL` → `ONSITE`, `OFFER`, `REJECTED`, or `WITHDRAWN`; `ONSITE` → `OFFER`, `REJECTED`, or `WITHDRAWN`; `OFFER` → `REJECTED` or `WITHDRAWN`. `REJECTED` and `WITHDRAWN` are terminal. Skipping interview rounds is allowed, but moving backward or repeating the current stage is rejected.

### Application interview logs

- `POST /api/v1/applications/{applicationId}/interviews` — add an interview record with `interviewAt` (ISO-8601 timestamp), `roundType` (1–40 characters), optional `reflectionNote` (up to 5,000 characters), and up to 30 question entries. Each entry requires a `questionText` (up to 2,000 characters) and may include a `questionId` for a currently published question.
- `GET /api/v1/applications/{applicationId}/interviews` and `GET /api/v1/applications/{applicationId}/interviews/{interviewId}` — list/read only the authenticated owner's logs.
- `PUT /api/v1/applications/{applicationId}/interviews/{interviewId}` — replace the record and its asked-question entries.
- `DELETE /api/v1/applications/{applicationId}/interviews/{interviewId}` — permanently delete the log (204).

Question text is retained as the learner's snapshot even when linked to a catalog question; if that catalog question is later deleted, the optional link becomes null. Interview notes and questions are private, owner-scoped, included in account JSON export, and cascaded on account/application deletion.
