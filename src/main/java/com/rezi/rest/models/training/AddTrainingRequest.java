package com.rezi.rest.models.training;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AddTrainingRequest {

    @NotNull(message = "Trainee username is required")
    private String traineeUsername;

    @NotNull(message = "Trainer username is required")
    private String trainerUsername;

    @NotNull(message = "Training name is required")
    private String trainingName;

    @NotNull(message = "Training date must be provided")
    private LocalDate trainingDate;

    @NotNull(message = "Training duration is required")
    @Positive(message = "Duration must be a positive number")
    private Integer trainingDuration;
}
