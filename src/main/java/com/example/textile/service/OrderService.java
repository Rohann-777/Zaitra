package com.example.textile.service;

import com.example.textile.dto.request.CreateOrderRequest;
import com.example.textile.dto.request.UpdateOrderLinesRequest;
import com.example.textile.dto.request.UpdateOrderRequest;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.dto.response.ProductionStepResponse;
import com.example.textile.entity.Order;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrder(Long id);

    Order getOrderEntityOrThrow(Long id);

    List<ProductionStepResponse> getProductionSteps(Long orderId);

    Page<OrderResponse> listOrders(OrderStatus status, Priority priority, String search, Pageable pageable);

    OrderResponse updateOrder(Long id, UpdateOrderRequest request);

    // Remplace les lignes ; uniquement pour une commande CREEE
    OrderResponse updateOrderLines(Long id, UpdateOrderLinesRequest request);

    // Passe la commande en ANNULEE ; interdit si LIVREE ou deja ANNULEE
    OrderResponse cancelOrder(Long id);

    // Suppression definitive ; uniquement pour une commande CREEE
    void deleteOrder(Long id);

    long countOrdersByStatus(OrderStatus status);
    
    long countOrdersByPriority(Priority priority);
}