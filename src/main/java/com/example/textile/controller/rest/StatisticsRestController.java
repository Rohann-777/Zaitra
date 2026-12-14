package com.example.textile.controller.rest;

import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import com.example.textile.service.OrderService;
import com.example.textile.service.ProductionWorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsRestController {

    public record StatisticsResponse(Map<OrderStatus, Long> parStatut,
                                     Map<Priority, Long> parPriorite,
                                     long total,
                                     long enRetard) {}

    private final OrderService orderService;
    private final ProductionWorkflowService workflowService;

    public StatisticsRestController(OrderService orderService, ProductionWorkflowService workflowService) {
        this.orderService = orderService;
        this.workflowService = workflowService;
    }

    @GetMapping
    public ResponseEntity<StatisticsResponse> statistics() {
        Map<OrderStatus, Long> parStatut = new LinkedHashMap<>();
        long total = 0;
        for (OrderStatus status : OrderStatus.values()) {
            long count = orderService.countOrdersByStatus(status);
            parStatut.put(status, count);
            total += count;
        }

        Map<Priority, Long> parPriorite = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            parPriorite.put(priority, orderService.countOrdersByPriority(priority));
        }

        long enRetard = workflowService.listDelayedOrders().size();
        return ResponseEntity.ok(new StatisticsResponse(parStatut, parPriorite, total, enRetard));
    }
}
