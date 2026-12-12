package com.interviewforge.application;

import com.interviewforge.application.ApplicationDtos.CreateRequest;
import com.interviewforge.application.ApplicationDtos.PageResponse;
import com.interviewforge.application.ApplicationDtos.Response;
import com.interviewforge.application.ApplicationDtos.StageHistoryResponse;
import com.interviewforge.application.ApplicationDtos.UpdateRequest;
import com.interviewforge.questionbank.ResourceNotFoundException;
import com.interviewforge.goal.ApplicationInterviewReminderCoordinator;
import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {
    private static final String SELECT = "SELECT id,company_name,company_id,role_title,role_id,source_url,source_retrieved_on,"
            + "stage,applied_on,interview_on,notes,outcome,created_at,updated_at FROM job_applications ";
    private static final RowMapper<Response> MAPPER = ApplicationService::map;
    private final JdbcTemplate jdbc;
    private final ApplicationInterviewReminderCoordinator interviewReminders;

    public ApplicationService(JdbcTemplate jdbc, ApplicationInterviewReminderCoordinator interviewReminders) {
        this.jdbc = jdbc;
        this.interviewReminders = interviewReminders;
    }

    @Transactional
    public Response create(UUID userId, CreateRequest request) {
        validate(request.companyId(), request.roleId(), request.sourceUrl(), request.sourceRetrievedOn(), request.appliedOn());
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO job_applications(id,user_id,company_name,company_id,role_title,role_id,source_url,"
                        + "source_retrieved_on,stage,applied_on,interview_on,notes,outcome,created_at,updated_at) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                id, userId, request.companyName().trim(), request.companyId(), request.roleTitle().trim(), request.roleId(),
                cleanUrl(request.sourceUrl()), request.sourceRetrievedOn(),
                request.stage() == null ? ApplicationStage.APPLIED.name() : request.stage().name(), request.appliedOn(),
                request.interviewOn(), clean(request.notes()), clean(request.outcome()), now, now);
        ApplicationStage initialStage = request.stage() == null ? ApplicationStage.APPLIED : request.stage();
        jdbc.update("INSERT INTO application_stage_history(id,application_id,user_id,from_stage,to_stage,changed_at) "
                + "VALUES (?,?,?,NULL,?,?)", UUID.randomUUID(), id, userId, initialStage.name(), now);
        interviewReminders.reconcile(userId);
        return get(userId, id);
    }

    @Transactional(readOnly = true)
    public PageResponse<Response> list(UUID userId, ApplicationStage stage, int page, int size) {
        String where = stage == null ? "WHERE user_id=?" : "WHERE user_id=? AND stage=?";
        Object[] filters = stage == null ? new Object[] { userId } : new Object[] { userId, stage.name() };
        Long total = jdbc.queryForObject("SELECT count(*) FROM job_applications " + where, Long.class, filters);
        List<Object> args = new ArrayList<>(List.of(filters));
        args.add(size);
        args.add((long) page * size);
        List<Response> rows = jdbc.query(SELECT + where + " ORDER BY updated_at DESC,id LIMIT ? OFFSET ?", MAPPER, args.toArray());
        long count = total == null ? 0 : total;
        return new PageResponse<>(rows, page, size, count, (int) ((count + size - 1) / size));
    }

    @Transactional(readOnly = true)
    public Response get(UUID userId, UUID applicationId) {
        Response response = jdbc.query(SELECT + "WHERE user_id=? AND id=?", rs -> rs.next() ? map(rs) : null,
                userId, applicationId);
        if (response == null) throw new ResourceNotFoundException("Application", applicationId);
        return response;
    }

    @Transactional
    public Response update(UUID userId, UUID applicationId, UpdateRequest request) {
        validate(request.companyId(), request.roleId(), request.sourceUrl(), request.sourceRetrievedOn(), request.appliedOn());
        int count = jdbc.update("UPDATE job_applications SET company_name=?,company_id=?,role_title=?,role_id=?,source_url=?,"
                        + "source_retrieved_on=?,applied_on=?,interview_on=?,notes=?,outcome=?,updated_at=? WHERE user_id=? AND id=?",
                request.companyName().trim(), request.companyId(), request.roleTitle().trim(), request.roleId(),
                cleanUrl(request.sourceUrl()), request.sourceRetrievedOn(), request.appliedOn(), request.interviewOn(),
                clean(request.notes()), clean(request.outcome()), Instant.now(), userId, applicationId);
        if (count == 0) throw new ResourceNotFoundException("Application", applicationId);
        interviewReminders.reconcile(userId);
        return get(userId, applicationId);
    }

    @Transactional
    public void delete(UUID userId, UUID applicationId) {
        if (jdbc.update("DELETE FROM job_applications WHERE user_id=? AND id=?", userId, applicationId) == 0)
            throw new ResourceNotFoundException("Application", applicationId);
        interviewReminders.reconcile(userId);
    }

    @Transactional(readOnly = true)
    public List<StageHistoryResponse> stageHistory(UUID userId, UUID applicationId) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM job_applications WHERE user_id=? AND id=?)",
                Boolean.class, userId, applicationId))) throw new ResourceNotFoundException("Application", applicationId);
        return jdbc.query("SELECT id,from_stage,to_stage,change_note,changed_at FROM application_stage_history "
                        + "WHERE user_id=? AND application_id=? ORDER BY changed_at,id",
                (rs, row) -> stageHistory(rs), userId, applicationId);
    }

    @Transactional
    public StageHistoryResponse changeStage(UUID userId, UUID applicationId, ApplicationStage target, String note) {
        String currentValue = jdbc.query("SELECT stage FROM job_applications WHERE user_id=? AND id=? FOR UPDATE",
                rs -> rs.next() ? rs.getString(1) : null, userId, applicationId);
        if (currentValue == null) throw new ResourceNotFoundException("Application", applicationId);
        ApplicationStage current = ApplicationStage.valueOf(currentValue);
        if (!ApplicationStageTransitions.allows(current, target)) throw new InvalidApplicationStageTransitionException();
        Instant now = Instant.now();
        jdbc.update("UPDATE job_applications SET stage=?,updated_at=? WHERE id=? AND user_id=?",
                target.name(), now, applicationId, userId);
        UUID historyId = UUID.randomUUID();
        jdbc.update("INSERT INTO application_stage_history(id,application_id,user_id,from_stage,to_stage,change_note,changed_at) "
                + "VALUES (?,?,?,?,?,?,?)", historyId, applicationId, userId, current.name(), target.name(), clean(note), now);
        interviewReminders.reconcile(userId);
        return new StageHistoryResponse(historyId, current, target, clean(note), now);
    }

    private void validate(UUID companyId, UUID roleId, String sourceUrl, LocalDate retrievedOn, LocalDate appliedOn) {
        if ((sourceUrl != null && !sourceUrl.isBlank()) != (retrievedOn != null))
            throw new IllegalArgumentException("Provide both sourceUrl and sourceRetrievedOn, or leave both empty.");
        if (sourceUrl != null && !sourceUrl.isBlank()) {
            URI uri;
            try { uri = URI.create(sourceUrl.trim()); }
            catch (IllegalArgumentException exception) { throw new IllegalArgumentException("Source URL must be a valid HTTP or HTTPS URL."); }
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https")))
                throw new IllegalArgumentException("Source URL must be a valid HTTP or HTTPS URL.");
        }
        if (retrievedOn != null && retrievedOn.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Source retrieval date cannot be in the future.");
        if (appliedOn != null && appliedOn.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Applied date cannot be in the future.");
        if (companyId != null && !Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM companies WHERE id=? AND active=true)", Boolean.class, companyId)))
            throw new ResourceNotFoundException("Active company", companyId);
        if (roleId != null) {
            if (companyId == null) throw new IllegalArgumentException("A catalog role requires its companyId.");
            if (!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM company_roles r "
                    + "JOIN companies c ON c.id=r.company_id WHERE r.id=? AND r.company_id=? AND r.active=true AND c.active=true)",
                    Boolean.class, roleId, companyId))) throw new ResourceNotFoundException("Active role for company", roleId);
        }
    }

    private static Response map(ResultSet rs, int row) throws SQLException { return map(rs); }
    private static Response map(ResultSet rs) throws SQLException {
        LocalDate retrievedOn = rs.getObject("source_retrieved_on", LocalDate.class);
        String freshness = retrievedOn == null ? null
                : retrievedOn.isBefore(LocalDate.now().minusDays(30)) ? "REVIEW_DUE" : "RECENTLY_RETRIEVED";
        return new Response(rs.getObject("id", UUID.class), rs.getString("company_name"),
                rs.getObject("company_id", UUID.class), rs.getString("role_title"), rs.getObject("role_id", UUID.class),
                rs.getString("source_url"), retrievedOn, freshness, ApplicationStage.valueOf(rs.getString("stage")),
                rs.getObject("applied_on", LocalDate.class), rs.getObject("interview_on", LocalDate.class),
                rs.getString("notes"), rs.getString("outcome"), rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant());
    }
    private StageHistoryResponse stageHistory(ResultSet rs) throws SQLException {
        String from = rs.getString("from_stage");
        return new StageHistoryResponse(rs.getObject("id", UUID.class),
                from == null ? null : ApplicationStage.valueOf(from),
                ApplicationStage.valueOf(rs.getString("to_stage")), rs.getString("change_note"),
                rs.getTimestamp("changed_at").toInstant());
    }
    private String cleanUrl(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
