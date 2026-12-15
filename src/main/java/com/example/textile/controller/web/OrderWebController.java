package com.example.textile.controller.web;

import com.example.textile.dto.request.*;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import com.example.textile.entity.QualityResult;
import com.example.textile.entity.StepType;
import com.example.textile.service.ClientService;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductService;
import com.example.textile.service.ProductionWorkflowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderWebController {

    private final OrderService orderService;
    private final ProductionWorkflowService workflowService;
    private final ClientService clientService;
    private final ProductService productService;

    public OrderWebController(OrderService orderService, ProductionWorkflowService workflowService,
                               ClientService clientService, ProductService productService) {
        this.orderService = orderService;
        this.workflowService = workflowService;
        this.clientService = clientService;
        this.productService = productService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status,
                        @RequestParam(required = false) Priority priority,
                        @RequestParam(required = false) String search,
                        @PageableDefault(size = 10, sort = "dateCommande") Pageable pageable,
                        Model model) {
        Page<OrderResponse> orders = orderService.listOrders(status, priority, search, pageable);
        model.addAttribute("orders", orders);
        model.addAttribute("statuts", OrderStatus.values());
        model.addAttribute("priorites", Priority.values());
        model.addAttribute("statusFiltre", status);
        model.addAttribute("prioriteFiltre", priority);
        model.addAttribute("search", search);
        return "orders/list";
    }

    @GetMapping("/delayed")
    public String delayed(Model model) {
        model.addAttribute("orders", workflowService.listDelayedOrders());
        model.addAttribute("atRisk", workflowService.listAtRiskOrders());
        return "orders/delayed";
    }

    /** Commandes en cours (ni livrees ni annulees), les plus urgentes d'abord. */
    @GetMapping("/in-progress")
    public String inProgress(Model model) {
        model.addAttribute("orders", workflowService.listInProgressOrders());
        return "orders/in-progress";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        OrderFormData formData = new OrderFormData();
        formData.getLignes().add(new OrderLineFormData());
        model.addAttribute("formData", formData);
        model.addAttribute("clients", clientService.listClients(Pageable.unpaged()).getContent());
        model.addAttribute("products", productService.listProducts(Pageable.unpaged()).getContent());
        return "orders/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("formData") OrderFormData formData, BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", clientService.listClients(Pageable.unpaged()).getContent());
            model.addAttribute("products", productService.listProducts(Pageable.unpaged()).getContent());
            return "orders/form";
        }

        List<OrderLineRequest> lignes = formData.getLignes().stream()
                .map(l -> new OrderLineRequest(l.getProductId(), l.getQuantite(), l.getTaille(), l.getCouleur(), l.getPrixUnitaire()))
                .toList();

        CreateOrderRequest request = new CreateOrderRequest(
                formData.getClientId(), formData.getDateLivraisonPrevue(), formData.getPriority(), lignes);

        OrderResponse created = orderService.createOrder(request);
        return "redirect:/orders/" + created.id();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrder(id));
        return "orders/detail";
    }

    @PostMapping("/{id}/workflow/start")
    public String startProduction(@PathVariable Long id, @RequestParam String responsable,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinPrevue) {
        workflowService.startProduction(id, new StartStepRequest(responsable, dateFinPrevue));
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/workflow/steps/{step}/start")
    public String startStep(@PathVariable Long id, @PathVariable StepType step, @RequestParam String responsable,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinPrevue) {
        workflowService.startStep(id, step, new StartStepRequest(responsable, dateFinPrevue));
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/workflow/steps/{step}/complete")
    public String completeStep(@PathVariable Long id, @PathVariable StepType step,
                                @RequestParam Integer quantiteTraitee,
                                @RequestParam(required = false) String commentaire) {
        workflowService.completeStep(id, step, new CompleteStepRequest(quantiteTraitee, null, commentaire));
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/workflow/quality-control")
    public String qualityControl(@PathVariable Long id, @RequestParam QualityResult result,
                                  @RequestParam String controleur,
                                  @RequestParam(required = false) String commentaire) {
        workflowService.performQualityControl(id, new QualityControlRequest(result, controleur, commentaire, null));
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/workflow/delivery")
    public String delivery(@PathVariable Long id) {
        workflowService.deliverOrder(id, new DeliveryRequest(null));
        return "redirect:/orders/" + id;
    }
}