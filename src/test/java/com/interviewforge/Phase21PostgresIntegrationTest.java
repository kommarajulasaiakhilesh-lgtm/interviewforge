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
import java.time.LocalDate;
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

    @Test
    void adminReportQueueFiltersTransitionsAndUnpublishesOnlyWhenRequested() throws Exception {
        JsonNode reporter = register(email());
        JsonNode secondReporter = register(email());
        JsonNode admin = register(email());
        UUID adminId = UUID.fromString(admin.path("user").path("id").asText());
        jdbc.update("UPDATE user_accounts SET role='ADMIN' WHERE id=?", adminId);

        JsonNode bank = objectMapper.readTree(mvc.perform(get("/api/v1/questions")
                        .header("Authorization", bearer(reporter)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        UUID questionToUnpublish = UUID.fromString(bank.path("content").get(0).path("id").asText());
        UUID questionToKeep = UUID.fromString(bank.path("content").get(1).path("id").asText());
        String outdated = "{\"reasonType\":\"OUTDATED\",\"reason\":\"The version referenced is old.\"}";
        String unclear = "{\"reasonType\":\"UNCLEAR\",\"reason\":\"The expected behavior is unclear.\"}";
        MvcResult first = mvc.perform(post("/api/v1/questions/{id}/reports", questionToUnpublish)
                        .header("Authorization", bearer(reporter)).contentType(MediaType.APPLICATION_JSON).content(outdated))
                .andExpect(status().isCreated()).andReturn();
        MvcResult second = mvc.perform(post("/api/v1/questions/{id}/reports", questionToKeep)
                        .header("Authorization", bearer(secondReporter)).contentType(MediaType.APPLICATION_JSON).content(unclear))
                .andExpect(status().isCreated()).andReturn();
        UUID firstReport = UUID.fromString(objectMapper.readTree(first.getResponse().getContentAsString()).path("id").asText());
        UUID secondReport = UUID.fromString(objectMapper.readTree(second.getResponse().getContentAsString()).path("id").asText());

        mvc.perform(get("/api/v1/admin/question-reports").header("Authorization", bearer(reporter)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/question-reports?status=OPEN&reason=OUTDATED")
                        .header("Authorization", bearer(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(firstReport.toString()));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/v1/admin/question-reports/{id}", firstReport)
                        .header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"reviewNote\":\"Updated the source.\",\"unpublishQuestion\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.reviewNote").value("Updated the source."));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/v1/admin/question-reports/{id}", firstReport)
                        .header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DISMISSED\",\"reviewNote\":\"Second transition.\",\"unpublishQuestion\":false}"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/questions/{id}", questionToUnpublish).header("Authorization", bearer(reporter)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/questions/{id}", questionToKeep).header("Authorization", bearer(reporter)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/users/me/question-reports/{id}", firstReport).header("Authorization", bearer(reporter)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reviewNote").value("Updated the source."));
        mvc.perform(get("/api/v1/users/me/question-reports/{id}", firstReport).header("Authorization", bearer(secondReporter)))
                .andExpect(status().isNotFound());

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/v1/admin/question-reports/{id}", secondReport)
                        .header("Authorization", bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DISMISSED\",\"reviewNote\":\"No content change needed.\",\"unpublishQuestion\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DISMISSED"));
        mvc.perform(get("/api/v1/questions/{id}", questionToKeep).header("Authorization", bearer(reporter)))
                .andExpect(status().isOk());
    }

    @Test
    void applicationsAreOwnerScopedAndValidateSourceAndCatalogLinks() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        JsonNode companies = objectMapper.readTree(mvc.perform(get("/api/v1/companies")
                        .header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        UUID companyId = UUID.fromString(companies.get(0).path("id").asText());
        String companyName = companies.get(0).path("name").asText();
        JsonNode roles = objectMapper.readTree(mvc.perform(get("/api/v1/companies/{id}/roles", companyId)
                        .header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        UUID roleId = UUID.fromString(roles.get(0).path("id").asText());
        String roleName = roles.get(0).path("name").asText();
        String createBody = """
                {"companyName":"%s","companyId":"%s","roleTitle":"%s","roleId":"%s",
                 "sourceUrl":"https://careers.example.test/jobs/1","sourceRetrievedOn":"%s",
                 "stage":"TECHNICAL","appliedOn":"%s","interviewOn":"%s",
                 "notes":"Prepare system design","outcome":"Awaiting decision"}
                """.formatted(companyName, companyId, roleName, roleId, LocalDate.now().minusDays(5),
                        LocalDate.now().minusDays(20), LocalDate.now().plusDays(5));
        MvcResult created = mvc.perform(post("/api/v1/applications").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stage").value("TECHNICAL"))
                .andExpect(jsonPath("$.sourceFreshness").value("RECENTLY_RETRIEVED")).andReturn();
        UUID applicationId = UUID.fromString(objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asText());

        mvc.perform(get("/api/v1/applications/{id}/stage-history", applicationId).header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].fromStage").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$[0].toStage").value("TECHNICAL"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/v1/applications/{id}/stage", applicationId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stage\":\"ONSITE\",\"note\":\"Panel round scheduled\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fromStage").value("TECHNICAL"))
                .andExpect(jsonPath("$.toStage").value("ONSITE"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/v1/applications/{id}/stage", applicationId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stage\":\"SCREEN\"}"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/applications/{id}/stage-history", applicationId).header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[1].toStage").value("ONSITE"));
        mvc.perform(get("/api/v1/applications/{id}/stage-history", applicationId).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/applications").header("Authorization", bearer(owner)).param("stage", "ONSITE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/applications").header("Authorization", bearer(other)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/v1/applications/{id}", applicationId).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/v1/applications/{id}", applicationId).header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"" + companyName + "\",\"roleTitle\":\"" + roleName
                                + "\",\"sourceUrl\":\"https://careers.example.test/1\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/applications").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Engineer\",\"notes\":\""
                                + "x".repeat(5001) + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/applications").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"companyId\":\"" + companies.get(1).path("id").asText()
                                + "\",\"roleTitle\":\"" + roleName + "\",\"roleId\":\"" + roleId + "\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/applications").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Engineer\","
                                + "\"sourceUrl\":\"https://example.test/job\",\"sourceRetrievedOn\":\""
                                + LocalDate.now().plusDays(1) + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/v1/applications/{id}", applicationId).header("Authorization", bearer(owner)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/applications/{id}", applicationId).header("Authorization", bearer(owner)))
                .andExpect(status().isNotFound());
    }

    @Test
    void applicationInterviewLogsArePrivateAndExportedWithOptionalQuestionLinks() throws Exception {
        JsonNode owner = register(email());
        JsonNode other = register(email());
        MvcResult application = mvc.perform(post("/api/v1/applications").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Backend Engineer\"}"))
                .andExpect(status().isCreated()).andReturn();
        UUID applicationId = UUID.fromString(objectMapper.readTree(application.getResponse().getContentAsString()).path("id").asText());
        JsonNode bank = objectMapper.readTree(mvc.perform(get("/api/v1/questions").header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        UUID questionId = UUID.fromString(bank.path("content").get(0).path("id").asText());
        String body = """
                {"interviewAt":"%s","roundType":"TECHNICAL","reflectionNote":"I should structure trade-offs.",
                 "questions":[{"questionText":"Explain the consistency model.","questionId":"%s"},
                 {"questionText":"Describe a difficult production issue."}]}
                """.formatted(Instant.now(), questionId);
        MvcResult interview = mvc.perform(post("/api/v1/applications/{id}/interviews", applicationId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.questions.length()").value(2))
                .andExpect(jsonPath("$.questions[0].questionId").value(questionId.toString())).andReturn();
        UUID interviewId = UUID.fromString(objectMapper.readTree(interview.getResponse().getContentAsString()).path("id").asText());

        mvc.perform(get("/api/v1/applications/{id}/interviews", applicationId).header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].reflectionNote").value("I should structure trade-offs."));
        mvc.perform(get("/api/v1/applications/{id}/interviews/{interviewId}", applicationId, interviewId)
                        .header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/applications/{id}/interviews", applicationId)
                        .header("Authorization", bearer(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"interviewAt\":\"" + Instant.now() + "\",\"roundType\":\""
                                + "R".repeat(41) + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/users/me/export").header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.applicationInterviews.length()").value(1))
                .andExpect(jsonPath("$.data.applicationInterviewQuestions.length()").value(2));
    }

    @Test
    void applicationInterviewRemindersRespectPreferencesAndReconcileDateChangesAndCancellation() throws Exception {
        JsonNode owner = register(email());
        String token = bearer(owner);
        mvc.perform(put("/api/v1/reminders/preferences").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":true,\"timeZone\":\"UTC\",\"weeklyGoalReminders\":false,"
                                + "\"interviewDateReminders\":true,\"interviewDaysBefore\":7}"))
                .andExpect(status().isOk());
        LocalDate interviewDate = LocalDate.now().plusDays(3);
        MvcResult application = mvc.perform(post("/api/v1/applications").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Engineer\","
                                + "\"interviewOn\":\"" + interviewDate + "\"}"))
                .andExpect(status().isCreated()).andReturn();
        UUID applicationId = UUID.fromString(objectMapper.readTree(application.getResponse().getContentAsString()).path("id").asText());

        mvc.perform(get("/api/v1/reminders").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reminders.length()").value(1))
                .andExpect(jsonPath("$.reminders[0].type").value("APPLICATION_INTERVIEW"));
        mvc.perform(get("/api/v1/reminders").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reminders.length()").value(1));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/users/me/preparation")
                        .header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"interviewDate\":\"" + interviewDate + "\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/reminders").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reminders.length()").value(1));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/users/me/preparation")
                        .header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"interviewDate\":null}"))
                .andExpect(status().isOk());

        LocalDate changedDate = LocalDate.now().plusDays(5);
        mvc.perform(put("/api/v1/applications/{id}", applicationId).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Engineer\",\"interviewOn\":\""
                                + changedDate + "\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/reminders").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reminders.length()").value(1))
                .andExpect(jsonPath("$.reminders[0].message").value(org.hamcrest.Matchers.containsString(changedDate.toString())));

        mvc.perform(put("/api/v1/applications/{id}", applicationId).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Example\",\"roleTitle\":\"Engineer\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/reminders").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reminders.length()").value(0));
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
