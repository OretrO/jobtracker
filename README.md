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

Prérequis : un JDK 21 (le wrapper Gradle télécharge le reste).

```bash
./gradlew bootRun
```

L'application répond sur <http://localhost:8081>. La base est créée dans `./data/jobtracker.db`.

Autres commandes :

```bash
./gradlew build   # compile, teste et produit le jar
./gradlew test    # tests unitaires seuls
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
| Back | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Scheduling) | écosystème standard, records Java pour les DTO |
| Front | Thymeleaf + HTMX 2 (servi localement) | interface dynamique (recherche, timeline, statuts) sans framework JavaScript ni étape de build front |
| Base | SQLite via `sqlite-jdbc` et le dialecte Hibernate communautaire | zéro installation, un seul fichier, suffisant pour un usage personnel |
| Conteneur | Containerfile multi-étapes + `compose.yaml`, Podman rootless | image finale sur JRE seul, utilisateur non-root, pas de démon |

Principes appliqués :

- **Aucune entité JPA dans les vues** : les controllers ne manipulent que des DTO (records).
- **Validation** avec Bean Validation sur les formulaires ; messages en français.
- **Erreurs** : les erreurs techniques (404, 500) sont centralisées dans un `@ControllerAdvice` ;
  les erreurs métier d'un formulaire ou d'un fragment HTMX sont renvoyées par le controller
  en `422`, avec le fragment et ses messages.
- **Temps injecté** : une `Clock` est injectée partout, jamais de `LocalDate.now()` direct, ce
  qui rend la détection des relances et les statistiques testables à date fixe.
- **Logique métier isolée** dans des classes pures (`ApplicationStatus`, `FollowUpPolicy`,
  `StatsCalculator`), testées sans contexte Spring.
- **Tests ciblés** : uniquement des tests unitaires sur la logique critique — transitions de
  statut, détection des relances, calcul des taux (17 tests). Pas de tests de controllers,
  d'intégration ou E2E : choix assumé pour un projet de cette taille.
- **Aucune bibliothèque de graphiques** : les statistiques sont des tableaux HTML avec des
  barres CSS proportionnelles.

## Architecture

```
src/main/java/fr/jobtracker
├── domain       entités JPA, enums, règles métier pures
├── repository   interfaces Spring Data
├── service      logique métier et transactions
├── controller   pages et fragments HTMX
├── dto          records d'entrée (validés) et de sortie
├── config       Clock, scheduling, création du dossier de la base
└── scheduler    job quotidien de détection des relances
src/main/resources
├── templates    Thymeleaf (une page par écran + fichiers de fragments)
└── static       CSS, htmx.min.js, app.js (copie du brouillon, messages d'erreur)
```

Les routes, formats et fragments HTMX sont décrits dans
[`docs/api-contract.md`](docs/api-contract.md).

## Développement multi-agents

Le projet a été développé avec Claude Code en mode multi-agents : un orchestrateur découpe
chaque fonctionnalité et délègue à des agents spécialisés définis dans
[`.claude/agents/`](.claude/agents/) — `backend-dev`, `frontend-dev`, `qa-checker`, `reviewer`,
`devops`.

- **Le contrat d'abord** : `docs/api-contract.md` (routes, formats, fragments, critères
  d'acceptation) est validé avant tout code, puis seul l'orchestrateur le modifie, avec accord.
- **Zones séparées** : chaque fichier appartient à un seul agent à la fois (backend =
  `src/main/java`, frontend = `templates` et `static`, devops = fichiers de conteneur), ce qui
  permet de faire travailler back et front en parallèle.
- **Cycle par fonctionnalité** : implémentation → vérification des critères par `qa-checker`
  → relecture du diff par `reviewer` → corrections renvoyées à l'agent concerné → commit.
- **Preuves exigées** : un rapport d'agent n'est accepté qu'avec les sorties des commandes
  (build, tests, requêtes `curl`), complétées par un test manuel dans le navigateur.

## Limites connues

- **Pas d'authentification ni de protection CSRF** : l'application est prévue pour tourner en
  local, pour une seule personne. Elle ne doit pas être exposée sur un réseau.
- **Schéma géré par `ddl-auto=update`**, sans outil de migration (Flyway, Liquibase) :
  suffisant ici, à remplacer avant toute évolution sérieuse du modèle.
- **Compteur « À relancer »** : après « Marquer comme relancée », le compteur de la barre de
  navigation se met à jour au rechargement de la page.
- **Podman rootless** : sans démon, `restart: unless-stopped` ne relance pas le conteneur
  après un redémarrage de WSL ou de la machine (il faut `podman compose up -d`, ou activer
  `podman-restart.service`).
- **`podman compose` sous WSL** : si `podman-compose` est installé dans `~/.local/bin`, il
  faut un shell de connexion (`bash -l`) pour qu'il soit dans le `PATH`.
- **Copie du brouillon** : elle utilise l'API Clipboard du navigateur ; si elle est refusée,
  le texte est sélectionné pour un Ctrl+C manuel.
