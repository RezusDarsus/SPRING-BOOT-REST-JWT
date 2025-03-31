package com.rezi.rest.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingType {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private int trainingTypeId;

    @Column(nullable = false, length = 50)
    private String trainingTypeName;
}
