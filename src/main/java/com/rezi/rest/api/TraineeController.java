package com.rezi.rest.api;

import com.rezi.rest.models.trainee.ActivateUserRequest;
import com.rezi.rest.models.trainee.TraineeProfileResponse;
import com.rezi.rest.models.trainer.TraineeRegistrationRequest;
import com.rezi.rest.models.trainer.TrainerShortInfo;
import com.rezi.rest.models.training.TraineeTrainingsFilterRequest;
import com.rezi.rest.entity.Trainee;
import com.rezi.rest.entity.Training;
import com.rezi.rest.entity.User;
import com.rezi.rest.service.TraineeService;
import com.rezi.rest.service.TrainerService;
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

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/trainees")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Trainee API",
        description = "Endpoints for managing trainees in Rezi's system"
)
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final UserService userService;
    private final TrainingService trainingService;

    @PostMapping
    @Operation(summary = "Register a new trainee")
    public ResponseEntity<?> registerTrainee(@RequestBody TraineeRegistrationRequest request) {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        trainee.setUser(user);
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());

        return ResponseEntity.status(200).body(traineeService.createTrainee(trainee));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Retrieve trainee profile by username")
    public ResponseEntity<TraineeProfileResponse> getTraineeProfile(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Optional<TraineeProfileResponse> trainee = traineeService.getTraineeProfile(username);
        return trainee.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{username}")
    @Operation(summary = "Edit trainee profile information")
    public ResponseEntity<TraineeProfileResponse> updateTraineeProfile(
            @PathVariable("username") String username,
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Valid @RequestBody TraineeProfileResponse request) {

        log.info("Request to update profile for: {}", username);

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username) || !username.equals(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setActive(request.getIsActive());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());

        Trainee updated = traineeService.updateTrainee(trainee);
        TraineeProfileResponse response = traineeService
                .getTraineeProfile(updated.getUser().getUserName())
                .orElseThrow();

        log.info("Trainee {} was updated successfully", username);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Remove trainee profile along with related trainings")
    public ResponseEntity<Void> deleteTrainee(
            @PathVariable("username") String username,
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        traineeService.deleteTrainee(username);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{username}")
    @Operation(summary = "Enable or disable a trainee account")
    public ResponseEntity<Void> toggleActivationTrainee(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username,
            @RequestBody @Valid ActivateUserRequest request) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        userService.updateUserActivationStatus(username, request.getIsActive());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Fetch all trainings for a trainee (with optional filters)")
    public ResponseEntity<List<Training>> getTraineeTrainings(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username,
            @Valid @ModelAttribute TraineeTrainingsFilterRequest request) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Training> trainings = trainingService.getTraineeTrainings(
                username,
                request.getFromDate(),
                request.getToDate(),
                request.getTrainerName(),
                request.getTrainingTypeName());

        return ResponseEntity.ok(trainings);
    }

    @GetMapping("/{username}/unassigned-trainers")
    @Operation(summary = "List all active trainers not assigned to the trainee")
    public ResponseEntity<List<TrainerShortInfo>> getNotAssignedTrainers(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<TrainerShortInfo> trainers = trainerService.getNotAssigned(username)
                .stream()
                .map(trainer -> {
                    TrainerShortInfo info = new TrainerShortInfo();
                    info.setUsername(trainer.getUser().getUserName());
                    info.setFirstName(trainer.getUser().getFirstName());
                    info.setLastName(trainer.getUser().getLastName());
                    info.setSpecialization(trainer.getSpecialization().toString());
                    return info;
                })
                .toList();

        return ResponseEntity.ok(trainers);
    }
}
