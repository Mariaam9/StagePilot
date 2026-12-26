# Migration CSR JavaScript → Angular

## Pourquoi Angular ?

Le CSR de la version précédente construisait des chaînes HTML dans un script JavaScript natif. La consigne mise à jour exige désormais Angular + Thymeleaf : le rendu côté navigateur repose donc sur des composants Angular et leurs templates, sans reproduire le rendu via innerHTML. Angular Router gère la navigation côté client ; HttpClient appelle l'API REST existante.

## Où trouver le code Angular ?

| Fichier | Responsabilité |
|---|---|
| frontend/src/main.ts | bootstrapApplication, provideRouter, provideHttpClient |
| frontend/src/app/models.ts | Interfaces TypeScript des DTO échangés |
| frontend/src/app/api.service.ts | HttpClient, récupération du CSRF, écriture REST, traitement d'erreur |
| frontend/src/app/stage-store.service.ts | Signals de session, stages, état du stage courant, chargement, actions et état du dialogue |
| frontend/src/app/app.component.* | Navigation globale, sidebar, menu compte, choix de stage et formulaires logout |
| frontend/src/app/stage-page.component.* | Vues dashboard, stage, avancements, livrables, réunions, observations |
| frontend/src/app/stage-content.component.* | Sections réutilisables (étapes, informations, graphique et listes) |
| frontend/src/app/calendar.component.* et calendar.ts | Calendrier Angular et fonctions pures |
| frontend/src/app/stage-dialog.component.* | Détail, onglets et formulaires Angular |
| frontend/src/app/ui.component.ts | Composants statut et métrique |

## Une requête (étudiant)

1. Le navigateur charge /csr/ depuis stagepilot.
2. Angular initialise ApiService et StageStore, appelle /api/session et /api/csrf.
3. L'étudiant saisit un avancement dans un formulaire Angular. NgForm et les bindings synchronisent les champs.
4. StageStore appelle ApiService.write ; HttpClient envoie le POST JSON et le jeton CSRF vers /api/etudiant/stages/{id}/avancements.
5. Nginx transmet à application:8080. Spring Security contrôle la session et le rôle ; EtudiantRestController appelle SuiviServiceImpl, qui contrôle le stage/les règles et appelle AvancementRepository.
6. MySQL persiste l'avancement ; Spring retourne HTTP 201. Angular recharge les données et actualise le template.

## Une requête (administration)

Navigateur → stagepilot:8080/admin → Nginx → AdminController → services → repos JPA → MySQL. Spring transmet les attributs au template Thymeleaf, puis renvoie le HTML via Nginx.

Il s'agit toujours d'un monolithe métier Spring Boot : les trois conteneurs distinguent la présentation Angular, l'application Java et la base, sans créer de microservices métier.

## Nom du conteneur et URL

Le service et conteneur d'entrée sont nommés stagepilot. Le réseau Compose résout stagepilot, application et mysql par DNS interne. Depuis le navigateur du PC, le script scripts/configurer-hote.sh associe stagepilot à l'adresse hôte publiée. L'adresse de démonstration est http://stagepilot:8080.

Le proxy conserve la même origine externe ; l'API Angular ne contient pas d'hôte codé en dur. Le port du backend et celui de MySQL ne sont pas publiés directement.

## Documents précédents

Les versions du rapport et du guide qui décrivent le CSR JavaScript natif ou deux conteneurs doivent être révisées pour correspondre à cette nouvelle architecture.
