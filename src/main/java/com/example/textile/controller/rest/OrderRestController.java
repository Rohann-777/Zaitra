package com.example.textile.controller.rest;

import com.example.textile.dto.request.*;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.dto.response.ProductionStepResponse;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import com.example.textile.entity.StepType;
import com.example.textile.mapper.OrderMapper;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductionWorkflowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    private final OrderService orderService;
    private final ProductionWorkflowService workflowService;
    private final OrderMapper orderMapper;

    public OrderRestController(OrderService orderService, ProductionWorkflowService workflowService,
                                OrderMapper orderMapper) {
        this.orderService = orderService;
        this.workflowService = workflowService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.createOrder(request);
        return ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "dateCommande") Pageable pageable) {
        return ResponseEntity.ok(orderService.listOrders(status, priority, search, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateOrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrder(id, request));
    }

    @PutMapping("/{id}/lignes")
    public ResponseEntity<OrderResponse> updateLines(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateOrderLinesRequest request) {
        return ResponseEntity.ok(orderService.updateOrderLines(id, request));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    /** Commandes dont la date prevue est depassee, les plus urgentes d'abord. */
    @GetMapping("/delayed")
    public ResponseEntity<List<OrderResponse>> delayed() {
        return ResponseEntity.ok(workflowService.listDelayedOrders());
    }

    /** Commandes en cours (ni livrees ni annulees), les plus urgentes d'abord : tableau de bord de production. */
    @GetMapping("/in-progress")
    public ResponseEntity<List<OrderResponse>> inProgress() {
        return ResponseEntity.ok(workflowService.listInProgressOrders());
    }

    /** Commandes pas encore en retard mais susceptibles d'etre livrees en retard. */
    @GetMapping("/at-risk")
    public ResponseEntity<List<OrderResponse>> atRisk() {
        return ResponseEntity.ok(workflowService.listAtRiskOrders());
    }

    @GetMapping("/{id}/production")
    public ResponseEntity<List<ProductionStepResponse>> production(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getProductionSteps(id));
    }

    @PostMapping("/{id}/production/start")
    public ResponseEntity<OrderResponse> startProduction(@PathVariable Long id,
                                                           @Valid @RequestBody StartStepRequest request) {
        return ResponseEntity.ok(workflowService.startProduction(id, request));
    }

    @PostMapping("/{id}/production/steps/{step}/start")
    public ResponseEntity<OrderResponse> startStep(@PathVariable Long id, @PathVariable StepType step,
                                                    @Valid @RequestBody StartStepRequest request) {
        return ResponseEntity.ok(workflowService.startStep(id, step, request));
    }

    @PostMapping("/{id}/production/steps/{step}/complete")
    public ResponseEntity<OrderResponse> completeStep(@PathVariable Long id, @PathVariable StepType step,
                                                       @Valid @RequestBody CompleteStepRequest request) {
        return ResponseEntity.ok(workflowService.completeStep(id, step, request));
    }

    @PostMapping("/{id}/quality-control")
    public ResponseEntity<OrderResponse> qualityControl(@PathVariable Long id,
                                                          @Valid @RequestBody QualityControlRequest request) {
        return ResponseEntity.ok(workflowService.performQualityControl(id, request));
    }

    @PostMapping("/{id}/delivery")
    public ResponseEntity<OrderResponse> delivery(@PathVariable Long id,
                                                   @Valid @RequestBody DeliveryRequest request) {
        return ResponseEntity.ok(workflowService.deliverOrder(id, request));
    }
}