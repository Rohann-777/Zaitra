package com.example.textile.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StartStepRequest(
        @NotBlank(message = "Le responsable est obligatoire")
        @Size(max = 100, message = "Le responsable ne doit pas depasser 100 caracteres")
        String responsable,

        // Facultatif : replanifie la fin prevue de l'etape (sinon le planning automatique est conserve)
        @FutureOrPresent(message = "La date de fin prevue ne peut pas etre dans le passe")
        LocalDate dateFinPrevue
) {
    public StartStepRequest(String responsable) {
        this(responsable, null);
    }
}
