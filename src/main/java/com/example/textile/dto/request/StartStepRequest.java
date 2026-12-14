package com.example.textile.dto.request;

import jakarta.validation.constraints.NotBlank;

public record StartStepRequest(
        @NotBlank(message = "Le responsable est obligatoire")
        String responsable
) {}