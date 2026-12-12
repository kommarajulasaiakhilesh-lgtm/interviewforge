package com.interviewforge.application;

import com.interviewforge.application.ApplicationInterviewDtos.AskedQuestionRequest;
import com.interviewforge.application.ApplicationInterviewDtos.AskedQuestionResponse;
import com.interviewforge.application.ApplicationInterviewDtos.InterviewRequest;
import com.interviewforge.application.ApplicationInterviewDtos.InterviewResponse;
import com.interviewforge.questionbank.ResourceNotFoundException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationInterviewService {
    private final JdbcTemplate jdbc;
    public ApplicationInterviewService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional
    public InterviewResponse create(UUID userId, UUID applicationId, InterviewRequest request) {
        requireApplication(userId, applicationId);
        validateQuestionLinks(request.questions());
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO application_interviews(id,application_id,user_id,interview_at,round_type,reflection_note,created_at,updated_at) "
                + "VALUES (?,?,?,?,?,?,?,?)", id, applicationId, userId, request.interviewAt(), request.roundType().trim(),
                clean(request.reflectionNote()), now, now);
        saveQuestions(userId, id, request.questions(), now);
        return get(userId, applicationId, id);
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> list(UUID userId, UUID applicationId) {
        requireApplication(userId, applicationId);
        List<UUID> ids = jdbc.query("SELECT id FROM application_interviews WHERE user_id=? AND application_id=? "
                        + "ORDER BY interview_at DESC,id", (rs, row) -> rs.getObject(1, UUID.class), userId, applicationId);
        return ids.stream().map(id -> get(userId, applicationId, id)).toList();
    }

    @Transactional(readOnly = true)
    public InterviewResponse get(UUID userId, UUID applicationId, UUID interviewId) {
        InterviewBase base = jdbc.query("SELECT id,application_id,interview_at,round_type,reflection_note,created_at,updated_at "
                        + "FROM application_interviews WHERE user_id=? AND application_id=? AND id=?",
                rs -> rs.next() ? mapBase(rs) : null, userId, applicationId, interviewId);
        if (base == null) throw new ResourceNotFoundException("Interview log", interviewId);
        List<AskedQuestionResponse> questions = jdbc.query("SELECT id,position,question_text,question_id,created_at "
                        + "FROM application_interview_questions WHERE user_id=? AND interview_id=? ORDER BY position",
                (rs, row) -> new AskedQuestionResponse(rs.getObject("id", UUID.class), rs.getInt("position"),
                        rs.getString("question_text"), rs.getObject("question_id", UUID.class), rs.getTimestamp("created_at").toInstant()),
                userId, interviewId);
        return new InterviewResponse(base.id(), base.applicationId(), base.interviewAt(), base.roundType(),
                base.reflectionNote(), questions, base.createdAt(), base.updatedAt());
    }

    @Transactional
    public InterviewResponse update(UUID userId, UUID applicationId, UUID interviewId, InterviewRequest request) {
        requireApplication(userId, applicationId);
        validateQuestionLinks(request.questions());
        Instant now = Instant.now();
        int count = jdbc.update("UPDATE application_interviews SET interview_at=?,round_type=?,reflection_note=?,updated_at=? "
                        + "WHERE user_id=? AND application_id=? AND id=?", request.interviewAt(), request.roundType().trim(),
                clean(request.reflectionNote()), now, userId, applicationId, interviewId);
        if (count == 0) throw new ResourceNotFoundException("Interview log", interviewId);
        jdbc.update("DELETE FROM application_interview_questions WHERE user_id=? AND interview_id=?", userId, interviewId);
        saveQuestions(userId, interviewId, request.questions(), now);
        return get(userId, applicationId, interviewId);
    }

    @Transactional
    public void delete(UUID userId, UUID applicationId, UUID interviewId) {
        requireApplication(userId, applicationId);
        if (jdbc.update("DELETE FROM application_interviews WHERE user_id=? AND application_id=? AND id=?",
                userId, applicationId, interviewId) == 0) throw new ResourceNotFoundException("Interview log", interviewId);
    }

    private void requireApplication(UUID userId, UUID applicationId) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM job_applications WHERE user_id=? AND id=?)",
                Boolean.class, userId, applicationId))) throw new ResourceNotFoundException("Application", applicationId);
    }

    private void validateQuestionLinks(List<AskedQuestionRequest> requests) {
        if (requests == null) return;
        for (AskedQuestionRequest request : requests) {
            if (request.questionId() != null && !Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM questions q "
                    + "JOIN topics t ON t.id=q.topic_id WHERE q.id=? AND q.published=true AND q.archived=false AND t.active=true)",
                    Boolean.class, request.questionId()))) throw new ResourceNotFoundException("Published question", request.questionId());
        }
    }

    private void saveQuestions(UUID userId, UUID interviewId, List<AskedQuestionRequest> requests, Instant now) {
        if (requests == null) return;
        int position = 1;
        for (AskedQuestionRequest request : requests) {
            jdbc.update("INSERT INTO application_interview_questions(id,interview_id,user_id,position,question_text,question_id,created_at) "
                            + "VALUES (?,?,?,?,?,?,?)", UUID.randomUUID(), interviewId, userId, position++,
                    request.questionText().trim(), request.questionId(), now);
        }
    }

    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private InterviewBase mapBase(ResultSet rs) throws SQLException {
        return new InterviewBase(rs.getObject("id", UUID.class), rs.getObject("application_id", UUID.class),
                rs.getTimestamp("interview_at").toInstant(), rs.getString("round_type"), rs.getString("reflection_note"),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());
    }
    private record InterviewBase(UUID id, UUID applicationId, Instant interviewAt, String roundType,
            String reflectionNote, Instant createdAt, Instant updatedAt) { }
}
