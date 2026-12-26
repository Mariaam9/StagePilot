# Architecture et préparation du rapport

## Architecture logique

Application Spring Boot monolithique, organisée en couches :
- Présentation SSR : navigateur → contrôleur MVC → service → modèle → template Thymeleaf.
- Présentation CSR : navigateur Angular (composants, Router, HttpClient) → Nginx → contrôleur REST → service → DTO JSON.
- Métier : règles de gestion, sécurité des méthodes et transactions.
- Persistance : Spring Data JPA → Hibernate → MySQL.

## Diagramme de paquetages (relations de dépendance)

```mermaid
flowchart TD
    Controller[controller / Thymeleaf] --> Service[service / impl]
    Angular[Angular : components / services] -->|HTTP via Nginx| Rest[rest / JSON]
    Rest --> Service
    Rest --> Dto[dto]
    Mapper[mapper] --> Dto
    Mapper --> Entity[entity]
    Service --> Repository[repository]
    Service --> Entity
    Repository --> Entity
    Config[config] --> Service
    Repository --> MySQL[(MySQL)]
```

Les contrôleurs métier passent par les services. SessionRestController consulte le repository utilisateur pour le nom affiché. Les mappers servent à communiquer avec les DTO.

## Diagramme de classes métier

```mermaid
classDiagram
    Utilisateur <|-- Administrateur
    Utilisateur <|-- Etudiant
    Utilisateur <|-- Enseignant
    Utilisateur "*" -- "*" Role
    Etudiant "1" <-- "*" Stage
    Enseignant "0..1" <-- "*" Stage
    Entreprise "1" <-- "*" Stage
    Stage "1" <-- "*" EtapeStage
    Stage "1" <-- "*" Avancement
    Stage "1" <-- "*" Livrable
    Stage "1" <-- "*" ReunionSuivi
    Stage "1" <-- "*" Observation
    class Stage{
        Long id
        String sujet
        Date dateDebut
        Date dateFin
        StatutStage statut
    }
    class Utilisateur{
        String username
        String nom
        String prenom
        String email
        String password
        boolean actived
    }
```

SINGLE_TABLE conserve le modèle de l'authentification JDBC avec les trois catégories d'utilisateurs dans users. Les stages référencent des entités de la bonne sous-classe. Les cardinalités 1 du métier sont contrôlées par les services ; le maximum d'un stage actif par étudiant est une règle métier.

## Déploiement

```mermaid
flowchart LR
    Navigateur[Navigateur : stagepilot:8080] -->|HTTP 8080| Front[stagepilot : Nginx + Angular compilé]
    Front -->|/api, MVC, login, CSS| App[application : Spring Boot]
    App -->|JDBC mysql:3306| BD[(mysql : MySQL)]
    BD --> Volume[(Volume stages_mysql)]
```

Le conteneur stagepilot publie le port 8080, distribue Angular sous /csr/ et transmet le reste à application. Les requêtes internes utilisent les noms de services Compose. Le navigateur résout stagepilot grâce à /etc/hosts sur le PC hôte. Les containers backend/base ne publient pas leurs ports. Authentification session, même origine et CSRF conservés.

## Séquence SSR – création d'un stage

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant C as AdminController
    participant S as StageService
    participant R as StageRepository
    participant B as MySQL
    A->>C: POST formulaire
    C->>C: Validation @Valid
    C->>S: enregistrer(StageDto)
    S->>R: Vérifier stage actif
    R->>B: JPQL
    B-->>R: Résultats
    S->>S: Vérifier dates et affectation
    S->>R: save
    R->>B: INSERT
    S-->>C: Stage
    C-->>A: Redirection vers liste
```

Les vérifications sont dans le service et non seulement dans le formulaire.

## Séquence CSR – déclaration d'avancement

```mermaid
sequenceDiagram
    actor E as Étudiant
    participant JS as Angular / HttpClient
    participant REST as EtudiantRestController
    participant S as SuiviService
    participant SS as StageService
    participant R as AvancementRepository
    E->>JS: Saisir description
    JS->>REST: POST JSON + jeton CSRF
    REST->>S: declarerAvancement
    S->>SS: consulter(stageId)
    SS->>SS: Vérifier propriétaire
    S->>R: save
    R-->>S: Avancement enregistré
    S-->>REST: Entité
    REST-->>JS: 201 DTO
    JS-->>E: Confirmation
```

Le navigateur transmet le cookie de session et le jeton CSRF ; le service contrôle l'identité de l'étudiant. Le client ne reçoit pas de mot de passe ni d'entité JPA brute.

## Rapport

Ces diagrammes et le README constituent une base pour les parties du rapport exigé (15–20 pages hors annexes).

- Introduction et cahier des charges.
- Architecture logique et physique.
- Conception UML (compléter les diagrammes de classes par couche).
- Réalisation et API.
- Travail collaboratif (ajouter les preuves et PR réelles).
- Tests, résultats réellement obtenus et déploiement (ajouter les captures du lancement).
