package com.rezi.rest.models.training;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeTrainingsFilterRequest {
    private String trainingName;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Long trainingTypeId;
    private Long trainingDuration;
    private String trainingTypeName;
    private String trainerName;
}
