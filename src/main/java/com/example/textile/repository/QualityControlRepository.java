package com.example.textile.repository;

import com.example.textile.entity.QualityControl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QualityControlRepository extends JpaRepository<QualityControl, Long> {
    Optional<QualityControl> findByOrderId(Long orderId);
}