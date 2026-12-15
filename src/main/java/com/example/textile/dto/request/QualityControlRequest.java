package com.example.textile.dto.request;

import com.example.textile.entity.QualityResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record QualityControlRequest(
        @NotNull(message = "Le resultat est obligatoire")
        QualityResult result,

        @NotBlank(message = "Le controleur est obligatoire")
        @Size(max = 100, message = "Le controleur ne doit pas depasser 100 caracteres")
        String controleur,

        @Size(max = 1000, message = "Le commentaire ne doit pas depasser 1000 caracteres")
        String commentaire,

        // Par defaut : aujourd'hui. Ne peut pas etre dans le futur.
        @PastOrPresent(message = "La date du controle ne peut pas etre dans le futur")
        LocalDate dateControle
) {}
