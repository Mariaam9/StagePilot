# Patrons de conception

| Patron | Problème | Solution | Classes |
|---|---|---|---|
| Layered / MVC | Mélanger interface, règles métier et accès aux données | Séparer contrôleurs, services, repositories, entités et vues | AdminController, StageService, StageRepository, templates |
| Repository | Répéter le code SQL d'accès aux entités | Interfaces Spring Data JPA et requêtes JPQL | StageRepository, EtudiantRepository, tous les repositories |
| Service Layer | Disperser les règles métier entre les écrans | Centraliser les règles et les transactions | StageServiceImpl, SuiviServiceImpl, AdministrationServiceImpl |
| IoC / Dependency Injection | Coupler les classes à la création de leurs collaborateurs | Injecter par constructeur des services et repositories Spring | Contrôleurs, services, mappers |
| DTO et Mapper | Exposer des entités JPA et des données sensibles en JSON | Objets de transfert et conversion manuelle | StageVueDto, StageMapper, SuiviMapper, CompteMapper |
| Factory | Dupliquer la création et la configuration des comptes | Créer la bonne sous-classe, associer le rôle et hacher le mot de passe | CompteFactory |
| Strategy | Mélanger plusieurs calculs de statistiques | Contrat commun, une implémentation par type de calcul | StrategieStatistique, StatistiqueParStatut, StatistiqueParEntreprise, StatistiqueParEnseignant |
| State léger | Autoriser des transitions de statut incohérentes | L'enum contient les transitions autorisées, vérifiées dans le service | StatutStage, StageServiceImpl |

Le patron State est une version simplifiée, sans classe par état. Les stratégies sont des beans Spring injectés dans StageServiceImpl : elles utilisent chacune une requête JPA de comptage. Pas de dépendance externe pour ces patrons.
