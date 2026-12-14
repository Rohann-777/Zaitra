package com.example.textile.config;

import com.example.textile.dto.request.*;
import com.example.textile.dto.response.ClientResponse;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.dto.response.ProductResponse;
import com.example.textile.entity.Priority;
import com.example.textile.entity.QualityResult;
import com.example.textile.entity.StepType;
import com.example.textile.repository.OrderRepository;
import com.example.textile.service.ClientService;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductService;
import com.example.textile.service.ProductionWorkflowService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Jeu de donnees de demonstration, recree a chaque demarrage (H2 est en
// memoire). Pour demarrer avec une base vide, commente l'annotation
// @Component ci-dessous.
@Component
public class DataSeeder implements CommandLineRunner {

    private final ClientService clientService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ProductionWorkflowService workflowService;
    private final OrderRepository orderRepository;

    public DataSeeder(ClientService clientService, ProductService productService, OrderService orderService,
                       ProductionWorkflowService workflowService, OrderRepository orderRepository) {
        this.clientService = clientService;
        this.productService = productService;
        this.orderService = orderService;
        this.workflowService = workflowService;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        ClientResponse dupont = clientService.createClient(
                new CreateClientRequest("Dupont Textile", "contact@dupont.mg", "0340000000", "Antananarivo"));
        ClientResponse rakoto = clientService.createClient(
                new CreateClientRequest("Rakoto SARL", "rakoto@sarl.mg", "0330000000", "Fianarantsoa"));
        ClientResponse rabe = clientService.createClient(
                new CreateClientRequest("Rabe Confection", "rabe@confection.mg", "0320000000", "Toamasina"));

        ProductResponse chemise = productService.createProduct(
                new CreateProductRequest("CHEM-001", "Chemise homme", "Chemise en coton"));
        ProductResponse pantalon = productService.createProduct(
                new CreateProductRequest("PANT-001", "Pantalon femme", "Pantalon en lin"));
        ProductResponse robe = productService.createProduct(
                new CreateProductRequest("ROBE-001", "Robe enfant", "Robe en coton imprime"));

        // Commande 1 : juste creee, workflow pas encore demarre
        creerCommande(dupont.id(), chemise.id(), 300, "M", "Bleu", "12.00", 20, Priority.NORMALE);

        // Commande 2 : en cours de production (coupe terminee, couture en cours)
        OrderResponse commande2 = creerCommande(rakoto.id(), pantalon.id(), 200, "L", "Noir", "15.00", 25, Priority.URGENTE);
        workflowService.startProduction(commande2.id(), new StartStepRequest("Rakoto"));
        workflowService.completeStep(commande2.id(), StepType.COUPE, new CompleteStepRequest(200, null, "RAS"));
        workflowService.startStep(commande2.id(), StepType.COUTURE, new StartStepRequest("Voahangy"));

        // Commande 3 : workflow complet jusqu'a la livraison
        OrderResponse commande3 = creerCommande(rabe.id(), robe.id(), 500, "S", "Rose", "10.00", 30, Priority.NORMALE);
        workflowService.startProduction(commande3.id(), new StartStepRequest("Rakoto"));
        workflowService.completeStep(commande3.id(), StepType.COUPE, new CompleteStepRequest(500, null, "RAS"));
        workflowService.startStep(commande3.id(), StepType.COUTURE, new StartStepRequest("Voahangy"));
        workflowService.completeStep(commande3.id(), StepType.COUTURE, new CompleteStepRequest(480, null, "20 pieces mises de cote"));
        workflowService.startStep(commande3.id(), StepType.FINITION, new StartStepRequest("Njaka"));
        workflowService.completeStep(commande3.id(), StepType.FINITION, new CompleteStepRequest(450, null, null));
        workflowService.performQualityControl(commande3.id(), new QualityControlRequest(QualityResult.CONFORME, "Hery", "RAS", null));
        workflowService.deliverOrder(commande3.id(), new DeliveryRequest(null));

        // Commande 4 : non conforme, livraison bloquee
        OrderResponse commande4 = creerCommande(dupont.id(), chemise.id(), 100, "L", "Blanc", "12.00", 15, Priority.TRES_URGENTE);
        workflowService.startProduction(commande4.id(), new StartStepRequest("Rakoto"));
        workflowService.completeStep(commande4.id(), StepType.COUPE, new CompleteStepRequest(100, null, null));
        workflowService.startStep(commande4.id(), StepType.COUTURE, new StartStepRequest("Voahangy"));
        workflowService.completeStep(commande4.id(), StepType.COUTURE, new CompleteStepRequest(100, null, null));
        workflowService.startStep(commande4.id(), StepType.FINITION, new StartStepRequest("Njaka"));
        workflowService.completeStep(commande4.id(), StepType.FINITION, new CompleteStepRequest(95, null, "5 pieces defectueuses"));
        workflowService.performQualityControl(commande4.id(), new QualityControlRequest(QualityResult.NON_CONFORME, "Hery", "Coutures irregulieres", null));

        // Commande 5 : en retard (date forcee dans le passe apres creation, pour contourner la validation @Future)
        OrderResponse commande5 = creerCommande(rakoto.id(), robe.id(), 150, "M", "Rouge", "11.50", 10, Priority.URGENTE);
        orderRepository.findById(commande5.id()).ifPresent(order -> {
            order.setDateLivraisonPrevue(LocalDate.now().minusDays(5));
            orderRepository.save(order);
        });

        System.out.println("### Jeu de donnees de demonstration cree : 3 clients, 3 produits, 5 commandes.");
    }

    private OrderResponse creerCommande(Long clientId, Long productId, int quantite, String taille, String couleur,
                                         String prixUnitaire, int joursDelai, Priority priority) {
        OrderLineRequest ligne = new OrderLineRequest(productId, quantite, taille, couleur, new BigDecimal(prixUnitaire));
        CreateOrderRequest request = new CreateOrderRequest(
                clientId, LocalDate.now().plusDays(joursDelai), priority, List.of(ligne));
        return orderService.createOrder(request);
    }
}