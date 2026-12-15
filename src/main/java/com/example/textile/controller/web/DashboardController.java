package com.example.textile.controller.web;

import com.example.textile.entity.OrderStatus;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductionWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final OrderService orderService;
    private final ProductionWorkflowService workflowService;

    public DashboardController(OrderService orderService, ProductionWorkflowService workflowService) {
        this.orderService = orderService;
        this.workflowService = workflowService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("enCours", orderService.countOrdersByStatus(OrderStatus.EN_PRODUCTION));
        model.addAttribute("enControle", orderService.countOrdersByStatus(OrderStatus.EN_CONTROLE_QUALITE));
        model.addAttribute("pretesLivraison", orderService.countOrdersByStatus(OrderStatus.PRETE_LIVRAISON));
        model.addAttribute("livrees", orderService.countOrdersByStatus(OrderStatus.LIVREE));
        model.addAttribute("nonConformes", orderService.countOrdersByStatus(OrderStatus.NON_CONFORME));
        // Listes deja triees par priorite (tres urgentes d'abord) par la couche service
        model.addAttribute("commandesEnCours", workflowService.listInProgressOrders());
        model.addAttribute("commandesEnRetard", workflowService.listDelayedOrders());
        model.addAttribute("commandesARisque", workflowService.listAtRiskOrders());
        return "dashboard";
    }
}
