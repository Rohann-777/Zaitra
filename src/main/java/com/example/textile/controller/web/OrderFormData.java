package com.example.textile.controller.web;

import com.example.textile.entity.Priority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderFormData {

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    @NotNull(message = "La date de livraison prevue est obligatoire")
    @Future(message = "La date de livraison prevue doit etre dans le futur")
    private LocalDate dateLivraisonPrevue;

    @NotNull(message = "La priorite est obligatoire")
    private Priority priority;

    @Valid
    private List<OrderLineFormData> lignes = new ArrayList<>();

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public LocalDate getDateLivraisonPrevue() { return dateLivraisonPrevue; }
    public void setDateLivraisonPrevue(LocalDate dateLivraisonPrevue) { this.dateLivraisonPrevue = dateLivraisonPrevue; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public List<OrderLineFormData> getLignes() { return lignes; }
    public void setLignes(List<OrderLineFormData> lignes) { this.lignes = lignes; }
}