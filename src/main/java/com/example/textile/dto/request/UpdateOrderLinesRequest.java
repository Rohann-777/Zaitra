package com.example.textile.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

// Remplace l'ensemble des lignes d'une commande (autorise uniquement tant que
// la production n'a pas demarre, regle verifiee en service).
public record UpdateOrderLinesRequest(
        @NotEmpty(message = "Une commande doit contenir au moins une ligne")
        @Valid
        List<OrderLineRequest> lignes
) {}
