package com.example.textile.controller.web;

import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import com.example.textile.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {

    private final OrderService orderService;

    public StatisticsController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String statistics(Model model) {
        Map<OrderStatus, Long> parStatut = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            parStatut.put(status, orderService.countOrdersByStatus(status));
        }

        Map<Priority, Long> parPriorite = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            parPriorite.put(priority, orderService.countOrdersByPriority(priority));
        }

        model.addAttribute("parStatut", parStatut);
        model.addAttribute("parPriorite", parPriorite);
        return "statistics";
    }
}