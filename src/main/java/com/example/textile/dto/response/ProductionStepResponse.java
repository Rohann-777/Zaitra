package com.example.textile.dto.response;

import com.example.textile.entity.StepStatus;
import com.example.textile.entity.StepType;

import java.time.LocalDate;

public record ProductionStepResponse(
        Long id,
        StepType type,
        StepStatus status,
        String responsable,
        LocalDate dateDebut,
        LocalDate dateFinPrevue,
        LocalDate dateFinReelle,
        String commentaire,
        Integer quantiteTraitee
) {}