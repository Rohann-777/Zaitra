package com.example.textile.dto.request;

import com.example.textile.entity.QualityResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record QualityControlRequest(
        @NotNull(message = "Le resultat est obligatoire")
        QualityResult result,

        @NotBlank(message = "Le controleur est obligatoire")
        String controleur,

        String commentaire,

        LocalDate dateControle
) {}