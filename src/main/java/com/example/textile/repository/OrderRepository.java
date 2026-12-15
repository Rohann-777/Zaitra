package com.example.textile.repository;

import com.example.textile.entity.Order;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    Optional<Order> findByNumero(String numero);
    boolean existsByNumero(String numero);
    List<Order> findByDateLivraisonPrevueBeforeAndStatusNotIn(LocalDate date, List<OrderStatus> statutsExclus);
    long countByStatus(OrderStatus status);
    long countByPriority(Priority priority);
    boolean existsByClientId(Long clientId);
    List<Order> findByStatusNotIn(List<OrderStatus> statuts);
    // Numeros au format CMD-AAAA-NNNN (zero-padded) : l'ordre alphabetique suit l'ordre numerique
    Optional<Order> findTopByNumeroStartingWithOrderByNumeroDesc(String prefix);
}