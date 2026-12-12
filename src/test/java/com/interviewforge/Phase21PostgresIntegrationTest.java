package com.interviewforge;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interviewforge.goal.InAppReminder;
import com.interviewforge.goal.InAppReminderRepository;
import java.time.Instant;
import java.util.UUID;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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
