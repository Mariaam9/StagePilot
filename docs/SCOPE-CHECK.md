# Périmètre : traçabilité cours / ateliers

## Techniques reprises des ressources fournies

| Technique utilisée | Référence |
|---|---|
| POM, dépendances, cycle de vie, tests JUnit 5 | Cour 1 Maven ; Atelier 1 partie 3 |
| Spring Boot 3.5.5, @SpringBootApplication, injection par constructeur | Cour 3 Spring IoC, section « Mise en œuvre de IoC avec Spring Boot » ; Atelier 2 |
| Architecture MVC et multicouche | Cour 4 Architectures logicielles |
| MySQL, spring-boot-starter-data-jpa, application.properties | Atelier 3 parties 1 et 2 |
| @Entity, @Id, @GeneratedValue, @Column, @Temporal | Cour 5 ; Atelier 3 parties 2, 6, 9 |
| Services @Service et @Transactional | Atelier 3 partie 3 ; Cour 3 et 5 |
| JpaRepository, méthodes dérivées et JPQL @Query, @Param | Atelier 3 partie 4 ; Cour 5 |
| @ManyToOne | Atelier 3 partie 6 |
| @ManyToMany et @JoinTable | Atelier 3 partie 7 ; Atelier 6 Stateful |
| Héritage JPA SINGLE_TABLE et discriminants | Atelier 3 partie 10 ; Cour 5 |
| Thymeleaf, Spring MVC, Model | Atelier 4 partie 1 |
| Pagination Page, Pageable, PageRequest, recherche | Atelier 4 parties 3 et 4 |
| @Valid, BindingResult, contraintes et @DateTimeFormat | Atelier 4 parties 4 et 5 |
| Layout Thymeleaf | Atelier 4 partie 6 |
| Sélection d'associations dans les formulaires | Atelier 4 partie 7 |
| Bootstrap 3.3.7 | Fichier bootstrap.min.css inclus dans Atelier 4 (copie identique) |
| Contrôleurs REST, JSON, verbes HTTP, @RequestBody, @PathVariable, @JsonIgnore | Atelier 5 partie 1 |
| Authentification par session, JDBC, users, role, users_roles, @Secured | Atelier 6 partie 1 Stateful |
| Notion de protection CSRF | Atelier 6 Stateful (le TP illustre sa désactivation ; ici la protection reste activée) |

## Compléments explicitement approuvés

Le fichier Pasted text.txt identifiait les exceptions ; l'étudiante a ensuite confirmé « OK pour tous les compléments listés ».

| Complément | Justification |
|---|---|
| Dockerfile multi-stage + Compose, variables et healthcheck | Exigé par l'énoncé, pas de TP Docker fourni |
| Angular 20 + TypeScript, HttpClient, Router, forms | Nouvelle exigence du 26/12/2026 : Angular CSR réel et Thymeleaf SSR |
| Nginx + conteneur stagepilot | Compilation npm, distribution Angular et proxy même origine vers Spring ; nom du conteneur dans l’URL |
| @RestControllerAdvice, @ExceptionHandler, ResponseEntity et statuts HTTP | Gestion des erreurs REST exigée |
| BCryptPasswordEncoder | Hachage plutôt que NoOpPasswordEncoder |
| Adaptation Spring Security 6 : EnableMethodSecurity, authorizeHttpRequests, requestMatchers, SecurityContextHolder, CsrfToken | Syntaxe compatible avec la version Spring Boot choisie ; contrôle de session et protection CSRF |
| @JoinColumn dans @JoinTable | Fixer exactement les colonnes de jointure des requêtes JDBC de l'atelier 6 |
| Tests SpringBootTest et H2 en mémoire, JUnit | Vérifier ensemble les services et repositories sans MySQL local |
| CommandLineRunner pour les données de démonstration | Initialisation automatique si la base d'utilisateurs est vide |
| DTO manuels, Factory, Strategy, State léger en Java | Demandés dans Pasted text.txt, sans nouvelle dépendance |
| @Enumerated(EnumType.STRING) | Stocker lisiblement les statuts dans la base |
| Extension des requêtes JPQL par count et not exists, collections Java | Statistiques et contrôles métier nécessaires au sujet |

Aucune utilisation de JWT, Lombok, MapStruct, ModelMapper, Swagger/OpenAPI, Flyway, Liquibase, WebClient, Spring Cloud, React ou Vue. Angular est désormais utilisé pour le CSR, comme demandé le 26/12/2026.

Le fichier Pasted text.txt précise les compléments de l'énoncé et le périmètre accepté. Il ne constitue pas un support de cours.
