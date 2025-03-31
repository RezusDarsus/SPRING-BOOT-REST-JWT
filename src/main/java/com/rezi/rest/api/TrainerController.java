package com.rezi.rest.api;

import com.rezi.rest.models.trainee.ActivateUserRequest;
import com.rezi.rest.models.trainer.TrainerProfileResponse;
import com.rezi.rest.models.trainee.TrainerRegistrationRequest;
import com.rezi.rest.models.training.TrainerTrainingsFilterRequest;
import com.rezi.rest.entity.Trainer;
import com.rezi.rest.entity.Training;
import com.rezi.rest.entity.User;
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
@RequestMapping("/trainers")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Trainer Management",
        description = "Endpoints for managing trainer data and actions"
)
public class TrainerController {

    private final TrainerService trainerService;
    private final UserService userService;
    private final TrainingService trainingService;

    @PostMapping
    @Operation(summary = "Register new trainer account")
    public ResponseEntity<?> registerTrainer(@RequestBody TrainerRegistrationRequest request) {
        Trainer trainer = new Trainer();
        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        trainer.setUser(user);
        trainer.setSpecialization(request.getSpecialization());

        return ResponseEntity.status(200).body(trainerService.createTrainer(trainer));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Fetch trainer profile by username")
    public ResponseEntity<TrainerProfileResponse> getTrainerProfile(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Optional<TrainerProfileResponse> trainer = trainerService.getTrainerProfile(username);
        return trainer.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{username}")
    @Operation(summary = "Modify trainer profile details")
    public ResponseEntity<TrainerProfileResponse> updateTrainerProfile(
            @PathVariable("username") String username,
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Valid @RequestBody TrainerProfileResponse request) {

        log.info("Trainer profile update requested for {}", username);

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username) || !username.equals(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User user = new User();
        user.setUserName(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setActive(request.getIsActive());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(request.getSpecialization());

        Trainer updated = trainerService.updateTrainer(trainer);
        TrainerProfileResponse response = trainerService
                .getTrainerProfile(updated.getUser().getUserName())
                .orElseThrow();

        log.info("Trainer {} profile successfully updated", username);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{username}")
    @Operation(summary = "Change trainer's activation status")
    public ResponseEntity<Void> toggleActivationTrainer(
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
    @Operation(summary = "Retrieve list of trainings conducted by trainer")
    public ResponseEntity<List<Training>> getTrainerTrainings(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @PathVariable("username") String username,
            @Valid TrainerTrainingsFilterRequest request) {

        if (userService.isInvalidPassword(authUsername, authPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!authUsername.equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Training> trainings = trainingService.getTrainerTrainings(
                username,
                request.getFromDate(),
                request.getToDate(),
                request.getTraineeName());

        return ResponseEntity.ok(trainings);
    }
}
