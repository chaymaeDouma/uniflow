
# UniFlow — Plateforme de suivi des formations
 eb51949ec8079bce034c3e50e62c4d0c87beed2b
![CI](https://github.com/chaymaeDouma/uniflow/actions/workflows/ci.yml/badge.svg)

UniFlow est une API REST qui gère les **étudiants**, les **formations** et les **inscriptions**.
Le projet met en place une chaîne DevOps complète : Git, tests automatisés, Docker, Docker Compose, Kubernetes (Minikube) et GitHub Actions.

## Technologies

| Besoin | Technologie |
| --- | --- |
| Langage | Java 21 |
| Framework | Spring Boot 3.5, Spring Data JPA, Bean Validation |
| Base de données | PostgreSQL 16 (H2 en mémoire pour les tests) |
| Tests | JUnit 5, MockMvc (tests d'API) |
| Documentation API | OpenAPI / Swagger (springdoc) |
| Conteneurisation | Docker (build multi-stage), Docker Compose |
| Orchestration | Kubernetes local avec Minikube |
| CI | GitHub Actions |

## Modèle de données

```mermaid
erDiagram
    ETUDIANT ||--o{ INSCRIPTION : "s'inscrit"
    FORMATION ||--o{ INSCRIPTION : "reçoit"
    ETUDIANT {
        Long id PK
        String nom "obligatoire, 100 max"
        String email "obligatoire, valide, unique"
    }
    FORMATION {
        Long id PK
        String titre "obligatoire, unique"
        String description "500 max"
        Integer dureeHeures "entre 1 et 2000"
    }
    INSCRIPTION {
        Long id PK
        Long etudiant_id FK
        Long formation_id FK
        LocalDate dateInscription
    }
```

Un étudiant ne peut être inscrit qu'une seule fois à une même formation (contrainte d'unicité).

## API

| Méthode | Adresse | Rôle |
| --- | --- | --- |
| GET | `/api/etudiants` | Lister les étudiants (`?nom=` ou `?formationId=` pour filtrer) |
| GET | `/api/etudiants/{id}` | Consulter un étudiant |
| POST | `/api/etudiants` | Ajouter un étudiant |
| PUT | `/api/etudiants/{id}` | Modifier un étudiant |
| DELETE | `/api/etudiants/{id}` | Supprimer un étudiant et ses inscriptions |
| GET | `/api/formations` | Lister les formations (`?titre=` pour filtrer) |
| GET / POST / PUT / DELETE | `/api/formations/{id}` | CRUD des formations |
| GET | `/api/inscriptions` | Lister les inscriptions (`?etudiantId=` ou `?formationId=`) |
| POST | `/api/inscriptions` | Inscrire un étudiant : `{"etudiantId":1,"formationId":1}` |
| DELETE | `/api/inscriptions/{id}` | Annuler une inscription |

Documentation interactive : http://localhost:8080/swagger-ui.html

### Codes d'erreur

| Code | Cas |
| --- | --- |
| 400 | Données invalides (nom vide, email invalide, durée hors limites) |
| 404 | Étudiant, formation ou inscription introuvable |
| 409 | Email ou titre déjà utilisé, étudiant déjà inscrit |

Chaque erreur renvoie un JSON : `{"status":409,"erreur":"Conflict","message":"Cet email est déjà utilisé","date":"..."}`.

## Lancer le projet avec Docker Compose

Prérequis : Docker Desktop démarré. Java et Maven ne sont pas nécessaires sur le poste : la compilation se fait dans l'image Docker.

```powershell
git clone https://github.com/chaymaeDouma/uniflow.git
cd uniflow
Copy-Item .env.example .env
# Modifier le mot de passe dans .env
docker compose up --build -d
docker compose ps
docker compose logs -f web
```

Tester l'API :

```powershell
curl.exe http://localhost:8080/actuator/health
curl.exe -X POST http://localhost:8080/api/etudiants -H "Content-Type: application/json" -d '{\"nom\":\"Sara Alaoui\",\"email\":\"sara@univ.ma\"}'
curl.exe http://localhost:8080/api/etudiants
```

Vérifier la persistance :

```powershell
docker compose down
docker compose up -d
curl.exe http://localhost:8080/api/etudiants
```

L'étudiant est toujours présent grâce au volume `donnees_postgres`. Attention : `docker compose down -v` supprime aussi le volume et les données.

## Lancer les tests

Dans GitHub Actions, les tests se lancent automatiquement à chaque push et pull request.
En local, sans installer Maven :

```powershell
docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B test
```

Les tests utilisent une base H2 en mémoire (profil `test`) : aucun PostgreSQL n'est nécessaire.

## Déployer sur Kubernetes

Voir [kubernetes/README.md](kubernetes/README.md).

## Organisation Git

- `main` : versions stables
- `develop` : intégration
- `feature/*` : une branche par fonctionnalité, fusionnée par pull request après revue

## Structure

```
uniflow/
├── Dockerfile            # build multi-stage
├── .dockerignore
├── .gitignore
├── compose.yaml          # application + PostgreSQL
├── .env.example          # modèle des variables (le vrai .env n'est pas versionné)
├── pom.xml
├── src/                  # code et tests
├── kubernetes/           # manifestes Kubernetes
├── docs/backlog.md       # backlog
└── .github/workflows/    # pipeline CI
```
