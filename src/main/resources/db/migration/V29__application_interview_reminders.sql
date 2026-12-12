ALTER TABLE in_app_reminders
    DROP CONSTRAINT in_app_reminders_reminder_type_check,
    ADD CONSTRAINT in_app_reminders_reminder_type_check
        CHECK (reminder_type IN ('WEEKLY_GOAL_NUDGE','WEEKLY_GOAL_REACHED','INTERVIEW_DATE','APPLICATION_INTERVIEW')),
    ADD COLUMN application_id UUID,
    ADD COLUMN application_interview_date DATE,
    ADD CONSTRAINT in_app_reminders_application_owner_fk
        FOREIGN KEY (application_id, user_id) REFERENCES job_applications(id, user_id) ON DELETE CASCADE,
    ADD CONSTRAINT in_app_reminders_application_fields_check
        CHECK ((reminder_type = 'APPLICATION_INTERVIEW' AND application_id IS NOT NULL
                    AND application_interview_date IS NOT NULL)
            OR (reminder_type <> 'APPLICATION_INTERVIEW' AND application_id IS NULL
                    AND application_interview_date IS NULL));

CREATE UNIQUE INDEX in_app_reminders_application_date_unique
    ON in_app_reminders(user_id, application_interview_date)
    WHERE reminder_type = 'APPLICATION_INTERVIEW';

CREATE INDEX in_app_reminders_application_owner_idx
    ON in_app_reminders(user_id, application_id)
    WHERE application_id IS NOT NULL;
