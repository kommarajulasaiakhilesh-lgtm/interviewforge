package com.interviewforge;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interviewforge.goal.InAppReminder;
import com.interviewforge.goal.InAppReminderRepository;
import com.interviewforge.user.UserAccountRepository;
import java.time.Instant;
import java.util.UUID;
import java.util.Set;
import java.util.stream.Collectors;
import com.interviewforge.user.OwnedDataRegistry;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@Tag("postgres-it")
@EnabledIfEnvironmentVariable(named = "IT_DB_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgres-test")
@Transactional
class Phase21PostgresIntegrationTest {

    private static final String PASSWORD = "IntegrationTestPassword123!";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private InAppReminderRepository reminders;
    @Autowired private UserAccountRepository accounts;
    @Autowired private OwnedDataRegistry ownedDataRegistry;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void registrationAndLoginIssueUsableSessions() throws Exception {
        String email = email();
        JsonNode registered = register(email);
        String accessToken = registered.path("accessToken").asText();

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", email, "password", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        mvc.perform(get("/api/v1/goals/weekly")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionsPerWeek").value(20));
    }

    @Test
    void goalsAndReminderPreferencesAreIsolatedByAuthenticatedOwner() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());

        mvc.perform(put("/api/v1/goals/weekly")
                        .header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionsPerWeek\":7}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionsPerWeek").value(7));

        mvc.perform(get("/api/v1/goals/weekly").header("Authorization", bearer(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionsPerWeek").value(20));

        mvc.perform(put("/api/v1/reminders/preferences")
                        .header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled":true,"timeZone":"Asia/Kolkata","quietHoursStart":"22:00:00",
                                 "quietHoursEnd":"07:00:00","weeklyGoalReminders":true,
                                 "interviewDateReminders":false,"interviewDaysBefore":4}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.timeZone").value("Asia/Kolkata"));

        mvc.perform(get("/api/v1/reminders/preferences").header("Authorization", bearer(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.timeZone").value("UTC"));
    }

    @Test
    void reminderFeedAndReadEndpointEnforceOwnerIsolation() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        UUID ownerId = UUID.fromString(owner.path("user").path("id").asText());
        Instant now = Instant.now();
        InAppReminder reminder = reminders.save(new InAppReminder(ownerId, "WEEKLY_GOAL_NUDGE",
                "Test reminder", "Integration fixture", "it:" + UUID.randomUUID(),
                now.minusSeconds(5), now.minusSeconds(5)));

        mvc.perform(get("/api/v1/reminders").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reminders.length()").value(1))
                .andExpect(jsonPath("$.unreadCount").value(1));

        mvc.perform(get("/api/v1/reminders").header("Authorization", bearer(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reminders.length()").value(0))
                .andExpect(jsonPath("$.unreadCount").value(0));

        mvc.perform(patch("/api/v1/reminders/{reminderId}/read", reminder.getId())
                        .header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());

        mvc.perform(patch("/api/v1/reminders/{reminderId}/read", reminder.getId())
                        .header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readAt").isNotEmpty());

        mvc.perform(get("/api/v1/reminders?unreadOnly=true").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reminders.length()").value(0))
                .andExpect(jsonPath("$.unreadCount").value(0));
    }

    @Test
    void userExportContainsOnlyCallerDataAndOmitsCredentialMaterial() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());

        mvc.perform(get("/api/v1/users/me/export").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaVersion").value(1))
                .andExpect(jsonPath("$.account.email").value(owner.path("user").path("email").asText()))
                .andExpect(jsonPath("$.data.profile[0].displayName").value("Postgres Test"))
                .andExpect(jsonPath("$.data.authSessions").doesNotExist())
                .andExpect(jsonPath("$..passwordHash").doesNotExist())
                .andExpect(jsonPath("$..tokenHash").doesNotExist());

        mvc.perform(get("/api/v1/users/me/export").header("Authorization", bearer(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account.email").value(other.path("user").path("email").asText()));
    }

    @Test
    void accountDeletionRequiresPasswordAndCascadesOnlyOwnersRows() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        UUID ownerId = UUID.fromString(owner.path("user").path("id").asText());
        UUID otherId = UUID.fromString(other.path("user").path("id").asText());
        InAppReminder ownerReminder = reminders.save(new InAppReminder(ownerId, "WEEKLY_GOAL_NUDGE",
                "Owner", "Owner row", "delete-owner:" + UUID.randomUUID(), Instant.now(), Instant.now()));
        InAppReminder otherReminder = reminders.save(new InAppReminder(otherId, "WEEKLY_GOAL_NUDGE",
                "Other", "Other row", "delete-other:" + UUID.randomUUID(), Instant.now(), Instant.now()));

        mvc.perform(delete("/api/v1/users/me").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"passwordConfirmation\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/users/me").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"passwordConfirmation\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertFalse(accounts.existsById(ownerId));
        org.junit.jupiter.api.Assertions.assertFalse(reminders.existsById(ownerReminder.getId()));
        org.junit.jupiter.api.Assertions.assertTrue(accounts.existsById(otherId));
        org.junit.jupiter.api.Assertions.assertTrue(reminders.existsById(otherReminder.getId()));
        mvc.perform(get("/api/v1/users/me").header("Authorization", bearer(owner)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registryExactlyCoversDirectAccountForeignKeysAndAllCascade() {
        Set<String> actual = jdbc.query("SELECT DISTINCT c.relname FROM pg_constraint r "
                        + "JOIN pg_class c ON c.oid=r.conrelid WHERE r.contype='f' "
                        + "AND r.confrelid='user_accounts'::regclass", (row, index) -> row.getString(1))
                .stream().collect(Collectors.toSet());
        Set<String> registered = ownedDataRegistry.tables().stream()
                .filter(OwnedDataRegistry.OwnedDataTable::directUserAccountForeignKey)
                .map(OwnedDataRegistry.OwnedDataTable::tableName).collect(Collectors.toSet());
        org.junit.jupiter.api.Assertions.assertEquals(actual, registered);
        Long nonCascade = jdbc.queryForObject("SELECT count(*) FROM pg_constraint r "
                + "WHERE r.contype='f' AND r.confrelid='user_accounts'::regclass AND r.confdeltype <> 'c'", Long.class);
        org.junit.jupiter.api.Assertions.assertEquals(0L, nonCascade);
    }

    @Test
    void bookmarkListsAreOwnerScopedAndOnlyAcceptPublishedQuestions() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        MvcResult questionsResult = mvc.perform(get("/api/v1/questions").header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andReturn();
        UUID questionId = objectMapper.readTree(questionsResult.getResponse().getContentAsString())
                .path("content").get(0).path("id").asText().isBlank() ? null
                : UUID.fromString(objectMapper.readTree(questionsResult.getResponse().getContentAsString())
                        .path("content").get(0).path("id").asText());
        org.junit.jupiter.api.Assertions.assertNotNull(questionId);

        MvcResult listResult = mvc.perform(post("/api/v1/bookmark-lists")
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Revise before interview\"}"))
                .andExpect(status().isCreated()).andReturn();
        UUID listId = UUID.fromString(objectMapper.readTree(listResult.getResponse().getContentAsString()).path("id").asText());
        String addBody = "{\"questionId\":\"" + questionId + "\",\"privateNote\":\"Review trade-offs\"}";
        mvc.perform(post("/api/v1/bookmark-lists/{id}/questions", listId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(addBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.privateNote").value("Review trade-offs"));
        mvc.perform(post("/api/v1/bookmark-lists/{id}/questions", listId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(addBody))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/bookmark-lists/{id}/questions", listId).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/bookmark-lists/{id}/questions", listId).header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].privateNote").value("Review trade-offs"));

        jdbc.update("UPDATE questions SET published=false WHERE id=?", questionId);
        mvc.perform(post("/api/v1/bookmark-lists/{id}/questions", listId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(addBody))
                .andExpect(status().isNotFound());
        jdbc.update("UPDATE questions SET published=true,archived=true WHERE id=?", questionId);
        mvc.perform(post("/api/v1/bookmark-lists/{id}/questions", listId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(addBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void bookmarkListsEnforceThePerOwnerLimit() throws Exception {
        JsonNode owner = register(email());
        for (int index = 0; index < 20; index++) {
            mvc.perform(post("/api/v1/bookmark-lists").header("Authorization", bearer(owner))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"List " + index + "\"}"))
                    .andExpect(status().isCreated());
        }
        mvc.perform(post("/api/v1/bookmark-lists").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"One too many\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void questionReportsAreOwnerScopedAndRejectDuplicateOrHiddenQuestions() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        JsonNode bank = objectMapper.readTree(mvc.perform(get("/api/v1/questions")
                        .header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        UUID questionId = UUID.fromString(bank.path("content").get(0).path("id").asText());
        String body = "{\"reasonType\":\"UNCLEAR\",\"reason\":\"Please clarify the edge case.\"}";
        MvcResult result = mvc.perform(post("/api/v1/questions/{id}/reports", questionId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("OPEN")).andReturn();
        UUID reportId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).path("id").asText());

        mvc.perform(post("/api/v1/questions/{id}/reports", questionId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/users/me/question-reports").header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/users/me/question-reports").header("Authorization", bearer(other)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/v1/users/me/question-reports/{id}", reportId).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());

        jdbc.update("UPDATE questions SET published=false WHERE id=?", questionId);
        mvc.perform(post("/api/v1/questions/{id}/reports", questionId)
                        .header("Authorization", bearer(other)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
        jdbc.update("UPDATE questions SET published=true,archived=true WHERE id=?", questionId);
        mvc.perform(post("/api/v1/questions/{id}/reports", questionId)
                        .header("Authorization", bearer(other)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    private JsonNode register(String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s","displayName":"Postgres Test"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private String bearer(JsonNode authResponse) {
        return "Bearer " + authResponse.path("accessToken").asText();
    }

    private String email() {
        return "phase21-it-" + UUID.randomUUID() + "@example.test";
    }

    private String json(String key1, String value1, String key2, String value2) {
        return "{\"" + key1 + "\":\"" + value1 + "\",\"" + key2 + "\":\"" + value2 + "\"}";
    }
}
