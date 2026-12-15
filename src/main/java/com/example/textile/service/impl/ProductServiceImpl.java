package com.example.textile.service.impl;

import com.example.textile.dto.request.CreateProductRequest;
import com.example.textile.dto.request.UpdateProductRequest;
import com.example.textile.dto.response.ProductResponse;
import com.example.textile.entity.Product;
import com.example.textile.exception.ConflictException;
import com.example.textile.exception.ResourceNotFoundException;
import com.example.textile.mapper.ProductMapper;
import com.example.textile.repository.OrderLineRepository;
import com.example.textile.repository.ProductRepository;
import com.example.textile.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated // valide les parametres annotes @Valid dans l'interface
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final OrderLineRepository orderLineRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, OrderLineRepository orderLineRepository,
                               ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.orderLineRepository = orderLineRepository;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        if (productRepository.existsByReference(request.reference())) {
            throw new ConflictException("Un produit existe deja avec cette reference : " + request.reference());
        }
        Product saved = productRepository.save(productMapper.toEntity(request));
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Product", id));
        productMapper.updateEntity(product, request);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Product", id));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(String search, Pageable pageable) {
        if (search == null || search.isBlank()) {
            return listProducts(pageable);
        }
        return productRepository.search(search.trim(), pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Product", id));
        if (orderLineRepository.existsByProductId(id)) {
            throw new ConflictException(
                    "Impossible de supprimer le produit " + product.getReference() + " : il figure dans des commandes");
        }
        productRepository.delete(product);
    }
}