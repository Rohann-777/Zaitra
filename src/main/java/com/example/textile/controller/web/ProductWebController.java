package com.example.textile.controller.web;

import com.example.textile.dto.request.CreateProductRequest;
import com.example.textile.dto.response.ProductResponse;
import com.example.textile.exception.ConflictException;
import com.example.textile.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
public class ProductWebController {

    private final ProductService productService;

    public ProductWebController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String list(Pageable pageable, Model model) {
        Page<ProductResponse> products = productService.listProducts(pageable);
        model.addAttribute("products", products);
        return "products/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("formData", new ProductFormData());
        return "products/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("formData") ProductFormData formData, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "products/form";
        }

        try {
            CreateProductRequest request = new CreateProductRequest(
                    formData.getReference(), formData.getNom(), formData.getDescription());
            productService.createProduct(request);
        } catch (ConflictException ex) {
            bindingResult.rejectValue("reference", "conflict", ex.getMessage());
            return "products/form";
        }

        return "redirect:/products";
    }
}