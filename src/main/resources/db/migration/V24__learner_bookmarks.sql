CREATE TABLE bookmark_lists (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT bookmark_lists_name_nonblank CHECK (length(trim(name)) > 0),
    CONSTRAINT bookmark_lists_owner_name_unique UNIQUE (user_id, name),
    CONSTRAINT bookmark_lists_id_user_unique UNIQUE (id, user_id)
);

CREATE INDEX bookmark_lists_user_updated_idx ON bookmark_lists(user_id, updated_at DESC);

CREATE TABLE bookmarked_questions (
    list_id UUID NOT NULL,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    private_note VARCHAR(2000),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (list_id, question_id),
    CONSTRAINT bookmarked_questions_list_owner_fk
        FOREIGN KEY (list_id, user_id) REFERENCES bookmark_lists(id, user_id) ON DELETE CASCADE
);

CREATE INDEX bookmarked_questions_user_created_idx ON bookmarked_questions(user_id, created_at DESC);
