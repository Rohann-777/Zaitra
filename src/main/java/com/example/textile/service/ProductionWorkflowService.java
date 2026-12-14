package com.example.textile.service;

import com.example.textile.dto.request.CompleteStepRequest;
import com.example.textile.dto.request.DeliveryRequest;
import com.example.textile.dto.request.QualityControlRequest;
import com.example.textile.dto.request.StartStepRequest;
import com.example.textile.dto.response.OrderResponse;
import com.example.textile.entity.StepType;

import java.util.List;

public interface ProductionWorkflowService {

    OrderResponse startProduction(Long orderId, StartStepRequest request);

    OrderResponse startStep(Long orderId, StepType type, StartStepRequest request);

    OrderResponse completeStep(Long orderId, StepType type, CompleteStepRequest request);

    OrderResponse performQualityControl(Long orderId, QualityControlRequest request);

    OrderResponse deliverOrder(Long orderId, DeliveryRequest request);

    List<OrderResponse> listDelayedOrders();
}