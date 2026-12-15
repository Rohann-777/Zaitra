package com.example.textile.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OrderLineRequest(
        @NotNull(message = "Le produit est obligatoire")
        Long productId,

        @NotNull(message = "La quantite est obligatoire")
        @Positive(message = "La quantite doit etre positive")
        Integer quantite,

        @Size(max = 20, message = "La taille ne doit pas depasser 20 caracteres")
        String taille,

        @Size(max = 50, message = "La couleur ne doit pas depasser 50 caracteres")
        String couleur,

        @NotNull(message = "Le prix unitaire est obligatoire")
        @Positive(message = "Le prix unitaire doit etre positif")
        BigDecimal prixUnitaire
) {}
