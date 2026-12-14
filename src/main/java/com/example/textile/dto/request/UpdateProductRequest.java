package com.example.textile.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProductRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        String description
) {}