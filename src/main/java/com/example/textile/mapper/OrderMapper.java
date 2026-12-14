package com.example.textile.mapper;

import java.util.List;
import com.example.textile.dto.response.*;
import com.example.textile.entity.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class OrderMapper {

    private final ClientMapper clientMapper;
    private final ProductMapper productMapper;

    public OrderMapper(ClientMapper clientMapper, ProductMapper productMapper) {
        this.clientMapper = clientMapper;
        this.productMapper = productMapper;
    }

    public OrderResponse toResponse(Order order) {
        List<OrderLineResponse> lignes = order.getLignes().stream()
                .map(this::toLineResponse)
                .toList();

        List<ProductionStepResponse> steps = order.getSteps().stream()
                .map(this::toStepResponse)
                .toList();

        QualityControlResponse qualityControlResponse = order.getQualityControl() != null
                ? toQualityControlResponse(order.getQualityControl())
                : null;

        return new OrderResponse(
                order.getId(),
                order.getNumero(),
                clientMapper.toResponse(order.getClient()),
                order.getDateCommande(),
                order.getDateLivraisonPrevue(),
                order.getDateLivraisonReelle(),
                order.getPriority(),
                order.getStatus(),
                lignes,
                steps,
                qualityControlResponse,
                calculerRetardEnJours(order)
        );
    }

    private OrderLineResponse toLineResponse(OrderLine line) {
        return new OrderLineResponse(
                line.getId(),
                productMapper.toResponse(line.getProduct()),
                line.getQuantite(),
                line.getTaille(),
                line.getCouleur(),
                line.getPrixUnitaire(),
                line.getQuantiteProduite()
        );
    }
    
    public List<ProductionStepResponse> toStepResponses(List<ProductionStep> steps) {
        return steps.stream().map(this::toStepResponse).toList();
    }
    
    private ProductionStepResponse toStepResponse(ProductionStep step) {
        return new ProductionStepResponse(
                step.getId(),
                step.getType(),
                step.getStatus(),
                step.getResponsable(),
                step.getDateDebut(),
                step.getDateFinPrevue(),
                step.getDateFinReelle(),
                step.getCommentaire(),
                step.getQuantiteTraitee()
        );
    }

    private QualityControlResponse toQualityControlResponse(QualityControl qualityControl) {
        return new QualityControlResponse(
                qualityControl.getId(),
                qualityControl.getResult(),
                qualityControl.getDateControle(),
                qualityControl.getControleur(),
                qualityControl.getCommentaire()
        );
    }

    // Retard = ecart entre aujourd'hui (ou la date de livraison reelle si deja livree)
    // et la date de livraison prevue. Negatif ou nul = pas de retard.
    private long calculerRetardEnJours(Order order) {
        LocalDate reference = order.getDateLivraisonReelle() != null
                ? order.getDateLivraisonReelle()
                : LocalDate.now();

        long ecart = ChronoUnit.DAYS.between(order.getDateLivraisonPrevue(), reference);
        return Math.max(ecart, 0);
    }
}