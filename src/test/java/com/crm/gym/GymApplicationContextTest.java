package com.crm.gym;

import com.crm.gym.web.logging.TransactionIdFilter;
import com.crm.gym.workload.ActionType;
import com.crm.gym.workload.messaging.TrainerWorkloadMessage;
import com.crm.gym.workload.messaging.TrainerWorkloadPublisher;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:gym-api;DB_CLOSE_DELAY=-1")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GymApplicationContextTest {

    private static final long YOGA_ID = 2L;
    private static final long FITNESS_ID = 1L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private TrainerWorkloadPublisher workloadPublisher;

    private String[] trainee;
    private String[] yogaTrainer;
    private String[] fitnessTrainer;

    @BeforeEach
    void setUp() throws Exception {
        yogaTrainer = registerTrainer("Maria", "Lopez", YOGA_ID);
        fitnessTrainer = registerTrainer("Carlos", "Diaz", FITNESS_ID);
        trainee = registerTrainee("John", "Smith");
    }

    @Test
    void registrationShouldGenerateUniqueCredentialsForTraineesAndTrainers() throws Exception {
        String[] sameNames = registerTrainer("John", "Smith", YOGA_ID);

        assertEquals("John.Smith", trainee[0]);
        assertEquals("John.Smith1", sameNames[0]);
        assertEquals(10, trainee[1].length());
    }

    @Test
    void passwordShouldBeStoredHashedWithSalt() {
        String storedPassword = jdbcTemplate.queryForObject("select password from users where username = ?",
                String.class, trainee[0]);

        assertTrue(storedPassword.startsWith("$2"), "BCrypt hash expected");
        assertFalse(storedPassword.contains(trainee[1]));
    }

    @Test
    void loginShouldReturnUsableTokenForValidCredentialsAndRejectInvalidOnes() throws Exception {
        String token = token(login(trainee[0], trainee[1]).andExpect(status().isOk()));
        mockMvc.perform(get("/api/v1/trainees/" + trainee[0]).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        login(trainee[0], "wrong")
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists(HttpHeaders.WWW_AUTHENTICATE))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void everyEndpointExceptRegistrationAndLoginShouldRequireAValidToken() throws Exception {
        mockMvc.perform(get("/api/v1/training-types"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Missing, invalid or expired token"));
        mockMvc.perform(get("/api/v1/trainees/" + trainee[0]).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username":"%s","oldPassword":"%s","newPassword":"N3wPassword"}"""
                        .formatted(trainee[0], trainee[1])))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/logout")).andExpect(status().isUnauthorized());
    }

    @Test
    void registrationShouldIgnoreAnInvalidTokenSentByTheClient() throws Exception {
        mockMvc.perform(post("/api/v1/trainees").header(HttpHeaders.AUTHORIZATION, "Bearer expired-or-invalid")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"firstName\":\"Ana\",\"lastName\":\"Paz\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void userShouldBeBlockedForFiveMinutesAfterThreeFailedLogins() throws Exception {
        for (int attempt = 0; attempt < 3; attempt++) {
            login(trainee[0], "wrong").andExpect(status().isUnauthorized());
        }

        login(trainee[0], trainee[1])
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.message").value(containsString("blocked")));
        login(yogaTrainer[0], yogaTrainer[1]).andExpect(status().isOk());
    }

    @Test
    void logoutShouldRevokeTheToken() throws Exception {
        mockMvc.perform(as(post("/api/v1/auth/logout"), trainee)).andExpect(status().isOk());

        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0]), trainee)).andExpect(status().isUnauthorized());
        String newToken = token(login(trainee[0], trainee[1]).andExpect(status().isOk()));
        mockMvc.perform(get("/api/v1/trainees/" + trainee[0]).header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken))
                .andExpect(status().isOk());
    }

    @Test
    void corsShouldAllowConfiguredOriginsOnly() throws Exception {
        mockMvc.perform(options("/api/v1/trainees/" + trainee[0])
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, HttpHeaders.AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"));

        mockMvc.perform(options("/api/v1/trainees/" + trainee[0])
                        .header(HttpHeaders.ORIGIN, "http://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePasswordShouldInvalidateOldPassword() throws Exception {
        mockMvc.perform(as(put("/api/v1/auth/password"), trainee).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","oldPassword":"%s","newPassword":"N3wPassword"}"""
                                .formatted(trainee[0], trainee[1])))
                .andExpect(status().isOk());

        login(trainee[0], trainee[1]).andExpect(status().isUnauthorized());
        login(trainee[0], "N3wPassword").andExpect(status().isOk());
    }

    @Test
    void traineeProfileShouldBeReadUpdatedAndKeepItsUsername() throws Exception {
        mockMvc.perform(as(put("/api/v1/trainees/" + trainee[0]), trainee).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Johnny","lastName":"Smith","dateOfBirth":"1998-03-21",
                                 "address":"221B Baker Street","isActive":true}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Smith"))
                .andExpect(jsonPath("$.dateOfBirth").value("1998-03-21"));

        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0]), trainee))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Johnny"))
                .andExpect(jsonPath("$.address").value("221B Baker Street"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.trainers", hasSize(0)));
    }

    @Test
    void trainersListShouldBeUpdatedAndReflectedInProfiles() throws Exception {
        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0] + "/unassigned-trainers"), trainee))
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(as(put("/api/v1/trainees/" + trainee[0] + "/trainers"), trainee)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainers\":[{\"username\":\"" + yogaTrainer[0] + "\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value(yogaTrainer[0]))
                .andExpect(jsonPath("$[0].specialization.trainingType").value("Yoga"));

        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0] + "/unassigned-trainers"), trainee))
                .andExpect(jsonPath("$[*].username").value(fitnessTrainer[0]));
        mockMvc.perform(as(get("/api/v1/trainers/" + yogaTrainer[0]), yogaTrainer))
                .andExpect(jsonPath("$.specialization.trainingTypeId").value(YOGA_ID))
                .andExpect(jsonPath("$.trainees[0].username").value(trainee[0]));
    }

    @Test
    void trainingShouldBeAddedAndFoundByBothProfiles() throws Exception {
        addTraining(trainee, yogaTrainer[0], "2026-02-01").andExpect(status().isCreated());
        addTraining(fitnessTrainer, fitnessTrainer[0], "2026-03-01").andExpect(status().isCreated());

        verify(workloadPublisher).publish(new TrainerWorkloadMessage(yogaTrainer[0], "Maria", "Lopez", true,
                LocalDate.of(2026, 2, 1), 60, ActionType.ADD));
        verify(workloadPublisher).publish(new TrainerWorkloadMessage(fitnessTrainer[0], "Carlos", "Diaz", true,
                LocalDate.of(2026, 3, 1), 60, ActionType.ADD));

        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0] + "/trainings"), trainee)
                        .param("periodFrom", "2026-01-01").param("trainingType", "Yoga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].trainingType").value("Yoga"))
                .andExpect(jsonPath("$[0].trainerName").value(yogaTrainer[0]))
                .andExpect(jsonPath("$[0].trainingDuration").value(60));
        mockMvc.perform(as(get("/api/v1/trainers/" + fitnessTrainer[0] + "/trainings"), fitnessTrainer)
                        .param("traineeName", trainee[0]))
                .andExpect(jsonPath("$[0].traineeName").value(trainee[0]))
                .andExpect(jsonPath("$[0].trainingDate").value("2026-03-01"));
    }

    @Test
    void activationShouldNotBeIdempotent() throws Exception {
        changeStatus("/api/v1/trainers/", yogaTrainer, false).andExpect(status().isOk());
        changeStatus("/api/v1/trainers/", yogaTrainer, false)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("already inactive")));

        addTraining(trainee, yogaTrainer[0], "2026-02-01").andExpect(status().isConflict());
        verifyNoInteractions(workloadPublisher);
        changeStatus("/api/v1/trainers/", yogaTrainer, true).andExpect(status().isOk());
        changeStatus("/api/v1/trainees/", trainee, false).andExpect(status().isOk());
    }

    @Test
    void deleteTraineeShouldRemoveProfileAndItsTrainingsAndCancelTheUpcomingOnes() throws Exception {
        addTraining(trainee, yogaTrainer[0], "2026-02-01").andExpect(status().isCreated());
        addTraining(trainee, yogaTrainer[0], "2099-01-15").andExpect(status().isCreated());

        mockMvc.perform(as(delete("/api/v1/trainees/" + trainee[0]), trainee)).andExpect(status().isOk());

        verify(workloadPublisher).publish(new TrainerWorkloadMessage(yogaTrainer[0], "Maria", "Lopez", true,
                LocalDate.of(2099, 1, 15), 60, ActionType.DELETE));
        verify(workloadPublisher, never()).publish(new TrainerWorkloadMessage(yogaTrainer[0], "Maria",
                "Lopez", true, LocalDate.of(2026, 2, 1), 60, ActionType.DELETE));

        login(trainee[0], trainee[1]).andExpect(status().isUnauthorized());
        mockMvc.perform(as(get("/api/v1/trainers/" + yogaTrainer[0] + "/trainings"), yogaTrainer))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void usersShouldOnlyAccessTheirOwnProfileWithTheirRole() throws Exception {
        mockMvc.perform(as(get("/api/v1/trainers/" + trainee[0]), trainee))
                .andExpect(status().isForbidden());
        mockMvc.perform(as(get("/api/v1/trainers/" + fitnessTrainer[0]), yogaTrainer))
                .andExpect(status().isForbidden());
        addTraining(fitnessTrainer, yogaTrainer[0], "2026-02-01").andExpect(status().isForbidden());
    }

    @Test
    void invalidRequestsShouldBeRejectedWithErrorDetails() throws Exception {
        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lastName\":\"Smith\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value(containsString("firstName")))
                .andExpect(jsonPath("$.transactionId").exists());
        mockMvc.perform(post("/api/v1/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ana\",\"lastName\":\"Paz\",\"specializationId\":99}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0] + "/trainings"), trainee)
                        .param("periodFrom", "2026-02-01").param("periodTo", "2026-01-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(as(get("/api/v1/trainees/" + trainee[0] + "/trainings"), trainee)
                        .param("periodFrom", "not-a-date"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(as(put("/api/v1/trainings"), trainee)).andExpect(status().isMethodNotAllowed());
        mockMvc.perform(as(get("/api/v1/unknown"), trainee)).andExpect(status().isNotFound());
    }

    @Test
    void trainingTypesAndApiDocumentationShouldBeAvailable() throws Exception {
        mockMvc.perform(as(get("/api/v1/training-types"), yogaTrainer).header(TransactionIdFilter.HEADER, "tx-123"))
                .andExpect(status().isOk())
                .andExpect(header().string(TransactionIdFilter.HEADER, "tx-123"))
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[1].trainingType").value("Yoga"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/trainees/{username}'].patch").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/v1/auth/logout'].post").exists());
    }

    @Test
    void actuatorHealthShouldIncludeCustomIndicatorsWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.database.status").value("UP"))
                .andExpect(jsonPath("$.components.database.details.database").value("H2"))
                .andExpect(jsonPath("$.components.trainingTypeCatalog.details.trainingTypes").value(5))
                .andExpect(jsonPath("$.components.memory.status").exists());
        mockMvc.perform(get("/actuator/info")).andExpect(status().isOk());
    }

    @Test
    void actuatorMetricsShouldRequireAToken() throws Exception {
        mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());

        mockMvc.perform(as(get("/actuator/prometheus"), trainee))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("gym_registrations_total")));
        mockMvc.perform(as(get("/actuator/metrics"), trainee)).andExpect(status().isOk());
    }

    private String[] registerTrainee(String firstName, String lastName) throws Exception {
        return register("/api/v1/trainees",
                "{\"firstName\":\"%s\",\"lastName\":\"%s\"}".formatted(firstName, lastName));
    }

    private String[] registerTrainer(String firstName, String lastName, long specializationId) throws Exception {
        return register("/api/v1/trainers", "{\"firstName\":\"%s\",\"lastName\":\"%s\",\"specializationId\":%d}"
                .formatted(firstName, lastName, specializationId));
    }

    private String[] register(String path, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString(path + "/")))
                .andReturn();
        String json = result.getResponse().getContentAsString();
        return new String[]{JsonPath.read(json, "$.username"), JsonPath.read(json, "$.password"),
                JsonPath.read(json, "$.token")};
    }

    private ResultActions login(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)));
    }

    private static String token(ResultActions login) throws Exception {
        return JsonPath.read(login.andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions addTraining(String[] caller, String trainerUsername,
                                                                          String date) throws Exception {
        return mockMvc.perform(as(post("/api/v1/trainings"), caller).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"traineeUsername":"%s","trainerUsername":"%s","trainingName":"Session",
                         "trainingDate":"%s","trainingDuration":60}""".formatted(trainee[0], trainerUsername, date)));
    }

    private ResultActions changeStatus(String path, String[] user,
                                                                           boolean active) throws Exception {
        return mockMvc.perform(as(patch(path + user[0]), user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"isActive\":" + active + "}"));
    }

    private static MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, String[] profile) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + profile[2]);
    }
}
