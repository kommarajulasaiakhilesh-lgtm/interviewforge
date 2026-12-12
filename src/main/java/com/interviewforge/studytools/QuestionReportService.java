package com.interviewforge.studytools;

import com.interviewforge.questionbank.ResourceNotFoundException;
import com.interviewforge.studytools.QuestionReportDtos.PageResponse;
import com.interviewforge.studytools.QuestionReportDtos.ReportResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuestionReportService {
    private static final String SELECT_REPORT = "SELECT r.id,r.question_id,q.title,r.reason_type,r.reason,r.status,"
            + "r.admin_note,r.created_at,r.updated_at,r.reviewed_at FROM question_reports r "
            + "JOIN questions q ON q.id=r.question_id ";
    private static final RowMapper<ReportResponse> ROW_MAPPER = QuestionReportService::map;
    private final JdbcTemplate jdbc;

    public QuestionReportService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional
    public ReportResponse submit(UUID userId, UUID questionId, QuestionReportReason reasonType, String reason) {
        boolean visible = Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM questions q "
                + "JOIN topics t ON t.id=q.topic_id WHERE q.id=? AND q.published=true AND q.archived=false AND t.active=true)",
                Boolean.class, questionId));
        if (!visible) throw new ResourceNotFoundException("Published question", questionId);
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        try {
            jdbc.update("INSERT INTO question_reports(id,user_id,question_id,reason_type,reason,status,created_at,updated_at) "
                    + "VALUES (?,?,?,?,?,'OPEN',?,?)", id, userId, questionId, reasonType.name(), reason.trim(), now, now);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateOpenQuestionReportException();
        }
        return owned(userId, id);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> listOwned(UUID userId, int page, int size) {
        long total = jdbc.queryForObject("SELECT count(*) FROM question_reports WHERE user_id=?", Long.class, userId);
        List<ReportResponse> content = jdbc.query(SELECT_REPORT + "WHERE r.user_id=? ORDER BY r.created_at DESC,r.id LIMIT ? OFFSET ?",
                ROW_MAPPER, userId, size, (long) page * size);
        return page(content, page, size, total);
    }

    @Transactional(readOnly = true)
    public ReportResponse getOwned(UUID userId, UUID reportId) { return owned(userId, reportId); }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> listQueue(QuestionReportStatus status, QuestionReportReason reason,
            int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE true");
        List<Object> args = new ArrayList<>();
        if (status != null) { where.append(" AND r.status=?"); args.add(status.name()); }
        if (reason != null) { where.append(" AND r.reason_type=?"); args.add(reason.name()); }
        Long total = jdbc.queryForObject("SELECT count(*) FROM question_reports r" + where, Long.class, args.toArray());
        args.add(size);
        args.add((long) page * size);
        List<ReportResponse> content = jdbc.query(SELECT_REPORT + where
                + " ORDER BY CASE WHEN r.status='OPEN' THEN 0 ELSE 1 END,r.created_at,r.id LIMIT ? OFFSET ?",
                ROW_MAPPER, args.toArray());
        return page(content, page, size, total == null ? 0 : total);
    }

    @Transactional
    public ReportResponse review(UUID adminId, UUID reportId, QuestionReportStatus targetStatus,
            String reviewNote, boolean unpublishQuestion) {
        if (targetStatus != QuestionReportStatus.RESOLVED && targetStatus != QuestionReportStatus.DISMISSED)
            throw new QuestionReportTransitionException();
        UUID questionId = jdbc.query("SELECT question_id FROM question_reports WHERE id=? AND status='OPEN' FOR UPDATE",
                rs -> rs.next() ? rs.getObject(1, UUID.class) : null, reportId);
        if (questionId == null) {
            boolean exists = Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM question_reports WHERE id=?)",
                    Boolean.class, reportId));
            if (!exists) throw new ResourceNotFoundException("Question report", reportId);
            throw new QuestionReportTransitionException();
        }
        Instant now = Instant.now();
        int changed = jdbc.update("UPDATE question_reports SET status=?,admin_note=?,reviewed_by=?,updated_at=?,reviewed_at=? "
                + "WHERE id=? AND status='OPEN'", targetStatus.name(), normalize(reviewNote), adminId, now, now, reportId);
        if (changed != 1) throw new QuestionReportTransitionException();
        if (unpublishQuestion) jdbc.update("UPDATE questions SET published=false,updated_at=? WHERE id=?", now, questionId);
        return any(reportId);
    }

    private ReportResponse owned(UUID userId, UUID reportId) {
        return jdbc.query(SELECT_REPORT + "WHERE r.user_id=? AND r.id=?", rs -> rs.next() ? map(rs) : null,
                userId, reportId);
    }

    private ReportResponse any(UUID reportId) {
        return jdbc.query(SELECT_REPORT + "WHERE r.id=?", rs -> rs.next() ? map(rs) : null, reportId);
    }

    private String normalize(String note) { return note == null || note.isBlank() ? null : note.trim(); }
    private static ReportResponse map(ResultSet rs, int row) throws SQLException { return map(rs); }
    private static ReportResponse map(ResultSet rs) throws SQLException {
        return new ReportResponse(rs.getObject("id", UUID.class), rs.getObject("question_id", UUID.class),
                rs.getString("title"), QuestionReportReason.valueOf(rs.getString("reason_type")), rs.getString("reason"),
                QuestionReportStatus.valueOf(rs.getString("status")), rs.getString("admin_note"),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant(),
                rs.getTimestamp("reviewed_at") == null ? null : rs.getTimestamp("reviewed_at").toInstant());
    }
    private PageResponse<ReportResponse> page(List<ReportResponse> content, int page, int size, long total) {
        return new PageResponse<>(content, page, size, total, (int) ((total + size - 1) / size));
    }
}
