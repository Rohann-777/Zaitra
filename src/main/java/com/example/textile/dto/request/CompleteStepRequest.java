package com.example.textile.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record CompleteStepRequest(
        @NotNull(message = "La quantite traitee est obligatoire")
        @PositiveOrZero(message = "La quantite traitee ne peut pas etre negative")
        Integer quantiteTraitee,

        LocalDate dateFinReelle,

        String commentaire
) {}