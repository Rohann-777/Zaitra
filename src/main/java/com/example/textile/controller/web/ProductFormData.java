package com.example.textile.controller.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProductFormData {

    @NotBlank(message = "La reference est obligatoire")
    @Size(max = 50, message = "La reference ne doit pas depasser 50 caracteres")
    private String reference;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private String description;

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}