package com.example.textile.dto.response;

public record ProductResponse(
        Long id,
        String reference,
        String nom,
        String description
) {}