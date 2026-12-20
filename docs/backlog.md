# Backlog UniFlow

| ID | En tant que... | Je souhaite... | Critères d'acceptation | Statut |
| --- | --- | --- | --- | --- |
| UNIFLOW-1 | Administrateur | Ajouter un étudiant | Nom obligatoire, email valide et unique (201, 400, 409) | Fait |
| UNIFLOW-2 | Administrateur | Consulter, modifier et supprimer un étudiant | 200, 204, 404 si introuvable | Fait |
| UNIFLOW-3 | Administrateur | Rechercher un étudiant par nom | Recherche partielle, sans tenir compte des majuscules | Fait |
| UNIFLOW-4 | Administrateur | Gérer les formations (CRUD) | Titre obligatoire et unique, durée entre 1 et 2000 h | Fait |
| UNIFLOW-5 | Administrateur | Rechercher une formation par titre | Recherche partielle | Fait |
| UNIFLOW-6 | Administrateur | Inscrire un étudiant à une formation | 201 ; 404 si étudiant ou formation inexistant ; 409 si déjà inscrit | Fait |
| UNIFLOW-7 | Administrateur | Lister les étudiants d'une formation | Filtre `formationId` | Fait |
| UNIFLOW-8 | Administrateur | Annuler une inscription | 204 | Fait |
| UNIFLOW-9 | Équipe | Documenter l'API | Swagger accessible sur /swagger-ui.html | Fait |
| UNIFLOW-10 | Équipe | Lancer l'application avec Docker Compose | Données conservées après redémarrage | Fait |
| UNIFLOW-11 | Équipe | Déployer sur Kubernetes | Pods prêts, persistance, scaling, rolling update | Fait |
