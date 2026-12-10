ALTER TABLE user_profiles
    ADD COLUMN job_posting_url VARCHAR(1000),
    ADD COLUMN job_posting_retrieved_on DATE,
    ADD CONSTRAINT user_profiles_job_posting_source_check CHECK (
        (job_posting_url IS NULL AND job_posting_retrieved_on IS NULL)
        OR (job_posting_url IS NOT NULL AND job_posting_retrieved_on IS NOT NULL)
    ),
    ADD CONSTRAINT user_profiles_job_posting_url_scheme_check CHECK (
        job_posting_url IS NULL OR job_posting_url ~* '^https?://[^[:space:]]+$'
    );
