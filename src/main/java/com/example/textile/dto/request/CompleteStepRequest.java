package com.example.textile.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CompleteStepRequest(
        // Une etape terminee a traite au moins une piece ; si tout est perdu, la commande doit etre annulee
        @NotNull(message = "La quantite traitee est obligatoire")
        @Positive(message = "La quantite traitee doit etre d'au moins 1 piece")
        Integer quantiteTraitee,

        // Par defaut : aujourd'hui. Ne peut pas etre dans le futur.
        @PastOrPresent(message = "La date de fin reelle ne peut pas etre dans le futur")
        LocalDate dateFinReelle,

        @Size(max = 1000, message = "Le commentaire ne doit pas depasser 1000 caracteres")
        String commentaire
) {}
