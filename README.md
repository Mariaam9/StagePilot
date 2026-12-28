# StagePilot

StagePilot est une application web de gestion et de suivi des stages universitaires. Elle centralise les affectations, les échéances, les avancements et les échanges pédagogiques entre étudiants, enseignants encadrants et administrateurs.

**Mini-projet Framework Spring — Institut International de Technologie (IIT), 2026–2027**

## Fonctionnalités

| Espace | Fonctionnalités |
| --- | --- |
| Administrateur | Gestion des étudiants, enseignants et entreprises ; création, affectation, approbation et clôture des stages ; tableau de bord statistique. |
| Enseignant | Consultation des stages encadrés ; planification des réunions ; observations et recommandations ; validation ou refus des étapes. |
| Étudiant | Consultation de son stage et de sa progression ; déclaration des avancements ; dépôt de livrables par description ou lien ; consultation des réunions et observations. |

L'accès aux fonctionnalités dépend du rôle de l'utilisateur. Chaque utilisateur possède un compte identifié par une adresse e-mail unique. Les listes d'étudiants et d'enseignants sont consultables par nom, prénom ou e-mail. La liste des stages permet de combiner une recherche par sujet avec les filtres statut, entreprise, encadrant et étudiant. Ces trois listes affichent 6 éléments par page.

## Technologies

| Couche | Technologies |
| --- | --- |
| Backend | Java 17, Spring Boot 3.5.5, Spring MVC |
| Persistance | Spring Data JPA, Hibernate, MySQL 8.4 |
| Sécurité | Spring Security, BCrypt, sessions HTTP, CSRF |
| Frontend | Angular 20, TypeScript, Thymeleaf, CSS |
| Infrastructure | Docker Compose, Nginx |

## Architecture

```mermaid
flowchart TB
    U[Navigateur] --> N[Nginx]
    N --> A[Angular CSR]
    N --> M[Spring MVC / Thymeleaf]
    U -->|Requêtes API REST| N
    N --> R[Contrôleurs REST]
    M --> S[Services métier]
    R --> S
    S --> J[Repositories Spring Data JPA]
    J --> D[(MySQL)]
```

L'administration et la connexion utilisent des vues Thymeleaf rendues côté serveur. Les espaces étudiant et enseignant disposent d'une interface Angular rendue côté client. Les deux interfaces partagent les mêmes services métier, les mêmes données et les mêmes règles d'autorisation.

Nginx publie l'application sur une origine unique et relaie les requêtes vers Spring Boot. La base de données et le backend communiquent au sein du réseau Docker.

## Installation et démarrage

### Prérequis

- Docker Engine
- Docker Compose v2
- Un environnement Linux avec accès au réseau pour le téléchargement initial des dépendances

Java, Maven et Node.js sont fournis par les images de construction Docker.

### Lancement

Depuis la racine du dépôt :

```bash
./scripts/configurer-hote.sh
docker compose up -d --build
docker compose ps
```

L'application est accessible à l'adresse **[http://stagepilot](http://stagepilot)**.

Le script configure la résolution locale de l'adresse. Si nécessaire, ajouter la ligne suivante dans `/etc/hosts` :

```text
127.0.0.1 stagepilot
```

### Services

| Service | Description | Port |
| --- | --- | --- |
| `stagepilot` | Serveur Nginx et interface Angular | 80 (hôte local) |
| `application` | Application Spring Boot | 8080 (interne) |
| `mysql` | Base de données `gestion_stages` | 3306 (interne) |

Les identifiants MySQL peuvent être configurés au moyen des variables d'environnement `MYSQL_PASSWORD` et `MYSQL_ROOT_PASSWORD`. Les données sont conservées dans le volume Docker `stages_mysql_role_enum`. Lors du premier démarrage, l'application initialise les comptes et les données de départ si la base est vide.

Le fichier `database/gestion_stages.sql` contient un jeu de données initial complet, destiné à une base vide. Il n'est pas importé automatiquement sur une base existante.

Pour consulter les journaux de l'application :

```bash
docker compose logs -f application
```

Pour arrêter les services tout en conservant les données :

```bash
docker compose down
```

## Organisation du projet

```text
StagePilot/
├── database/
│   └── gestion_stages.sql
├── frontend/
│   ├── src/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── scripts/
│   └── configurer-hote.sh
├── src/
│   └── main/
│       ├── java/tn/iit/stages/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── repository/
│       │   ├── rest/
│       │   └── service/
│       └── resources/
│           ├── static/
│           ├── templates/
│           └── application.properties
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

Les contrôleurs et l'API REST assurent la présentation et la communication HTTP. La couche service applique les règles métier et les transactions. Les repositories gèrent la persistance des entités. Les DTO et les mappers assurent les échanges entre les couches.

## Gestion du cycle de vie d'un stage

```mermaid
stateDiagram-v2
    [*] --> PLANIFIE
    PLANIFIE --> APPROUVE
    APPROUVE --> EN_COURS
    EN_COURS --> TERMINE
    PLANIFIE --> ANNULE
    APPROUVE --> ANNULE
    EN_COURS --> ANNULE
    TERMINE --> [*]
    ANNULE --> [*]
```

- Un étudiant ne peut disposer que d'un seul stage actif à la fois.
- L'approbation nécessite un enseignant encadrant.
- Le démarrage est autorisé entre les dates de début et de fin du stage.
- Les avancements, livrables, observations et validations d'étapes sont réservés aux stages en cours.
- Les réunions peuvent être organisées dès l'approbation.
- Un stage terminé ou annulé reste consultable dans l'historique.
- Les comptes et les entreprises associés à un stage ne peuvent pas être supprimés.
- Le téléphone d'une entreprise est facultatif ; lorsqu'il est renseigné, il comprend huit chiffres et peut être précédé de l'indicatif +216.

## API REST

| Méthode | Route | Description |
| --- | --- | --- |
| GET | `/api/session` | Session de l'utilisateur connecté |
| GET | `/api/admin/stages` | Recherche paginée des stages (sujet, statut, étudiant, encadrant, entreprise) |
| POST | `/api/admin/stages` | Création d'un stage |
| GET, PUT | `/api/admin/stages/{id}` | Consultation et modification |
| PUT | `/api/admin/stages/{id}/statut` | Changement de statut |
| GET | `/api/admin/statistiques` | Statistiques du tableau de bord |
| GET | `/api/etudiant/stages` | Stages de l'étudiant connecté |
| GET | `/api/enseignant/stages` | Stages encadrés par l'enseignant connecté |

Les opérations d'écriture sont protégées par un jeton CSRF. Le serveur contrôle l'autorisation pour chaque ressource, indépendamment de l'interface.

## Équipe

- Amal Jallouli
- Hadil Abdelkafi
- Mariem Kallel
