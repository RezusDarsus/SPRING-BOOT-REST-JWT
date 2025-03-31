package com.rezi.rest.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "trainee_id", nullable = false)
    @NotNull(message = "Trainee must be selected")
    private Trainee trainee;

    @ManyToOne
    @JoinColumn(name = "trainer_id", nullable = false)
    @NotNull(message = "Trainer must be selected")
    private Trainer trainer;

    @ManyToOne
    @JoinColumn(name = "training_type_id", nullable = false)
    @NotNull(message = "Training type is required")
    private TrainingType trainingType;

    @Column(nullable = false, length = 50)
    @NotNull(message = "Training name cannot be null")
    @Size(max = 50, message = "Training name must be 50 characters or fewer")
    private String trainingName;

    @Column(nullable = false)
    @NotNull(message = "Training date must be specified")
    private LocalDate trainingDate;

    @Column(nullable = false)
    @NotNull(message = "Training duration must be specified")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Long trainingDuration;
}
