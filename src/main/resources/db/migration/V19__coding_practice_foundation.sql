CREATE TABLE coding_problems (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    title VARCHAR(160) NOT NULL,
    difficulty VARCHAR(12) NOT NULL CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    statement TEXT NOT NULL,
    input_format TEXT NOT NULL,
    output_format TEXT NOT NULL,
    time_limit_minutes INTEGER NOT NULL CHECK (time_limit_minutes BETWEEN 5 AND 180),
    supported_languages JSONB NOT NULL CHECK (jsonb_typeof(supported_languages) = 'array'),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE coding_test_cases (
    id UUID PRIMARY KEY,
    problem_id UUID NOT NULL REFERENCES coding_problems(id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position > 0),
    input_text TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    sample BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (problem_id, position)
);

CREATE TABLE coding_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    problem_id UUID NOT NULL REFERENCES coding_problems(id),
    status VARCHAR(16) NOT NULL CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'EXPIRED')),
    started_at TIMESTAMPTZ NOT NULL,
    deadline_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    CHECK (deadline_at > started_at),
    CHECK ((status = 'COMPLETED' AND completed_at IS NOT NULL) OR status <> 'COMPLETED')
);

CREATE INDEX coding_sessions_user_started_idx ON coding_sessions(user_id, started_at DESC);
CREATE INDEX coding_test_cases_problem_sample_idx ON coding_test_cases(problem_id, sample, position);

INSERT INTO coding_problems (id, slug, title, difficulty, statement, input_format, output_format,
                             time_limit_minutes, supported_languages, active, created_at, updated_at)
VALUES
    (md5('interviewforge-coding:two-sum')::uuid, 'two-sum', 'Two Sum', 'EASY',
     'Given a list of integers and a target value, return the zero-based indices of two distinct values whose sum equals the target. Assume exactly one solution exists. Do not use the same list element twice.',
     'Line 1: space-separated integers. Line 2: target integer.',
     'Print the two zero-based indices in ascending order, separated by one space.', 20, '["PYTHON", "JAVA"]'::jsonb, TRUE, now(), now()),
    (md5('interviewforge-coding:valid-palindrome')::uuid, 'valid-palindrome', 'Valid Palindrome', 'EASY',
     'Determine whether a string is a palindrome after converting letters to lowercase and removing every character that is not a letter or digit.',
     'One line containing the input string.',
     'Print true if the normalized string is a palindrome; otherwise print false.', 20, '["PYTHON", "JAVA"]'::jsonb, TRUE, now(), now()),
    (md5('interviewforge-coding:merge-intervals')::uuid, 'merge-intervals', 'Merge Intervals', 'MEDIUM',
     'Given a list of closed integer intervals, merge all overlapping intervals and return the resulting non-overlapping intervals sorted by start value.',
     'Line 1: number of intervals. The next lines each contain start and end integers.',
     'Print one merged interval per line as two space-separated integers.', 35, '["PYTHON", "JAVA"]'::jsonb, TRUE, now(), now())
ON CONFLICT (slug) DO NOTHING;

INSERT INTO coding_test_cases (id, problem_id, position, input_text, expected_output, sample)
VALUES
    (md5('interviewforge-case:two-sum:1')::uuid, md5('interviewforge-coding:two-sum')::uuid, 1, '4 7 2 9\n9', '0 3', TRUE),
    (md5('interviewforge-case:two-sum:2')::uuid, md5('interviewforge-coding:two-sum')::uuid, 2, '3 2 4\n6', '1 2', TRUE),
    (md5('interviewforge-case:two-sum:3')::uuid, md5('interviewforge-coding:two-sum')::uuid, 3, '3 3\n6', '0 1', FALSE),
    (md5('interviewforge-case:palindrome:1')::uuid, md5('interviewforge-coding:valid-palindrome')::uuid, 1, 'A man, a plan, a canal: Panama', 'true', TRUE),
    (md5('interviewforge-case:palindrome:2')::uuid, md5('interviewforge-coding:valid-palindrome')::uuid, 2, 'race a car', 'false', TRUE),
    (md5('interviewforge-case:palindrome:3')::uuid, md5('interviewforge-coding:valid-palindrome')::uuid, 3, '.,', 'true', FALSE),
    (md5('interviewforge-case:intervals:1')::uuid, md5('interviewforge-coding:merge-intervals')::uuid, 1, '4\n1 3\n2 6\n8 10\n15 18', '1 6\n8 10\n15 18', TRUE),
    (md5('interviewforge-case:intervals:2')::uuid, md5('interviewforge-coding:merge-intervals')::uuid, 2, '2\n1 4\n4 5', '1 5', TRUE),
    (md5('interviewforge-case:intervals:3')::uuid, md5('interviewforge-coding:merge-intervals')::uuid, 3, '3\n1 10\n2 3\n4 8', '1 10', FALSE)
ON CONFLICT (id) DO NOTHING;
