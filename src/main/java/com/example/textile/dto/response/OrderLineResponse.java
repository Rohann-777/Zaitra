package com.example.textile.dto.response;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long id,
        ProductResponse product,
        Integer quantite,
        String taille,
        String couleur,
        BigDecimal prixUnitaire,
        Integer quantiteProduite
) {}