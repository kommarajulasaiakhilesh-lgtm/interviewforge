CREATE TABLE user_weekly_goals (
    user_id UUID PRIMARY KEY REFERENCES user_accounts(id) ON DELETE CASCADE,
    target_questions INTEGER NOT NULL DEFAULT 20 CHECK (target_questions BETWEEN 1 AND 500),
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE user_reminder_preferences (
    user_id UUID PRIMARY KEY REFERENCES user_accounts(id) ON DELETE CASCADE,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    time_zone VARCHAR(64) NOT NULL DEFAULT 'UTC',
    quiet_hours_start TIME,
    quiet_hours_end TIME,
    weekly_goal_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    interview_date_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    interview_days_before SMALLINT NOT NULL DEFAULT 7 CHECK (interview_days_before BETWEEN 1 AND 30),
    updated_at TIMESTAMPTZ NOT NULL,
    CHECK ((quiet_hours_start IS NULL AND quiet_hours_end IS NULL)
        OR (quiet_hours_start IS NOT NULL AND quiet_hours_end IS NOT NULL))
);

CREATE TABLE in_app_reminders (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    reminder_type VARCHAR(32) NOT NULL CHECK (reminder_type IN ('WEEKLY_GOAL_NUDGE', 'WEEKLY_GOAL_REACHED', 'INTERVIEW_DATE')),
    title VARCHAR(160) NOT NULL,
    message VARCHAR(500) NOT NULL,
    dedupe_key VARCHAR(140) NOT NULL,
    scheduled_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    read_at TIMESTAMPTZ,
    UNIQUE (user_id, dedupe_key)
);

CREATE INDEX in_app_reminders_feed_idx ON in_app_reminders(user_id, scheduled_at DESC);
CREATE INDEX in_app_reminders_unread_idx ON in_app_reminders(user_id, read_at, scheduled_at);
