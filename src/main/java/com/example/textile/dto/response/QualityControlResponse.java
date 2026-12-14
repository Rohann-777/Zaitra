package com.example.textile.dto.response;

import com.example.textile.entity.QualityResult;

import java.time.LocalDate;

public record QualityControlResponse(
        Long id,
        QualityResult result,
        LocalDate dateControle,
        String controleur,
        String commentaire
) {}