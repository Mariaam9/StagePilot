# Collaboration à trois — StagePilot Angular + Thymeleaf

## Répartition des contributions

| Membre | Responsabilité | Dossiers principaux | Branche |
|---|---|---|---|
| 1 | SSR et interface web | controller/, templates/, static/css/, static/js/ | feature/ssr |
| 2 | REST et CSR | rest/, dto/, mapper/ (hors CompteFactory), RestExceptionHandler, frontend Angular et tests Angular | feature/rest-csr |
| 3 | Métier, persistance, sécurité et intégration | services, repositories, entités, configuration, exceptions métier, tests Java, Maven, Docker, Nginx, documentation | feature/metier-persistance |

Chaque archive contient une contribution complémentaire, et non une application autonome. Les trois archives s'ajoutent à la racine du même dépôt. Les CSS partagées sont fournies par le membre 1 ; les fichiers Docker/Nginx par le membre 3. Le projet complet nécessite les trois contributions.

## Création du dépôt

Une personne crée un dépôt GitHub privé avec un README initial sur main, invite les deux autres membres et crée une branche develop :

```bash
git switch main
git switch -c develop
git push -u origin develop
```

Chaque membre clone le même dépôt, configure son propre nom et son propre e-mail Git, puis crée sa branche depuis origin/develop. Par exemple, pour le membre SSR (sous Ubuntu) :

```bash
git fetch origin
git switch -c feature/ssr origin/develop
unzip -o "$(xdg-user-dir DOWNLOAD)/StagePilot_Membre1_SSR_V2.zip"
git status --short
git add -A
git commit -m "Ajout des interfaces SSR Thymeleaf"
git push -u origin feature/ssr
```

Pour le membre REST/CSR, utiliser feature/rest-csr et StagePilot_Membre2_REST_Angular_V2.zip. Pour le membre métier/intégration, utiliser feature/metier-persistance et StagePilot_Membre3_Metier_Integration_V2.zip. Chacun crée une Pull Request vers develop. Les membres relisent les contributions avant fusion.

## Intégration et exécution

Après fusion des trois contributions vers develop, chaque membre récupère la version complète :

```bash
git fetch origin
git switch develop
git pull --ff-only origin develop
bash scripts/configurer-hote.sh
docker compose up -d --build
docker compose ps
```

Ouvrir http://stagepilot:8080/login après démarrage de Spring Boot. Les tests Java et Angular sont exécutés au build. Effectuer aussi la recette du README et les vérifications de docs/VERIFICATION.md. Après validation, créer une PR develop vers main. Ne pas ajouter les mots de passe personnels, .env, node_modules, target ou données MySQL au dépôt. Aucun historique Git ni aucune PR réelle n'est fourni dans les archives.
