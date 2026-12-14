package com.example.textile.mapper;

import com.example.textile.dto.request.CreateProductRequest;
import com.example.textile.dto.request.UpdateProductRequest;
import com.example.textile.dto.response.ProductResponse;
import com.example.textile.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(CreateProductRequest request) {
        Product product = new Product();
        product.setReference(request.reference());
        product.setNom(request.nom());
        product.setDescription(request.description());
        return product;
    }

    public void updateEntity(Product product, UpdateProductRequest request) {
        product.setNom(request.nom());
        product.setDescription(request.description());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getReference(),
                product.getNom(),
                product.getDescription()
        );
    }
}