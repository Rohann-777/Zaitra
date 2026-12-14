package com.example.textile.dto.request;

import com.example.textile.entity.Priority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Le client est obligatoire")
        Long clientId,

        @NotNull(message = "La date de livraison prevue est obligatoire")
        @Future(message = "La date de livraison prevue doit etre dans le futur")
        LocalDate dateLivraisonPrevue,

        @NotNull(message = "La priorite est obligatoire")
        Priority priority,

        @NotEmpty(message = "Une commande doit contenir au moins une ligne")
        @Valid
        List<OrderLineRequest> lignes
) {}