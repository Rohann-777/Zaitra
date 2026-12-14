package com.example.textile.dto.request;

import java.time.LocalDate;

public record DeliveryRequest(
        LocalDate dateLivraisonReelle
) {}