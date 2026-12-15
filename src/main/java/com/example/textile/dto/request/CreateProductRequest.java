package com.example.textile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "La reference est obligatoire")
        @Size(max = 50, message = "La reference ne doit pas depasser 50 caracteres")
        String reference,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas depasser 150 caracteres")
        String nom,

        @Size(max = 255, message = "La description ne doit pas depasser 255 caracteres")
        String description
) {}
