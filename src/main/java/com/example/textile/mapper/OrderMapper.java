package com.example.textile.mapper;

import com.example.textile.dto.response.OrderLineResponse;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.dto.response.ProductionStepResponse;
import com.example.textile.dto.response.QualityControlResponse;
import com.example.textile.entity.Order;
import com.example.textile.entity.OrderLine;
import com.example.textile.entity.ProductionStep;
import com.example.textile.entity.QualityControl;
import com.example.textile.entity.StepStatus;
import com.example.textile.util.DelaiCalculator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class OrderMapper {

    private final ClientMapper clientMapper;
    private final ProductMapper productMapper;

    public OrderMapper(ClientMapper clientMapper, ProductMapper productMapper) {
        this.clientMapper = clientMapper;
        this.productMapper = productMapper;
    }

    public OrderResponse toResponse(Order order) {
        LocalDate today = LocalDate.now();

        List<OrderLineResponse> lignes = order.getLignes().stream()
                .map(this::toLineResponse)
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
                toStepResponses(order),
                qualityControlResponse,
                DelaiCalculator.retardEnJours(order, today),
                DelaiCalculator.dureePrevueJours(order),
                DelaiCalculator.dureeReelleJours(order, today),
                DelaiCalculator.datePrevisionnelleLivraison(order, today),
                DelaiCalculator.retardPrevisionnelJours(order, today),
                DelaiCalculator.risqueRetard(order, today),
                DelaiCalculator.quantiteCommandee(order)
        );
    }

    public List<ProductionStepResponse> toStepResponses(Order order) {
        LocalDate today = LocalDate.now();
        return order.getSteps().stream().map(step -> toStepResponse(order, step, today)).toList();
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

    private ProductionStepResponse toStepResponse(Order order, ProductionStep step, LocalDate today) {
        Integer attendue = DelaiCalculator.quantiteAttendue(order, step);
        // Ecart = pieces perdues a l'etape (ex : 500 coupees -> 480 cousues : ecart de 20 a la couture)
        Integer ecart = step.getStatus() == StepStatus.TERMINEE && attendue != null
                ? attendue - step.getQuantiteTraitee()
                : null;
        return new ProductionStepResponse(
                step.getId(),
                step.getType(),
                step.getStatus(),
                step.getResponsable(),
                step.getDateDebut(),
                step.getDateFinPrevue(),
                step.getDateFinReelle(),
                step.getCommentaire(),
                step.getQuantiteTraitee(),
                attendue,
                ecart,
                DelaiCalculator.retardEtape(step, today)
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
}
