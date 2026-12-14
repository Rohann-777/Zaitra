package com.example.textile.repository;

import com.example.textile.entity.ProductionStep;
import com.example.textile.entity.StepType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductionStepRepository extends JpaRepository<ProductionStep, Long> {
    List<ProductionStep> findByOrderIdOrderByIdAsc(Long orderId);
    Optional<ProductionStep> findByOrderIdAndType(Long orderId, StepType type);
}