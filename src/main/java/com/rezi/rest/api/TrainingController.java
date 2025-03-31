package com.rezi.rest.api;

import com.rezi.rest.models.training.AddTrainingRequest;
import com.rezi.rest.service.TrainingService;
import com.rezi.rest.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Training Management",
        description = "Endpoints for managing training sessions between trainers and trainees"
)
public class TrainingController {

    private final UserService userService;
    private final TrainingService trainingService;

    @PostMapping
    @Operation(summary = "Create a training session")
    public ResponseEntity<Void> addTraining(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Valid @RequestBody AddTrainingRequest request) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(request.getTrainerUsername())
                && !authUsername.equals(request.getTraineeUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        trainingService.createTraining(request);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
