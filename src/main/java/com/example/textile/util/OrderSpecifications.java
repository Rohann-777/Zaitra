package com.example.textile.util;

import com.example.textile.entity.Order;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;
import org.springframework.data.jpa.domain.Specification;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Order> hasPriority(Priority priority) {
        return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    // Recherche libre : numero de commande OU nom du client
    public static Specification<Order> matchesSearch(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return null;
            }
            String pattern = "%" + search.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("numero")), pattern),
                    cb.like(cb.lower(root.join("client").get("nom")), pattern)
            );
        };
    }
}