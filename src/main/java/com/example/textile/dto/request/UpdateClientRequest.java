package com.example.textile.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateClientRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas depasser 150 caracteres")
        String nom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email doit etre valide")
        @Size(max = 150, message = "L'email ne doit pas depasser 150 caracteres")
        String email,

        @Size(max = 30, message = "Le telephone ne doit pas depasser 30 caracteres")
        String telephone,

        @Size(max = 255, message = "L'adresse ne doit pas depasser 255 caracteres")
        String adresse
) {}
