CREATE TABLE application_interviews (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    interview_at TIMESTAMPTZ NOT NULL,
    round_type VARCHAR(40) NOT NULL CHECK (length(trim(round_type)) > 0),
    reflection_note VARCHAR(5000),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT application_interviews_id_user_unique UNIQUE (id, user_id),
    CONSTRAINT application_interviews_application_owner_fk
        FOREIGN KEY (application_id, user_id) REFERENCES job_applications(id, user_id) ON DELETE CASCADE
);

CREATE INDEX application_interviews_app_date_idx ON application_interviews(user_id, application_id, interview_at DESC);

CREATE TABLE application_interview_questions (
    id UUID PRIMARY KEY,
    interview_id UUID NOT NULL,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    position SMALLINT NOT NULL CHECK (position BETWEEN 1 AND 30),
    question_text VARCHAR(2000) NOT NULL CHECK (length(trim(question_text)) > 0),
    question_id UUID REFERENCES questions(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT application_interview_questions_position_unique UNIQUE (interview_id, position),
    CONSTRAINT application_interview_questions_interview_owner_fk
        FOREIGN KEY (interview_id, user_id) REFERENCES application_interviews(id, user_id) ON DELETE CASCADE
);

CREATE INDEX application_interview_questions_owner_idx ON application_interview_questions(user_id, interview_id, position);
