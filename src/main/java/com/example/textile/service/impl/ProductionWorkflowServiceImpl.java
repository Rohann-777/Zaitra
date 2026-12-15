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
import com.example.textile.util.DelaiCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
@Validated // valide les parametres annotes @Valid dans l'interface
public class ProductionWorkflowServiceImpl implements ProductionWorkflowService {

    private static final List<StepType> ORDRE_ETAPES = Arrays.asList(StepType.values());
    private static final List<OrderStatus> STATUTS_TERMINES = List.of(OrderStatus.LIVREE, OrderStatus.ANNULEE);

    // Tableau de bord : les plus urgentes d'abord (TRES_URGENTE > URGENTE > NORMALE), puis la plus proche echeance.
    // Tri fait en Java : en base, la priorite est stockee en texte et un tri SQL serait alphabetique.
    private static final Comparator<Order> PAR_PRIORITE = Comparator
            .comparing(Order::getPriority, Comparator.reverseOrder())
            .thenComparing(Order::getDateLivraisonPrevue)
            .thenComparing(Order::getNumero);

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
        demarrer(order, coupe, request);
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

        // Workflow strict : une etape n'est AUTORISEE que lorsque la precedente est TERMINEE
        if (step.getStatus() != StepStatus.AUTORISEE) {
            throw new InvalidOperationException(
                    "L'etape " + type + " n'est pas autorisee (l'etape precedente n'est pas terminee, ou celle-ci est deja demarree)");
        }

        demarrer(order, step, request);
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

        // Quantites : jamais plus que commande, jamais plus que l'etape precedente
        int quantiteCommandee = DelaiCalculator.quantiteCommandee(order);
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

        // Dates coherentes : fin reelle ni dans le futur, ni avant le debut de l'etape
        LocalDate today = LocalDate.now();
        LocalDate dateFin = request.dateFinReelle() != null ? request.dateFinReelle() : today;
        if (dateFin.isAfter(today)) {
            throw new BusinessException("La date de fin reelle ne peut pas etre dans le futur");
        }
        if (step.getDateDebut() != null && dateFin.isBefore(step.getDateDebut())) {
            throw new BusinessException("La date de fin reelle (" + dateFin
                    + ") ne peut pas etre anterieure au debut de l'etape (" + step.getDateDebut() + ")");
        }

        step.setQuantiteTraitee(request.quantiteTraitee());
        step.setDateFinReelle(dateFin);
        step.setCommentaire(request.commentaire());
        step.setStatus(StepStatus.TERMINEE);

        repartirQuantiteProduite(order, request.quantiteTraitee());

        if (indexEtape < ORDRE_ETAPES.size() - 1) {
            // ex : COUPE_TERMINEE -> COUTURE_AUTORISEE
            ProductionStep etapeSuivante = getStep(order, ORDRE_ETAPES.get(indexEtape + 1));
            etapeSuivante.setStatus(StepStatus.AUTORISEE);
        } else {
            // Finition terminee : controle qualite obligatoire avant livraison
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

        LocalDate today = LocalDate.now();
        LocalDate dateControle = request.dateControle() != null ? request.dateControle() : today;
        if (dateControle.isAfter(today)) {
            throw new BusinessException("La date du controle ne peut pas etre dans le futur");
        }
        LocalDate finFinition = getStep(order, StepType.FINITION).getDateFinReelle();
        if (finFinition != null && dateControle.isBefore(finFinition)) {
            throw new BusinessException("Le controle (" + dateControle
                    + ") ne peut pas etre anterieur a la fin de la finition (" + finFinition + ")");
        }

        QualityControl qualityControl = new QualityControl();
        qualityControl.setResult(request.result());
        qualityControl.setControleur(request.controleur());
        qualityControl.setCommentaire(request.commentaire());
        qualityControl.setDateControle(dateControle);

        order.setQualityControl(qualityControl);
        // Une commande non conforme ne pourra pas etre livree (statut NON_CONFORME bloquant)
        order.setStatus(request.result() == QualityResult.CONFORME
                ? OrderStatus.PRETE_LIVRAISON
                : OrderStatus.NON_CONFORME);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse deliverOrder(Long orderId, DeliveryRequest request) {
        Order order = orderService.getOrderEntityOrThrow(orderId);

        if (order.getStatus() == OrderStatus.NON_CONFORME) {
            throw new InvalidOperationException("Une commande non conforme ne peut pas etre livree");
        }
        if (order.getStatus() != OrderStatus.PRETE_LIVRAISON) {
            throw new InvalidOperationException(
                    "La commande ne peut pas etre livree : elle doit etre conforme et la production terminee");
        }

        LocalDate today = LocalDate.now();
        LocalDate dateLivraison = request.dateLivraisonReelle() != null ? request.dateLivraisonReelle() : today;
        if (dateLivraison.isAfter(today)) {
            throw new BusinessException("La date de livraison ne peut pas etre dans le futur");
        }
        LocalDate dateControle = order.getQualityControl() != null ? order.getQualityControl().getDateControle() : null;
        if (dateControle != null && dateLivraison.isBefore(dateControle)) {
            throw new BusinessException("La livraison (" + dateLivraison
                    + ") ne peut pas etre anterieure au controle qualite (" + dateControle + ")");
        }

        order.setDateLivraisonReelle(dateLivraison);
        order.setStatus(OrderStatus.LIVREE);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listDelayedOrders() {
        return orderRepository
                .findByDateLivraisonPrevueBeforeAndStatusNotIn(LocalDate.now(), STATUTS_TERMINES)
                .stream()
                .sorted(PAR_PRIORITE)
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listInProgressOrders() {
        return orderRepository.findByStatusNotIn(STATUTS_TERMINES).stream()
                .sorted(PAR_PRIORITE)
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listAtRiskOrders() {
        LocalDate today = LocalDate.now();
        return orderRepository.findByStatusNotIn(STATUTS_TERMINES).stream()
                // pas encore en retard (celles-la sont dans /delayed) ...
                .filter(order -> !order.getDateLivraisonPrevue().isBefore(today))
                // ... mais susceptibles de l'etre
                .filter(order -> DelaiCalculator.risqueRetard(order, today))
                .sorted(PAR_PRIORITE)
                .map(orderMapper::toResponse)
                .toList();
    }

    private void demarrer(Order order, ProductionStep step, StartStepRequest request) {
        step.setStatus(StepStatus.EN_COURS);
        step.setResponsable(request.responsable().trim());
        step.setDateDebut(LocalDate.now());
        if (request.dateFinPrevue() != null) {
            if (request.dateFinPrevue().isAfter(order.getDateLivraisonPrevue())) {
                throw new BusinessException("La fin prevue de l'etape (" + request.dateFinPrevue()
                        + ") ne peut pas depasser la livraison prevue (" + order.getDateLivraisonPrevue() + ")");
            }
            step.setDateFinPrevue(request.dateFinPrevue());
            // Les etapes suivantes sont replanifiees a partir de cette nouvelle echeance
            DelaiCalculator.planifier(order, LocalDate.now());
        }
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
        int quantiteTotale = DelaiCalculator.quantiteCommandee(order);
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
