package com.example.textile.repository;

import com.example.textile.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByReference(String reference);

    // Recherche libre insensible a la casse : reference, nom ou description
    @Query("""
            select p from Product p
            where lower(p.reference) like lower(concat('%', :search, '%'))
               or lower(p.nom) like lower(concat('%', :search, '%'))
               or lower(coalesce(p.description, '')) like lower(concat('%', :search, '%'))
            """)
    Page<Product> search(@Param("search") String search, Pageable pageable);
}
