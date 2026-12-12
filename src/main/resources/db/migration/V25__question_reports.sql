CREATE TABLE question_reports (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    reason_type VARCHAR(16) NOT NULL CHECK (reason_type IN ('WRONG', 'UNCLEAR', 'OUTDATED', 'OTHER')),
    reason TEXT NOT NULL CHECK (length(trim(reason)) BETWEEN 1 AND 2000),
    status VARCHAR(16) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'RESOLVED', 'DISMISSED')),
    admin_note VARCHAR(2000),
    reviewed_by UUID REFERENCES user_accounts(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    reviewed_at TIMESTAMPTZ
);

CREATE UNIQUE INDEX question_reports_one_open_per_user_question
    ON question_reports(user_id, question_id) WHERE status = 'OPEN';
CREATE INDEX question_reports_owner_created_idx ON question_reports(user_id, created_at DESC, id);
CREATE INDEX question_reports_queue_idx ON question_reports(status, created_at, id);
