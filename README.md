# StagePilot — Gestion des stages et du suivi des étudiants

Mini-projet IIT — Framework Spring, 2026–2027.

**Version Angular + Thymeleaf** : Angular 20 (CSR) pour les espaces étudiant et enseignant ; Spring MVC + Thymeleaf (SSR) pour la connexion, l'administration et les vues de suivi SSR ; API REST Spring Boot 3.5.5, Java 17, Spring Security et MySQL 8.4. Les mêmes services et repositories Java sont utilisés par les deux présentations.

## 1. Architecture et adresse du projet

```mermaid
flowchart TD
    B[Navigateur : http://stagepilot:8080] --> G[Conteneur stagepilot : Angular compilé + Nginx]
    G -->|HTML SSR, login, CSS| MVC[Spring Boot : MVC + Thymeleaf]
    G -->|API REST JSON : /api/...| REST[Spring Boot : contrôleurs REST]
    MVC --> S[Services : règles métier + transactions]
    REST --> S
    S --> R[Repositories Spring Data JPA + entités]
    R -->|JDBC mysql:3306| DB[(Conteneur mysql)]
    DB --> V[(Volume stages_mysql)]
```

| Service Compose | Rôle | Port |
|---|---|---|
| `stagepilot` (nom du conteneur : `stagepilot`) | Angular compilé avec npm puis servi par Nginx ; point d'entrée et proxy | 8080 publié |
| `application` | Spring Boot : Thymeleaf, REST, métier, persistance | 8080 interne |
| `mysql` | Base gestion_stages, volume durable | 3306 interne |

L'adresse officielle est **http://stagepilot:8080**. Dans le réseau Compose, Docker résout les noms des services automatiquement ; depuis le PC hôte, le navigateur doit pouvoir résoudre le nom `stagepilot`. Le script fourni ajoute l'entrée `127.0.0.1 stagepilot` à /etc/hosts. L'adresse loopback sert uniquement au routage local vers le port publié par Docker. Aucun nom interne `application` ni `mysql` n'est utilisé par les requêtes du navigateur.

Les requêtes Angular utilisent des chemins relatifs (`/api/...`). Nginx transfère ces requêtes et toutes les routes SSR vers `http://application:8080`. Ceci conserve la même origine, le cookie de session et le CSRF ; aucun CORS ni JWT n'est nécessaire.

## 2. Lancement sur Ubuntu/Linux

Prérequis : Docker Engine et Compose v2, accès Internet pour les images et dépendances au premier build. Java, Maven et Node.js sont fournis par les images de construction ; pas besoin de les installer sur le PC.

Depuis le dossier contenant docker-compose.yml :

```bash
./scripts/configurer-hote.sh
docker compose config
docker compose up -d --build
docker compose ps
docker compose logs -f application
```

Le script peut demander le mot de passe sudo du PC (ne pas utiliser les mots de passe du projet). Ctrl+C quitte seulement les logs. Attendre le démarrage Spring Boot, puis ouvrir **http://stagepilot:8080/login**.

Sinon, ajouter manuellement la ligne suivante à /etc/hosts avec sudoedit :

```text
127.0.0.1 stagepilot
```

Vérifier ensuite :

```bash
getent hosts stagepilot
curl -I http://stagepilot:8080/login
curl -o /dev/null -s -w '%{http_code}\n' http://stagepilot:8080/api/session
```

Attendu : page login accessible ; API session sans authentification : 401.

Redémarrage courant : `docker compose up -d`. Après modification du code Angular ou Java : `docker compose up -d --build`. Arrêt sans effacer la base : `docker compose down`.

**Migration depuis l'ancienne version :** arrêter l'ancienne composition (sans -v), conserver le dossier précédent en sauvegarde, extraire cette archive dans un nouveau dossier mini-projet-stages, puis suivre les commandes ci-dessus. Le nom de projet Compose mini-projet-stages conserve le volume d'une installation précédente portant ce nom. Ne pas démarrer simultanément Spring depuis Eclipse sur le port 8080. Pour identifier un conflit de port : `ss -ltnp | grep ':8080'`.

Ne pas utiliser `docker compose down -v` si vous souhaitez conserver les données. Les identifiants MySQL d'une base existante restent ceux utilisés lors de son initialisation ; les valeurs par défaut sont réservées à la démonstration locale.

## 3. Comptes de démonstration

Créés seulement au premier démarrage si la table des utilisateurs est vide, avec mots de passe hachés BCrypt.

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | admin | Admin@2027 |
| Enseignant 1 | enseignant1 | Prof@2027 |
| Enseignant 2 | enseignant2 | Prof@2027 |
| Étudiant 1 | etudiant1 | Etud@2027 |
| Étudiant 2 | etudiant2 | Etud@2027 |
| Étudiant 3 | etudiant3 | Etud@2027 |

## 4. Démonstration des deux technologies

| Page | URL | Technologie |
|---|---|---|
| Connexion | http://stagepilot:8080/login | Thymeleaf SSR |
| Admin, comptes, entreprises, stages | http://stagepilot:8080/admin | Thymeleaf SSR |
| Dashboard de suivi (après login étudiant/enseignant) | http://stagepilot:8080/csr/#/dashboard | Angular CSR |
| Stage et popup | http://stagepilot:8080/csr/#/stage | Angular CSR |
| Calendrier | http://stagepilot:8080/csr/#/reunions | Angular CSR |
| Vue de suivi enseignant (alternative) | http://stagepilot:8080/enseignant | Thymeleaf SSR |
| Vue de suivi étudiant (alternative) | http://stagepilot:8080/etudiant | Thymeleaf SSR |

Les routes SSR et CSR partagent les mêmes données et droits. Le suivi détaillé Angular s'ouvre dans une fenêtre fermable par X, sans quitter la page. Il n'y a pas de double bouton ni de terme SSR/CSR visible dans la navigation principale.

Indicateurs du dashboard, calendrier, icônes, menu déroulant du compte, sidebar rétractable, déconnexion et design de la version précédente conservés. Le calendrier permet le changement de mois, la sélection d'un jour, la création/modification/suppression de réunion (enseignant) et la consultation (étudiant).

## 5. Organisation du code

- `src/main/java/tn/iit/stages/controller` : contrôleurs MVC, retournent les noms des vues Thymeleaf.
- `src/main/resources/templates` : vues SSR ; CSS et polices existantes dans static/css.
- `src/main/java/tn/iit/stages/rest` : API JSON ; DTO et gestion des erreurs.
- `service`, `service/impl` : règles métier, transactions et contrôles d'accès aux stages.
- `repository`, `entity` : persistance Spring Data JPA, Hibernate et MySQL.
- `frontend/src/main.ts` : démarrage Angular standalone, routeur et HttpClient.
- `frontend/src/app` : modèles TypeScript, ApiService, StageStore, composants interface/calendrier/popup.
- `frontend/package.json`, `package-lock.json`, `angular.json` : dépendances npm et configuration du build.
- `frontend/Dockerfile`, `frontend/nginx.conf` : build Angular et publication du point d'entrée.

L'ancien static/csr/app.js n'est plus utilisé ni inclus dans le projet. Les composants Angular reposent sur les templates, les bindings, les événements, les formulaires Angular, les signals et les services. Préfixe de base /csr/, navigation avec Angular Router. Session et CSRF récupérés par HttpClient.

## 6. Règles métier et API

- Un étudiant peut conserver un historique mais avoir au maximum un stage actif (PLANIFIE ou EN_COURS).
- PLANIFIE → EN_COURS ou ANNULE ; EN_COURS → TERMINE ou ANNULE. Un encadrant est requis pour démarrer. États finaux définitifs.
- Création automatique de trois étapes : Cadrage du sujet, Réalisation, Finalisation. A_VALIDER → VALIDEE ou REFUSEE ; REFUSEE → VALIDEE. Étape validée définitive.
- Les écritures de suivi sont réservées aux stages actifs et à l'utilisateur concerné. Contrôles côté serveur, indépendants de l'interface.
- L'étudiant d'un stage existant ne peut pas être changé. Les entreprises/comptes liés à un stage ne sont pas supprimables.
- Les livrables sont titre, description et/ou lien ; pas de téléversement de fichiers.

| Méthode | Route | Usage |
|---|---|---|
| GET | /api/session ; /api/csrf | Session et jeton CSRF |
| GET | /api/admin/stages?mc=&page=0 | Recherche paginée |
| POST | /api/admin/stages | Création |
| GET, PUT | /api/admin/stages/{id} | Lecture/modification |
| PUT | /api/admin/stages/{id}/statut?statut=EN_COURS | Transition |
| GET | /api/admin/statistiques | Statistiques |
| GET | /api/{role}/stages ; /api/{role}/stages/{id} | Stages et détail (étudiant/enseignant) |
| GET | /api/{role}/stages/{id}/{type} | avancements, livrables, reunions, observations, etapes |
| POST | /api/etudiant/stages/{id}/avancements ; /livrables | Déclarer/déposer |
| POST | /api/enseignant/stages/{id}/reunions ; /observations | Réunions/observations |
| PUT, DELETE | /api/enseignant/stages/{id}/reunions/{reunionId} | Modifier/supprimer |
| PUT | /api/enseignant/stages/{id}/etapes/{etapeId}?statut=VALIDEE | Valider/refuser |

Le suffixe après un point-virgule signifie une route distincte. {role} = enseignant ou etudiant. Les écritures REST nécessitent le jeton CSRF. Statuts HTTP : 200, 201, 204, 400, 401, 403, 404, 409. Les pages Thymeleaf gardent la redirection vers /login quand une session manque ; les requêtes API sans session utilisent HTTP 401.

## 7. Recette

1. Admin : créer un étudiant demo27, mot de passe Etud@2027, nom Démo, prénom Sara, email demo27@example.com, matricule DEMO27, formation Génie informatique. Créer un stage avec Nova Informatique, Amine Mansour, du 01/02/2027 au 30/06/2027, sujet Application de démonstration. Démarrer le stage.
2. Étudiant demo27 : ouvrir le dashboard Angular ; déclarer « Conception UML terminée », déposer un livrable Rapport V1 (description Version 1), ouvrir puis fermer la fenêtre de suivi.
3. Enseignant1 : sélectionner le stage de Sara ; ajouter réunion 15/02/2027, sujet Suivi, compte rendu Vérifier UML ; modifier puis supprimer une réunion de test ; ajouter observation et recommandation ; valider l'étape Cadrage.
4. Étudiant demo27 : vérifier les données et la progression. Enseignant2 : vérifier que ce stage ne figure pas dans ses stages.
5. Depuis les comptes de suivi, ouvrir aussi la vue Thymeleaf /enseignant ou /etudiant et vérifier les mêmes données.

## 8. Tests

Le Dockerfile Spring exécute les tests Maven avec H2 en mémoire. Le Dockerfile Angular exécute npm test et npm run build.

Si Node.js 22.13+ et npm sont installés sur une machine de développement :

```bash
cd frontend
npm ci
npm test
npm run build
```

Le test navigateur optionnel `frontend/tests/smoke_browser.py` utilise Playwright Python et Chromium et simule les réponses API. Il vérifie les composants Angular, les interactions et les en-têtes CSRF ; il ne remplace pas une recette intégrée Docker réelle. Consulter docs/VERIFICATION.md.

Voir aussi docs/ARCHITECTURE.md, docs/PATTERNS.md, docs/SCOPE-CHECK.md et docs/GIT-WORKFLOW.md.
