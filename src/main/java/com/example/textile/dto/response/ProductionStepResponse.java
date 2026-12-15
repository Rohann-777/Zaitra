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
        Integer quantiteTraitee,

        /** Quantite disponible en entree : commandee pour la coupe, sinon sortie de l'etape precedente. */
        Integer quantiteAttendue,
        /** Pieces perdues a cette etape (attendue - traitee) ; null tant que l'etape n'est pas terminee. */
        Integer ecart,
        /** Retard de l'etape sur sa fin prevue (0 si dans les temps ou non planifiee). */
        long retardEnJours
) {}
