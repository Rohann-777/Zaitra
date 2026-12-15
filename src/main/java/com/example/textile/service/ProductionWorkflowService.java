package com.example.textile.service;

import com.example.textile.dto.request.CompleteStepRequest;
import com.example.textile.dto.request.DeliveryRequest;
import com.example.textile.dto.request.QualityControlRequest;
import com.example.textile.dto.request.StartStepRequest;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.entity.StepType;
import jakarta.validation.Valid;

import java.util.List;

// Validation de methode : memes regles pour l'API REST et pour l'interface Thymeleaf.
public interface ProductionWorkflowService {

    OrderResponse startProduction(Long orderId, @Valid StartStepRequest request);

    OrderResponse startStep(Long orderId, StepType type, @Valid StartStepRequest request);

    OrderResponse completeStep(Long orderId, StepType type, @Valid CompleteStepRequest request);

    OrderResponse performQualityControl(Long orderId, @Valid QualityControlRequest request);

    OrderResponse deliverOrder(Long orderId, @Valid DeliveryRequest request);

    /** Commandes dont la date prevue est depassee (ni livrees ni annulees), les plus urgentes d'abord. */
    List<OrderResponse> listDelayedOrders();

    /** Commandes en cours (ni livrees ni annulees), triees par priorite puis par date prevue. */
    List<OrderResponse> listInProgressOrders();

    /**
     * Commandes pas encore en retard mais susceptibles de l'etre (prevision posterieure a la date
     * prevue, ou livraison bloquee par un controle non conforme), les plus urgentes d'abord.
     */
    List<OrderResponse> listAtRiskOrders();
}
