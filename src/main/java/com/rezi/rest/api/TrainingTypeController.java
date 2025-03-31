package com.rezi.rest.api;

import com.rezi.rest.models.trainingType.TrainingTypeDto;
import com.rezi.rest.repository.TrainingTypeRepo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/training-types")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Training Type Management",
        description = "Provides access to available training type definitions"
)
public class TrainingTypeController {

    private final TrainingTypeRepo trainingTypeRepo;

    @GetMapping
    @Operation(summary = "Retrieve list of all training types")
    public ResponseEntity<List<TrainingTypeDto>> getAllTrainingTypes() {
        List<TrainingTypeDto> types = trainingTypeRepo.findAll().stream()
                .map(type -> new TrainingTypeDto(
                        type.getTrainingTypeId(),
                        type.getTrainingTypeName()))
                .toList();

        return ResponseEntity.ok(types);
    }
}
