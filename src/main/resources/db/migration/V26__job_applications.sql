CREATE TABLE job_applications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    company_name VARCHAR(160) NOT NULL CHECK (length(trim(company_name)) > 0),
    company_id UUID REFERENCES companies(id) ON DELETE SET NULL,
    role_title VARCHAR(200) NOT NULL CHECK (length(trim(role_title)) > 0),
    role_id UUID REFERENCES company_roles(id) ON DELETE SET NULL,
    source_url VARCHAR(1000),
    source_retrieved_on DATE,
    stage VARCHAR(16) NOT NULL DEFAULT 'APPLIED'
        CHECK (stage IN ('APPLIED','SCREEN','TECHNICAL','ONSITE','OFFER','REJECTED','WITHDRAWN')),
    applied_on DATE,
    interview_on DATE,
    notes VARCHAR(5000),
    outcome VARCHAR(2000),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT job_applications_source_pair CHECK ((source_url IS NULL) = (source_retrieved_on IS NULL)),
    CONSTRAINT job_applications_role_company_check CHECK (role_id IS NULL OR company_id IS NOT NULL)
);

CREATE INDEX job_applications_owner_stage_idx ON job_applications(user_id, stage, updated_at DESC);
CREATE INDEX job_applications_owner_created_idx ON job_applications(user_id, created_at DESC, id);
