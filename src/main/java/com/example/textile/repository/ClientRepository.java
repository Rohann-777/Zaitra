package com.example.textile.repository;

import com.example.textile.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByEmail(String email);

    // Recherche libre insensible a la casse : nom, email, adresse ou telephone
    @Query("""
            select c from Client c
            where lower(c.nom) like lower(concat('%', :search, '%'))
               or lower(c.email) like lower(concat('%', :search, '%'))
               or lower(coalesce(c.adresse, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(c.telephone, '')) like lower(concat('%', :search, '%'))
            """)
    Page<Client> search(@Param("search") String search, Pageable pageable);
}
