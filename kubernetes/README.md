# Déploiement de UniFlow sur Kubernetes (Minikube)

## Variante utilisée pour la démonstration : Kubernetes de Docker Desktop

Minikube a échoué sur le poste de démonstration (système de fichiers en lecture seule après une mise en pause de Docker Desktop). Le déploiement a donc été réalisé sur le cluster Kubernetes intégré à Docker Desktop (kubeadm), avec exactement les mêmes manifestes. Seules deux étapes changent :

| Étape | Minikube | Docker Desktop |
| --- | --- | --- |
| 1. Démarrer le cluster | `minikube start --driver=docker --cpus=2 --memory=4096` | Docker Desktop → Kubernetes → Create cluster (Kubeadm), puis `kubectl config use-context docker-desktop` |
| 2. Construire l'image | `minikube image build -t uniflow:1.0 .` | `docker build -t uniflow:1.0 .` |

Les étapes 3 à 11 ci-dessous sont identiques. Pour la mise à jour progressive sans reconstruire l'image : `docker tag uniflow:1.0 uniflow:1.1`.

Toutes les commandes se lancent depuis la racine du projet, dans PowerShell.

## 1. Démarrer le cluster

```powershell
minikube start --driver=docker --cpus=2 --memory=4096
kubectl get nodes
```

## 2. Construire l'image dans Minikube

```powershell
minikube image build -t uniflow:1.0 .
minikube image ls | Select-String uniflow
```

L'image est construite directement dans le cluster : aucun registre n'est nécessaire.

## 3. Créer le namespace et le Secret

```powershell
kubectl apply -f kubernetes/namespace.yaml
kubectl -n uniflow create secret generic uniflow-secret --from-literal=POSTGRES_USER=uniflow --from-literal=POSTGRES_PASSWORD=MotDePasse_Demo_2026
```

Le fichier `secret.yaml` n'est qu'un modèle : le vrai Secret est créé dans le cluster et n'est jamais versionné.

## 4. Déployer PostgreSQL puis l'application

```powershell
kubectl apply -f kubernetes/configmap.yaml
kubectl apply -f kubernetes/postgres-service.yaml
kubectl apply -f kubernetes/postgres-statefulset.yaml
kubectl apply -f kubernetes/deployment.yaml
kubectl apply -f kubernetes/service.yaml
kubectl -n uniflow get pods --watch
```

Attendre que tous les Pods soient `Running` et `1/1` (Ctrl + C pour quitter).

## 5. Afficher les objets

```powershell
kubectl -n uniflow get pods,services,deployments,statefulsets,pvc
```

## 6. Accéder à l'API

```powershell
kubectl -n uniflow port-forward svc/uniflow 8090:8080
```

Dans un autre terminal :

```powershell
curl.exe http://localhost:8090/actuator/health
curl.exe -X POST http://localhost:8090/api/etudiants -H "Content-Type: application/json" -d '{\"nom\":\"Sara Alaoui\",\"email\":\"sara@univ.ma\"}'
curl.exe http://localhost:8090/api/etudiants
```

Swagger : http://localhost:8090/swagger-ui.html

## 7. Tester la persistance

```powershell
kubectl -n uniflow delete pod postgres-0
kubectl -n uniflow get pods --watch
curl.exe http://localhost:8090/api/etudiants
```

Le StatefulSet recrée `postgres-0` avec le même volume : l'étudiant ajouté est toujours présent.

## 8. Logs et diagnostic

```powershell
kubectl -n uniflow logs deployment/uniflow
kubectl -n uniflow describe pod <nom-du-pod>
```

Panne simulée : demander une image inexistante.

```powershell
kubectl -n uniflow set image deployment/uniflow uniflow=uniflow:inexistante
kubectl -n uniflow get pods
kubectl -n uniflow describe pod <nom-du-nouveau-pod>
```

Le nouveau Pod reste en `ErrImageNeverPull` ou `ImagePullBackOff`, mais les anciens continuent de servir (`maxUnavailable: 0`).
Retour arrière :

```powershell
kubectl -n uniflow rollout undo deployment/uniflow
```

## 9. Mise à l'échelle

```powershell
kubectl -n uniflow scale deployment/uniflow --replicas=3
kubectl -n uniflow get pods
```

## 10. Mise à jour progressive (rolling update)

```powershell
minikube image build -t uniflow:1.1 .
kubectl -n uniflow set image deployment/uniflow uniflow=uniflow:1.1
kubectl -n uniflow rollout status deployment/uniflow
kubectl -n uniflow rollout history deployment/uniflow
```

## 11. Nettoyage

```powershell
kubectl delete namespace uniflow
minikube stop
```
