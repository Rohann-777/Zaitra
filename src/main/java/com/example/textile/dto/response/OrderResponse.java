package com.example.textile.dto.response;

import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.Priority;

import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        Long id,
        String numero,
        ClientResponse client,
        LocalDate dateCommande,
        LocalDate dateLivraisonPrevue,
        LocalDate dateLivraisonReelle,
        Priority priority,
        OrderStatus status,
        List<OrderLineResponse> lignes,
        List<ProductionStepResponse> steps,
        QualityControlResponse qualityControl,

        // --- Delais (calcules, cf. util.DelaiCalculator) ---
        /** Retard constate : jours depasses par rapport a la date prevue (0 si aucun). */
        long retardEnJours,
        /** Duree prevue : date de commande -> date de livraison prevue. */
        long dureePrevueJours,
        /** Duree reelle : date de commande -> livraison reelle (ou aujourd'hui si pas encore livree). */
        long dureeReelleJours,
        /** Date de livraison estimee d'apres l'avancement ; null si livraison impossible (non conforme, annulee). */
        LocalDate datePrevisionnelleLivraison,
        /** Retard prevu : jours entre la date prevue et la date previsionnelle (0 si dans les temps). */
        long retardPrevisionnelJours,
        /** Vrai si la commande risque d'etre (ou est deja) livree en retard. */
        boolean risqueRetard,
        /** Total des pieces commandees (toutes lignes). */
        int quantiteCommandee
) {}
