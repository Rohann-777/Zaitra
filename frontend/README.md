# Zaitra — front-end Angular

Interface web de suivi de production textile (commandes, workflow coupe → couture → finition,
contrôle qualité, livraison), branchée sur l'API REST Spring Boot du projet (`/api/**`).

## Design

- Palette bleu nuit → violet avec une pointe de cyan ; tokens CSS dans `src/styles.css`.
- Thème clair / sombre : suit le système par défaut, bouton Auto / Clair / Sombre mémorisé
  (`core/theme.service.ts`, appliqué sur `<html data-theme>` avant le démarrage par `index.html`).
- Transitions entre pages via la View Transitions API (`withViewTransitions`), dévoilement circulaire
  au changement de thème, apparitions en cascade, compteurs animés (`shared/count-up.ts`).
- Toutes les animations sont coupées si le système demande de réduire les mouvements.
- Polices auto-hébergées (Inter, Plus Jakarta Sans via `@fontsource-variable`) : aucun appel externe.
- Raccourci : `/` ou `Ctrl+K` place le curseur dans la recherche globale.

## Démarrer en développement

1. Lancer le back-end depuis la racine du projet : `./mvnw spring-boot:run` (port 8080).
2. Dans ce dossier : `npm install` (première fois), puis `npm start`.
3. Ouvrir http://localhost:4200.

`ng serve` redirige `/api` vers `http://localhost:8080` grâce à `proxy.conf.json` :
pas de CORS à configurer.

## Comptes de démonstration

Définis dans `SecurityConfig` (back-end) ; boutons de connexion rapide sur l'écran de connexion.

| Identifiant | Mot de passe  | Rôle     | Droits dans l'interface                                          |
|-------------|---------------|----------|------------------------------------------------------------------|
| admin       | admin123      | ADMIN    | tout                                                             |
| manager     | manager123    | MANAGER  | clients, produits, commandes, contrôle qualité, livraison        |
| operator    | operator123   | OPERATOR | démarrer / terminer les étapes de production                     |
| user        | user123       | USER     | consultation seule                                               |

Les boutons et routes sont masqués ou protégés selon le rôle, mais c'est le back-end qui fait foi
(un 403 éventuel est affiché en notification).

## Authentification

HTTP Basic sur l'API (chaîne sans session). Le jeton `base64(user:mot de passe)` est conservé en
`sessionStorage` (effacé à la fermeture de l'onglet) et ajouté par `core/auth.interceptor.ts`.
L'en-tête `X-Requested-With: XMLHttpRequest` évite la fenêtre de connexion native du navigateur
sur les 401.

## Structure

```
src/app/
  core/       modèles (DTO), services API, auth (service, intercepteur, guards), libellés FR, utilitaires
  shared/     badge de statut, pagination, notifications, icônes
  layout/     coquille avec barre latérale
  features/
    login/        connexion
    dashboard/    tableau de bord (KPI, retards, dernières commandes)
    orders/       liste filtrable, création, détail + workflow, retards
    clients/      liste, création / modification
    products/     liste, création / modification
    statistics/   indicateurs et graphiques (vue tableau disponible)
```

## Endpoints back-end ajoutés pour le front

| Endpoint | Règle | Rôles |
|---|---|---|
| `GET /api/auth/me` | utilisateur connecté et rôles (sert aussi à vérifier les identifiants) | tous |
| `GET /api/statistics` | compteurs par statut et priorité, total, nombre de retards | tous |
| `GET /api/clients?search=` | recherche sur nom, email, adresse, téléphone | tous |
| `GET /api/products?search=` | recherche sur référence, nom, description | tous |
| `PUT /api/orders/{id}/lignes` | remplace les lignes ; commande `CREEE` uniquement (sinon 422) | ADMIN, MANAGER |
| `POST /api/orders/{id}/cancel` | passe en `ANNULEE`, étapes non terminées en `BLOQUEE` ; interdit si livrée/annulée (422) | ADMIN, MANAGER |
| `DELETE /api/orders/{id}` | commande `CREEE` uniquement ; sinon il faut l'annuler (422) | ADMIN, MANAGER |
| `DELETE /api/clients/{id}` | refusé si le client a des commandes (409) | ADMIN, MANAGER |
| `DELETE /api/products/{id}` | refusé si le produit figure dans une commande (409) | ADMIN, MANAGER |
| `GET /api/orders/in-progress` | commandes ni livrées ni annulées, les plus urgentes d'abord | tous |
| `GET /api/orders/at-risk` | pas encore en retard mais susceptibles de l'être (prévision ou contrôle non conforme) | tous |

Chaque commande renvoie aussi ses délais calculés (`dureePrevueJours`, `dureeReelleJours`,
`datePrevisionnelleLivraison`, `retardPrevisionnelJours`, `risqueRetard`), et chaque étape sa fin prévue
(planning automatique), sa `quantiteAttendue`, son `ecart` (pièces perdues) et son `retardEnJours`.

Les numéros de commande proviennent d'un compteur persistant par année (`order_number_sequences`) :
un numéro n'est jamais réattribué, même après suppression d'une commande.

## Build de production

`npm run build` → `dist/frontend/browser/`.
