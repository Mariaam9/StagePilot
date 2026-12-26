# Vérifications — version Angular + Thymeleaf, 26/12/2026

## Vérifications réellement effectuées

- Installation des dépendances Angular à partir de package.json et création de package-lock.json.
- Compilation de production Angular avec templates et TypeScript stricts : réussie (ng build).
- Cinq tests Node sur les fonctions de calendrier : février, année bissextile, six semaines, passage d'année, sélection de date et liens HTTP uniquement : réussis.
- Recette navigateur Chromium sur les fichiers Angular compilés, thème CSS réel du projet, avec API simulée :
  - étudiant : dashboard, menu et sidebar, popup de suivi et fermeture X, déclaration d'avancement, dépôt et détail livrable, calendrier et compte rendu, observation, formulaire POST de déconnexion et jeton CSRF ;
  - enseignant : choix du stage, validation/refus des étapes, ajout/modification/suppression de réunion, navigation du calendrier, ajout d'observation et déconnexion ;
  - absence de session : redirection du frontend vers /login sur HTTP 401.
- Structure YAML Compose analysée ; service stagepilot seul à publier le port 8080 ; application et mysql internes.
- Syntaxe Bash du script configurer-hote.sh contrôlée.
- Suppression du CSR historique JavaScript ; conservation des services métier, entités, repositories, API et vues Thymeleaf. Adaptations Java limitées à redirection de connexion et traitement de l'API sans session.

Les réponses REST du test navigateur sont simulées. Les résultats ne constituent pas une exécution intégrée du backend, du proxy ou de MySQL.

## À vérifier sur un poste équipé de Docker

Docker, Maven et le JDK de compilation ne sont pas disponibles dans l'environnement de modification. Le build Docker complet, les 17 tests JUnit (15 existants, 2 ajoutés pour les accès HTTP) et le démarrage réel des trois conteneurs restent à confirmer.

```bash
./scripts/configurer-hote.sh
docker compose config
docker compose up -d --build
docker compose ps
docker compose logs --tail=100 application
curl -I http://stagepilot:8080/login
curl -s -o /dev/null -w '%{http_code}\n' http://stagepilot:8080/api/session
```

Attendus : trois services démarrés ; MySQL healthy ; Spring Boot démarré ; accès à la page de connexion ; 401 pour l'API session anonyme. Puis exécuter la recette du README avec les comptes de démonstration. Ne pas présenter les résultats attendus comme déjà obtenus.

## Répartition des technologies

Angular CSR est servi depuis un conteneur distinct Nginx. Spring Boot conserve MVC + Thymeleaf pour les vues SSR et REST pour les appels Angular. Nginx garde la même origine externe, de sorte que l'authentification par session et le CSRF servent aux deux interfaces. Les règles métier et la base n'ont pas été dupliquées.

## Correctif d'authentification après le premier build réel

Le journal de la première construction sur le poste utilisateur confirme le build Angular/Nginx, la réussite de 16 tests JUnit sur 17, et l'échec du test de redirection SSR (401 au lieu de 302). SecurityConfig utilise désormais un point d'entrée d'authentification explicite : 401 pour les routes /api/**, redirection /login pour les autres routes protégées. Le test initial reste inchangé ; le nouveau build Docker doit confirmer sa réussite.
