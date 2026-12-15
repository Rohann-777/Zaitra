# Zaitra — Textile Orders

Application de gestion de production textile : suivi des commandes clients de la coupe à la livraison,
avec contrôle des quantités à chaque étape, contrôle qualité et détection des retards.

- **Back-end** : Spring Boot 4.1 (Java 21), Spring Data JPA, Spring Security, base H2 en mémoire
- **Front-end** : Angular 22 (composants standalone, signals), dans [`frontend/`](frontend/)
- Une interface Thymeleaf historique est encore servie par le back-end sur le port 8080

## Fonctionnalités

- **Commandes** : création multi-lignes (produit, quantité, taille, couleur, prix), recherche, filtres par statut
  et priorité, modification, annulation, suppression tant que la production n'a pas démarré
- **Workflow de production** : Coupe → Couture → Finition → Contrôle qualité → Livraison, avec des règles métier
  appliquées côté serveur (étapes dans l'ordre, une quantité traitée ne peut pas dépasser celle de l'étape précédente,
  livraison seulement si la commande est conforme)
- **Pilotage** : tableau de bord, commandes en retard, statistiques par statut et par priorité
- **Référentiel** : clients et produits (recherche, création, modification, suppression protégée)
- **Rôles** : administrateur, responsable, opérateur, consultation ; les actions affichées dépendent du rôle

## Démarrage rapide

Prérequis : Java 21, Node.js et npm.

```bash
# Terminal 1 : back-end (port 8080)
./mvnw spring-boot:run

# Terminal 2 : front-end (port 4200)
cd frontend
npm install      # première fois seulement
npm start
```

Ouvrir http://localhost:4200. Arrêt : `Ctrl + C` dans chaque terminal.

Toutes les commandes (Windows, ports bloqués, dépannage, build de production) : [`commandes.md`](commandes.md).

## Comptes de démonstration

| Identifiant | Mot de passe | Rôle | Peut… |
|---|---|---|---|
| admin | admin123 | ADMIN | tout faire |
| manager | manager123 | MANAGER | gérer clients, produits, commandes, contrôle qualité, livraison |
| operator | operator123 | OPERATOR | démarrer et terminer les étapes de production |
| user | user123 | USER | consulter |

Ces comptes sont définis en mémoire dans `SecurityConfig`, uniquement pour la démonstration. La base H2 est
recréée avec un jeu de données d'exemple à chaque démarrage.

## API REST

Authentification HTTP Basic, préfixe `/api`.

| Ressource | Endpoints |
|---|---|
| Clients | `GET/POST /clients` (`?search=`), `GET/PUT/DELETE /clients/{id}` |
| Produits | `GET/POST /products` (`?search=`), `GET/PUT/DELETE /products/{id}` |
| Commandes | `GET/POST /orders` (`?status=&priority=&search=`), `GET/PUT/DELETE /orders/{id}`, `PUT /orders/{id}/lignes`, `POST /orders/{id}/cancel`, `GET /orders/delayed`, `GET /orders/in-progress`, `GET /orders/at-risk` |
| Production | `GET /orders/{id}/production`, `POST /orders/{id}/production/start`, `POST /orders/{id}/production/steps/{step}/start`, `POST /orders/{id}/production/steps/{step}/complete` |
| Qualité / livraison | `POST /orders/{id}/quality-control`, `POST /orders/{id}/delivery` |
| Divers | `GET /auth/me`, `GET /statistics` |

Le détail des règles et des droits par endpoint est dans [`frontend/README.md`](frontend/README.md).

## Structure

```
src/main/java/com/example/textile/
  controller/rest/   API REST          controller/web/   interface Thymeleaf
  service/           règles métier     repository/       accès aux données (Spring Data JPA)
  entity/            modèle JPA        dto/              requêtes et réponses de l'API
  security/          Spring Security   config/           jeu de données de démo
frontend/            application Angular
```
