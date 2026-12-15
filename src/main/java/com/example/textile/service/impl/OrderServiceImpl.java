package com.example.textile.service.impl;

import com.example.textile.dto.request.CreateOrderRequest;
import com.example.textile.dto.request.OrderLineRequest;
import com.example.textile.dto.request.UpdateOrderLinesRequest;
import com.example.textile.dto.request.UpdateOrderRequest;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.dto.response.ProductionStepResponse;
import com.example.textile.entity.*;
import com.example.textile.exception.InvalidOperationException;
import com.example.textile.exception.ResourceNotFoundException;
import com.example.textile.mapper.OrderMapper;
import com.example.textile.repository.ClientRepository;
import com.example.textile.repository.OrderNumberSequenceRepository;
import com.example.textile.repository.OrderRepository;
import com.example.textile.repository.ProductRepository;
import com.example.textile.service.OrderService;
import com.example.textile.util.DelaiCalculator;
import com.example.textile.util.OrderSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@Validated // valide les parametres annotes @Valid dans l'interface
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderNumberSequenceRepository numberSequenceRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ClientRepository clientRepository,
                             ProductRepository productRepository,
                             OrderNumberSequenceRepository numberSequenceRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.numberSequenceRepository = numberSequenceRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Client", request.clientId()));

        Order order = new Order();
        order.setNumero(genererNumero());
        order.setClient(client);
        order.setDateCommande(LocalDate.now());
        order.setDateLivraisonPrevue(request.dateLivraisonPrevue());
        order.setPriority(request.priority());
        order.setStatus(OrderStatus.CREEE);

        for (OrderLineRequest ligneRequest : request.lignes()) {
            order.addLigne(construireLigne(ligneRequest));
        }

        initialiserEtapesProduction(order);
        // Planification : date de fin prevue de chaque etape, jusqu'a la livraison prevue
        DelaiCalculator.planifier(order, LocalDate.now());

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return orderMapper.toResponse(getOrderEntityOrThrow(id));
    }

    @Override
    public Order getOrderEntityOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Order", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductionStepResponse> getProductionSteps(Long orderId) {
        Order order = getOrderEntityOrThrow(orderId);
        return orderMapper.toStepResponses(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(OrderStatus status, Priority priority, String search, Pageable pageable) {
        Specification<Order> spec = Specification
                .where(OrderSpecifications.hasStatus(status))
                .and(OrderSpecifications.hasPriority(priority))
                .and(OrderSpecifications.matchesSearch(search));

        return orderRepository.findAll(spec, pageable).map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderResponse updateOrder(Long id, UpdateOrderRequest request) {
        Order order = getOrderEntityOrThrow(id);

        if (order.getStatus() == OrderStatus.LIVREE) {
            throw new InvalidOperationException("Impossible de modifier une commande deja livree");
        }
        if (order.getStatus() == OrderStatus.ANNULEE) {
            throw new InvalidOperationException("Impossible de modifier une commande annulee");
        }

        boolean dateModifiee = !request.dateLivraisonPrevue().equals(order.getDateLivraisonPrevue());
        order.setDateLivraisonPrevue(request.dateLivraisonPrevue());
        order.setPriority(request.priority());
        if (dateModifiee) {
            // Nouvelle echeance : on replanifie les etapes qui n'ont pas encore demarre
            DelaiCalculator.planifier(order, LocalDate.now());
        }
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderLines(Long id, UpdateOrderLinesRequest request) {
        Order order = getOrderEntityOrThrow(id);

        // Les quantites servent de reference au workflow : on les fige des le demarrage
        if (order.getStatus() != OrderStatus.CREEE) {
            throw new InvalidOperationException(
                    "Les lignes ne sont modifiables que tant que la production n'a pas demarre");
        }

        // orphanRemoval supprime les anciennes lignes
        order.getLignes().clear();
        for (OrderLineRequest ligneRequest : request.lignes()) {
            order.addLigne(construireLigne(ligneRequest));
        }
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = getOrderEntityOrThrow(id);

        if (order.getStatus() == OrderStatus.LIVREE) {
            throw new InvalidOperationException("Impossible d'annuler une commande deja livree");
        }
        if (order.getStatus() == OrderStatus.ANNULEE) {
            throw new InvalidOperationException("La commande est deja annulee");
        }

        // Les etapes non terminees sont bloquees : plus aucune action de workflow possible
        for (ProductionStep step : order.getSteps()) {
            if (step.getStatus() != StepStatus.TERMINEE) {
                step.setStatus(StepStatus.BLOQUEE);
            }
        }
        order.setStatus(OrderStatus.ANNULEE);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Order order = getOrderEntityOrThrow(id);

        if (order.getStatus() != OrderStatus.CREEE) {
            throw new InvalidOperationException(
                    "Seule une commande dont la production n'a pas demarre peut etre supprimee ; sinon, annulez-la");
        }
        orderRepository.delete(order);
    }

    private OrderLine construireLigne(OrderLineRequest ligneRequest) {
        Product product = productRepository.findById(ligneRequest.productId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Product", ligneRequest.productId()));

        OrderLine ligne = new OrderLine();
        ligne.setProduct(product);
        ligne.setQuantite(ligneRequest.quantite());
        ligne.setTaille(ligneRequest.taille());
        ligne.setCouleur(ligneRequest.couleur());
        ligne.setPrixUnitaire(ligneRequest.prixUnitaire());
        return ligne;
    }
    
    @Override
    public long countOrdersByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }
    
    @Override
    public long countOrdersByPriority(Priority priority) {
        return orderRepository.countByPriority(priority);
    }

    private void initialiserEtapesProduction(Order order) {
        for (StepType type : StepType.values()) {
            ProductionStep step = new ProductionStep();
            step.setType(type);
            step.setStatus(StepStatus.EN_ATTENTE);
            order.addStep(step);
        }
    }

    private String genererNumero() {
        int annee = Year.now().getValue();
        String prefix = "CMD-" + annee + "-";

        // Compteur persistant par annee (verrouille) : un numero n'est jamais reattribue,
        // meme si la commande qui le portait a ete supprimee. A la premiere utilisation,
        // il est initialise depuis le plus grand numero existant de l'annee.
        OrderNumberSequence compteur = numberSequenceRepository.findWithLockByAnnee(annee)
                .orElseGet(() -> new OrderNumberSequence(annee,
                        orderRepository.findTopByNumeroStartingWithOrderByNumeroDesc(prefix)
                                .map(last -> Long.parseLong(last.getNumero().substring(prefix.length())))
                                .orElse(0L)));

        long sequence = compteur.getDernierNumero() + 1;
        String numero = prefix + String.format("%04d", sequence);

        while (orderRepository.existsByNumero(numero)) {
            sequence++;
            numero = prefix + String.format("%04d", sequence);
        }

        compteur.setDernierNumero(sequence);
        numberSequenceRepository.save(compteur);
        return numero;
    }
}