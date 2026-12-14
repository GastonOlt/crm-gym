package com.crm.gym.web.controller;

import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.service.TrainerService;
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
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINER_MAPPER;
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINING_MAPPER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private static final String USERNAME = "Maria.Lopez";
    private static final String PROFILE_URL = "/api/v1/trainers/" + USERNAME;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenService jwtTokenService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.mockMvc(new TrainerController(trainerService, trainingService, userService,
                TRAINER_MAPPER, TRAINING_MAPPER, jwtTokenService));
    }

    @Test
    void registerShouldPassSpecializationReferenceAndReturnCredentials() throws Exception {
        when(trainerService.create(any())).thenReturn(new Credentials(USERNAME, "aB3dE5fG7h"));
        when(jwtTokenService.issue(USERNAME, UserRole.TRAINER)).thenReturn("signed.jwt.token");

        mockMvc.perform(post("/api/v1/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Maria\",\"lastName\":\"Lopez\",\"specializationId\":2}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + PROFILE_URL))
                .andExpect(jsonPath("$.username").value(USERNAME))
                .andExpect(jsonPath("$.password").value("aB3dE5fG7h"))
                .andExpect(jsonPath("$.token").value("signed.jwt.token"));

        ArgumentCaptor<Trainer> trainer = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerService).create(trainer.capture());
        assertEquals(2L, trainer.getValue().getSpecialization().getId());
    }

    @Test
    void registerShouldRequireSpecialization() throws Exception {
        mockMvc.perform(post("/api/v1/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Maria\",\"lastName\":\"Lopez\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("specializationId: must not be null"));
        verifyNoInteractions(trainerService);
    }

    @Test
    void registerShouldReturnNotFoundForUnknownSpecialization() throws Exception {
        when(trainerService.create(any())).thenThrow(new EntityNotFoundException(TrainingType.class, 99L));

        mockMvc.perform(post("/api/v1/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Maria\",\"lastName\":\"Lopez\",\"specializationId\":99}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProfileShouldReturnProfileWithTrainees() throws Exception {
        when(trainerService.getProfile(USERNAME)).thenReturn(trainerWithTrainee());

        mockMvc.perform(get(PROFILE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialization.trainingType").value(YOGA))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.trainees[0].username").value("John.Smith"));
    }

    @Test
    void updateProfileShouldReturnUpdatedProfile() throws Exception {
        when(trainerService.update(eq(USERNAME), any())).thenReturn(trainerWithTrainee());

        mockMvc.perform(put(PROFILE_URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Maria\",\"lastName\":\"Lopez\",\"isActive\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(USERNAME));
    }

    @Test
    void updateProfileShouldReturnBadRequestWhenSpecializationChanges() throws Exception {
        when(trainerService.update(eq(USERNAME), any()))
                .thenThrow(new IllegalArgumentException("specialization is read-only and cannot be changed"));

        mockMvc.perform(put(PROFILE_URL).contentType(MediaType.APPLICATION_JSON).content(
                        "{\"firstName\":\"Maria\",\"lastName\":\"Lopez\",\"specializationId\":1,\"isActive\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("specialization is read-only and cannot be changed"));
    }

    @Test
    void changeActiveStatusShouldDelegateToUserService() throws Exception {
        mockMvc.perform(patch(PROFILE_URL).contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":true}"))
                .andExpect(status().isOk());

        verify(userService).changeActiveStatus(USERNAME, true);
    }

    @Test
    void changeActiveStatusShouldRequireStatus() throws Exception {
        mockMvc.perform(patch(PROFILE_URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void getTrainingsShouldApplyFilters() throws Exception {
        Training training = training(YOGA, LocalDate.of(2026, 2, 1));
        training.setTrainee(trainee("John.Smith"));
        TrainerTrainingCriteria criteria = new TrainerTrainingCriteria(null, null, "John.Smith");
        when(trainingService.getTrainerTrainings(USERNAME, criteria)).thenReturn(List.of(training));

        mockMvc.perform(get(PROFILE_URL + "/trainings").param("traineeName", "John.Smith"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].traineeName").value("John.Smith"))
                .andExpect(jsonPath("$[0].trainingType").value(YOGA))
                .andExpect(jsonPath("$[0].trainingDuration").value(60));
    }

    private static Trainer trainerWithTrainee() {
        Trainer trainer = trainer(USERNAME);
        trainer.setSpecialization(trainingType(2L, YOGA));
        Trainee trainee = trainee("John.Smith");
        trainer.getTrainees().add(trainee);
        return trainer;
    }
}
