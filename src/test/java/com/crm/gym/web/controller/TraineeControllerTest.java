package com.crm.gym.web.controller;

import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.TrainingService;
import com.crm.gym.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static com.crm.gym.support.TestEntities.trainingType;
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINEE_MAPPER;
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINER_MAPPER;
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINING_MAPPER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private static final String USERNAME = "John.Smith";
    private static final String PROFILE_URL = "/api/v1/trainees/" + USERNAME;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenService jwtTokenService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.mockMvc(new TraineeController(traineeService, trainingService, userService,
                TRAINEE_MAPPER, TRAINER_MAPPER, TRAINING_MAPPER, jwtTokenService));
    }

    @Test
    void registerShouldReturnCreatedWithGeneratedCredentialsAndToken() throws Exception {
        when(traineeService.create(any())).thenReturn(new Credentials(USERNAME, "aB3dE5fG7h"));
        when(jwtTokenService.issue(USERNAME, UserRole.TRAINEE)).thenReturn("signed.jwt.token");

        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"John\",\"lastName\":\"Smith\",\"dateOfBirth\":\"1998-03-21\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + PROFILE_URL))
                .andExpect(jsonPath("$.username").value(USERNAME))
                .andExpect(jsonPath("$.password").value("aB3dE5fG7h"))
                .andExpect(jsonPath("$.token").value("signed.jwt.token"));
    }

    @Test
    void registerShouldRejectMissingNamesAndFutureBirthDate() throws Exception {
        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\" \",\"dateOfBirth\":\"2999-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(3));
        verifyNoInteractions(traineeService);
    }

    @Test
    void registerShouldRejectMalformedBody() throws Exception {
        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or missing request body"));
    }

    @Test
    void registerShouldRejectNonJsonContent() throws Exception {
        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.TEXT_PLAIN).content("John"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void getProfileShouldReturnProfileWithTrainers() throws Exception {
        when(traineeService.getProfile(USERNAME)).thenReturn(traineeWithTrainer());

        mockMvc.perform(get(PROFILE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.dateOfBirth").value("1990-05-10"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.trainers[0].username").value("Maria.Lopez"))
                .andExpect(jsonPath("$.trainers[0].specialization.trainingType").value(YOGA));
    }

    @Test
    void getProfileShouldReturnNotFoundWhenTraineeDoesNotExist() throws Exception {
        when(traineeService.getProfile(USERNAME)).thenThrow(new EntityNotFoundException(Trainee.class, USERNAME));

        mockMvc.perform(get(PROFILE_URL))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trainee 'John.Smith' not found"));
    }

    @Test
    void updateProfileShouldPassChangesAndReturnUpdatedProfile() throws Exception {
        when(traineeService.update(eq(USERNAME), any())).thenReturn(traineeWithTrainer());

        mockMvc.perform(put(PROFILE_URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Johnny\",\"lastName\":\"Smith\",\"isActive\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(USERNAME));

        ArgumentCaptor<Trainee> changes = ArgumentCaptor.forClass(Trainee.class);
        verify(traineeService).update(eq(USERNAME), changes.capture());
        assertEquals("Johnny", changes.getValue().getUser().getFirstName());
        assertEquals(false, changes.getValue().getUser().isActive());
    }

    @Test
    void updateProfileShouldRequireActiveStatus() throws Exception {
        mockMvc.perform(put(PROFILE_URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Johnny\",\"lastName\":\"Smith\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("isActive: must not be null"));
    }

    @Test
    void deleteProfileShouldDeleteTrainee() throws Exception {
        mockMvc.perform(delete(PROFILE_URL)).andExpect(status().isOk());

        verify(traineeService).delete(USERNAME);
    }

    @Test
    void changeActiveStatusShouldDelegateToUserService() throws Exception {
        mockMvc.perform(patch(PROFILE_URL).contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isOk());

        verify(userService).changeActiveStatus(USERNAME, false);
    }

    @Test
    void changeActiveStatusShouldReturnConflictWhenStatusIsRepeated() throws Exception {
        doThrow(new ConflictException("already inactive")).when(userService).changeActiveStatus(USERNAME, false);

        mockMvc.perform(patch(PROFILE_URL).contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("already inactive"));
    }

    @Test
    void getUnassignedTrainersShouldReturnTrainerSummaries() throws Exception {
        when(traineeService.getUnassignedTrainers(USERNAME)).thenReturn(List.of(yogaTrainer()));

        mockMvc.perform(get(PROFILE_URL + "/unassigned-trainers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Maria.Lopez"))
                .andExpect(jsonPath("$[0].specialization.trainingTypeId").value(2));
    }

    @Test
    void updateTrainersShouldPassRequestedUsernames() throws Exception {
        when(traineeService.updateTrainers(USERNAME, List.of("Maria.Lopez"))).thenReturn(List.of(yogaTrainer()));

        mockMvc.perform(put(PROFILE_URL + "/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainers\":[{\"username\":\"Maria.Lopez\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"));
    }

    @Test
    void updateTrainersShouldRequireTrainersList() throws Exception {
        mockMvc.perform(put(PROFILE_URL + "/trainers").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(traineeService);
    }

    @Test
    void getTrainingsShouldApplyFilters() throws Exception {
        Training training = training(YOGA, LocalDate.of(2026, 2, 1));
        training.setTrainer(yogaTrainer());
        TraineeTrainingCriteria criteria = new TraineeTrainingCriteria(LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 1), "Maria.Lopez", YOGA);
        when(trainingService.getTraineeTrainings(USERNAME, criteria)).thenReturn(List.of(training));

        mockMvc.perform(get(PROFILE_URL + "/trainings").param("periodFrom", "2026-01-01")
                        .param("periodTo", "2026-03-01").param("trainerName", "Maria.Lopez")
                        .param("trainingType", YOGA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Yoga session"))
                .andExpect(jsonPath("$[0].trainingDate").value("2026-02-01"))
                .andExpect(jsonPath("$[0].trainerName").value("Maria.Lopez"));
    }

    @Test
    void getTrainingsShouldRejectInvertedPeriod() throws Exception {
        mockMvc.perform(get(PROFILE_URL + "/trainings").param("periodFrom", "2026-03-01")
                        .param("periodTo", "2026-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("validPeriod: periodFrom must not be after periodTo"));
        verifyNoInteractions(trainingService);
    }

    @Test
    void getTrainingsShouldRejectInvalidDate() throws Exception {
        mockMvc.perform(get(PROFILE_URL + "/trainings").param("periodFrom", "yesterday"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("periodFrom: invalid value"));
    }

    private static Trainee traineeWithTrainer() {
        Trainee trainee = trainee(USERNAME);
        trainee.getTrainers().add(yogaTrainer());
        return trainee;
    }

    private static Trainer yogaTrainer() {
        Trainer trainer = trainer("Maria.Lopez");
        trainer.setSpecialization(trainingType(2L, YOGA));
        return trainer;
    }
}
