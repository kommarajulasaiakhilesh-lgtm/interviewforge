package com.interviewforge.user;

import java.util.List;
import org.springframework.stereotype.Component;

/** Inventory of account-owned tables, export dispositions, and their JSON export queries. */
@Component
public class OwnedDataRegistry {
    private final List<OwnedDataTable> tables = List.of(
            new OwnedDataTable("user_profiles", true, "profile", null,
                    "SELECT to_jsonb(t)::text FROM user_profiles t WHERE t.user_id = ?"),
            new OwnedDataTable("auth_sessions", true, null, "Credential/session state is sensitive and never exported.", null),
            new OwnedDataTable("practice_sessions", true, "practiceSessions", null,
                    "SELECT to_jsonb(t)::text FROM practice_sessions t WHERE t.user_id = ? ORDER BY t.started_at, t.id"),
            new OwnedDataTable("mock_interview_sessions", true, "mockInterviewSessions", null,
                    "SELECT to_jsonb(t)::text FROM mock_interview_sessions t WHERE t.user_id = ? ORDER BY t.started_at, t.id"),
            new OwnedDataTable("user_question_reviews", true, "questionReviews", null,
                    "SELECT to_jsonb(t)::text FROM user_question_reviews t WHERE t.user_id = ? ORDER BY t.question_id"),
            new OwnedDataTable("workplace_case_sessions", true, "workplaceCaseSessions", null,
                    "SELECT to_jsonb(t)::text FROM workplace_case_sessions t WHERE t.user_id = ? ORDER BY t.started_at, t.id"),
            new OwnedDataTable("experience_stories", true, "experienceStories", null,
                    "SELECT to_jsonb(t)::text FROM experience_stories t WHERE t.user_id = ? ORDER BY t.created_at, t.id"),
            new OwnedDataTable("coding_sessions", true, "codingSessions", null,
                    "SELECT to_jsonb(t)::text FROM coding_sessions t WHERE t.user_id = ? ORDER BY t.started_at, t.id"),
            new OwnedDataTable("user_weekly_goals", true, "weeklyGoal", null,
                    "SELECT to_jsonb(t)::text FROM user_weekly_goals t WHERE t.user_id = ?"),
            new OwnedDataTable("user_reminder_preferences", true, "reminderPreferences", null,
                    "SELECT to_jsonb(t)::text FROM user_reminder_preferences t WHERE t.user_id = ?"),
            new OwnedDataTable("in_app_reminders", true, "reminders", null,
                    "SELECT to_jsonb(t)::text FROM in_app_reminders t WHERE t.user_id = ? ORDER BY t.created_at, t.id"),
            new OwnedDataTable("bookmark_lists", true, "bookmarkLists", null,
                    "SELECT to_jsonb(t)::text FROM bookmark_lists t WHERE t.user_id = ? ORDER BY t.created_at, t.id"),
            new OwnedDataTable("bookmarked_questions", true, "bookmarkedQuestions", null,
                    "SELECT to_jsonb(t)::text FROM bookmarked_questions t WHERE t.user_id = ? ORDER BY t.created_at, t.list_id, t.question_id"),
            new OwnedDataTable("question_reports", true, "questionReports", null,
                    "SELECT (to_jsonb(t) - 'reviewed_by')::text FROM question_reports t WHERE t.user_id = ? ORDER BY t.created_at, t.id"),
            new OwnedDataTable("job_applications", true, "jobApplications", null,
                    "SELECT to_jsonb(t)::text FROM job_applications t WHERE t.user_id = ? ORDER BY t.created_at, t.id"),
            new OwnedDataTable("application_stage_history", true, "applicationStageHistory", null,
                    "SELECT to_jsonb(t)::text FROM application_stage_history t WHERE t.user_id = ? ORDER BY t.changed_at, t.id"),
            new OwnedDataTable("application_interviews", true, "applicationInterviews", null,
                    "SELECT to_jsonb(t)::text FROM application_interviews t WHERE t.user_id = ? ORDER BY t.interview_at, t.id"),
            new OwnedDataTable("application_interview_questions", true, "applicationInterviewQuestions", null,
                    "SELECT to_jsonb(t)::text FROM application_interview_questions t WHERE t.user_id = ? ORDER BY t.interview_id, t.position"),
            new OwnedDataTable("practice_session_items", false, "practiceSessionItems", null,
                    "SELECT to_jsonb(i)::text FROM practice_session_items i JOIN practice_sessions s ON s.id = i.session_id WHERE s.user_id = ? ORDER BY s.started_at, i.position"),
            new OwnedDataTable("mock_interview_items", false, "mockInterviewItems", null,
                    "SELECT to_jsonb(i)::text FROM mock_interview_items i JOIN mock_interview_sessions s ON s.id = i.session_id WHERE s.user_id = ? ORDER BY s.started_at, i.position"),
            new OwnedDataTable("workplace_case_decisions", false, "workplaceCaseDecisions", null,
                    "SELECT to_jsonb(d)::text FROM workplace_case_decisions d JOIN workplace_case_sessions s ON s.id = d.session_id WHERE s.user_id = ? ORDER BY s.started_at, d.position"),
            new OwnedDataTable("experience_story_skills", false, "experienceStorySkills", null,
                    "SELECT jsonb_build_object('story_id', l.story_id, 'skill_id', l.skill_id, 'skill_name', k.name)::text FROM experience_story_skills l JOIN experience_stories s ON s.id = l.story_id JOIN skills k ON k.id = l.skill_id WHERE s.user_id = ? ORDER BY l.story_id, k.name"));

    public List<OwnedDataTable> tables() { return tables; }

    public record OwnedDataTable(String tableName, boolean directUserAccountForeignKey,
            String exportKey, String exportExclusionReason, String exportSql) {
        public boolean includedInExport() { return exportKey != null; }
    }
}
