package com.example.textile.dto.response;

import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;

import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        Long id,
        String numero,
        ClientResponse client,
        LocalDate dateCommande,
        LocalDate dateLivraisonPrevue,
        LocalDate dateLivraisonReelle,
        Priority priority,
        OrderStatus status,
        List<OrderLineResponse> lignes,
        List<ProductionStepResponse> steps,
        QualityControlResponse qualityControl,
        long retardEnJours
) {}