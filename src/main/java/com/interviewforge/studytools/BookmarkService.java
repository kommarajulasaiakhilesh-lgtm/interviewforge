package com.interviewforge.studytools;

import com.interviewforge.questionbank.ResourceNotFoundException;
import com.interviewforge.studytools.BookmarkDtos.BookmarkResponse;
import com.interviewforge.studytools.BookmarkDtos.ListSummary;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookmarkService {
    public static final int MAX_LISTS_PER_USER = 20;
    private final JdbcTemplate jdbc;

    public BookmarkService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional
    public ListSummary createList(UUID userId, String name) {
        lockAccount(userId);
        int count = jdbc.queryForObject("SELECT count(*) FROM bookmark_lists WHERE user_id = ?", Integer.class, userId);
        if (count >= MAX_LISTS_PER_USER) throw new BookmarkListLimitException();
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO bookmark_lists(id,user_id,name,created_at,updated_at) VALUES (?,?,?,?,?)",
                id, userId, name.trim(), now, now);
        return summary(userId, id);
    }

    @Transactional(readOnly = true)
    public List<ListSummary> listLists(UUID userId) {
        return jdbc.query("SELECT l.id,l.name,l.created_at,l.updated_at,count(b.question_id) AS question_count "
                        + "FROM bookmark_lists l LEFT JOIN bookmarked_questions b ON b.list_id=l.id AND b.user_id=l.user_id "
                        + "WHERE l.user_id=? GROUP BY l.id ORDER BY l.created_at,l.id",
                (rs, row) -> summary(rs), userId);
    }

    @Transactional
    public ListSummary rename(UUID userId, UUID listId, String name) {
        int updated = jdbc.update("UPDATE bookmark_lists SET name=?,updated_at=? WHERE id=? AND user_id=?",
                name.trim(), Instant.now(), listId, userId);
        if (updated == 0) throw new ResourceNotFoundException("Bookmark list", listId);
        return summary(userId, listId);
    }

    @Transactional
    public void deleteList(UUID userId, UUID listId) {
        if (jdbc.update("DELETE FROM bookmark_lists WHERE id=? AND user_id=?", listId, userId) == 0)
            throw new ResourceNotFoundException("Bookmark list", listId);
    }

    @Transactional(readOnly = true)
    public List<BookmarkResponse> getQuestions(UUID userId, UUID listId) {
        requireList(userId, listId);
        return jdbc.query("SELECT q.id,q.title,q.question_text,t.name,q.difficulty,q.type,b.private_note,b.created_at,b.updated_at "
                        + "FROM bookmarked_questions b JOIN questions q ON q.id=b.question_id JOIN topics t ON t.id=q.topic_id "
                        + "WHERE b.user_id=? AND b.list_id=? ORDER BY b.created_at,b.question_id",
                (rs, row) -> item(rs), userId, listId);
    }

    @Transactional
    public BookmarkResponse addQuestion(UUID userId, UUID listId, UUID questionId, String note) {
        requireList(userId, listId);
        boolean visible = Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM questions q "
                + "JOIN topics t ON t.id=q.topic_id WHERE q.id=? AND q.published=true AND q.archived=false AND t.active=true)",
                Boolean.class, questionId));
        if (!visible) throw new ResourceNotFoundException("Published question", questionId);
        Instant now = Instant.now();
        try {
            jdbc.update("INSERT INTO bookmarked_questions(list_id,user_id,question_id,private_note,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                    listId, userId, questionId, normalizeNote(note), now, now);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateBookmarkException();
        }
        return getItem(userId, listId, questionId);
    }

    @Transactional
    public void removeQuestion(UUID userId, UUID listId, UUID questionId) {
        requireList(userId, listId);
        if (jdbc.update("DELETE FROM bookmarked_questions WHERE user_id=? AND list_id=? AND question_id=?",
                userId, listId, questionId) == 0) throw new ResourceNotFoundException("Bookmarked question", questionId);
    }

    @Transactional
    public BookmarkResponse updateNote(UUID userId, UUID listId, UUID questionId, String note) {
        requireList(userId, listId);
        int updated = jdbc.update("UPDATE bookmarked_questions SET private_note=?,updated_at=? "
                + "WHERE user_id=? AND list_id=? AND question_id=?",
                normalizeNote(note), Instant.now(), userId, listId, questionId);
        if (updated == 0) throw new ResourceNotFoundException("Bookmarked question", questionId);
        return getItem(userId, listId, questionId);
    }

    private BookmarkResponse getItem(UUID userId, UUID listId, UUID questionId) {
        return jdbc.query("SELECT q.id,q.title,q.question_text,t.name,q.difficulty,q.type,b.private_note,b.created_at,b.updated_at "
                        + "FROM bookmarked_questions b JOIN questions q ON q.id=b.question_id JOIN topics t ON t.id=q.topic_id "
                        + "WHERE b.user_id=? AND b.list_id=? AND b.question_id=?",
                rs -> rs.next() ? item(rs) : null, userId, listId, questionId);
    }

    private void lockAccount(UUID userId) {
        jdbc.queryForObject("SELECT id FROM user_accounts WHERE id=? FOR UPDATE", UUID.class, userId);
    }

    private ListSummary summary(UUID userId, UUID listId) {
        return jdbc.query("SELECT l.id,l.name,l.created_at,l.updated_at,count(b.question_id) AS question_count "
                        + "FROM bookmark_lists l LEFT JOIN bookmarked_questions b ON b.list_id=l.id AND b.user_id=l.user_id "
                        + "WHERE l.user_id=? AND l.id=? GROUP BY l.id",
                rs -> rs.next() ? summary(rs) : null, userId, listId);
    }

    private void requireList(UUID userId, UUID listId) {
        Boolean exists = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM bookmark_lists WHERE user_id=? AND id=?)",
                Boolean.class, userId, listId);
        if (!Boolean.TRUE.equals(exists)) throw new ResourceNotFoundException("Bookmark list", listId);
    }

    private String normalizeNote(String note) { return note == null || note.isBlank() ? null : note.trim(); }
    private ListSummary summary(ResultSet rs) throws SQLException {
        return new ListSummary(rs.getObject("id", UUID.class), rs.getString("name"), rs.getInt("question_count"),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());
    }
    private BookmarkResponse item(ResultSet rs) throws SQLException {
        return new BookmarkResponse(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getString(6), rs.getString(7), rs.getTimestamp(8).toInstant(), rs.getTimestamp(9).toInstant());
    }
}
