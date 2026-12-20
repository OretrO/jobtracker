# JobTracker

Application web de suivi de candidatures de stage et d'alternance : entreprises et contacts,
candidatures et statuts, historique des échanges, relances et statistiques.

Projet personnel, pensé pour un usage local : une seule personne, pas de compte, une base SQLite.

## Fonctionnalités

- **Entreprises et contacts** : nom, site, secteur, ville, notes ; plusieurs contacts par
  entreprise (nom, poste, email, téléphone, LinkedIn). Recherche par nom, insensible à la casse et
  aux accents (« gene » trouve « Société Générale »).
- **Candidatures et statuts** : poste, type (stage ou alternance), lien de l'offre, source,
  contact éventuel. Les statuts suivent un cycle contrôlé :

  | Depuis | Vers |
  |---|---|
  | À postuler | Postulée |
  | Postulée | Entretien, Refusée, Sans réponse |
  | Sans réponse | Entretien, Refusée |
  | Entretien | Offre, Refusée |
  | Offre | Acceptée, Refusée |
  | Acceptée, Refusée | — (statuts finaux) |

  Une transition invalide est refusée avec un message clair. Liste filtrable par statut.
- **Historique** : timeline par candidature (emails, appels, entretiens, notes). Chaque
  changement de statut ajoute un événement automatiquement, et la fiche se met à jour sans
  rechargement.
- **Relances** : une candidature « Postulée » sans activité depuis 10 jours (réglable) est à
  relancer. Un job quotidien la détecte ; la page « À relancer » propose un brouillon d'email
  à copier. **L'application n'envoie jamais rien elle-même.**
- **Statistiques** : candidatures par statut, par mois (12 derniers mois) et par source, taux
  de réponse et taux d'entretien.

## Lancer l'application

### En local

Prérequis : un JDK 21 et Node.js 22.12 ou plus récent (le wrapper Gradle télécharge le reste).

```bash
./gradlew bootRun
```

Gradle installe les dépendances du front (`npm ci`), le construit, puis lance Spring Boot qui sert
l'interface React et l'API. L'application répond sur <http://localhost:8081>. La base est créée
dans `./data/jobtracker.db`.

Pour développer le front avec rechargement à chaud, garder le backend lancé et, dans un second
terminal :

```bash
cd frontend
npm run dev       # http://localhost:5173, les appels /api sont relayés vers le port 8081
```

Autres commandes :

```bash
./gradlew build                  # construit le front, compile, teste et produit le jar
./gradlew build -PskipFrontend   # même chose sans lancer npm (réutilise frontend/dist s'il existe)
./gradlew test                   # tests unitaires seuls (Node n'est pas nécessaire)
```

### En conteneur (Podman)

Prérequis : Podman et `podman-compose` (testé avec Podman 5.7 rootless sous WSL Ubuntu).

```bash
podman compose up --build -d
```

L'application répond sur <http://localhost:8081>, y compris depuis Windows quand elle tourne
dans WSL. La base est stockée dans le volume nommé `jobtracker-data` et survit à un
`podman compose down` (mais pas à `podman compose down -v`, qui supprime le volume).

### Configuration

| Réglage | Défaut | Rôle |
|---|---|---|
| `JOBTRACKER_DB_PATH` (variable d'environnement) | `./data/jobtracker.db` (`/data/jobtracker.db` en conteneur) | chemin de la base SQLite |
| `jobtracker.follow-up.delay-days` | `10` | jours sans activité avant relance |
| `jobtracker.follow-up.cron` | `0 0 8 * * *` | heure du job de détection (tous les jours à 8 h) |
| `server.port` | `8081` | port HTTP |

Les propriétés Spring se surchargent au lancement, par exemple :

```bash
./gradlew bootRun --args='--jobtracker.follow-up.delay-days=7'
```

Aucun secret n'est nécessaire.

## Choix techniques

| Domaine | Choix | Pourquoi |
|---|---|---|
| Back | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Scheduling), API REST JSON sous `/api` | écosystème standard, records Java pour les DTO |
| Front | React 19 + TypeScript, Vite, React Router, Recharts | application monopage typée ; le build est embarqué dans le jar et servi par Spring (un seul processus, pas de CORS) |
| Base | SQLite via `sqlite-jdbc` et le dialecte Hibernate communautaire | zéro installation, un seul fichier, suffisant pour un usage personnel |
| Conteneur | Containerfile multi-étapes (Node → JDK → JRE) + `compose.yaml`, Podman rootless | image finale sur JRE seul, utilisateur non-root, pas de démon |

Principes appliqués :

- **Contrat d'API d'abord** : routes, DTO et codes d'erreur sont fixés avant l'implémentation ;
  les types TypeScript du front sont le miroir exact des DTO Java.
- **Aucune entité JPA dans les réponses** : les controllers ne manipulent que des DTO (records).
- **Validation** avec Bean Validation sur les corps JSON ; messages en français.
- **Erreurs** : toutes centralisées dans un `@RestControllerAdvice`, au format unique
  `{ message, fieldErrors }` (`422` pour la validation et les règles métier, `404`, `400`,
  `500` sans stack trace) ; le front affiche les erreurs sous chaque champ.
- **Temps injecté** : une `Clock` est injectée partout, jamais de `LocalDate.now()` direct, ce
  qui rend la détection des relances et les statistiques testables à date fixe.
- **Logique métier isolée** dans des classes pures (`ApplicationStatus`, `FollowUpPolicy`,
  `StatsCalculator`), testées sans contexte Spring.
- **Tests ciblés** : uniquement des tests unitaires sur la logique critique — transitions de
  statut, détection des relances, calcul des taux (17 tests). Pas de tests de controllers,
  d'intégration ou E2E : choix assumé pour un projet de cette taille.
- **Graphiques Recharts** chargés à la demande (seulement sur la page Statistiques), avec les
  données aussi disponibles en tableau pour l'accessibilité.

## Architecture

```
src/main/java/fr/jobtracker
├── domain       entités JPA, enums, règles métier pures
├── repository   interfaces Spring Data
├── service      logique métier et transactions
├── controller   controllers REST (/api) et gestion des erreurs
├── dto          records d'entrée (validés) et de sortie
├── config       Clock, JSON, service de l'app React, création du dossier de la base
└── scheduler    job quotidien de détection des relances
frontend/src
├── api          client HTTP unique, une fonction par route
├── types.ts     miroir des DTO
├── pages        un écran par route (entreprises, candidatures, relances, statistiques)
└── components   layout, champs de formulaire, états chargement / vide / erreur
```

## Limites connues

- **Pas d'authentification ni de protection CSRF** : l'application est prévue pour tourner en
  local, pour une seule personne. Elle ne doit pas être exposée sur un réseau.
- **Schéma géré par `ddl-auto=update`**, sans outil de migration (Flyway, Liquibase) :
  suffisant ici, à remplacer avant toute évolution sérieuse du modèle.
- **Podman rootless** : sans démon, `restart: unless-stopped` ne relance pas le conteneur
  après un redémarrage de WSL ou de la machine (il faut `podman compose up -d`, ou activer
  `podman-restart.service`).
- **`podman compose` sous WSL** : si `podman-compose` est installé dans `~/.local/bin`, il
  faut un shell de connexion (`bash -l`) pour qu'il soit dans le `PATH`.
- **Copie du brouillon** : elle utilise l'API Clipboard du navigateur ; si elle est refusée,
  un message invite à sélectionner le texte et à le copier manuellement.
