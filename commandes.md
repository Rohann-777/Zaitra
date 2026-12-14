# Commandes du projet Textile Orders

Toutes les commandes se lancent depuis la racine du projet (`textile/`), sauf indication contraire.

## Résumé

| Action | Commande |
|---|---|
| Back-end | `./mvnw spring-boot:run` |
| Front-end | `cd frontend && npm start` |
| Application Angular | http://localhost:4200 |
| Arrêter | `Ctrl + C` dans chaque terminal |

---

## 1. Prérequis (une seule fois)

- Java 21
- Node.js et npm

Installer les dépendances du front (première fois, ou après une modification de `package.json`) :

```bash
cd frontend
npm install
```

## 2. Lancer le projet

Il faut **deux terminaux** : un pour le back-end, un pour le front-end. Le back-end doit être démarré pour que le front fonctionne.

### Terminal 1 : back-end (Spring Boot, port 8080)

Git Bash :

```bash
./mvnw spring-boot:run
```

PowerShell ou cmd :

```powershell
.\mvnw.cmd spring-boot:run
```

Le back-end est prêt quand la ligne `Started TextileApplication` apparaît.

### Terminal 2 : front-end (Angular, port 4200)

```bash
cd frontend
npm start
```

Le front est prêt quand `Local: http://localhost:4200/` apparaît. Les appels `/api` sont redirigés vers le port 8080 (fichier `frontend/proxy.conf.json`).

### Adresses

| Adresse | Contenu |
|---|---|
| http://localhost:4200 | Application Angular |
| http://localhost:8080 | Ancienne interface Thymeleaf |
| http://localhost:8080/h2-console | Console de la base H2 : JDBC URL `jdbc:h2:mem:textiledb`, utilisateur `sa`, mot de passe vide |

### Comptes de démonstration

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| admin | admin123 | Administrateur |
| manager | manager123 | Responsable |
| operator | operator123 | Opérateur |
| user | user123 | Consultation |

La base H2 est en mémoire : les données de démonstration sont recréées à chaque démarrage du back-end, et tout ce qui a été saisi est perdu à l'arrêt.

## 3. Arrêter le projet

Dans chaque terminal (back-end et front-end) :

```
Ctrl + C
```

Sous Windows, répondre `O` (ou `Y`) si la question « Terminer le programme de commandes (O/N) ? » s'affiche.

### Si un port reste occupé

Message du type `Port 8080 was already in use` ou `Port 4200 is already in use` : un ancien processus tourne encore.

PowerShell (remplacer `8080` par `4200` pour le front) :

```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
```

Ou avec cmd :

```cmd
netstat -ano | findstr :8080
taskkill /PID <numéro_affiché_en_dernière_colonne> /F
```

## 4. Dépannage

**Erreur `Unresolved compilation problem` au démarrage du back-end.**
Eclipse a compilé une classe pendant une modification en cours. Nettoyer puis relancer :

```bash
./mvnw clean spring-boot:run
```

**Le front affiche « Serveur injoignable ».**
Le back-end n'est pas démarré, ou il a planté : regarder le terminal 1.

**Dépendances du front cassées.**

```bash
cd frontend
rm -rf node_modules
npm install
```

## 5. Build de production

Back-end (crée `target/textile-0.0.1-SNAPSHOT.jar`), puis lancement du jar :

```bash
./mvnw clean package
java -jar target/textile-0.0.1-SNAPSHOT.jar
```

Front-end (fichiers statiques générés dans `frontend/dist/frontend/browser/`) :

```bash
cd frontend
npm run build
```
