package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.model.Training;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.TrainingService;
import com.crm.gym.web.security.AuthenticationInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static com.crm.gym.web.controller.ControllerTestSupport.TRAINING_MAPPER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private static final String BODY = """
            {"traineeUsername":"John.Smith","trainerUsername":"Maria.Lopez","trainingName":"Morning Yoga",
             "trainingDate":"2026-12-15","trainingDuration":60}""";

    @Mock
    private TrainingService trainingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.mockMvc(new TrainingController(trainingService, TRAINING_MAPPER));
    }

    @Test
    void addTrainingShouldCreateTrainingWhenCalledByTheTrainee() throws Exception {
        mockMvc.perform(addTraining(BODY, "John.Smith", UserRole.TRAINEE)).andExpect(status().isCreated());

        ArgumentCaptor<Training> training = ArgumentCaptor.forClass(Training.class);
        verify(trainingService).create(eq("John.Smith"), eq("Maria.Lopez"), training.capture());
        assertEquals("Morning Yoga", training.getValue().getTrainingName());
        assertEquals(LocalDate.of(2026, 12, 15), training.getValue().getTrainingDate());
        assertEquals(60, training.getValue().getTrainingDuration());
    }

    @Test
    void addTrainingShouldBeAllowedToTheTrainer() throws Exception {
        mockMvc.perform(addTraining(BODY, "Maria.Lopez", UserRole.TRAINER)).andExpect(status().isCreated());
    }

    @Test
    void addTrainingShouldBeForbiddenToOtherUsers() throws Exception {
        mockMvc.perform(addTraining(BODY, "Jane.Doe", UserRole.TRAINEE)).andExpect(status().isForbidden());
        verifyNoInteractions(trainingService);
    }

    @Test
    void addTrainingShouldRejectNonPositiveDuration() throws Exception {
        String body = BODY.replace("\"trainingDuration\":60", "\"trainingDuration\":0");

        mockMvc.perform(addTraining(body, "John.Smith", UserRole.TRAINEE)).andExpect(status().isBadRequest());
        verifyNoInteractions(trainingService);
    }

    @Test
    void addTrainingShouldReturnConflictWhenParticipantIsInactive() throws Exception {
        when(trainingService.create(any(), any(), any())).thenThrow(new ConflictException("Trainer is not active"));

        mockMvc.perform(addTraining(BODY, "John.Smith", UserRole.TRAINEE)).andExpect(status().isConflict());
    }

    private static MockHttpServletRequestBuilder addTraining(String body, String username, UserRole role) {
        return post("/api/v1/trainings").contentType(MediaType.APPLICATION_JSON).content(body)
                .requestAttr(AuthenticationInterceptor.AUTHENTICATED_USER, new AuthenticatedUser(username, role));
    }
}
