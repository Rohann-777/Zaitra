package com.example.textile.util;

import com.example.textile.entity.Order;
import com.example.textile.entity.OrderLine;
import com.example.textile.entity.OrderStatus;
import com.example.textile.entity.ProductionStep;
import com.example.textile.entity.StepStatus;
import com.example.textile.entity.StepType;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Planification de la production et calcul des delais (cahier des charges : "planifier la production",
 * "calculer duree prevue, duree reelle, retard, date previsionnelle de livraison").
 * Fonctions pures : la date du jour est passee en parametre (testable).
 */
public final class DelaiCalculator {

    /**
     * Part du delai total allouee a chaque etape. Le reste (15 %) est reserve
     * au controle qualite et a la livraison.
     */
    private static final Map<StepType, Double> POIDS = new EnumMap<>(Map.of(
            StepType.COUPE, 0.25,
            StepType.COUTURE, 0.40,
            StepType.FINITION, 0.20));
    private static final double PART_CONTROLE_ET_LIVRAISON = 0.15;

    private DelaiCalculator() {
    }

    // ------------------------------------------------------------------ planification

    /**
     * (Re)planifie les dates de fin prevues des etapes pas encore demarrees (EN_ATTENTE / AUTORISEE),
     * en repartissant le temps restant jusqu'a la livraison prevue selon le poids de chaque etape.
     * Les etapes terminees ou en cours gardent leurs dates ; les suivantes commencent apres elles.
     */
    public static void planifier(Order order, LocalDate today) {
        List<ProductionStep> steps = etapesOrdonnees(order);

        // On planifie a partir d'aujourd'hui (a la creation, c'est la date de commande),
        // et apres la fin des etapes deja terminees ou en cours.
        LocalDate debut = today;
        for (ProductionStep step : steps) {
            if (estFigee(step)) {
                LocalDate fin = step.getDateFinReelle() != null ? step.getDateFinReelle() : step.getDateFinPrevue();
                if (fin != null && fin.isAfter(debut)) {
                    debut = fin;
                }
            }
        }

        List<ProductionStep> aPlanifier = steps.stream().filter(s -> !estFigee(s)).toList();
        if (aPlanifier.isEmpty()) {
            return;
        }

        LocalDate livraison = order.getDateLivraisonPrevue();
        long disponible = Math.max(0, ChronoUnit.DAYS.between(debut, livraison));
        double totalPoids = aPlanifier.stream().mapToDouble(s -> POIDS.get(s.getType())).sum()
                + PART_CONTROLE_ET_LIVRAISON;

        double cumul = 0;
        LocalDate precedente = debut;
        for (ProductionStep step : aPlanifier) {
            cumul += POIDS.get(step.getType());
            LocalDate fin = debut.plusDays(Math.round(disponible * cumul / totalPoids));
            // Une etape demande au moins une journee : si le delai est trop court, le planning
            // depasse la livraison prevue, ce qui fait apparaitre la commande "a risque".
            LocalDate auPlusTot = precedente.plusDays(1);
            if (fin.isBefore(auPlusTot)) {
                fin = auPlusTot;
            }
            step.setDateFinPrevue(fin);
            precedente = fin;
        }
    }

    // ------------------------------------------------------------------ delais de la commande

    /** Retard constate (jours depasses), 0 si dans les temps, livree a l'heure ou annulee. */
    public static long retardEnJours(Order order, LocalDate today) {
        if (order.getStatus() == OrderStatus.ANNULEE) {
            return 0;
        }
        LocalDate reference = order.getDateLivraisonReelle() != null ? order.getDateLivraisonReelle() : today;
        return Math.max(0, ChronoUnit.DAYS.between(order.getDateLivraisonPrevue(), reference));
    }

    public static long dureePrevueJours(Order order) {
        return Math.max(0, ChronoUnit.DAYS.between(order.getDateCommande(), order.getDateLivraisonPrevue()));
    }

    /** Duree reelle si livree, sinon duree ecoulee depuis la commande. */
    public static long dureeReelleJours(Order order, LocalDate today) {
        LocalDate fin = order.getDateLivraisonReelle() != null ? order.getDateLivraisonReelle() : today;
        return Math.max(0, ChronoUnit.DAYS.between(order.getDateCommande(), fin));
    }

    /**
     * Date de livraison estimee d'apres l'avancement reel :
     * une etape en retard decale toutes les suivantes, sans jamais avancer le planning.
     * Null si la livraison est impossible en l'etat (non conforme, annulee).
     */
    public static LocalDate datePrevisionnelleLivraison(Order order, LocalDate today) {
        LocalDate prevue = order.getDateLivraisonPrevue();
        switch (order.getStatus()) {
            case LIVREE:
                return order.getDateLivraisonReelle();
            case ANNULEE:
            case NON_CONFORME:
                return null;
            case EN_CONTROLE_QUALITE:
            case PRETE_LIVRAISON:
                return max(prevue, today);
            default:
                break;
        }

        LocalDate curseur = today;
        LocalDate finPlanifieePrecedente = order.getDateCommande();
        for (ProductionStep step : etapesOrdonnees(order)) {
            LocalDate finPrevue = step.getDateFinPrevue();
            long dureePlanifiee = finPrevue != null
                    ? Math.max(0, ChronoUnit.DAYS.between(finPlanifieePrecedente, finPrevue))
                    : 1;

            switch (step.getStatus()) {
                case TERMINEE -> { /* deja fait : n'ajoute rien */ }
                case EN_COURS -> curseur = max(curseur, finPrevue != null ? finPrevue : today);
                default -> {
                    LocalDate finEstimee = curseur.plusDays(dureePlanifiee);
                    curseur = finPrevue != null ? max(finPrevue, finEstimee) : finEstimee;
                }
            }
            if (finPrevue != null) {
                finPlanifieePrecedente = finPrevue;
            }
        }

        // Temps reserve au controle qualite et a la livraison apres la finition
        long marge = Math.max(0, ChronoUnit.DAYS.between(finPlanifieePrecedente, prevue));
        return max(prevue, curseur.plusDays(marge));
    }

    public static long retardPrevisionnelJours(Order order, LocalDate today) {
        LocalDate prevision = datePrevisionnelleLivraison(order, today);
        return prevision == null ? 0 : Math.max(0, ChronoUnit.DAYS.between(order.getDateLivraisonPrevue(), prevision));
    }

    /**
     * Commande susceptible d'etre livree en retard (ou deja en retard) :
     * prevision posterieure a la date prevue, ou livraison bloquee (non conforme).
     */
    public static boolean risqueRetard(Order order, LocalDate today) {
        OrderStatus status = order.getStatus();
        if (status == OrderStatus.LIVREE || status == OrderStatus.ANNULEE) {
            return false;
        }
        if (status == OrderStatus.NON_CONFORME) {
            return true;
        }
        return retardPrevisionnelJours(order, today) > 0;
    }

    // ------------------------------------------------------------------ etapes

    /** Retard d'une etape sur sa fin prevue (fin reelle si terminee, sinon aujourd'hui). */
    public static long retardEtape(ProductionStep step, LocalDate today) {
        if (step.getDateFinPrevue() == null || step.getStatus() == StepStatus.BLOQUEE) {
            return 0;
        }
        LocalDate reference = step.getStatus() == StepStatus.TERMINEE && step.getDateFinReelle() != null
                ? step.getDateFinReelle()
                : today;
        return Math.max(0, ChronoUnit.DAYS.between(step.getDateFinPrevue(), reference));
    }

    /** Quantite disponible en entree d'une etape : commandee (coupe) ou sortie de l'etape precedente terminee. */
    public static Integer quantiteAttendue(Order order, ProductionStep step) {
        int index = step.getType().ordinal();
        if (index == 0) {
            return quantiteCommandee(order);
        }
        StepType precedente = StepType.values()[index - 1];
        return order.getSteps().stream()
                .filter(s -> s.getType() == precedente && s.getStatus() == StepStatus.TERMINEE)
                .map(ProductionStep::getQuantiteTraitee)
                .findFirst()
                .orElse(null);
    }

    public static int quantiteCommandee(Order order) {
        return order.getLignes().stream().mapToInt(OrderLine::getQuantite).sum();
    }

    // ------------------------------------------------------------------ outils

    private static List<ProductionStep> etapesOrdonnees(Order order) {
        return order.getSteps().stream().sorted(Comparator.comparing(ProductionStep::getType)).toList();
    }

    /** Etape dont les dates ne doivent plus bouger : terminee, en cours ou bloquee. */
    private static boolean estFigee(ProductionStep step) {
        return step.getStatus() == StepStatus.TERMINEE
                || step.getStatus() == StepStatus.EN_COURS
                || step.getStatus() == StepStatus.BLOQUEE;
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }
}
