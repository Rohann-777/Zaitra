package com.example.textile.dto.response;

public record ClientResponse(
        Long id,
        String nom,
        String email,
        String telephone,
        String adresse
) {}