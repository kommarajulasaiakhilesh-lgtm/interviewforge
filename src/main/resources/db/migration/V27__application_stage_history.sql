ALTER TABLE job_applications
    ADD CONSTRAINT job_applications_id_user_unique UNIQUE (id, user_id);

CREATE TABLE application_stage_history (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    from_stage VARCHAR(16) CHECK (from_stage IS NULL OR from_stage IN
        ('APPLIED','SCREEN','TECHNICAL','ONSITE','OFFER','REJECTED','WITHDRAWN')),
    to_stage VARCHAR(16) NOT NULL CHECK (to_stage IN
        ('APPLIED','SCREEN','TECHNICAL','ONSITE','OFFER','REJECTED','WITHDRAWN')),
    change_note VARCHAR(1000),
    changed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT application_stage_history_not_same CHECK (from_stage IS NULL OR from_stage <> to_stage),
    CONSTRAINT application_stage_history_application_owner_fk
        FOREIGN KEY (application_id, user_id) REFERENCES job_applications(id, user_id) ON DELETE CASCADE
);

CREATE INDEX application_stage_history_owner_idx ON application_stage_history(user_id, changed_at, id);
CREATE INDEX application_stage_history_application_idx ON application_stage_history(application_id, changed_at, id);

INSERT INTO application_stage_history(id,application_id,user_id,from_stage,to_stage,change_note,changed_at)
SELECT gen_random_uuid(),id,user_id,NULL,stage,NULL,created_at FROM job_applications;
