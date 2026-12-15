package com.example.textile.service;

import com.example.textile.dto.request.CreateProductRequest;
import com.example.textile.dto.request.UpdateProductRequest;
import com.example.textile.dto.response.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse createProduct(@Valid CreateProductRequest request);

    ProductResponse updateProduct(Long id, @Valid UpdateProductRequest request);

    ProductResponse getProduct(Long id);

    Page<ProductResponse> listProducts(Pageable pageable);

    // search null ou vide : equivalent a listProducts(pageable)
    Page<ProductResponse> listProducts(String search, Pageable pageable);

    // Refuse (ConflictException) si le produit figure dans une ligne de commande
    void deleteProduct(Long id);
}