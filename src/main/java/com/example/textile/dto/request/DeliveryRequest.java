package com.example.textile.dto.request;

import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record DeliveryRequest(
        // Par defaut : aujourd'hui. Ne peut pas etre dans le futur.
        @PastOrPresent(message = "La date de livraison reelle ne peut pas etre dans le futur")
        LocalDate dateLivraisonReelle
) {}
