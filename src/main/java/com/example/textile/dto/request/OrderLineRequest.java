package com.example.textile.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderLineRequest(
        @NotNull(message = "Le produit est obligatoire")
        Long productId,

        @NotNull(message = "La quantite est obligatoire")
        @Positive(message = "La quantite doit etre positive")
        Integer quantite,

        String taille,

        String couleur,

        @NotNull(message = "Le prix unitaire est obligatoire")
        @Positive(message = "Le prix unitaire doit etre positif")
        BigDecimal prixUnitaire
) {}