package com.example.textile.dto.request;

import com.example.textile.entity.Priority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Une commande deja livree ne peut plus etre modifiee (regle verifiee en service).
// Seuls la date prevue et la priorite sont modifiables ici ; les lignes
// et le workflow de production ont leurs propres endpoints dedies (phase 4/5).
public record UpdateOrderRequest(
        @NotNull(message = "La date de livraison prevue est obligatoire")
        @Future(message = "La date de livraison prevue doit etre dans le futur")
        LocalDate dateLivraisonPrevue,

        @NotNull(message = "La priorite est obligatoire")
        Priority priority
) {}