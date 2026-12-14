package com.example.textile.service.impl;

import com.example.textile.dto.request.CompleteStepRequest;
import com.example.textile.dto.request.DeliveryRequest;
import com.example.textile.dto.request.QualityControlRequest;
import com.example.textile.dto.request.StartStepRequest;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.entity.*;
import com.example.textile.exception.BusinessException;
import com.example.textile.exception.InvalidOperationException;
import com.example.textile.mapper.OrderMapper;
import com.example.textile.repository.OrderRepository;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductionWorkflowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductionWorkflowServiceImpl implements ProductionWorkflowService {

    private static final List<StepType> ORDRE_ETAPES = Arrays.asList(StepType.values());

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public ProductionWorkflowServiceImpl(OrderService orderService, OrderRepository orderRepository,
                                          OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderResponse startProduction(Long orderId, StartStepRequest request) {
        Order order = orderService.getOrderEntityOrThrow(orderId);

        if (order.getStatus() != OrderStatus.CREEE) {
            throw new InvalidOperationException("La production a deja ete demarree pour cette commande");
        }

        ProductionStep coupe = getStep(order, StepType.COUPE);
        coupe.setStatus(StepStatus.EN_COURS);
        coupe.setResponsable(request.responsable());
        coupe.setDateDebut(LocalDate.now());

        order.setStatus(OrderStatus.EN_PRODUCTION);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse startStep(Long orderId, StepType type, StartStepRequest request) {
        if (type == StepType.COUPE) {
            throw new InvalidOperationException("L'etape COUPE demarre via /production/start");
        }

        Order order = orderService.getOrderEntityOrThrow(orderId);
        ProductionStep step = getStep(order, type);

        if (step.getStatus() != StepStatus.AUTORISEE) {
            throw new InvalidOperationException(
                    "L'etape " + type + " n'est pas autorisee (l'etape precedente n'est pas terminee, ou celle-ci est deja demarree)");
        }

        step.setStatus(StepStatus.EN_COURS);
        step.setResponsable(request.responsable());
        step.setDateDebut(LocalDate.now());

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse completeStep(Long orderId, StepType type, CompleteStepRequest request) {
        Order order = orderService.getOrderEntityOrThrow(orderId);
        ProductionStep step = getStep(order, type);

        if (step.getStatus() != StepStatus.EN_COURS) {
            throw new InvalidOperationException("L'etape " + type + " n'est pas en cours, impossible de la terminer");
        }

        int quantiteCommandee = order.getLignes().stream().mapToInt(OrderLine::getQuantite).sum();
        if (request.quantiteTraitee() > quantiteCommandee) {
            throw new BusinessException(
                    "La quantite traitee (" + request.quantiteTraitee()
                            + ") ne peut pas depasser la quantite commandee (" + quantiteCommandee + ")");
        }

        int indexEtape = ORDRE_ETAPES.indexOf(type);
        if (indexEtape > 0) {
            ProductionStep etapePrecedente = getStep(order, ORDRE_ETAPES.get(indexEtape - 1));
            if (request.quantiteTraitee() > etapePrecedente.getQuantiteTraitee()) {
                throw new BusinessException(
                        "La quantite traitee a l'etape " + type + " (" + request.quantiteTraitee()
                                + ") ne peut pas depasser celle de l'etape precedente ("
                                + etapePrecedente.getQuantiteTraitee() + ")");
            }
        }

        step.setQuantiteTraitee(request.quantiteTraitee());
        step.setDateFinReelle(request.dateFinReelle() != null ? request.dateFinReelle() : LocalDate.now());
        step.setCommentaire(request.commentaire());
        step.setStatus(StepStatus.TERMINEE);

        repartirQuantiteProduite(order, request.quantiteTraitee());

        if (indexEtape < ORDRE_ETAPES.size() - 1) {
            ProductionStep etapeSuivante = getStep(order, ORDRE_ETAPES.get(indexEtape + 1));
            etapeSuivante.setStatus(StepStatus.AUTORISEE);
        } else {
            order.setStatus(OrderStatus.EN_CONTROLE_QUALITE);
        }

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse performQualityControl(Long orderId, QualityControlRequest request) {
        Order order = orderService.getOrderEntityOrThrow(orderId);

        if (order.getStatus() != OrderStatus.EN_CONTROLE_QUALITE) {
            throw new InvalidOperationException(
                    "La commande n'est pas prete pour le controle qualite (production non terminee)");
        }

        QualityControl qualityControl = new QualityControl();
        qualityControl.setResult(request.result());
        qualityControl.setControleur(request.controleur());
        qualityControl.setCommentaire(request.commentaire());
        qualityControl.setDateControle(request.dateControle() != null ? request.dateControle() : LocalDate.now());

        order.setQualityControl(qualityControl);
        order.setStatus(request.result() == QualityResult.CONFORME
                ? OrderStatus.PRETE_LIVRAISON
                : OrderStatus.NON_CONFORME);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse deliverOrder(Long orderId, DeliveryRequest request) {
        Order order = orderService.getOrderEntityOrThrow(orderId);

        if (order.getStatus() != OrderStatus.PRETE_LIVRAISON) {
            throw new InvalidOperationException(
                    "La commande ne peut pas etre livree : elle doit etre conforme et la production terminee");
        }

        order.setDateLivraisonReelle(
                request.dateLivraisonReelle() != null ? request.dateLivraisonReelle() : LocalDate.now());
        order.setStatus(OrderStatus.LIVREE);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listDelayedOrders() {
        List<OrderStatus> statutsExclus = List.of(OrderStatus.LIVREE, OrderStatus.ANNULEE);
        return orderRepository
                .findByDateLivraisonPrevueBeforeAndStatusNotIn(LocalDate.now(), statutsExclus)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    private ProductionStep getStep(Order order, StepType type) {
        return order.getSteps().stream()
                .filter(step -> step.getType() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Etape " + type + " introuvable pour la commande " + order.getId()));
    }

    // Repartit la quantite traitee a une etape entre les lignes de la commande,
    // proportionnellement a la quantite commandee de chaque ligne.
    // Simplification assumee : le cahier des charges raisonne au niveau de la
    // commande entiere (exemple des 500 chemises), donc quantiteProduite sur
    // chaque ligne refletera la derniere etape completee, repartie au prorata.
    private void repartirQuantiteProduite(Order order, int quantiteTraitee) {
        int quantiteTotale = order.getLignes().stream().mapToInt(OrderLine::getQuantite).sum();
        if (quantiteTotale == 0) {
            return;
        }
        int quantiteRestante = quantiteTraitee;
        List<OrderLine> lignes = order.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            OrderLine ligne = lignes.get(i);
            int part;
            if (i == lignes.size() - 1) {
                part = quantiteRestante;
            } else {
                part = (int) Math.floor((double) ligne.getQuantite() / quantiteTotale * quantiteTraitee);
                quantiteRestante -= part;
            }
            ligne.setQuantiteProduite(part);
        }
    }
}